//
//  ExploreView.swift
//  JapanGo
//
//  Created by Demain Petropavlov on 14.03.2026.
//

import SwiftUI
import Kingfisher

struct ExploreView: View {

    @Binding var path: NavigationPath
    @EnvironmentObject var exploreViewModel: ExploreViewModel
    @EnvironmentObject var favoriteViewModel: FavoriteViewModel
    @EnvironmentObject var authViewModel: AuthViewModel

    var body: some View {

        NavigationStack(path: $path) {

            VStack {

                //Avatar Name Button
                HStack {
                    KFImage(authViewModel.photoURL)
                        .resizable()
                        .scaledToFill()
                        .frame(width: 50, height: 50)
                        .clipShape(Circle())

                    VStack(alignment: .leading) {
                        Text("Good to see you,")
                            .font(.subheadline)
                            .foregroundStyle(.whiteJG)
                        Text(authViewModel.userName)
                            .foregroundStyle(.whiteJG)
                            .font(.title2)
                            .fontWeight(.bold)
                    }

                    Spacer()

                    Button {
                        print("notifications tapped")
                    } label: {
                        Image(systemName: "bell")
                            .font(.system(size: 20))
                            .foregroundStyle(.whiteJG)
                    }
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 20)

                //TextField

                SearchFieldView(text: $exploreViewModel.searchText)
                    .padding(.horizontal, 20)
                    .padding(.bottom, 5)

                //Chips
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack {
                        ForEach(PlaceCategory.allCases, id: \.self) { category in
                            Button {
                                withAnimation(.easeInOut(duration: 0.3)) {
                                    if category == exploreViewModel.selectedCategory {
                                        exploreViewModel.selectedCategory = nil
                                    } else {
                                        exploreViewModel.selectedCategory = category
                                    }
                                }
                            } label: {
                                Text(category.title)
                                    .foregroundStyle(.whiteJG)
                                    .padding(10)
                                    .background(Capsule().fill(category == exploreViewModel.selectedCategory ? .redJG : .blackGrayJG))
                            }
                        }
                    }
                    .padding(.horizontal, 20)
                    .padding(.bottom, 20)
                }

                //Header
                HStack {
                    Text("Places")
                        .font(.title)
                        .fontWeight(.semibold)
                        .foregroundStyle(.whiteJG)

                    Spacer()

                    Button {
                        path.append(Route.allPlaces)
                    } label: {
                        Text("See all")
                            .foregroundStyle(.whiteJG)
                    }

                }
                .padding(.horizontal, 20)

                if exploreViewModel.isLoading {
                    ProgressView("Loading places…")
                        .tint(.whiteJG)
                        .foregroundStyle(.whiteJG)
                } else if let loadError = exploreViewModel.loadError {
                    VStack(spacing: 8) {
                        Text(loadError)
                            .foregroundStyle(.whiteJG)

                        Button("Try again") {
                            Task { await exploreViewModel.fetchPlaces() }
                        }
                        .buttonStyle(.bordered)
                        .tint(.whiteJG)
                    }
                    .padding(.horizontal, 20)
                }

                //PlaceScrollView
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 20) {
                        ForEach(exploreViewModel.previewPlaces) { place in
                            PlaceCardView(
                                url: place.imageURLs[0],
                                placeName: place.name,
                                placePrice: place.price,
                                placeDescription: place.descriptionEN,
                                cardWidth: 300,
                                cardheight: 400,
                                isFavorite: favoriteViewModel.isFavorite(id: place.id),
                                isFavoritePending: favoriteViewModel.isLoading || favoriteViewModel.pendingPlaceIDs.contains(place.id)
                            ) {
                                Task { await favoriteViewModel.toggleFavorite(place: place) }
                            }
                            .onTapGesture {
                                path.append(Route.placeDetail(place))
                            }
                        }
                    }
                    .padding(.horizontal, 20)

                }

                Spacer()
            }
            .task {
                await exploreViewModel.fetchPlaces()
            }
            .background(.blackJG)
            .navigationDestination(for: Route.self) { route in
                switch route {
                case .placeDetail(let place):
                    PlaceDetailView(place: place)
                case .allPlaces:
                    AllPlacesView(viewModel: exploreViewModel, path: $path)
                }
            }
        }
    }
}

#Preview {
    @Previewable @StateObject var favoriteViewModel = FavoriteViewModel(service: RemoteFavoriteService(userID: "preview"))
    @Previewable @StateObject var authViewModel = AuthViewModel()
    @Previewable @StateObject var exploreViewModel = ExploreViewModel(service: LocalPlaceService())

    @Previewable @State var explorePath = NavigationPath()

    ExploreView(path: $explorePath)
        .environmentObject(favoriteViewModel)
        .environmentObject(authViewModel)
        .environmentObject(exploreViewModel)
}
