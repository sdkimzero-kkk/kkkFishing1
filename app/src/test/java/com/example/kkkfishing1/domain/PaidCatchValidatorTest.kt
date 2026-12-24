package com.example.kkkfishing1.domain

import com.example.kkkfishing1.data.model.FishSpecies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaidCatchValidatorTest {

    @Test
    fun acceptsValidPaidCatchReport() {
        val error = PaidCatchValidator.validate(
            parkName = "바다사랑 유료터",
            summary = "오늘 참돔과 감성돔 조황이 매우 좋습니다.",
            fishSpecies = listOf(FishSpecies.BLACK_PORGY),
            contactInfo = "010-1234-5678"
        )
        assertNull(error)
    }

    @Test
    fun rejectsShortParkNameOrSummary() {
        assertEquals(
            PaidCatchValidationError.PARK_NAME_INVALID,
            PaidCatchValidator.validate("가", "오늘 조황 좋습니다.", emptyList(), "")
        )
        assertEquals(
            PaidCatchValidationError.SUMMARY_INVALID,
            PaidCatchValidator.validate("테스트 낚시터", "짧음", emptyList(), "")
        )
    }

    @Test
    fun rejectsTooManySpecies() {
        val species = listOf(
            FishSpecies.BLACK_PORGY,
            FishSpecies.ROCKFISH,
            FishSpecies.FLOUNDER,
            FishSpecies.MACKEREL,
            FishSpecies.SEA_BASS,
            FishSpecies.CUTTLEFISH
        )
        assertEquals(
            PaidCatchValidationError.TOO_MANY_SPECIES,
            PaidCatchValidator.validate("테스트 낚시터", "오늘 조황 좋습니다.", species, "")
        )
    }
}
