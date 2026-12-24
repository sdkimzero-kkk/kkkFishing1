package com.example.kkkfishing1.domain

import com.example.kkkfishing1.data.model.FishSpecies

enum class PaidCatchValidationError {
    PARK_NAME_INVALID,
    SUMMARY_INVALID,
    TOO_MANY_SPECIES,
    CONTACT_TOO_LONG
}

object PaidCatchValidator {
    fun validate(
        parkName: String,
        summary: String,
        fishSpecies: List<FishSpecies>,
        contactInfo: String
    ): PaidCatchValidationError? {
        val trimmedName = parkName.trim()
        if (trimmedName.length < 2 || trimmedName.length > 40) {
            return PaidCatchValidationError.PARK_NAME_INVALID
        }
        val trimmedSummary = summary.trim()
        if (trimmedSummary.length < 5 || trimmedSummary.length > 500) {
            return PaidCatchValidationError.SUMMARY_INVALID
        }
        if (fishSpecies.size > 5) {
            return PaidCatchValidationError.TOO_MANY_SPECIES
        }
        if (contactInfo.trim().length > 50) {
            return PaidCatchValidationError.CONTACT_TOO_LONG
        }
        return null
    }
}
