package com.webitel.voice.sdk.internal.sip


/** ICE server returned by the auth endpoint (WebRTC `RTCIceServer` shape). */
internal data class SipIceServer(
    val urls: List<String>,
    val username: String?,
    val credential: String?
)


/** Media options returned by the auth endpoint (e.g. `SRTP_MODE_OPTIONAL`, `opus`). */
internal data class SipMedia(
    val srtp: String?,
    val keying: List<String>,
    val codecs: List<String>
)


internal data class SipConfig(
    /** SIP digest username (`auth_id`). */
    val auth: String,
    /** SIP realm / domain. */
    val domain: String,
    /** SIP user (`user_id`). */
    val extension: String,
    /** SIP digest password (`secret`). */
    val password: String,
    val displayName: String? = null,
    /** Loose-routing outbound proxies, in order. */
    val proxies: List<String>,

    // Stored only
    val iceServers: List<SipIceServer> = emptyList(),
    val media: SipMedia? = null,
    val registrationExpires: Int? = null,
    val wsUri: String? = null,
    /** Whether the server allows video for this account. */
    val videoAllowed: Boolean? = null,
    // No access token here: it changes on every login, and `SipManager.start` compares
    // configs to decide whether the account must be recreated. `AuthManager` keeps it.
    val contactId: String? = null
) {

    /** Outbound proxies as SIP URIs, e.g. `sip:host:port;transport=tcp;lr`. */
    fun proxyUris(): List<String> = proxies
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map {
            if (it.startsWith("sip:", ignoreCase = true) || it.startsWith("sips:", ignoreCase = true)) it
            else "sip:$it"
        }


    /** First proxy, used to pick the SIP transport. */
    fun proxyUri(): String = proxyUris().firstOrNull().orEmpty()


    fun registrarUri(): String = "sip:$domain"


    fun getIdUri(): String {
        val uri = "sip:$extension@$domain"
        val name = displayName?.replace("\"", "")?.takeIf { it.isNotBlank() }
        return if (name != null) "\"$name\" <$uri>" else uri
    }


    /** Calls target the realm; they are routed via the outbound proxies. */
    fun getSipUri(number: String, name: String): String {
        return "\"$name\"<sip:$number@$domain>"
    }


    /** Never prints the password or tokens. */
    override fun toString(): String {
        return "SipConfig(auth=$auth, domain=$domain, extension=$extension, proxies=$proxies)"
    }
}
