//
//  RootView.swift
//  JapanGo
//
//  Created by Demain Petropavlov on 31.03.2026.
//

import SwiftUI

struct RootView: View {

    @EnvironmentObject private var authViewModel: AuthViewModel
    @State private var explorePath = NavigationPath()
    @State private var mapPath = NavigationPath()
    @State private var favoritePath = NavigationPath()
    @State private var profilePath = NavigationPath()
    @State private var selectedTab: Tab = .home
    @StateObject private var favoriteViewModel: FavoriteViewModel
    @Namespace private var tabAnimation

    init(userID: String) {
        _favoriteViewModel = StateObject(
            wrappedValue: FavoriteViewModel(service: RemoteFavoriteService(userID: userID))
        )
    }

    private var isTabBarHidden: Bool {
        !explorePath.isEmpty || !mapPath.isEmpty || !favoritePath.isEmpty || !profilePath.isEmpty
    }

    var body: some View {
        ZStack(alignment: .bottom) {
            
            Group {
                switch selectedTab {
                case .home:
                    ExploreView(path: $explorePath)
                case .map:
                    MapView(path: $mapPath)
                case .favorite:
                    FavoriteView()
                case .profile:
                    ProfileView(path: $profilePath)
                }
            }

            if !isTabBarHidden {
                JapanTabBar(
                    selectedTab: $selectedTab,
                    animation: tabAnimation
                )
                .transition(.opacity)
            }
        }
        .disabled(authViewModel.isDeletingAccount)
        .animation(.easeInOut(duration: 0.5), value: isTabBarHidden)
        .background(.blackJG)
        .environmentObject(favoriteViewModel)
        .task {
            await favoriteViewModel.loadFavorites()
        }
        .alert("Favorites", isPresented: Binding(
            get: { favoriteViewModel.errorMessage != nil },
            set: { if !$0 { favoriteViewModel.errorMessage = nil } }
        )) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(favoriteViewModel.errorMessage ?? "")
        }
    }
}
