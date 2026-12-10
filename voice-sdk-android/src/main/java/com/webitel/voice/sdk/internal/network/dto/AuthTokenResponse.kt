package com.webitel.voice.sdk.internal.network.dto

import com.google.gson.annotations.SerializedName


internal data class AuthTokenResponse(
    val token: TokenInfo?,
    val contact: ContactInfo?,
    val voip: VoipInfo?
)


internal data class TokenInfo(
    @SerializedName("token_type")
    val tokenType: String?,
    @SerializedName("access_token")
    val accessToken: String?,
    val scope: List<String>?
)


internal data class ContactInfo(
    val id: String?,
    val iss: String?,
    val sub: String?,
    val type: String?,
    val name: String?,
    val username: String?
)


internal data class VoipInfo(
    val proxy: List<String>?,
    val realm: String?,
    @SerializedName("user_id")
    val userId: String?,
    @SerializedName("auth_id")
    val authId: String?,
    val secret: String?,
    @SerializedName("display_name")
    val displayName: String?,
    val video: Boolean?,
    @SerializedName("ws_uri")
    val wsUri: String?,
    val expires: Int?,
    @SerializedName("ice_servers")
    val iceServers: List<IceServerInfo>?,
    val media: MediaInfo?
)


internal data class IceServerInfo(
    val urls: List<String>?,
    val username: String?,
    val credential: String?
)


internal data class MediaInfo(
    val srtp: String?,
    val keying: List<String>?,
    val codecs: List<String>?
)
