//
//  ExploreViewModel.swift
//  JapanGo
//
//  Created by Demain Petropavlov on 17.03.2026.
//

import Foundation
import Combine

@MainActor
final class ExploreViewModel: ObservableObject {

    @Published var places: [Place] = []
    @Published var isLoading: Bool = false
    @Published private(set) var loadError: String?
    @Published var selectedCategory: PlaceCategory? = nil
    @Published var searchText = ""

    var cancellables = Set<AnyCancellable>()


    var filteredPlaces: [Place] {
        places
            .filter { selectedCategory == nil || $0.category == selectedCategory }
            .filter { searchText.isEmpty || $0.name.localizedCaseInsensitiveContains(searchText) }
    }

    var previewPlaces: [Place] {
        return Array(filteredPlaces.prefix(10))
    }
    private let service: PlaceService

    init(service: PlaceService) {
        self.service = service
        $searchText
            .debounce(for: .milliseconds(300), scheduler: RunLoop.main)
            .removeDuplicates()
            .sink { print("Пользователь начал вводить: \($0)") }
            .store(in: &cancellables)
    }

    func fetchPlaces() async {
        guard !isLoading else { return }
        isLoading = true
        loadError = nil
        defer { isLoading = false }

        do {
            let loadedPlaces = try await service.getPlaces()
            try Task.checkCancellation()
            places = loadedPlaces
        } catch {
            if !Task.isCancelled {
                loadError = "Couldn’t load places."
            }
        }
    }
}
