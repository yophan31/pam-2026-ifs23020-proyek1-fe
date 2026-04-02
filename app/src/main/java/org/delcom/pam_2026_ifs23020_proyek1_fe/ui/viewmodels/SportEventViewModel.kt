package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestSportEvent
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestUserChange
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestUserChangePassword
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseSportEventData
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseSportEventStatsData
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.ResponseUserData
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.service.ISportEventRepository
import javax.inject.Inject

sealed interface ProfileUIState {
    data class Success(val data: ResponseUserData) : ProfileUIState
    data class Error(val message: String) : ProfileUIState
    object Loading : ProfileUIState
}

sealed interface SportEventsUIState {
    data class Success(val data: List<ResponseSportEventData>) : SportEventsUIState
    data class Error(val message: String) : SportEventsUIState
    object Loading : SportEventsUIState
}

sealed interface SportEventDetailUIState {
    data class Success(val data: ResponseSportEventData) : SportEventDetailUIState
    data class Error(val message: String) : SportEventDetailUIState
    object Loading : SportEventDetailUIState
}

sealed interface StatsUIState {
    data class Success(val data: ResponseSportEventStatsData) : StatsUIState
    data class Error(val message: String) : StatsUIState
    object Loading : StatsUIState
}

sealed interface SportEventActionUIState {
    data class Success(val message: String) : SportEventActionUIState
    data class Error(val message: String) : SportEventActionUIState
    object Loading : SportEventActionUIState
}

data class UIStateSportEvent(
    val profile: ProfileUIState = ProfileUIState.Loading,
    val profileChange: SportEventActionUIState = SportEventActionUIState.Loading,
    val profileChangePassword: SportEventActionUIState = SportEventActionUIState.Loading,
    val profileChangePhoto: SportEventActionUIState = SportEventActionUIState.Loading,
    val sportEvents: SportEventsUIState = SportEventsUIState.Loading,
    val sportEventDetail: SportEventDetailUIState = SportEventDetailUIState.Loading,
    val stats: StatsUIState = StatsUIState.Loading,
    val sportEventAdd: SportEventActionUIState = SportEventActionUIState.Loading,
    val sportEventEdit: SportEventActionUIState = SportEventActionUIState.Loading,
    val sportEventDelete: SportEventActionUIState = SportEventActionUIState.Loading,
    val sportEventCover: SportEventActionUIState = SportEventActionUIState.Loading,
    // Pagination
    val currentPage: Int = 1,
    val hasMoreData: Boolean = true,
    val isLoadingMore: Boolean = false,
    // Filter state
    val searchQuery: String = "",
    val filterStatus: String = "",
    val filterKategori: String = "",
    val allSportEvents: List<ResponseSportEventData> = emptyList(),
)

