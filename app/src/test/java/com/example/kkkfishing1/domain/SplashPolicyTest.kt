package com.example.kkkfishing1.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SplashPolicyTest {

    @Test
    fun holdsInitialStageUntilMinimumDisplayDurationEvenWhenReady() {
        assertEquals(SplashStage.INITIAL, SplashPolicy.evaluate(0L, isBootstrapReady = true))
        assertEquals(SplashStage.INITIAL, SplashPolicy.evaluate(1_599L, isBootstrapReady = true))
        assertEquals(SplashStage.FINISHED, SplashPolicy.evaluate(1_600L, isBootstrapReady = true))
    }

    @Test
    fun transitionsToSlowMessageAtTwoSecondsAndRetryAtFiveSecondsWhenNotReady() {
        assertEquals(SplashStage.INITIAL, SplashPolicy.evaluate(1_999L, isBootstrapReady = false))
        assertEquals(SplashStage.SLOW_CHECKING, SplashPolicy.evaluate(2_000L, isBootstrapReady = false))
        assertEquals(SplashStage.SLOW_CHECKING, SplashPolicy.evaluate(4_999L, isBootstrapReady = false))
        assertEquals(SplashStage.TIMED_OUT_RETRY, SplashPolicy.evaluate(5_000L, isBootstrapReady = false))
    }

    @Test
    fun finishesImmediatelyOnceReadyAfterTwoSeconds() {
        assertEquals(SplashStage.FINISHED, SplashPolicy.evaluate(2_500L, isBootstrapReady = true))
    }
}
