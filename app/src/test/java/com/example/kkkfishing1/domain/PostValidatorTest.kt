package com.example.kkkfishing1.domain

import com.example.kkkfishing1.data.model.BoardType
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.SeaRegion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PostValidatorTest {

    @Test
    fun chatPostRequiresValidTitleAndContent() {
        assertEquals(
            PostValidator.ValidationError.CHAT_TITLE_INVALID,
            PostValidator.validatePost(
                boardType = BoardType.CHAT,
                title = " ",
                content = "오늘 감성돔 잘 나옵니다!",
                seaRegion = null,
                locationName = "",
                fishSpecies = emptyList(),
                photoCount = 0
            )
        )
        assertEquals(
            PostValidator.ValidationError.CHAT_CONTENT_INVALID,
            PostValidator.validatePost(
                boardType = BoardType.CHAT,
                title = "태안 방파제 조황",
                content = "좋아요",
                seaRegion = SeaRegion.WEST,
                locationName = "태안 안면도",
                fishSpecies = listOf(FishSpecies.BLACK_PORGY),
                photoCount = 0
            )
        )
        assertNull(
            PostValidator.validatePost(
                boardType = BoardType.CHAT,
                title = "태안 방파제 조황",
                content = "새벽 들물에 감성돔 두 마리 올렸습니다!",
                seaRegion = SeaRegion.WEST,
                locationName = "태안 안면도",
                fishSpecies = listOf(FishSpecies.BLACK_PORGY),
                photoCount = 1
            )
        )
    }

    @Test
    fun catchPhotoRequiresPhotoRegionAndLocationName() {
        assertEquals(
            PostValidator.ValidationError.CATCH_PHOTO_REQUIRED,
            PostValidator.validatePost(
                boardType = BoardType.CATCH_PHOTO,
                title = "",
                content = "",
                seaRegion = SeaRegion.EAST,
                locationName = "포항 구룡포",
                fishSpecies = emptyList(),
                photoCount = 0
            )
        )
        assertEquals(
            PostValidator.ValidationError.CATCH_REGION_REQUIRED,
            PostValidator.validatePost(
                boardType = BoardType.CATCH_PHOTO,
                title = "",
                content = "",
                seaRegion = null,
                locationName = "포항 구룡포",
                fishSpecies = emptyList(),
                photoCount = 1
            )
        )
        assertEquals(
            PostValidator.ValidationError.CATCH_LOCATION_REQUIRED,
            PostValidator.validatePost(
                boardType = BoardType.CATCH_PHOTO,
                title = "",
                content = "",
                seaRegion = SeaRegion.EAST,
                locationName = " 포 ",
                fishSpecies = emptyList(),
                photoCount = 1
            )
        )
        assertNull(
            PostValidator.validatePost(
                boardType = BoardType.CATCH_PHOTO,
                title = "",
                content = "",
                seaRegion = SeaRegion.EAST,
                locationName = "포항 구룡포 방파제",
                fishSpecies = listOf(FishSpecies.ROCKFISH, FishSpecies.JACOPEVER),
                photoCount = 2
            )
        )
    }

    @Test
    fun photoAndSpeciesLimitsAreEnforced() {
        assertEquals(
            PostValidator.ValidationError.PHOTO_LIMIT_EXCEEDED,
            PostValidator.validatePost(
                boardType = BoardType.CATCH_PHOTO,
                title = "",
                content = "",
                seaRegion = SeaRegion.SOUTH,
                locationName = "여수 돌산",
                fishSpecies = emptyList(),
                photoCount = 4
            )
        )
        assertEquals(
            PostValidator.ValidationError.SPECIES_LIMIT_EXCEEDED,
            PostValidator.validatePost(
                boardType = BoardType.CATCH_PHOTO,
                title = "",
                content = "",
                seaRegion = SeaRegion.SOUTH,
                locationName = "여수 돌산",
                fishSpecies = listOf(
                    FishSpecies.BLACK_PORGY,
                    FishSpecies.ROCKFISH,
                    FishSpecies.FLOUNDER,
                    FishSpecies.MACKEREL,
                    FishSpecies.JACOPEVER,
                    FishSpecies.SEA_BASS
                ),
                photoCount = 1
            )
        )
    }

    @Test
    fun commentValidationChecksTrimmedBounds() {
        assertEquals(PostValidator.ValidationError.COMMENT_INVALID, PostValidator.validateComment("   "))
        assertEquals(
            PostValidator.ValidationError.COMMENT_INVALID,
            PostValidator.validateComment("가".repeat(301))
        )
        assertNull(PostValidator.validateComment("좋은 정보 감사합니다!"))
    }
}
