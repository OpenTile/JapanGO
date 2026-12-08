//
//  FavoriteViewModel.swift
//  JapanGo
//
//  Created by Demain Petropavlov on 30.03.2026.
//

import Foundation
import Combine

@MainActor
final class FavoriteViewModel: ObservableObject {
    @Published private(set) var favoritePlaces: [FavoritePlace] = []
    @Published private(set) var isLoading = false
    @Published private(set) var pendingPlaceIDs: Set<String> = []
    @Published var errorMessage: String?

    private let service: RemoteFavoriteService

    init(service: RemoteFavoriteService) {
        self.service = service
    }

    func loadFavorites() async {
        guard !isLoading, pendingPlaceIDs.isEmpty else { return }
        isLoading = true
        defer { isLoading = false }

        do {
            let loadedPlaces = try await service.getFavorites()
            try Task.checkCancellation()
            favoritePlaces = loadedPlaces
        } catch {
            if !Task.isCancelled {
                errorMessage = "Couldn’t load favorites."
                print("Favorites load failed:", error)
            }
        }
    }

    func isFavorite(id: String) -> Bool {
        favoritePlaces.contains { $0.id == id }
    }

    func toggleFavorite(place: Place) async {
        await setFavorite(place: place, saved: !isFavorite(id: place.id))
    }

    func removeFromFavorites(place: Place) async {
        await setFavorite(place: place, saved: false)
    }

    func updateNote(placeID: String, note: String) async throws {
        guard !isLoading, !pendingPlaceIDs.contains(placeID), isFavorite(id: placeID) else {
            throw URLError(.resourceUnavailable)
        }
        pendingPlaceIDs.insert(placeID)
        defer { pendingPlaceIDs.remove(placeID) }

        try await service.updateNote(placeID: placeID, note: note)
        if let index = favoritePlaces.firstIndex(where: { $0.id == placeID }) {
            favoritePlaces[index].note = note
        }
    }

    func removeAllFavorites() async throws {
        guard !isLoading, pendingPlaceIDs.isEmpty else {
            throw URLError(.resourceUnavailable)
        }
        isLoading = true
        defer { isLoading = false }

        try await service.removeAll()
        favoritePlaces = []
    }

    private func setFavorite(place: Place, saved: Bool) async {
        guard !isLoading, !pendingPlaceIDs.contains(place.id),
              saved != isFavorite(id: place.id) else { return }
        pendingPlaceIDs.insert(place.id)
        defer { pendingPlaceIDs.remove(place.id) }

        do {
            if saved {
                try await service.add(placeID: place.id)
                favoritePlaces.append(FavoritePlace(place: place))
            } else {
                try await service.remove(placeID: place.id)
                favoritePlaces.removeAll { $0.id == place.id }
            }
        } catch {
            errorMessage = saved
                ? "Couldn’t add this place to favorites."
                : "Couldn’t remove this place from favorites."
            print("Favorite request failed:", error)
        }
    }
}
