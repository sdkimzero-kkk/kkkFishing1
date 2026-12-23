package com.example.kkkfishing1.domain

enum class SplashStage {
    INITIAL,
    SLOW_CHECKING,
    TIMED_OUT_RETRY,
    FINISHED
}

object SplashPolicy {
    const val MIN_DISPLAY_MS = 1_600L
    const val SLOW_MESSAGE_THRESHOLD_MS = 2_000L
    const val RETRY_THRESHOLD_MS = 5_000L

    fun evaluate(elapsedMs: Long, isBootstrapReady: Boolean): SplashStage {
        if (isBootstrapReady && elapsedMs >= MIN_DISPLAY_MS) {
            return SplashStage.FINISHED
        }
        return when {
            elapsedMs >= RETRY_THRESHOLD_MS -> SplashStage.TIMED_OUT_RETRY
            elapsedMs >= SLOW_MESSAGE_THRESHOLD_MS -> SplashStage.SLOW_CHECKING
            else -> SplashStage.INITIAL
        }
    }
}
