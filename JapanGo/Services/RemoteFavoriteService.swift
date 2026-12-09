import FirebaseAuth
import Foundation

final class RemoteFavoriteService {
    private enum RequestError: Error {
        case unexpectedStatus(Int)
    }

    private struct UpdateNoteBody: Encodable {
        let note: String
    }

    private let favoritesURL = Configuration.backendURL?
        .appending(component: "me")
        .appending(component: "favorites")
    private let userID: String

    init(userID: String) {
        self.userID = userID
    }

    func getFavorites() async throws -> [FavoritePlace] {
        guard let favoritesURL else { throw URLError(.badURL) }
        let data = try await request(url: favoritesURL, method: "GET", expectedStatus: 200)
        return try JSONDecoder().decode([FavoritePlace].self, from: data)
    }

    func add(placeID: String) async throws {
        guard let favoritesURL else { throw URLError(.badURL) }
        let url = favoritesURL.appending(component: placeID)
        _ = try await request(url: url, method: "PUT", expectedStatus: 204)
    }

    func updateNote(placeID: String, note: String) async throws {
        guard let favoritesURL else { throw URLError(.badURL) }
        let url = favoritesURL.appending(component: placeID)
        let body = try JSONEncoder().encode(UpdateNoteBody(note: note))
        _ = try await request(url: url, method: "PATCH", expectedStatus: 204, body: body)
    }

    func remove(placeID: String) async throws {
        guard let favoritesURL else { throw URLError(.badURL) }
        let url = favoritesURL.appending(component: placeID)
        _ = try await request(url: url, method: "DELETE", expectedStatus: 204)
    }

    func removeAll() async throws {
        guard let favoritesURL else { throw URLError(.badURL) }
        _ = try await request(url: favoritesURL, method: "DELETE", expectedStatus: 204)
    }

    private func request(url: URL, method: String, expectedStatus: Int, body: Data? = nil) async throws -> Data {
        guard let user = Auth.auth().currentUser, user.uid == userID else {
            throw URLError(.userAuthenticationRequired)
        }

        let token = try await user.getIDToken(forcingRefresh: false)
        var request = URLRequest(url: url)
        request.httpMethod = method
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")

        if let body {
            request.httpBody = body
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        }

        let (data, response) = try await URLSession.shared.data(for: request)
        guard let httpResponse = response as? HTTPURLResponse else {
            throw URLError(.badServerResponse)
        }
        guard httpResponse.statusCode == expectedStatus else {
            throw RequestError.unexpectedStatus(httpResponse.statusCode)
        }
        return data
    }
}
