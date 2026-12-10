package com.webitel.voice.sdk.internal.services

import com.webitel.voice.sdk.internal.network.HttpClient
import com.webitel.voice.sdk.internal.network.PushApi
import com.webitel.voice.sdk.internal.network.dto.DeviceRegistrationRequest
import com.webitel.voice.sdk.internal.network.dto.VoipTokens


/** Push flows that need the current access token from [AuthManager]. All methods throw `CallError`. */
internal class PushService(
    private val authManager: AuthManager,
    private val http: HttpClient
) {
    private val api = http.create(PushApi::class.java)


    suspend fun confirmPush(callId: String) {
        authManager.withAccessToken { token ->
            http.send("confirmPush") { api.confirmPush(token, callId.lowercase()) }
        }
    }


    suspend fun registerPushToken(fcmToken: String) {
        authManager.withAccessToken { token ->
            http.send("registerDevice") {
                api.registerDevice(token, DeviceRegistrationRequest(VoipTokens(fcm = fcmToken)))
            }
        }
    }


    suspend fun unregisterPushToken(fcmToken: String) {
        authManager.withAccessToken { token ->
            http.send("unregisterDevice") {
                api.unregisterDevice(token, DeviceRegistrationRequest(VoipTokens(fcm = fcmToken)))
            }
        }
    }
}
