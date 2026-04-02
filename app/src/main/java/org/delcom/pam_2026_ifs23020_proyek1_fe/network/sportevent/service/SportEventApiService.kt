package org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.service

import okhttp3.MultipartBody
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.ResponseMessage
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestAuthLogin
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestAuthLogout
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestAuthRefreshToken
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestAuthRegister
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestSportEvent
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestUserChange
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestUserChangePassword
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseAuthLogin
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseAuthRegister
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseSportEvent
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseSportEventAdd
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseSportEventStats
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseSportEvents
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseUser
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface SportEventApiService {

    // ─────────────────────────────────────────
    // AUTH
    // ─────────────────────────────────────────

    @POST("auth/register")
    suspend fun postRegister(
        @Body request: RequestAuthRegister
    ): ResponseMessage<ResponseAuthRegister?>

    @POST("auth/login")
    suspend fun postLogin(
        @Body request: RequestAuthLogin
    ): ResponseMessage<ResponseAuthLogin?>

    @POST("auth/logout")
    suspend fun postLogout(
        @Body request: RequestAuthLogout
    ): ResponseMessage<Any?>

    @POST("auth/refresh-token")
    suspend fun postRefreshToken(
        @Body request: RequestAuthRefreshToken
    ): ResponseMessage<ResponseAuthLogin?>

    // ─────────────────────────────────────────
    // USER
    // ─────────────────────────────────────────

    @GET("users/me")
    suspend fun getUserMe(
        @Header("Authorization") token: String
    ): ResponseMessage<ResponseUser?>

    @PUT("users/me")
    suspend fun putUserMe(
        @Header("Authorization") token: String,
        @Body request: RequestUserChange
    ): ResponseMessage<Any?>

    @PUT("users/me/password")
    suspend fun putUserMePassword(
        @Header("Authorization") token: String,
        @Body request: RequestUserChangePassword
    ): ResponseMessage<Any?>

    @Multipart
    @PUT("users/me/photo")
    suspend fun putUserMePhoto(
        @Header("Authorization") token: String,
        @Part file: MultipartBody.Part
    ): ResponseMessage<Any?>

    // ─────────────────────────────────────────
    // SPORT EVENTS
    // ─────────────────────────────────────────

    @GET("sport-events/stats")
    suspend fun getSportEventStats(
        @Header("Authorization") token: String
    ): ResponseMessage<ResponseSportEventStats?>

    @GET("sport-events")
    suspend fun getSportEvents(
        @Header("Authorization") token: String,
        @Query("search") search: String = "",
        @Query("status") status: String = "",
        @Query("kategori") kategori: String = "",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10,
    ): ResponseMessage<ResponseSportEvents?>

    @POST("sport-events")
    suspend fun postSportEvent(
        @Header("Authorization") token: String,
        @Body request: RequestSportEvent
    ): ResponseMessage<ResponseSportEventAdd?>

    @GET("sport-events/{sportEventId}")
    suspend fun getSportEventById(
        @Header("Authorization") token: String,
        @Path("sportEventId") sportEventId: String
    ): ResponseMessage<ResponseSportEvent?>

    @PUT("sport-events/{sportEventId}")
    suspend fun putSportEvent(
        @Header("Authorization") token: String,
        @Path("sportEventId") sportEventId: String,
        @Body request: RequestSportEvent
    ): ResponseMessage<Any?>

    @Multipart
    @PUT("sport-events/{sportEventId}/cover")
    suspend fun putSportEventCover(
        @Header("Authorization") token: String,
        @Path("sportEventId") sportEventId: String,
        @Part file: MultipartBody.Part
    ): ResponseMessage<Any?>

    @DELETE("sport-events/{sportEventId}")
    suspend fun deleteSportEvent(
        @Header("Authorization") token: String,
        @Path("sportEventId") sportEventId: String
    ): ResponseMessage<Any?>
}
