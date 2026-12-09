//
//  RemotePlaceService.swift
//  JapanGo
//
//  Created by Demain Petropavlov on 05.12.2026.
//

import Foundation

final class RemotePlaceService: PlaceService {
    private let placesURL = Configuration.backendURL?.appending(component: "places")

    func getPlaces() async throws -> [Place] {
        guard let placesURL else { throw URLError(.badURL) }
        let (data, response) = try await URLSession.shared.data(from: placesURL)
        guard let httpResponse = response as? HTTPURLResponse,
              httpResponse.statusCode == 200 else {
            throw URLError(.badServerResponse)
        }

        return try JSONDecoder().decode([Place].self, from: data)
    }
}
