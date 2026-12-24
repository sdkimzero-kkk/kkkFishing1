package com.example.kkkfishing1.data.local

import com.example.kkkfishing1.data.model.SeaRegion

data class MarineStation(
    val id: String,
    val obsCode: String,
    val name: String,
    val seaRegion: SeaRegion,
    val latitude: Double,
    val longitude: Double,
    val highTideOffsetMinutes: Int,
    val avgTidalRangeCm: Int
)

data class SeaCctvStation(
    val id: String,
    val name: String,
    val area: String,
    val seaRegion: SeaRegion,
    val latitude: Double,
    val longitude: Double,
    val webUrl: String
)

object MarineCatalog {
    val tideStations: List<MarineStation> = listOf(
        MarineStation("st_sokcho", "DT_0012", "속초", SeaRegion.EAST, 38.2070, 128.5942, highTideOffsetMinutes = -20, avgTidalRangeCm = 35),
        MarineStation("st_pohang", "DT_0091", "포항", SeaRegion.EAST, 36.0510, 129.3765, highTideOffsetMinutes = 0, avgTidalRangeCm = 40),
        MarineStation("st_incheon", "DT_0001", "인천", SeaRegion.WEST, 37.4519, 126.5922, highTideOffsetMinutes = 95, avgTidalRangeCm = 790),
        MarineStation("st_taean", "DT_0067", "태안(안흥)", SeaRegion.WEST, 36.6746, 126.1296, highTideOffsetMinutes = 60, avgTidalRangeCm = 620),
        MarineStation("st_gunsan", "DT_0018", "군산", SeaRegion.WEST, 35.9756, 126.5631, highTideOffsetMinutes = 40, avgTidalRangeCm = 590),
        MarineStation("st_yeosu", "DT_0016", "여수", SeaRegion.SOUTH, 34.7471, 127.7654, highTideOffsetMinutes = 15, avgTidalRangeCm = 310),
        MarineStation("st_tongyeong", "DT_0014", "통영", SeaRegion.SOUTH, 34.8276, 128.4347, highTideOffsetMinutes = 10, avgTidalRangeCm = 270),
        MarineStation("st_busan", "DT_0005", "부산", SeaRegion.SOUTH, 35.0964, 129.0353, highTideOffsetMinutes = -10, avgTidalRangeCm = 135),
        MarineStation("st_jeju", "DT_0004", "제주", SeaRegion.JEJU, 33.5275, 126.5431, highTideOffsetMinutes = 30, avgTidalRangeCm = 230)
    )

    val liveCamLinks: List<SeaCctvStation> = listOf(
        SeaCctvStation(
            id = "yt_sokcho",
            name = "속초해수욕장 실시간 라이브",
            area = "강원 속초시 · 동해",
            seaRegion = SeaRegion.EAST,
            latitude = 38.1904,
            longitude = 128.6030,
            webUrl = "https://www.youtube.com/results?search_query=%EC%86%8D%EC%B4%88%ED%95%B4%EC%88%98%EC%9A%95%EC%9E%A5+%EC%8B%A4%EC%8B%9C%EA%B0%84+%EB%9D%BC%EC%9D%B4%EB%B8%8C&sp=EgJAAQ%3D%3D"
        ),
        SeaCctvStation(
            id = "yt_gyeongpo",
            name = "강릉 경포·강문해변 라이브",
            area = "강원 강릉시 · 동해",
            seaRegion = SeaRegion.EAST,
            latitude = 37.8057,
            longitude = 128.9074,
            webUrl = "https://www.youtube.com/results?search_query=%EA%B2%BD%ED%8F%AC%ED%95%B4%EB%B3%80+%EC%8B%A4%EC%8B%9C%EA%B0%84+%EB%9D%BC%EC%9D%B4%EB%B8%8C&sp=EgJAAQ%3D%3D"
        ),
        SeaCctvStation(
            id = "yt_taean",
            name = "태안 만리포·꽃지 라이브",
            area = "충남 태안군 · 서해",
            seaRegion = SeaRegion.WEST,
            latitude = 36.7848,
            longitude = 126.1436,
            webUrl = "https://www.youtube.com/results?search_query=%EB%A7%8C%EB%A6%AC%ED%8F%AC+%ED%95%B4%EC%88%98%EC%9A%95%EC%9E%A5+%EC%8B%A4%EC%8B%9C%EA%B0%84&sp=EgJAAQ%3D%3D"
        ),
        SeaCctvStation(
            id = "yt_incheon",
            name = "인천·영종도 바다 라이브",
            area = "인천 중구 · 서해",
            seaRegion = SeaRegion.WEST,
            latitude = 37.4563,
            longitude = 126.3738,
            webUrl = "https://www.youtube.com/results?search_query=%EC%9D%B8%EC%B2%9C+%EB%B0%94%EB%8B%A4+%EC%8B%A4%EC%8B%9C%EA%B0%84+CCTV&sp=EgJAAQ%3D%3D"
        ),
        SeaCctvStation(
            id = "yt_yeosu",
            name = "여수 바다·항만 라이브",
            area = "전남 여수시 · 남해",
            seaRegion = SeaRegion.SOUTH,
            latitude = 34.7471,
            longitude = 127.7654,
            webUrl = "https://www.youtube.com/results?search_query=%EC%97%AC%EC%88%98+%EB%B0%94%EB%8B%A4+%EC%8B%A4%EC%8B%9C%EA%B0%84+%EB%9D%BC%EC%9D%B4%EB%B8%8C&sp=EgJAAQ%3D%3D"
        ),
        SeaCctvStation(
            id = "yt_haeundae",
            name = "부산 해운대·광안리 라이브",
            area = "부산 해운대구 · 남해",
            seaRegion = SeaRegion.SOUTH,
            latitude = 35.1587,
            longitude = 129.1604,
            webUrl = "https://www.youtube.com/results?search_query=%ED%95%B4%EC%9A%B4%EB%8C%80+%EC%8B%A4%EC%8B%9C%EA%B0%84+%EB%9D%BC%EC%9D%B4%EB%B8%8C%EC%BA%A0&sp=EgJAAQ%3D%3D"
        ),
        SeaCctvStation(
            id = "yt_jeju",
            name = "제주 함덕·협재·중문 라이브",
            area = "제주 · 제주해역",
            seaRegion = SeaRegion.JEJU,
            latitude = 33.5430,
            longitude = 126.6692,
            webUrl = "https://www.youtube.com/results?search_query=%EC%A0%9C%EC%A3%BC+%EB%B0%94%EB%8B%A4+%EC%8B%A4%EC%8B%9C%EA%B0%84+%EB%9D%BC%EC%9D%B4%EB%B8%8C&sp=EgJAAQ%3D%3D"
        )
    )
}
