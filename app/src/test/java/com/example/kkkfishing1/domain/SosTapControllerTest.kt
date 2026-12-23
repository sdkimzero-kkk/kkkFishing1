package com.example.kkkfishing1.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SosTapControllerTest {

    private val controller = SosTapController()

    @Test
    fun firstAndSecondTapsWithinWindowReturnCountdownWithoutOpeningDialog() {
        val first = controller.onTap(SosTapState(), nowEpochMs = 1_000L)
        assertEquals(1, first.state.tapCount)
        assertFalse(first.state.isDialogVisible)
        assertEquals(SosTapOutcome.Countdown(remainingTaps = 2), first.outcome)

        val second = controller.onTap(first.state, nowEpochMs = 2_000L)
        assertEquals(2, second.state.tapCount)
        assertFalse(second.state.isDialogVisible)
        assertEquals(SosTapOutcome.Countdown(remainingTaps = 1), second.outcome)
    }

    @Test
    fun thirdTapWithinThreeSecondsOpensEmergencyGuideAndResetsCount() {
        val t1 = controller.onTap(SosTapState(), nowEpochMs = 1_000L)
        val t2 = controller.onTap(t1.state, nowEpochMs = 2_200L)
        val t3 = controller.onTap(t2.state, nowEpochMs = 3_500L)

        assertTrue(t3.state.isDialogVisible)
        assertEquals(0, t3.state.tapCount)
        assertEquals(SosTapOutcome.OpenEmergencyGuide, t3.outcome)
    }

    @Test
    fun tapAfterWindowExpiryResetsCounterToOne() {
        val t1 = controller.onTap(SosTapState(), nowEpochMs = 1_000L)
        val t2 = controller.onTap(t1.state, nowEpochMs = 2_000L)
        val afterExpiry = controller.onTap(t2.state, nowEpochMs = 5_001L)

        assertEquals(1, afterExpiry.state.tapCount)
        assertFalse(afterExpiry.state.isDialogVisible)
        assertEquals(SosTapOutcome.Countdown(remainingTaps = 2), afterExpiry.outcome)
    }

    @Test
    fun timeoutClearsPendingTapCount() {
        val t1 = controller.onTap(SosTapState(), nowEpochMs = 1_000L)
        val stillActive = controller.onTimeout(t1.state, nowEpochMs = 3_500L)
        assertEquals(1, stillActive.tapCount)

        val cleared = controller.onTimeout(t1.state, nowEpochMs = 4_000L)
        assertEquals(0, cleared.tapCount)
        assertEquals(0L, cleared.lastTapEpochMs)
    }

    @Test
    fun rapidExtraTapsWhileDialogIsOpenAreIgnored() {
        val opened = SosTapState(tapCount = 0, lastTapEpochMs = 0L, isDialogVisible = true)
        val fourth = controller.onTap(opened, nowEpochMs = 4_000L)
        val fifth = controller.onTap(fourth.state, nowEpochMs = 4_100L)

        assertEquals(SosTapOutcome.Ignored, fourth.outcome)
        assertEquals(SosTapOutcome.Ignored, fifth.outcome)
        assertTrue(fifth.state.isDialogVisible)
    }

    @Test
    fun dismissResetsDialogAndCount() {
        val opened = SosTapState(tapCount = 2, lastTapEpochMs = 3_000L, isDialogVisible = true)
        val dismissed = controller.onDismiss(opened)

        assertFalse(dismissed.isDialogVisible)
        assertEquals(0, dismissed.tapCount)
        assertEquals(0L, dismissed.lastTapEpochMs)
    }
}
