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

interface ISportEventRepository {
    suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>
    suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>
    suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<Any?>
    suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    suspend fun getUserMe(token: String): ResponseMessage<ResponseUser?>
    suspend fun putUserMe(token: String, request: RequestUserChange): ResponseMessage<Any?>
    suspend fun putUserMePassword(token: String, request: RequestUserChangePassword): ResponseMessage<Any?>
    suspend fun putUserMePhoto(token: String, file: MultipartBody.Part): ResponseMessage<Any?>

    suspend fun getSportEventStats(token: String): ResponseMessage<ResponseSportEventStats?>
    suspend fun getSportEvents(
        token: String,
        search: String,
        status: String,
        kategori: String,
        page: Int,
        limit: Int,
    ): ResponseMessage<ResponseSportEvents?>
    suspend fun postSportEvent(token: String, request: RequestSportEvent): ResponseMessage<ResponseSportEventAdd?>
    suspend fun getSportEventById(token: String, sportEventId: String): ResponseMessage<ResponseSportEvent?>
    suspend fun putSportEvent(token: String, sportEventId: String, request: RequestSportEvent): ResponseMessage<Any?>
    suspend fun putSportEventCover(token: String, sportEventId: String, file: MultipartBody.Part): ResponseMessage<Any?>
    suspend fun deleteSportEvent(token: String, sportEventId: String): ResponseMessage<Any?>
}
