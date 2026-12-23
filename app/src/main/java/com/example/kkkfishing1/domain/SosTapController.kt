package com.example.kkkfishing1.domain

data class SosTapState(
    val tapCount: Int = 0,
    val lastTapEpochMs: Long = 0L,
    val isDialogVisible: Boolean = false
)

sealed interface SosTapOutcome {
    data class Countdown(val remainingTaps: Int) : SosTapOutcome
    data object OpenEmergencyGuide : SosTapOutcome
    data object Ignored : SosTapOutcome
}

data class SosTapResult(
    val state: SosTapState,
    val outcome: SosTapOutcome
)

class SosTapController(
    private val requiredTaps: Int = DEFAULT_REQUIRED_TAPS,
    private val windowMs: Long = DEFAULT_WINDOW_MS
) {
    fun onTap(current: SosTapState, nowEpochMs: Long): SosTapResult {
        if (current.isDialogVisible) {
            return SosTapResult(state = current, outcome = SosTapOutcome.Ignored)
        }

        val isExpired = current.tapCount > 0 && (nowEpochMs - current.lastTapEpochMs) > windowMs
        val nextCount = if (isExpired) 1 else current.tapCount + 1

        return if (nextCount >= requiredTaps) {
            SosTapResult(
                state = SosTapState(
                    tapCount = 0,
                    lastTapEpochMs = 0L,
                    isDialogVisible = true
                ),
                outcome = SosTapOutcome.OpenEmergencyGuide
            )
        } else {
            SosTapResult(
                state = SosTapState(
                    tapCount = nextCount,
                    lastTapEpochMs = nowEpochMs,
                    isDialogVisible = false
                ),
                outcome = SosTapOutcome.Countdown(remainingTaps = requiredTaps - nextCount)
            )
        }
    }

    fun onTimeout(current: SosTapState, nowEpochMs: Long): SosTapState {
        if (current.isDialogVisible || current.tapCount == 0) return current
        return if ((nowEpochMs - current.lastTapEpochMs) >= windowMs) {
            current.copy(tapCount = 0, lastTapEpochMs = 0L)
        } else {
            current
        }
    }

    fun onDismiss(current: SosTapState): SosTapState {
        return SosTapState(tapCount = 0, lastTapEpochMs = 0L, isDialogVisible = false)
    }

    companion object {
        const val DEFAULT_REQUIRED_TAPS = 3
        const val DEFAULT_WINDOW_MS = 3_000L
    }
}
