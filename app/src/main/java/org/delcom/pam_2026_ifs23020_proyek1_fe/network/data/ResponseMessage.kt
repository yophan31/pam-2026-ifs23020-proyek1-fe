package org.delcom.pam_2026_ifs23020_proyek1_fe.network.data

import com.google.gson.annotations.SerializedName

data class ResponseMessage<T>(
    @SerializedName("status") val status: String = "",
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: T? = null
)
