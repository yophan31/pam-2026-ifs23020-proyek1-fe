package org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data

import com.google.gson.annotations.SerializedName

// ─────────────────────────────────────────
// AUTH REQUESTS
// ─────────────────────────────────────────

data class RequestAuthRegister(
    @SerializedName("name") val name: String,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
)

data class RequestAuthLogin(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
)

data class RequestAuthLogout(
    @SerializedName("authToken") val authToken: String,
)

data class RequestAuthRefreshToken(
    @SerializedName("authToken") val authToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
)

// ─────────────────────────────────────────
// AUTH RESPONSES
// ─────────────────────────────────────────

data class ResponseAuthRegister(
    @SerializedName("userId") val userId: String
)

data class ResponseAuthLogin(
    @SerializedName("authToken") val authToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
)

// ─────────────────────────────────────────
// USER REQUESTS
// ─────────────────────────────────────────

data class RequestUserChange(
    @SerializedName("name") val name: String,
    @SerializedName("username") val username: String,
    @SerializedName("about") val about: String? = null,
)

data class RequestUserChangePassword(
    @SerializedName("password") val password: String,
    @SerializedName("newPassword") val newPassword: String,
)

// ─────────────────────────────────────────
// USER RESPONSES
// ─────────────────────────────────────────

data class ResponseUser(
    @SerializedName("user") val user: ResponseUserData
)

data class ResponseUserData(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("username") val username: String,
    @SerializedName("about") val about: String? = null,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String,
)

// ─────────────────────────────────────────
// SPORT EVENT REQUESTS
// ─────────────────────────────────────────

data class RequestSportEvent(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("kategori") val kategori: String,
    @SerializedName("tanggalEvent") val tanggalEvent: String,
    @SerializedName("lokasi") val lokasi: String,
    @SerializedName("status") val status: String = "akan datang",
    @SerializedName("penyelenggara") val penyelenggara: String,
)

// ─────────────────────────────────────────
// SPORT EVENT RESPONSES
// ─────────────────────────────────────────

data class ResponseSportEvents(
    @SerializedName("sportEvents") val sportEvents: List<ResponseSportEventData>
)

data class ResponseSportEvent(
    @SerializedName("sportEvent") val sportEvent: ResponseSportEventData
)

data class ResponseSportEventAdd(
    @SerializedName("sportEventId") val sportEventId: String
)

data class ResponseSportEventData(
    @SerializedName("id") val id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("kategori") val kategori: String,
    @SerializedName("tanggalEvent") val tanggalEvent: String,
    @SerializedName("lokasi") val lokasi: String,
    @SerializedName("status") val status: String,
    @SerializedName("penyelenggara") val penyelenggara: String,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String,
)

data class ResponseSportEventStats(
    @SerializedName("stats") val stats: ResponseSportEventStatsData
)

data class ResponseSportEventStatsData(
    @SerializedName("total") val total: Int = 0,
    @SerializedName("akanDatang") val akanDatang: Int = 0,
    @SerializedName("berlangsung") val berlangsung: Int = 0,
    @SerializedName("selesai") val selesai: Int = 0,
)

// ─────────────────────────────────────────
// ENUMS
// ─────────────────────────────────────────

enum class SportEventStatus(val value: String, val label: String) {
    AKAN_DATANG("akan datang", "Akan Datang"),
    BERLANGSUNG("berlangsung", "Berlangsung"),
    SELESAI("selesai", "Selesai");

    companion object {
        fun getAllValues(): List<String> = entries.map { it.value }
        fun getAllLabels(): List<String> = entries.map { it.label }
        fun fromValue(value: String): SportEventStatus =
            entries.firstOrNull { it.value == value } ?: AKAN_DATANG
    }
}

enum class SportEventKategori(val label: String) {
    SEPAK_BOLA("Sepak Bola"),
    BASKET("Basket"),
    VOLI("Voli"),
    BULU_TANGKIS("Bulu Tangkis"),
    RENANG("Renang"),
    ATLETIK("Atletik"),
    TENIS("Tenis"),
    LAINNYA("Lainnya");

    companion object {
        fun getAllLabels(): List<String> = entries.map { it.label }
    }
}
