package com.webitel.voice.sdk.internal.network.dto

import com.google.gson.annotations.SerializedName
import com.webitel.voice.sdk.User


internal data class AuthTokenRequest(
    @SerializedName("client_id")
    val clientId: String,
    val identity: IdentityDto,
    val scope: List<String>
)


/**
 * OpenID Connect identity claims sent with the token request, the same set as the iOS SDK.
 * `null` fields are omitted from the JSON (Gson skips nulls by default).
 */
internal data class IdentityDto(
    val iss: String,
    val sub: String,
    val name: String,
    @SerializedName("given_name")
    val givenName: String? = null,
    @SerializedName("middle_name")
    val middleName: String? = null,
    @SerializedName("family_name")
    val familyName: String? = null,
    val email: String? = null,
    @SerializedName("email_verified")
    val emailVerified: Boolean? = null,
    @SerializedName("phone_number")
    val phoneNumber: String? = null,
    @SerializedName("phone_number_verified")
    val phoneNumberVerified: Boolean? = null,
    val birthdate: String? = null,
    val gender: String? = null,
    val locale: String? = null,
    val zoneinfo: String? = null,
    val metadata: Map<String, String?>? = null
) {
    companion object {
        /** Blank optional fields of [User] are left out rather than sent as `""`. */
        fun from(user: User): IdentityDto {
            val email = user.email.nonBlank()
            val phone = user.phoneNumber.nonBlank()
            return IdentityDto(
                iss = user.iss,
                sub = user.sub,
                name = user.name,
                givenName = user.givenName.nonBlank(),
                middleName = user.middleName.nonBlank(),
                familyName = user.familyName.nonBlank(),
                email = email,
                emailVerified = user.emailVerified.takeIf { email != null || it },
                phoneNumber = phone,
                phoneNumberVerified = user.phoneNumberVerified.takeIf { phone != null || it },
                birthdate = user.birthdate.nonBlank(),
                gender = user.gender.nonBlank(),
                locale = user.locale.nonBlank(),
                zoneinfo = user.zoneinfo.nonBlank(),
                metadata = user.metadata?.takeIf { it.isNotEmpty() }
            )
        }

        private fun String?.nonBlank(): String? = this?.takeIf { it.isNotBlank() }
    }
}
