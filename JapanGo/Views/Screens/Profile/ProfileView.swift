//
//  ProfileView.swift
//  JapanGo
//
//  Created by Demain Petropavlov on 31.03.2026.
//

import SwiftUI
import Kingfisher

// MARK: - ProfileView

struct ProfileView: View {

    @State private var showLogoutAlert: Bool = false
    @State private var showDeleteAccountAlert: Bool = false
    @State private var showDeleteAccountError: Bool = false
    @State private var deleteAccountErrorMessage: String = ""
    @Binding var path: NavigationPath
    @EnvironmentObject var authViewModel: AuthViewModel
    @EnvironmentObject var favoriteViewModel: FavoriteViewModel

    var body: some View {

        NavigationStack(path: $path) {
            VStack {
                Text("Profile")
                    .font(.largeTitle)
                    .foregroundStyle(.whiteJG)

                List {
                    avatarSection
                    accountSection
                    logOutSection
                }
                .padding(.bottom, 70)
                .listStyle(.insetGrouped)
                .scrollContentBackground(.hidden)
                .navigationBarTitleDisplayMode(.large)
            }
            .background(.blackJG)
            .alert("Не удалось удалить аккаунт", isPresented: $showDeleteAccountError) {
                Button("OK", role: .cancel) {}
            } message: {
                Text(deleteAccountErrorMessage)
            }
        }
    }
}

// MARK: - Sections

private extension ProfileView {

    // MARK: Avatar

    var avatarSection: some View {
        Section {
            HStack(spacing: 14) {
                KFImage(authViewModel.photoURL)
                    .resizable()
                    .scaledToFill()
                    .frame(width: 50, height: 50)
                    .clipShape(Circle())

                VStack(alignment: .leading, spacing: 2) {
                    Text(authViewModel.userName)
                        .font(.system(size: 16, weight: .medium))

                    Text(authViewModel.email)
                        .font(.system(size: 13))
                }
                .foregroundStyle(.whiteJG)
            }
            .padding(.vertical, 4)
        }
        .listRowBackground(Color.blackGrayJG)
    }

    // MARK: Account

    var accountSection: some View {
        Section {
            Button(role: .destructive) {
                showDeleteAccountAlert = true
            } label: {
                HStack {
                    if authViewModel.isDeletingAccount {
                        ProgressView()
                    } else {
                        Image(systemName: "trash")
                            .frame(width: 24)
                    }

                    Text(authViewModel.isDeletingAccount ? "Удаление..." : "Удалить аккаунт")
                }
            }
            .disabled(authViewModel.isDeletingAccount)
            .alert("Удалить аккаунт JapanGO?", isPresented: $showDeleteAccountAlert) {
                Button("Отмена", role: .cancel) {}
                Button("Удалить", role: .destructive) {
                    Task {
                        await deleteAccount()
                    }
                }
            } message: {
                Text("Избранное будет удалено с сервера, затем аккаунт будет удалён из Firebase. Это действие нельзя отменить.")
            }
        } header: {
            Text("Account")
                .foregroundStyle(.white)
                .font(.system(size: 14, weight: .semibold))
        }
        .listRowBackground(Color.blackGrayJG)
    }

    // MARK: Log Out

    var logOutSection: some View {
        Section {
            Button(role: .destructive) {
                showLogoutAlert = true
            } label: {
                Text("Выйти")
                    .font(.system(size: 15, weight: .medium))
                    .frame(maxWidth: .infinity)
            }
            .alert("Выйти из JapanGO", isPresented: $showLogoutAlert) {
                Button("Отмена", role: .cancel) {}
                Button("Да", role: .destructive) {
                    authViewModel.logout()
                }
            } message: {
                Text("Вы точно хотите выйти?")
            }
        }
        .listRowBackground(Color.blackGrayJG)
    }

    func deleteAccount() async {
        var favoritesCleared = false
        do {
            try await authViewModel.deleteAccount {
                try await favoriteViewModel.removeAllFavorites()
                favoritesCleared = true
            }
        } catch {
            deleteAccountErrorMessage = favoritesCleared
                ? "Избранное удалено, но Firebase не подтвердил удаление аккаунта. Попробуйте выйти, войти снова и повторить удаление."
                : "Не удалось очистить избранное. Проверьте подключение и повторите попытку."
            showDeleteAccountError = true
        }
    }
}

// MARK: - Components

private extension ProfileView {

    func profileRow(
        icon: String,
        iconColor: Color,
        title: String,
        detail: String? = nil
    ) -> some View {
        HStack {
            Image(systemName: icon)
                .foregroundStyle(iconColor)
                .frame(width: 24)

            Text(title)
                .foregroundStyle(.whiteJG)

            if let detail {
                Spacer()
                Text(detail)
                    .foregroundStyle(.secondary)
                    .font(.system(size: 14))
            }
        }
    }

}

// MARK: - Preview

#Preview {
    @Previewable @State var profilePath = NavigationPath()
    NavigationStack {
        ProfileView(path: $profilePath)
            .environmentObject(AuthViewModel())
            .environmentObject(FavoriteViewModel(service: RemoteFavoriteService(userID: "preview")))
    }
}
