package com.japango.backend;

import com.japango.backend.catalog.PlaceLookup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "server.address=127.0.0.1")
@Import(JapanGoApiTest.TestAuthentication.class)
class JapanGoApiTest {
    private static final String FAVORITES = "/me/favorites";
    private static final String TEST_TOKEN_PREFIX = "test-token-";
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PlaceLookup places;

    @Autowired
    private TransactionTemplate transactions;

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Test
    void catalogReturnsPlacesAndFindsAPlaceById() throws Exception {
        JsonNode places = JSON.readTree(expectStatus(200, send("GET", "/places", null)).body());
        assertTrue(places.isArray());
        assertFalse(places.isEmpty());
        assertEquals("1", places.get(0).path("id").asString());

        JsonNode place = JSON.readTree(expectStatus(200, send("GET", "/places/1", null)).body());
        assertEquals("1", place.path("id").asString());
        assertEquals("Fushimi Inari Taisha", place.path("name").asString());
        assertTrue(place.path("imageURLs").isArray());
    }

    @Test
    void catalogReturnsNotFoundForAnUnknownPlace() throws Exception {
        expectNotFound(send("GET", "/places/no-such-place", null), "Place not found");
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /me/favorites",
            "PUT, /me/favorites/1",
            "PATCH, /me/favorites/1",
            "DELETE, /me/favorites/1",
            "DELETE, /me/favorites"
    })
    void favoritesRequireAnAuthenticatedUser(String method, String path) throws Exception {
        expectStatus(401, send(method, path, null));
    }

    @Test
    void favoritesRejectAnInvalidBearerToken() throws Exception {
        expectStatus(401, send("GET", FAVORITES, "invalid-token"));
    }

    @Test
    void repeatedPutCreatesOneFavoriteAndPreservesItsNote() throws Exception {
        String token = tokenFor("repeat-put-user");
        assertTrue(getFavorites(token).isEmpty());

        expectStatus(204, send("PUT", FAVORITES + "/1", token));
        assertTrue(getFavorites(token).get(0).path("note").isNull());

        expectStatus(204, updateNote(FAVORITES + "/1", token, "Arrive early"));
        expectStatus(204, send("PUT", FAVORITES + "/1", token));

        JsonNode favorites = getFavorites(token);
        assertEquals(1, favorites.size());
        JsonNode favorite = favorites.get(0);
        assertEquals("1", favorite.path("id").asString());
        assertEquals("Fushimi Inari Taisha", favorite.path("name").asString());
        assertEquals("Arrive early", favorite.path("note").asString());
        assertFalse(favorite.has("place"));
    }

    @Test
    void commandsReturnNotFoundForAnUnknownPlaceOrFavorite() throws Exception {
        String token = tokenFor("missing-favorite-user");

        expectNotFound(send("PUT", FAVORITES + "/no-such-place", token), "Place not found");
        expectNotFound(updateNote(FAVORITES + "/1", token, "Arrive early"), "Favorite not found");
        assertTrue(getFavorites(token).isEmpty());
    }

    @Test
    void placeLookupPreventsAnExclusiveRowLockUntilTheTransactionEnds() {
        var exclusiveLock = new TransactionTemplate(transactions.getTransactionManager());
        exclusiveLock.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        String query = "SELECT id FROM catalog_places WHERE id = ? FOR UPDATE SKIP LOCKED";

        transactions.executeWithoutResult(status -> {
            assertTrue(places.lockById("1"));
            var availablePlaces = exclusiveLock.execute(other -> jdbc.queryForList(query, String.class, "1"));
            assertEquals(List.of(), availablePlaces);
        });

        assertEquals(List.of("1"), exclusiveLock.execute(status -> jdbc.queryForList(query, String.class, "1")));
    }

    @Test
    void patchRequiresANoteAndPreservesTheExistingNoteOnBadInput() throws Exception {
        String token = tokenFor("note-validation-user");
        String path = FAVORITES + "/1";
        expectStatus(204, send("PUT", path, token));
        expectStatus(204, updateNote(path, token, "Original note"));

        expectStatus(400, send("PATCH", path, token, "{}"));
        expectStatus(400, send("PATCH", path, token, "{\"note\":null}"));

        assertEquals("Original note", getFavorites(token).get(0).path("note").asString());
    }

    @Test
    void patchAccepts500CharactersAndRejects501WithoutChangingTheNote() throws Exception {
        String token = tokenFor("note-length-user");
        String path = FAVORITES + "/1";
        String allowedNote = "я".repeat(500);
        expectStatus(204, send("PUT", path, token));

        expectStatus(204, updateNote(path, token, allowedNote));
        expectStatus(400, updateNote(path, token, allowedNote + "я"));

        assertEquals(allowedNote, getFavorites(token).get(0).path("note").asString());
    }

    @Test
    void emptyNoteClearsTheNoteAndKeepsTheFavorite() throws Exception {
        String userId = "clear-note-user";
        String token = tokenFor(userId);
        String path = FAVORITES + "/1";
        expectStatus(204, send("PUT", path, token));
        expectStatus(204, updateNote(path, token, "Arrive early"));

        expectStatus(204, updateNote(path, token, ""));

        JsonNode favorites = getFavorites(token);
        assertEquals(1, favorites.size());
        assertTrue(favorites.get(0).path("note").isNull());
        assertEquals(Boolean.TRUE, jdbc.queryForObject(
                "SELECT note IS NULL FROM favorite_places WHERE user_id = ? AND place_id = ?",
                Boolean.class, userId, "1"));
    }

    @Test
    void databaseRejectsAnOversizedNoteEvenWithoutHttpValidation() throws Exception {
        String userId = "database-note-limit-user";
        expectStatus(204, send("PUT", FAVORITES + "/1", tokenFor(userId)));

        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(
                "UPDATE favorite_places SET note = ? WHERE user_id = ? AND place_id = ?",
                "я".repeat(501), userId, "1"));

        assertTrue(getFavorites(tokenFor(userId)).get(0).path("note").isNull());
    }

    @Test
    void usersCanOnlyReadUpdateAndDeleteTheirOwnFavorites() throws Exception {
        String alice = tokenFor("alice");
        String bob = tokenFor("bob");
        String sharedPlace = FAVORITES + "/1";

        expectStatus(204, send("PUT", sharedPlace, alice));
        expectStatus(204, send("PUT", FAVORITES + "/2", alice));
        expectStatus(204, send("PUT", sharedPlace, bob));
        expectStatus(204, updateNote(sharedPlace, bob, "Bob's note"));
        expectStatus(204, updateNote(sharedPlace + "?userId=bob", alice, "Alice's note"));

        JsonNode aliceFavorites = getFavorites(alice);
        assertEquals(2, aliceFavorites.size());
        assertEquals("Alice's note", aliceFavorites.get(0).path("note").asString());

        expectStatus(204, send("DELETE", sharedPlace + "?userId=bob", alice));
        expectStatus(204, send("DELETE", sharedPlace, alice));
        JsonNode remaining = getFavorites(alice);
        assertEquals(1, remaining.size());
        assertEquals("2", remaining.get(0).path("id").asString());

        expectStatus(204, send("DELETE", FAVORITES + "?userId=bob", alice));
        assertTrue(getFavorites(alice).isEmpty());

        JsonNode bobFavorites = getFavorites(bob);
        assertEquals(1, bobFavorites.size());
        assertEquals("1", bobFavorites.get(0).path("id").asString());
        assertEquals("Bob's note", bobFavorites.get(0).path("note").asString());
    }

    private JsonNode getFavorites(String token) throws IOException, InterruptedException {
        var response = expectStatus(200, send("GET", FAVORITES, token));
        JsonNode favorites = JSON.readTree(response.body());
        assertTrue(favorites.isArray());
        return favorites;
    }

    private HttpResponse<String> updateNote(String path, String token, String note)
            throws IOException, InterruptedException {
        return send("PATCH", path, token, JSON.writeValueAsString(Map.of("note", note)));
    }

    private HttpResponse<String> send(String method, String path, String token)
            throws IOException, InterruptedException {
        return send(method, path, token, null);
    }

    private HttpResponse<String> send(String method, String path, String token, String body)
            throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(10));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.header("Content-Type", "application/json");
        }

        var publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);
        return HTTP.send(request.method(method, publisher).build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> expectStatus(int status, HttpResponse<String> response) {
        assertEquals(status, response.statusCode(), response::body);
        return response;
    }

    private static void expectNotFound(HttpResponse<String> response, String detail) {
        expectStatus(404, response);
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/problem+json"));
        JsonNode problem = JSON.readTree(response.body());
        assertEquals(404, problem.path("status").asInt());
        assertEquals(detail, problem.path("detail").asString());
    }

    private static String tokenFor(String userId) {
        return TEST_TOKEN_PREFIX + userId;
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class TestAuthentication {
        @Bean
        JwtDecoder jwtDecoder() {
            return token -> {
                if (!token.startsWith(TEST_TOKEN_PREFIX) || token.length() == TEST_TOKEN_PREFIX.length()) {
                    throw new BadJwtException("Unknown test token");
                }

                return Jwt.withTokenValue(token)
                        .header("alg", "RS256")
                        .subject(token.substring(TEST_TOKEN_PREFIX.length()))
                        .build();
            };
        }
    }
}
