//
//  PlaceDetailView.swift
//  JapanGo
//
//  Created by Demain Petropavlov on 15.03.2026.
//

import SwiftUI

struct PlaceDetailView: View {

    @EnvironmentObject var favoriteViewModel: FavoriteViewModel
    let place: Place

    var chips: [(title: String, value: String)] {[
        ("Rating", "\(place.rating)"),
        ("Hours", place.hours),
        ("City", place.city),
        ("Region", place.region)
    ]}

    var body: some View {

        VStack(spacing: -30) {
            CachedImageView(url: place.imageURLs[0])
                .overlay(alignment: .top) {
                    ZStack {
                        Text("\(place.name)")
                            .font(.title)
                            .fontWeight(.bold)
                            .shadow(color: .black.opacity(0.5), radius: 4)
                            .foregroundStyle(.whiteJG)
                        HStack {
                            BackButtonView()

                            Spacer()
                        }
                        .padding(.leading, 20)
                    }
                    .padding(.top, 50)
                }
                .overlay(alignment: .bottomTrailing) {
                    if let imageSourceURL = place.imageSourceURL,
                       let url = URL(string: imageSourceURL) {
                        Link(place.imageCredit ?? "Image credit", destination: url)
                            .font(.system(size: 11, weight: .medium))
                            .foregroundStyle(.whiteJG)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(Color.black.opacity(0.55))
                            .clipShape(Capsule())
                            .padding(.trailing, 16)
                            .padding(.bottom, 42)
                    }
                }
            //InformationView
            VStack(alignment: .leading) {
                VStack(alignment: .leading, spacing: 10) {
                    Text("📍\(place.address)")
                        .font(.title)
                        .foregroundStyle(.whiteJG)

                    Text("\(place.price)")
                        .foregroundStyle(.whiteJG)

                }
                .padding(.top, 20)
                .padding(.leading, 20)

                //Chips
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack {
                        ForEach(chips, id: \.title) { chip in

                            VStack(alignment: .leading, spacing: 4) {
                                Text(chip.title)
                                    .font(.title3)
                                    .foregroundStyle(.grayJG)
                                Text(chip.value)
                                    .font(.subheadline)
                                    .fontWeight(.semibold)
                                    .foregroundStyle(.whiteJG)

                            }
                            .padding(.horizontal, 30)
                            .padding(.vertical, 10)
                            .background(RoundedRectangle(cornerRadius: 20).fill(.blackGrayJG))
                        }
                    }
                    .padding(10)
                }


                Text("\(place.descriptionEN)")
                    .foregroundStyle(.whiteJG)
                    .padding(.leading, 20)

                Button {
                    Task {
                        await favoriteViewModel.toggleFavorite(place: place)
                    }
                } label: {
                    Text(favoriteViewModel.isFavorite(id: place.id) ? "Remove from Favorites" : "Add to Favorite")
                        .foregroundStyle(.whiteJG)
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Capsule().fill(.blackGrayJG))
                }
                .disabled(favoriteViewModel.isLoading || favoriteViewModel.pendingPlaceIDs.contains(place.id))
                .padding(20)
            }
            .frame(maxWidth: .infinity)
            .background(.blackJG)
            .clipShape(UnevenRoundedRectangle(topLeadingRadius: 20, topTrailingRadius: 20))
        }
        .ignoresSafeArea()
        .navigationBarBackButtonHidden(true)
    }
}

#Preview {
    PlaceDetailView(place: Place.mock)
        .environmentObject(FavoriteViewModel(service: RemoteFavoriteService(userID: "preview")))
}
