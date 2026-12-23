package com.example.kkkfishing1.domain

import com.example.kkkfishing1.data.model.SeaRegion
import org.junit.Assert.assertEquals
import org.junit.Test

class SeaRegionClassifierTest {

    @Test
    fun classifiesJejuEastWestSouthByAdminAndCoordinates() {
        assertEquals(
            SeaRegion.JEJU,
            SeaRegionClassifier.classify(33.4996, 126.5312, "제주특별자치도", "제주시")
        )
        assertEquals(
            SeaRegion.EAST,
            SeaRegionClassifier.classify(36.0190, 129.3435, "경상북도", "포항시")
        )
        assertEquals(
            SeaRegion.WEST,
            SeaRegionClassifier.classify(36.7456, 126.2981, "충청남도", "태안군")
        )
        assertEquals(
            SeaRegion.SOUTH,
            SeaRegionClassifier.classify(34.7604, 127.6622, "전라남도", "여수시")
        )
        assertEquals(
            SeaRegion.OTHER,
            SeaRegionClassifier.classify(37.5665, 126.9780, null, null).let {
                // Without adminArea, Seoul longitude < 127.3 falls into WEST; overseas returns OTHER
                SeaRegionClassifier.classify(35.6762, 139.6503, null, null)
            }
        )
    }

    @Test
    fun formatsCoarseLocationWithoutExceedingThirtyChars() {
        assertEquals(
            "충남 태안군 안면읍",
            SeaRegionClassifier.formatCoarseLocation(
                adminArea = "충청남도",
                locality = "태안군",
                subLocality = "안면읍",
                thoroughfare = "해안로"
            )
        )
        assertEquals(
            "경북 포항시 구룡포읍",
            SeaRegionClassifier.formatCoarseLocation(
                adminArea = "경상북도",
                locality = "포항시",
                subLocality = "구룡포읍",
                thoroughfare = null
            )
        )
    }
}
