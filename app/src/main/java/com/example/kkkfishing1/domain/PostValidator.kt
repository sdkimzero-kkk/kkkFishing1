package com.example.kkkfishing1.domain

import com.example.kkkfishing1.data.model.BoardType
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.SeaRegion

object PostValidator {
    const val MIN_CHAT_TITLE = 2
    const val MAX_TITLE = 60
    const val MIN_CHAT_CONTENT = 5
    const val MAX_CONTENT = 1_000
    const val MIN_CATCH_LOCATION = 2
    const val MAX_LOCATION = 30
    const val MAX_PHOTOS = 3
    const val MAX_SPECIES = 5
    const val MIN_COMMENT = 1
    const val MAX_COMMENT = 300

    enum class ValidationError {
        CHAT_TITLE_INVALID,
        CHAT_CONTENT_INVALID,
        TITLE_TOO_LONG,
        CONTENT_TOO_LONG,
        CATCH_PHOTO_REQUIRED,
        PHOTO_LIMIT_EXCEEDED,
        CATCH_REGION_REQUIRED,
        CATCH_LOCATION_REQUIRED,
        LOCATION_TOO_LONG,
        SPECIES_LIMIT_EXCEEDED,
        COMMENT_INVALID
    }

    fun validatePost(
        boardType: BoardType,
        title: String,
        content: String,
        seaRegion: SeaRegion?,
        locationName: String,
        fishSpecies: List<FishSpecies>,
        photoCount: Int
    ): ValidationError? {
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()
        val trimmedLocation = locationName.trim()

        if (photoCount > MAX_PHOTOS) return ValidationError.PHOTO_LIMIT_EXCEEDED
        if (fishSpecies.distinct().size > MAX_SPECIES) return ValidationError.SPECIES_LIMIT_EXCEEDED

        return when (boardType) {
            BoardType.CHAT -> {
                when {
                    trimmedTitle.length !in MIN_CHAT_TITLE..MAX_TITLE -> ValidationError.CHAT_TITLE_INVALID
                    trimmedContent.length !in MIN_CHAT_CONTENT..MAX_CONTENT -> ValidationError.CHAT_CONTENT_INVALID
                    trimmedLocation.length > MAX_LOCATION -> ValidationError.LOCATION_TOO_LONG
                    else -> null
                }
            }

            BoardType.CATCH_PHOTO -> {
                when {
                    photoCount < 1 -> ValidationError.CATCH_PHOTO_REQUIRED
                    seaRegion == null -> ValidationError.CATCH_REGION_REQUIRED
                    trimmedLocation.length !in MIN_CATCH_LOCATION..MAX_LOCATION -> ValidationError.CATCH_LOCATION_REQUIRED
                    trimmedTitle.length > MAX_TITLE -> ValidationError.TITLE_TOO_LONG
                    trimmedContent.length > MAX_CONTENT -> ValidationError.CONTENT_TOO_LONG
                    else -> null
                }
            }
        }
    }

    fun validateComment(content: String): ValidationError? {
        val trimmed = content.trim()
        return if (trimmed.length in MIN_COMMENT..MAX_COMMENT) {
            null
        } else {
            ValidationError.COMMENT_INVALID
        }
    }
}
