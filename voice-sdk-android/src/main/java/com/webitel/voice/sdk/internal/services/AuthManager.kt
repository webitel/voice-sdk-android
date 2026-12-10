package com.webitel.voice.sdk.internal.services

import com.webitel.voice.sdk.AuthMethod
import com.webitel.voice.sdk.CallError
import com.webitel.voice.sdk.User
import com.webitel.voice.sdk.internal.client.ClientContext
import com.webitel.voice.sdk.internal.network.HttpClient
import com.webitel.voice.sdk.internal.network.TokenApi
import com.webitel.voice.sdk.internal.network.dto.AuthTokenRequest
import com.webitel.voice.sdk.internal.network.dto.AuthTokenResponse
import com.webitel.voice.sdk.internal.network.dto.IdentityDto
import com.webitel.voice.sdk.internal.sip.SipConfig
import com.webitel.voice.sdk.internal.sip.SipIceServer
import com.webitel.voice.sdk.internal.sip.SipMedia
import com.webitel.voice.sdk.internal.support.SdkLogger


/** Obtains SIP credentials and the access token for authenticated non-SIP requests. */
internal class AuthManager(
    private val context: ClientContext,
    private val http: HttpClient
) {
    private val api = http.create(TokenApi::class.java)

    /**
     * Last access token obtained while fetching the SIP config: the provider JWT for
     * [AuthMethod.Token], or `token.access_token` returned by login for [AuthMethod.Contact].
     */
    @Volatile
    private var accessToken: String? = null


    /** @throws CallError */
    suspend fun getSipConfig(): SipConfig {
        return when (val method = context.authMethod) {
            is AuthMethod.Contact -> fetchSipConfigWithUser(method.identity)
            is AuthMethod.Token -> fetchSipConfigWithJwt(method.tokenProvider())
        }
    }


    /**
     * Token for authenticated non-SIP requests (push subscription/confirmation, call rating).
     * @throws CallError
     */
    suspend fun currentAccessToken(): String {
        when (val method = context.authMethod) {
            is AuthMethod.Token -> accessToken = method.tokenProvider()
            is AuthMethod.Contact -> if (accessToken == null) getSipConfig()
        }
        return accessToken?.takeIf { it.isNotEmpty() }
            ?: throw CallError.Unauthorized("Access token is not available")
    }


    /**
     * Runs [request] with the current access token. On [CallError.Unauthorized] the cached
     * token is dropped and the request is retried once with a fresh one (re-login for
     * [AuthMethod.Contact], the provider for [AuthMethod.Token]). A second 401 is thrown —
     * there are no further retries.
     * @throws CallError
     */
    suspend fun <T> withAccessToken(request: suspend (String) -> T): T {
        val token = currentAccessToken()
        return try {
            request(token)
        } catch (e: CallError.Unauthorized) {
            SdkLogger.warn(TAG, "Access token rejected (${e.message}), retrying once with a fresh one")
            // A concurrent request may have refreshed it already.
            if (accessToken == token) accessToken = null
            request(currentAccessToken())
        }
    }


    /**
     * Token of the current session for logout: the provider JWT for [AuthMethod.Token], the
     * cached login token for [AuthMethod.Contact]. `null` if there is no session — logout
     * must not log in just to log out.
     */
    fun logoutToken(): String? {
        val token = when (val method = context.authMethod) {
            is AuthMethod.Token -> method.tokenProvider()
            is AuthMethod.Contact -> accessToken
        }
        return token?.takeIf { it.isNotEmpty() }
    }


    /** Forgets the cached access token; the next request authenticates again. */
    fun clearSession() {
        accessToken = null
    }


    private suspend fun fetchSipConfigWithUser(user: User): SipConfig {
        SdkLogger.debug(TAG, "fetchSipConfigWithUser: sub - ${user.sub}; name - ${user.name}")
        val request = AuthTokenRequest(
            clientId = context.clientToken,
            identity = IdentityDto.from(user),
            scope = SCOPE
        )
        val response = http.send("login") { api.login(request) }
        response?.token?.accessToken?.takeIf { it.isNotEmpty() }?.let { accessToken = it }
        return processSipResponse(response)
    }


    private suspend fun fetchSipConfigWithJwt(jwt: String): SipConfig {
        SdkLogger.debug(TAG, "fetchSipConfigWithJwt")
        if (jwt.isEmpty()) throw CallError.Unauthorized("The token provider returned an empty token")
        val response = http.send("getSipConfig") { api.getSipConfig(jwt) }
        accessToken = jwt
        return processSipResponse(response)
    }


    private fun processSipResponse(response: AuthTokenResponse?): SipConfig {
        val voip = response?.voip
            ?: throw CallError.InvalidResponse("SIP config (voip) not found in response")
        val proxies = voip.proxy.orEmpty().filter { it.isNotBlank() }
        if (proxies.isEmpty()) throw CallError.InvalidResponse("SIP proxy not found in response")
        val authId = voip.authId?.takeIf { it.isNotEmpty() }
        val secret = voip.secret?.takeIf { it.isNotEmpty() }
        val realm = voip.realm?.takeIf { it.isNotEmpty() }
        val userId = voip.userId?.takeIf { it.isNotEmpty() }
        if (authId == null || secret == null || realm == null || userId == null) {
            throw CallError.InvalidResponse("SIP credentials not found in response")
        }

        val config = SipConfig(
            auth = authId,
            domain = realm,
            extension = userId,
            password = secret,
            displayName = voip.displayName,
            proxies = proxies,
            iceServers = voip.iceServers.orEmpty().map {
                SipIceServer(urls = it.urls.orEmpty(), username = it.username, credential = it.credential)
            },
            media = voip.media?.let {
                SipMedia(srtp = it.srtp, keying = it.keying.orEmpty(), codecs = it.codecs.orEmpty())
            },
            registrationExpires = voip.expires,
            wsUri = voip.wsUri,
            videoAllowed = voip.video,
            contactId = response.contact?.id
        )
        SdkLogger.debug(TAG, "processSipResponse: $config")
        return config
    }


    private companion object {
        const val TAG = "AuthManager"
        val SCOPE = listOf("voip")
    }
}
