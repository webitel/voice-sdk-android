package com.webitel.voice.sdk.internal.network

import com.webitel.voice.sdk.internal.network.dto.AuthTokenRequest
import com.webitel.voice.sdk.internal.network.dto.AuthTokenResponse
import com.webitel.voice.sdk.internal.network.dto.DeviceRegistrationRequest
import com.webitel.voice.sdk.internal.network.dto.MeetingResponse
import com.webitel.voice.sdk.internal.network.dto.SatisfactionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path


internal interface TokenApi {
    @POST("api/v1/auth/token")
    suspend fun login(@Body request: AuthTokenRequest): Response<AuthTokenResponse>

    @GET("api/v1/auth/token")
    suspend fun getSipConfig(@Header(HEADER_WEBITEL_ACCESS) jwt: String): Response<AuthTokenResponse>
}


/** `api/im/v1/auth` — session management. */
internal interface AuthApi {
    /** Closes the session of [accessToken] on the server and removes its push tokens. */
    @POST("api/im/v1/auth/logout")
    suspend fun logout(@Header(HEADER_WEBITEL_ACCESS) accessToken: String): Response<Unit>
}


/** Call rating, available for calls placed into a meeting. */
internal interface MeetingApi {
    @GET("api/meetings/{id}")
    suspend fun getMeeting(
        @Header(HEADER_WEBITEL_ACCESS) accessToken: String,
        @Path("id") meetingId: String
    ): Response<MeetingResponse>

    @POST("api/meetings/{id}/satisfaction")
    suspend fun submitSatisfaction(
        @Header(HEADER_WEBITEL_ACCESS) accessToken: String,
        @Path("id") meetingId: String,
        @Body request: SatisfactionRequest
    ): Response<Unit>
}


/** Push device (un)registration and incoming-call push confirmation. */
internal interface PushApi {
    /** Registers the device's push token, so the server can deliver call pushes to it. */
    @POST("api/im/v1/auth/device")
    suspend fun registerDevice(
        @Header(HEADER_WEBITEL_ACCESS) accessToken: String,
        @Body request: DeviceRegistrationRequest
    ): Response<Unit>

    /** Unregisters the given push token, so the server stops sending call pushes to it. */
    @POST("api/im/v1/auth/device/unregister")
    suspend fun unregisterDevice(
        @Header(HEADER_WEBITEL_ACCESS) accessToken: String,
        @Body request: DeviceRegistrationRequest
    ): Response<Unit>

    /**
     * Tells the server the SIP account is registered, so the incoming call announced by
     * a push can now be delivered.
     */
    @PATCH("api/calls/active/{id}/confirm_push")
    suspend fun confirmPush(
        @Header(HEADER_WEBITEL_ACCESS) accessToken: String,
        @Path("id") callId: String
    ): Response<Unit>
}


internal const val HEADER_WEBITEL_ACCESS = "x-webitel-access"
