package com.japango.backend.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
class JwtSecurityTest {
    private static final String USER_ID = "signed-jwt-user";
    private static final String KEY_ID = "test-signing-key";
    private static final RSAKey SIGNING_KEY = generateKey();
    private static final RSAKey OTHER_KEY = generateKey();
    private static final AtomicInteger KEY_REQUESTS = new AtomicInteger();
    private static final HttpServer KEY_SERVER = startKeyServer();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    @LocalServerPort
    private int port;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuer;

    @Value("${spring.security.oauth2.resourceserver.jwt.audiences}")
    private String audience;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void configureTestServices(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
                () -> "http://127.0.0.1:" + KEY_SERVER.getAddress().getPort() + "/jwks");
    }

    @AfterAll
    static void stopKeyServer() {
        KEY_SERVER.stop(0);
    }

    @Test
    void acceptsAValidSignatureAndUsesTheSubjectAsTheUserId() throws Exception {
        jdbc.update("INSERT INTO favorite_places (user_id, place_id) VALUES (?, ?)", USER_ID, "1");
        jdbc.update("INSERT INTO favorite_places (user_id, place_id) VALUES (?, ?)", "another-user", "2");

        var response = getFavorites(sign(SIGNING_KEY, validClaims()));

        assertEquals(200, response.statusCode(), response::body);
        JsonNode favorites = JsonMapper.builder().build().readTree(response.body());
        assertEquals(1, favorites.size());
        assertEquals("1", favorites.get(0).path("id").asString());
        assertTrue(KEY_REQUESTS.get() > 0, "The real decoder must fetch the public signing key");
    }

    @Test
    void rejectsATokenForAnotherProject() throws Exception {
        assertUnauthorized(sign(SIGNING_KEY, validClaims().audience(audience + "-other")));
    }

    @Test
    void rejectsATokenFromAnotherIssuer() throws Exception {
        assertUnauthorized(sign(SIGNING_KEY, validClaims().issuer(issuer + "-other")));
    }

    @Test
    void rejectsAnExpiredToken() throws Exception {
        Instant past = Instant.now().minusSeconds(600);
        assertUnauthorized(sign(SIGNING_KEY, validClaims()
                .issueTime(Date.from(past.minusSeconds(600)))
                .expirationTime(Date.from(past))));
    }

    @Test
    void rejectsATokenThatIsNotValidYet() throws Exception {
        assertUnauthorized(sign(SIGNING_KEY, validClaims()
                .notBeforeTime(Date.from(Instant.now().plusSeconds(600)))));
    }

    @Test
    void rejectsASignatureMadeWithADifferentPrivateKey() throws Exception {
        // The key ID is the same, so the decoder must actually verify the signature.
        assertUnauthorized(sign(OTHER_KEY, validClaims()));
    }

    @Test
    void rejectsAMalformedToken() throws Exception {
        assertUnauthorized("not-a-jwt");
    }

    private JWTClaimsSet.Builder validClaims() {
        Instant now = Instant.now();
        return new JWTClaimsSet.Builder()
                .subject(USER_ID)
                .issuer(issuer)
                .audience(audience)
                .issueTime(Date.from(now.minusSeconds(10)))
                .notBeforeTime(Date.from(now.minusSeconds(10)))
                .expirationTime(Date.from(now.plusSeconds(1200)));
    }

    private static String sign(RSAKey key, JWTClaimsSet.Builder claims) throws JOSEException {
        var header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .type(JOSEObjectType.JWT)
                .keyID(KEY_ID)
                .build();
        var jwt = new SignedJWT(header, claims.build());
        jwt.sign(new RSASSASigner(key));
        return jwt.serialize();
    }

    private void assertUnauthorized(String token) throws IOException, InterruptedException {
        var response = getFavorites(token);
        assertEquals(401, response.statusCode(), response::body);
    }

    private HttpResponse<String> getFavorites(String token) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/me/favorites"))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();
        return HTTP.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static RSAKey generateKey() {
        try {
            return new RSAKeyGenerator(2048).keyID(KEY_ID).generate();
        } catch (JOSEException error) {
            throw new IllegalStateException("Could not generate the test signing key", error);
        }
    }

    private static HttpServer startKeyServer() {
        try {
            var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            byte[] publicKeys = new JWKSet(SIGNING_KEY.toPublicJWK())
                    .toString().getBytes(StandardCharsets.UTF_8);
            server.createContext("/jwks", exchange -> {
                KEY_REQUESTS.incrementAndGet();
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, publicKeys.length);
                try (var body = exchange.getResponseBody()) {
                    body.write(publicKeys);
                }
            });
            server.start();
            return server;
        } catch (IOException error) {
            throw new IllegalStateException("Could not start the test public-key server", error);
        }
    }
}
