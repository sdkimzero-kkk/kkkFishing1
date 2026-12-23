package com.example.kkkfishing1.domain

import com.example.kkkfishing1.data.model.SeaRegion

object SeaRegionClassifier {

    private val adminShortNames = mapOf(
        "서울특별시" to "서울",
        "부산광역시" to "부산",
        "대구광역시" to "대구",
        "인천광역시" to "인천",
        "광주광역시" to "광주",
        "대전광역시" to "대전",
        "울산광역시" to "울산",
        "세종특별자치시" to "세종",
        "경기도" to "경기",
        "강원특별자치도" to "강원",
        "강원도" to "강원",
        "충청북도" to "충북",
        "충청남도" to "충남",
        "전북특별자치도" to "전북",
        "전라북도" to "전북",
        "전라남도" to "전남",
        "경상북도" to "경북",
        "경상남도" to "경남",
        "제주특별자치도" to "제주"
    )

    fun classify(
        latitude: Double,
        longitude: Double,
        adminArea: String? = null,
        locality: String? = null
    ): SeaRegion {
        val text = listOfNotNull(adminArea, locality).joinToString(" ")

        if (text.contains("제주") || (latitude in 33.0..34.0 && longitude in 126.0..127.15)) {
            return SeaRegion.JEJU
        }
        if (listOf("강원", "울산", "경북", "경상북", "포항", "영덕", "울진", "강릉", "속초", "동해", "삼척", "고성", "경주").any { text.contains(it) }) {
            return SeaRegion.EAST
        }
        if (listOf("부산", "경남", "경상남", "통영", "거제", "여수", "남해", "완도", "고흥", "진도", "창원", "사천", "광양", "하동").any { text.contains(it) }) {
            return SeaRegion.SOUTH
        }
        if (listOf("인천", "경기", "충남", "충청남", "전북", "전라북", "태안", "보령", "서산", "당진", "군산", "부안", "목포", "신안", "무안", "영광", "화성", "안산").any { text.contains(it) }) {
            return SeaRegion.WEST
        }

        // Fallback coordinate heuristic around Korean peninsula
        if (latitude in 34.0..38.7 && longitude in 124.5..131.0) {
            return when {
                longitude >= 128.6 && latitude >= 35.4 -> SeaRegion.EAST
                latitude < 35.35 && longitude >= 126.35 -> SeaRegion.SOUTH
                longitude < 127.3 -> SeaRegion.WEST
                else -> SeaRegion.OTHER
            }
        }
        return SeaRegion.OTHER
    }

    fun formatCoarseLocation(
        adminArea: String?,
        locality: String?,
        subLocality: String?,
        thoroughfare: String?
    ): String {
        val normalizedAdmin = adminArea?.trim()?.let { adminShortNames[it] ?: it }.orEmpty()
        val parts = listOf(
            normalizedAdmin,
            locality?.trim().orEmpty(),
            subLocality?.trim().orEmpty(),
            if (subLocality.isNullOrBlank()) thoroughfare?.trim().orEmpty() else ""
        )
            .filter { it.isNotBlank() }
            .distinct()

        val combined = parts.joinToString(" ").trim()
        return combined.take(PostValidator.MAX_LOCATION).trim()
    }
}
