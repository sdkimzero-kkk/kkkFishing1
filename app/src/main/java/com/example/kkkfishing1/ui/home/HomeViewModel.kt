package com.example.kkkfishing1.ui.home

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kkkfishing1.R
import com.example.kkkfishing1.domain.SosTapController
import com.example.kkkfishing1.domain.SosTapOutcome
import com.example.kkkfishing1.domain.SosTapState
import com.example.kkkfishing1.platform.GpsLocationProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface GpsLookupState {
    data object Idle : GpsLookupState
    data object Loading : GpsLookupState
    data class Success(val latitude: Double, val longitude: Double) : GpsLookupState
    data object PermissionDenied : GpsLookupState
    data class Error(@StringRes val reasonResId: Int) : GpsLookupState
}

data class SosActionFeedback(
    @StringRes val messageResId: Int,
    val formatArg: String? = null
)

data class SosGuideState(
    val tapCount: Int = 0,
    val lastTapEpochMs: Long = 0L,
    val isDialogVisible: Boolean = false,
    val remainingTapsHint: Int? = null,
    val gpsState: GpsLookupState = GpsLookupState.Idle,
    val actionFeedback: SosActionFeedback? = null
)

class HomeViewModel(
    private val gpsLocationProvider: GpsLocationProvider,
    private val sosTapController: SosTapController = SosTapController(),
    private val nowMs: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _sosState = MutableStateFlow(SosGuideState())
    val sosState: StateFlow<SosGuideState> = _sosState.asStateFlow()

    private var resetTimerJob: Job? = null

    fun onSosButtonClicked() {
        val current = _sosState.value
        val result = sosTapController.onTap(
            current = SosTapState(
                tapCount = current.tapCount,
                lastTapEpochMs = current.lastTapEpochMs,
                isDialogVisible = current.isDialogVisible
            ),
            nowEpochMs = nowMs()
        )

        when (val outcome = result.outcome) {
            is SosTapOutcome.Countdown -> {
                _sosState.update {
                    it.copy(
                        tapCount = result.state.tapCount,
                        lastTapEpochMs = result.state.lastTapEpochMs,
                        isDialogVisible = false,
                        remainingTapsHint = outcome.remainingTaps
                    )
                }
                scheduleAutoReset()
            }

            SosTapOutcome.OpenEmergencyGuide -> {
                resetTimerJob?.cancel()
                _sosState.value = SosGuideState(
                    tapCount = 0,
                    lastTapEpochMs = 0L,
                    isDialogVisible = true,
                    remainingTapsHint = null,
                    gpsState = GpsLookupState.Idle,
                    actionFeedback = null
                )
            }

            SosTapOutcome.Ignored -> Unit
        }
    }

    fun consumeTapHint() {
        _sosState.update { it.copy(remainingTapsHint = null) }
    }

    fun onLocationPermissionDenied() {
        _sosState.update {
            it.copy(
                gpsState = GpsLookupState.PermissionDenied,
                actionFeedback = null
            )
        }
    }

    fun fetchCurrentGpsCoordinates() {
        if (_sosState.value.gpsState is GpsLookupState.Loading) return

        _sosState.update {
            it.copy(
                gpsState = GpsLookupState.Loading,
                actionFeedback = null
            )
        }

        viewModelScope.launch {
            val coordinates = gpsLocationProvider.getCurrentCoordinates()
            _sosState.update { state ->
                if (coordinates != null) {
                    state.copy(
                        gpsState = GpsLookupState.Success(
                            latitude = coordinates.latitude,
                            longitude = coordinates.longitude
                        )
                    )
                } else {
                    state.copy(
                        gpsState = GpsLookupState.Error(R.string.sos_gps_unavailable)
                    )
                }
            }
        }
    }

    fun reportActionFeedback(@StringRes messageResId: Int, formatArg: String? = null) {
        _sosState.update {
            it.copy(actionFeedback = SosActionFeedback(messageResId = messageResId, formatArg = formatArg))
        }
    }

    fun dismissSosDialog() {
        resetTimerJob?.cancel()
        val current = _sosState.value
        val reset = sosTapController.onDismiss(
            SosTapState(
                tapCount = current.tapCount,
                lastTapEpochMs = current.lastTapEpochMs,
                isDialogVisible = current.isDialogVisible
            )
        )
        _sosState.value = SosGuideState(
            tapCount = reset.tapCount,
            lastTapEpochMs = reset.lastTapEpochMs,
            isDialogVisible = reset.isDialogVisible,
            remainingTapsHint = null,
            gpsState = GpsLookupState.Idle,
            actionFeedback = null
        )
    }

    private fun scheduleAutoReset() {
        resetTimerJob?.cancel()
        resetTimerJob = viewModelScope.launch {
            delay(SosTapController.DEFAULT_WINDOW_MS)
            _sosState.update { current ->
                val updated = sosTapController.onTimeout(
                    current = SosTapState(
                        tapCount = current.tapCount,
                        lastTapEpochMs = current.lastTapEpochMs,
                        isDialogVisible = current.isDialogVisible
                    ),
                    nowEpochMs = nowMs()
                )
                current.copy(
                    tapCount = updated.tapCount,
                    lastTapEpochMs = updated.lastTapEpochMs
                )
            }
        }
    }

    companion object {
        fun provideFactory(gpsLocationProvider: GpsLocationProvider): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(gpsLocationProvider = gpsLocationProvider) as T
                }
            }
        }
    }
}
