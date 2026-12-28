package com.example.kkkfishing1.ui.spots

import android.content.Context
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.local.FavoritesPreferences
import com.example.kkkfishing1.data.local.PublicSpotLoader
import com.example.kkkfishing1.data.local.SpotCatalog
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.FishingSpot
import com.example.kkkfishing1.data.model.NearbyRestroom
import com.example.kkkfishing1.data.model.PaidCatchReport
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.data.model.YoutubePromo
import com.example.kkkfishing1.data.repository.PromoRepository
import com.example.kkkfishing1.domain.PaidCatchValidationError
import com.example.kkkfishing1.domain.PaidCatchValidator
import com.example.kkkfishing1.domain.YoutubeUrlParser
import com.example.kkkfishing1.platform.GpsCoordinates
import com.example.kkkfishing1.platform.GpsLocationProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SpotsPromoUiState(
    val spots: List<FishingSpot> = SpotCatalog.spots,
    val publicRestrooms: List<NearbyRestroom> = emptyList(),
    val favoriteSpotIds: Set<String> = emptySet(),
    val paidCatches: List<PaidCatchReport> = emptyList(),
    val youtubePromos: List<YoutubePromo> = emptyList(),
    val isLoadingPaidCatches: Boolean = false,
    val isLoadingYoutubePromos: Boolean = false,
    val isSubmitting: Boolean = false,
    val userCoordinates: GpsCoordinates? = null,
    val isLocatingUser: Boolean = false,
    val focusUserToken: Int = 0,
    @StringRes val errorMessageResId: Int? = null,
    @StringRes val infoMessageResId: Int? = null
)

class SpotsPromoViewModel(
    private val appContext: Context,
    private val promoRepository: PromoRepository,
    private val favoritesPreferences: FavoritesPreferences,
    private val gpsLocationProvider: GpsLocationProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SpotsPromoUiState(favoriteSpotIds = favoritesPreferences.getFavoriteSpotIds())
    )
    val uiState: StateFlow<SpotsPromoUiState> = _uiState.asStateFlow()

    private var spotsLoaded = false
    private var paidCatchesLoaded = false
    private var youtubePromosLoaded = false

    fun ensureSpotsLoaded() {
        if (spotsLoaded) return
        spotsLoaded = true
        viewModelScope.launch {
            val loaded = PublicSpotLoader.loadAllSpots(appContext)
            _uiState.update {
                it.copy(
                    spots = loaded,
                    publicRestrooms = PublicSpotLoader.getCachedRestrooms()
                )
            }
        }
    }

    fun ensurePaidCatchesLoaded() {
        if (paidCatchesLoaded) return
        paidCatchesLoaded = true
        refreshPaidCatches()
    }

    fun ensureYoutubePromosLoaded() {
        if (youtubePromosLoaded) return
        youtubePromosLoaded = true
        refreshYoutubePromos()
    }

    fun toggleFavorite(spotId: String) {
        val updated = favoritesPreferences.toggleFavorite(spotId)
        _uiState.update { it.copy(favoriteSpotIds = updated) }
    }

    fun refreshPaidCatches() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPaidCatches = true) }
            promoRepository.fetchPaidCatches()
                .onSuccess { list ->
                    _uiState.update { it.copy(paidCatches = list, isLoadingPaidCatches = false) }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            isLoadingPaidCatches = false,
                            errorMessageResId = R.string.spots_error_load_failed
                        )
                    }
                }
        }
    }

    fun submitPaidCatch(
        author: UserProfile,
        parkName: String,
        seaRegion: SeaRegion,
        fishSpecies: List<FishSpecies>,
        summary: String,
        contactInfo: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        val error = PaidCatchValidator.validate(parkName, summary, fishSpecies, contactInfo)
        if (error != null) {
            val resId = when (error) {
                PaidCatchValidationError.PARK_NAME_INVALID -> R.string.paid_error_park_name
                PaidCatchValidationError.SUMMARY_INVALID -> R.string.paid_error_summary
                PaidCatchValidationError.TOO_MANY_SPECIES -> R.string.paid_error_species_limit
                PaidCatchValidationError.CONTACT_TOO_LONG -> R.string.paid_error_contact
            }
            _uiState.update { it.copy(errorMessageResId = resId) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessageResId = null) }
            promoRepository.createPaidCatch(
                author = author,
                parkName = parkName,
                seaRegion = seaRegion,
                fishSpecies = fishSpecies,
                summary = summary,
                contactInfo = contactInfo
            ).onSuccess { created ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        paidCatches = listOf(created) + it.paidCatches,
                        infoMessageResId = R.string.paid_submit_success
                    )
                }
                onSuccess()
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessageResId = R.string.spots_error_submit_failed
                    )
                }
            }
        }
    }

    fun deletePaidCatch(reportId: String) {
        viewModelScope.launch {
            promoRepository.deletePaidCatch(reportId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            paidCatches = state.paidCatches.filterNot { it.reportId == reportId },
                            infoMessageResId = R.string.community_deleted
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(errorMessageResId = R.string.spots_error_delete_failed) }
                }
        }
    }

    fun refreshYoutubePromos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingYoutubePromos = true) }
            promoRepository.fetchYoutubePromos()
                .onSuccess { list ->
                    _uiState.update { it.copy(youtubePromos = list, isLoadingYoutubePromos = false) }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            isLoadingYoutubePromos = false,
                            errorMessageResId = R.string.spots_error_load_failed
                        )
                    }
                }
        }
    }

    fun submitYoutubePromo(
        author: UserProfile,
        rawUrl: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSubmitting) return
        val parsed = YoutubeUrlParser.parse(rawUrl)
        if (parsed == null) {
            _uiState.update { it.copy(errorMessageResId = R.string.youtube_error_invalid_url) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessageResId = null) }
            promoRepository.createYoutubePromo(author, parsed)
                .onSuccess { created ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            youtubePromos = listOf(created) + it.youtubePromos,
                            infoMessageResId = R.string.youtube_submit_success
                        )
                    }
                    onSuccess()
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessageResId = R.string.spots_error_submit_failed
                        )
                    }
                }
        }
    }

    fun deleteYoutubePromo(promoId: String) {
        viewModelScope.launch {
            promoRepository.deleteYoutubePromo(promoId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            youtubePromos = state.youtubePromos.filterNot { it.promoId == promoId },
                            infoMessageResId = R.string.community_deleted
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(errorMessageResId = R.string.spots_error_delete_failed) }
                }
        }
    }

    fun requestCurrentLocation(focusMap: Boolean = true) {
        if (_uiState.value.isLocatingUser) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLocatingUser = true) }
            val coords = gpsLocationProvider.getCurrentCoordinates()
            if (coords != null) {
                _uiState.update {
                    it.copy(
                        userCoordinates = coords,
                        isLocatingUser = false,
                        focusUserToken = if (focusMap) it.focusUserToken + 1 else it.focusUserToken
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLocatingUser = false,
                        errorMessageResId = R.string.map_location_unavailable
                    )
                }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.update {
            it.copy(
                isLocatingUser = false,
                errorMessageResId = R.string.map_location_permission_denied
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessageResId = null, infoMessageResId = null) }
    }

    companion object {
        fun provideFactory(
            appContext: Context,
            promoRepository: PromoRepository,
            favoritesPreferences: FavoritesPreferences,
            gpsLocationProvider: GpsLocationProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SpotsPromoViewModel(
                    appContext = appContext.applicationContext,
                    promoRepository = promoRepository,
                    favoritesPreferences = favoritesPreferences,
                    gpsLocationProvider = gpsLocationProvider
                ) as T
            }
        }
    }
}