@HiltViewModel
@Keep
class SportEventViewModel @Inject constructor(
    private val repository: ISportEventRepository
) : ViewModel() {

    val uiState = MutableStateFlow(UIStateSportEvent())
    val uiStateFlow = uiState.asStateFlow()

    // ─── Profile ──────────────────────────────────────────────────────

    fun getProfile(token: String) {
        viewModelScope.launch {
            uiState.update { it.copy(profile = ProfileUIState.Loading) }
            val tmpState = runCatching { repository.getUserMe(token) }.fold(
                onSuccess = { response ->
                    if (response.status == "success" && response.data != null) {
                        ProfileUIState.Success(response.data.user)
                    } else {
                        ProfileUIState.Error(response.message)
                    }
                },
                onFailure = { error -> ProfileUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(profile = tmpState) }
        }
    }

    fun putUserMe(token: String, name: String, username: String, about: String) {
        viewModelScope.launch {
            uiState.update { it.copy(profileChange = SportEventActionUIState.Loading) }
            val tmpState = runCatching {
                repository.putUserMe(token, RequestUserChange(name = name, username = username, about = about.ifBlank { null }))
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success") SportEventActionUIState.Success(response.message)
                    else SportEventActionUIState.Error(response.message)
                },
                onFailure = { error -> SportEventActionUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(profileChange = tmpState) }
        }
    }

    fun putUserMePassword(token: String, oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            uiState.update { it.copy(profileChangePassword = SportEventActionUIState.Loading) }
            val tmpState = runCatching {
                repository.putUserMePassword(token, RequestUserChangePassword(password = oldPassword, newPassword = newPassword))
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success") SportEventActionUIState.Success(response.message)
                    else SportEventActionUIState.Error(response.message)
                },
                onFailure = { error -> SportEventActionUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(profileChangePassword = tmpState) }
        }
    }

    fun putUserMePhoto(token: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            uiState.update { it.copy(profileChangePhoto = SportEventActionUIState.Loading) }
            val tmpState = runCatching {
                repository.putUserMePhoto(token, file)
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success") SportEventActionUIState.Success(response.message)
                    else SportEventActionUIState.Error(response.message)
                },
                onFailure = { error -> SportEventActionUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(profileChangePhoto = tmpState) }
        }
    }

    // ─── Stats ────────────────────────────────────────────────────────

    fun getSportEventStats(token: String) {
        viewModelScope.launch {
            uiState.update { it.copy(stats = StatsUIState.Loading) }
            val tmpState = runCatching { repository.getSportEventStats(token) }.fold(
                onSuccess = { response ->
                    if (response.status == "success" && response.data != null) {
                        StatsUIState.Success(response.data.stats)
                    } else {
                        StatsUIState.Error(response.message)
                    }
                },
                onFailure = { error -> StatsUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(stats = tmpState) }
        }
    }

    // ─── Sport Events List (with pagination) ─────────────────────────

    fun getSportEvents(
        token: String,
        search: String = "",
        status: String = "",
        kategori: String = "",
        resetPage: Boolean = false
    ) {
        viewModelScope.launch {
            val page = if (resetPage) 1 else uiState.value.currentPage

            if (page == 1) {
                uiState.update { it.copy(sportEvents = SportEventsUIState.Loading, allSportEvents = emptyList()) }
            } else {
                uiState.update { it.copy(isLoadingMore = true) }
            }

            val result = runCatching {
                repository.getSportEvents(token, search, status, kategori, page, 10)
            }

            result.fold(
                onSuccess = { response ->
                    if (response.status == "success" && response.data != null) {
                        val newItems = response.data.sportEvents
                        val allItems = if (page == 1) newItems
                        else uiState.value.allSportEvents + newItems

                        uiState.update {
                            it.copy(
                                sportEvents = SportEventsUIState.Success(allItems),
                                allSportEvents = allItems,
                                currentPage = page + 1,
                                hasMoreData = newItems.size == 10,
                                isLoadingMore = false,
                                searchQuery = search,
                                filterStatus = status,
                                filterKategori = kategori,
                            )
                        }
                    } else {
                        uiState.update {
                            it.copy(
                                sportEvents = SportEventsUIState.Error(response.message),
                                isLoadingMore = false,
                                hasMoreData = false,
                            )
                        }
                    }
                },
                onFailure = { error ->
                    uiState.update {
                        it.copy(
                            sportEvents = SportEventsUIState.Error(error.message ?: "Unknown error"),
                            isLoadingMore = false,
                        )
                    }
                }
            )
        }
    }

    fun loadMoreSportEvents(token: String) {
        val state = uiState.value
        if (!state.hasMoreData || state.isLoadingMore) return
        getSportEvents(token, state.searchQuery, state.filterStatus, state.filterKategori, resetPage = false)
    }

    // ─── Sport Event Detail ───────────────────────────────────────────

    fun getSportEventById(token: String, sportEventId: String) {
        viewModelScope.launch {
            uiState.update { it.copy(sportEventDetail = SportEventDetailUIState.Loading) }
            val tmpState = runCatching { repository.getSportEventById(token, sportEventId) }.fold(
                onSuccess = { response ->
                    if (response.status == "success" && response.data != null) {
                        SportEventDetailUIState.Success(response.data.sportEvent)
                    } else {
                        SportEventDetailUIState.Error(response.message)
                    }
                },
                onFailure = { error -> SportEventDetailUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(sportEventDetail = tmpState) }
        }
    }

    // ─── Add Sport Event ──────────────────────────────────────────────

    fun postSportEvent(token: String, request: RequestSportEvent) {
        viewModelScope.launch {
            uiState.update { it.copy(sportEventAdd = SportEventActionUIState.Loading) }
            val tmpState = runCatching { repository.postSportEvent(token, request) }.fold(
                onSuccess = { response ->
                    if (response.status == "success") SportEventActionUIState.Success(response.data?.sportEventId ?: "")
                    else SportEventActionUIState.Error(response.message)
                },
                onFailure = { error -> SportEventActionUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(sportEventAdd = tmpState) }
        }
    }

    // ─── Edit Sport Event ─────────────────────────────────────────────

    fun putSportEvent(token: String, sportEventId: String, request: RequestSportEvent) {
        viewModelScope.launch {
            uiState.update { it.copy(sportEventEdit = SportEventActionUIState.Loading) }
            val tmpState = runCatching { repository.putSportEvent(token, sportEventId, request) }.fold(
                onSuccess = { response ->
                    if (response.status == "success") SportEventActionUIState.Success(response.message)
                    else SportEventActionUIState.Error(response.message)
                },
                onFailure = { error -> SportEventActionUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(sportEventEdit = tmpState) }
        }
    }

    // ─── Upload Cover ─────────────────────────────────────────────────

    fun putSportEventCover(token: String, sportEventId: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            uiState.update { it.copy(sportEventCover = SportEventActionUIState.Loading) }
            val tmpState = runCatching { repository.putSportEventCover(token, sportEventId, file) }.fold(
                onSuccess = { response ->
                    if (response.status == "success") SportEventActionUIState.Success(response.message)
                    else SportEventActionUIState.Error(response.message)
                },
                onFailure = { error -> SportEventActionUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(sportEventCover = tmpState) }
        }
    }

    // ─── Delete Sport Event ───────────────────────────────────────────

    fun deleteSportEvent(token: String, sportEventId: String) {
        viewModelScope.launch {
            uiState.update { it.copy(sportEventDelete = SportEventActionUIState.Loading) }
            val tmpState = runCatching { repository.deleteSportEvent(token, sportEventId) }.fold(
                onSuccess = { response ->
                    if (response.status == "success") SportEventActionUIState.Success(response.message)
                    else SportEventActionUIState.Error(response.message)
                },
                onFailure = { error -> SportEventActionUIState.Error(error.message ?: "Unknown error") }
            )
            uiState.update { it.copy(sportEventDelete = tmpState) }
        }
    }

    // ─── Reset states ─────────────────────────────────────────────────

    fun resetActionStates() {
        uiState.update {
            it.copy(
                sportEventAdd = SportEventActionUIState.Loading,
                sportEventEdit = SportEventActionUIState.Loading,
                sportEventDelete = SportEventActionUIState.Loading,
                sportEventCover = SportEventActionUIState.Loading,
                profileChange = SportEventActionUIState.Loading,
                profileChangePassword = SportEventActionUIState.Loading,
                profileChangePhoto = SportEventActionUIState.Loading,
            )
        }
    }
}
