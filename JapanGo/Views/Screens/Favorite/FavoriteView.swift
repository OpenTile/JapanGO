//
//  FavoriteView.swift
//  JapanGo
//
//  Created by Demain Petropavlov on 31.03.2026.
//

import SwiftUI

struct FavoriteView: View {
    @EnvironmentObject var favoriteViewModel: FavoriteViewModel
    @State private var favoriteToEdit: FavoritePlace?

    var body: some View {
        ZStack {
            Color.blackJG.ignoresSafeArea()

            VStack {
                Text("Favorite Places")
                    .foregroundStyle(.whiteJG)

                if favoriteViewModel.isLoading && favoriteViewModel.favoritePlaces.isEmpty {
                    ProgressView()
                        .tint(.whiteJG)
                }

                List {
                    ForEach(favoriteViewModel.favoritePlaces) { favorite in
                        let canEdit = !favoriteViewModel.isLoading && !favoriteViewModel.pendingPlaceIDs.contains(favorite.id)
                        FavoriteCardView(place: favorite.place, note: favorite.note, canEditNote: canEdit) {
                            favoriteToEdit = favorite
                        }
                            .listRowBackground(Color.clear)
                            .listRowSeparator(.hidden)
                            .swipeActions(edge: .trailing) {
                                Button {
                                    Task { await favoriteViewModel.removeFromFavorites(place: favorite.place) }
                                } label: {
                                    Label("Remove", systemImage: "trash")
                                }
                                .tint(.redJG)
                                .disabled(!canEdit)
                            }
                    }
                }
                .listStyle(.plain)
                .scrollContentBackground(.hidden)
                .refreshable {
                    await favoriteViewModel.loadFavorites()
                }
            }
        }
        .sheet(item: $favoriteToEdit) { favorite in
            FavoriteNoteEditor(favorite: favorite)
        }
    }
}

private struct FavoriteNoteEditor: View {
    @Environment(\.dismiss) private var dismiss
    @EnvironmentObject private var favoriteViewModel: FavoriteViewModel
    @State private var note: String
    @State private var isSaving = false
    @State private var errorMessage: String?

    let favorite: FavoritePlace

    init(favorite: FavoritePlace) {
        self.favorite = favorite
        _note = State(initialValue: favorite.note ?? "")
    }

    var body: some View {
        NavigationStack {
            Form {
                TextField("Note", text: $note, axis: .vertical)
                    .lineLimit(4...8)
                    .disabled(isSaving)

                if let errorMessage {
                    Text(errorMessage)
                        .foregroundStyle(.red)
                }
            }
            .navigationTitle(favorite.place.name)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                        .disabled(isSaving)
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(isSaving ? "Saving…" : "Save") {
                        Task { await saveNote() }
                    }
                    .disabled(isSaving || note == (favorite.note ?? ""))
                }
            }
        }
        .interactiveDismissDisabled(isSaving)
    }

    private func saveNote() async {
        guard !isSaving else { return }
        isSaving = true
        errorMessage = nil
        defer { isSaving = false }

        do {
            try await favoriteViewModel.updateNote(placeID: favorite.id, note: note)
            dismiss()
        } catch {
            errorMessage = "Couldn’t save the note. Try again."
            print("Favorite note update failed:", error)
        }
    }
}

#Preview {
    @Previewable @StateObject var favoriteViewModel = FavoriteViewModel(service: RemoteFavoriteService(userID: "preview"))

    FavoriteView()
        .environmentObject(favoriteViewModel)
}
