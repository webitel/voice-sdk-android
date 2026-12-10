package com.webitel.voice.sdk.internal.network.dto


/**
 * Body of `api/im/v1/auth/device` and `api/im/v1/auth/device/unregister`:
 * `{"voip": {"fcm": "..."}}`. Null tokens are omitted from the JSON.
 */
internal data class DeviceRegistrationRequest(
    val voip: VoipTokens
)


internal data class VoipTokens(
    /** FCM registration token. */
    val fcm: String? = null
)
