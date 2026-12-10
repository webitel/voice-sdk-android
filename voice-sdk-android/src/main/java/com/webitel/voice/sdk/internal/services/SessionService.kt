package com.webitel.voice.sdk.internal.services

import com.webitel.voice.sdk.internal.network.AuthApi
import com.webitel.voice.sdk.internal.network.HttpClient


/** Server session flows that need the access token from [AuthManager]. All methods throw `CallError`. */
internal class SessionService(
    private val authManager: AuthManager,
    private val http: HttpClient
) {
    private val api = http.create(AuthApi::class.java)


    /**
     * Closes the server session, if there is one, and always clears the local one —
     * even if the request fails (e.g. no network).
     */
    suspend fun logout() {
        val token = authManager.logoutToken() ?: return
        try {
            http.send("logout") { api.logout(token) }
        } finally {
            authManager.clearSession()
        }
    }
}
