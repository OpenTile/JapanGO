//
//  AuthViewModel.swift
//  JapanGo
//
//  Created by Demain Petropavlov on 02.04.2026.
//

import Foundation
import FirebaseAuth
import AuthenticationServices
import Combine

@MainActor
final class AuthViewModel: ObservableObject {

    private let googleAuthService = GoogleAuthService()
    private let appleAuthService = AppleAuthService()

    @Published private(set) var userID: String?
    @Published private(set) var isDeletingAccount = false
    @Published var userName: String = ""
    @Published var email: String = ""
    @Published var photoURL: URL?

    private var authStateHandle: AuthStateDidChangeListenerHandle?

    init() {
        authStateHandle = Auth.auth().addStateDidChangeListener { [weak self] _, user in
            Task { @MainActor in
                if let user {
                    self?.setUser(user: user)
                } else {
                    self?.clearUser()
                }
            }
        }
    }

    func signIn() async {
        do {
            let user = try await googleAuthService.signIn()
            setUser(user: user)
        } catch {
            print(error)
        }
    }

    func generateAppleNonce() -> String {
        appleAuthService.generateNonce()
    }

    func signInWithApple(result: Result<ASAuthorization, Error>) async {
        switch result {
        case .success(let authorization):
            do {
                let user = try await appleAuthService.signIn(with: authorization)
                setUser(user: user)
            } catch {
                print(error)
            }
        case .failure(let error):
            print(error)
        }
    }

    private func setUser(user: User) {
        userID = user.uid
        userName = user.displayName ?? ""
        email = user.email ?? ""
        photoURL = user.photoURL
    }

    private func clearUser() {
        userID = nil
        userName = ""
        email = ""
        photoURL = nil
    }

    func logout() {
        googleAuthService.logout()
    }

    func deleteAccount(beforeDelete: () async throws -> Void) async throws {
        guard !isDeletingAccount else { return }
        guard let user = Auth.auth().currentUser, user.uid == userID else {
            throw URLError(.userAuthenticationRequired)
        }

        isDeletingAccount = true
        defer { isDeletingAccount = false }

        try await beforeDelete()
        guard Auth.auth().currentUser?.uid == user.uid else {
            throw URLError(.userAuthenticationRequired)
        }
        try await user.delete()

        if let currentUser = Auth.auth().currentUser, currentUser.uid != user.uid {
            return
        }
        googleAuthService.logout()
        clearUser()
    }
}
