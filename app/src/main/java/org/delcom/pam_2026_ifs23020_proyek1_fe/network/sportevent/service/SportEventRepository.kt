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

class SportEventRepository(private val apiService: SportEventApiService) : ISportEventRepository {

    override suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?> =
        apiService.postRegister(request)

    override suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?> =
        apiService.postLogin(request)

    override suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<Any?> =
        apiService.postLogout(request)

    override suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?> =
        apiService.postRefreshToken(request)

    override suspend fun getUserMe(token: String): ResponseMessage<ResponseUser?> =
        apiService.getUserMe("Bearer $token")

    override suspend fun putUserMe(token: String, request: RequestUserChange): ResponseMessage<Any?> =
        apiService.putUserMe("Bearer $token", request)

    override suspend fun putUserMePassword(token: String, request: RequestUserChangePassword): ResponseMessage<Any?> =
        apiService.putUserMePassword("Bearer $token", request)

    override suspend fun putUserMePhoto(token: String, file: MultipartBody.Part): ResponseMessage<Any?> =
        apiService.putUserMePhoto("Bearer $token", file)

    override suspend fun getSportEventStats(token: String): ResponseMessage<ResponseSportEventStats?> =
        apiService.getSportEventStats("Bearer $token")

    override suspend fun getSportEvents(
        token: String,
        search: String,
        status: String,
        kategori: String,
        page: Int,
        limit: Int,
    ): ResponseMessage<ResponseSportEvents?> =
        apiService.getSportEvents("Bearer $token", search, status, kategori, page, limit)

    override suspend fun postSportEvent(token: String, request: RequestSportEvent): ResponseMessage<ResponseSportEventAdd?> =
        apiService.postSportEvent("Bearer $token", request)

    override suspend fun getSportEventById(token: String, sportEventId: String): ResponseMessage<ResponseSportEvent?> =
        apiService.getSportEventById("Bearer $token", sportEventId)

    override suspend fun putSportEvent(token: String, sportEventId: String, request: RequestSportEvent): ResponseMessage<Any?> =
        apiService.putSportEvent("Bearer $token", sportEventId, request)

    override suspend fun putSportEventCover(token: String, sportEventId: String, file: MultipartBody.Part): ResponseMessage<Any?> =
        apiService.putSportEventCover("Bearer $token", sportEventId, file)

    override suspend fun deleteSportEvent(token: String, sportEventId: String): ResponseMessage<Any?> =
        apiService.deleteSportEvent("Bearer $token", sportEventId)
}
