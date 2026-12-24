package com.example.kkkfishing1.data.local

import com.example.kkkfishing1.data.model.CookingPolicy
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.FishingSpot
import com.example.kkkfishing1.data.model.RestroomGrade
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.SpotType

object SpotCatalog {
    val spots: List<FishingSpot> = listOf(
        FishingSpot(
            id = "bw_sokcho_daepo",
            name = "대포항 방파제",
            spotType = SpotType.BREAKWATER,
            seaRegion = SeaRegion.EAST,
            address = "강원 속초시 대포항희망길",
            latitude = 38.1726,
            longitude = 128.6097,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.B,
            fishSpecies = listOf(FishSpecies.ROCKFISH, FishSpecies.FLOUNDER, FishSpecies.MACKEREL),
            note = "주차 편리, 야간 방파제 안전 장비 필수"
        ),
        FishingSpot(
            id = "bw_pohang_guryongpo",
            name = "구룡포 방파제",
            spotType = SpotType.BREAKWATER,
            seaRegion = SeaRegion.EAST,
            address = "경북 포항시 남구 구룡포읍",
            latitude = 35.9873,
            longitude = 129.5553,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.A,
            fishSpecies = listOf(FishSpecies.BLACK_PORGY, FishSpecies.MACKEREL, FishSpecies.ROCKFISH),
            note = "인근 공영 화장실 청결, 편의시설 우수"
        ),
        FishingSpot(
            id = "bw_incheon_yeonpyeong",
            name = "영종도 삼목선착장 방파제",
            spotType = SpotType.BREAKWATER,
            seaRegion = SeaRegion.WEST,
            address = "인천 중구 운북동",
            latitude = 37.5015,
            longitude = 126.4730,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.C,
            fishSpecies = listOf(FishSpecies.JACOPEVER, FishSpecies.FLOUNDER, FishSpecies.WEBFOOT_OCTOPUS),
            note = "간조·만조 유속 확인 후 낚시 권장"
        ),
        FishingSpot(
            id = "np_taean_hakampo",
            name = "태안해안 국립공원 학암포",
            spotType = SpotType.NATIONAL_PARK,
            seaRegion = SeaRegion.WEST,
            address = "충남 태안군 원북면 학암포길",
            latitude = 36.8981,
            longitude = 126.2046,
            isNationalPark = true,
            cookingPolicy = CookingPolicy.DESIGNATED_ONLY,
            restroomGrade = RestroomGrade.A,
            fishSpecies = listOf(FishSpecies.JACOPEVER, FishSpecies.SEA_BASS, FishSpecies.WEBFOOT_OCTOPUS),
            note = "국립공원 지정 야영장 외 취사·야영 금지"
        ),
        FishingSpot(
            id = "np_dadohae_wandosindo",
            name = "다도해해상 국립공원 완도 신지도",
            spotType = SpotType.NATIONAL_PARK,
            seaRegion = SeaRegion.SOUTH,
            address = "전남 완도군 신지면 명사십리길",
            latitude = 34.3248,
            longitude = 126.8261,
            isNationalPark = true,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.B,
            fishSpecies = listOf(FishSpecies.BLACK_PORGY, FishSpecies.CUTTLEFISH, FishSpecies.SEA_BASS),
            note = "출입 통제 갯바위 구간 확인 필수"
        ),
        FishingSpot(
            id = "bw_busan_gijang",
            name = "기장 대변항 방파제",
            spotType = SpotType.BREAKWATER,
            seaRegion = SeaRegion.SOUTH,
            address = "부산 기장군 기장읍 대변로",
            latitude = 35.2289,
            longitude = 129.2285,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.B,
            fishSpecies = listOf(FishSpecies.BLACK_PORGY, FishSpecies.MACKEREL, FishSpecies.CUTTLEFISH),
            note = "주말 혼잡, 쓰레기 되가져가기 실천"
        ),
        FishingSpot(
            id = "fp_yeosu_dolsan",
            name = "여수 돌산도 갯바위 포인트",
            spotType = SpotType.FISHING_POINT,
            seaRegion = SeaRegion.SOUTH,
            address = "전남 여수시 돌산읍",
            latitude = 34.6774,
            longitude = 127.7689,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.NONE,
            fishSpecies = listOf(FishSpecies.BLACK_PORGY, FishSpecies.SEA_BASS, FishSpecies.CUTTLEFISH),
            note = "화장실 없음, 구명조끼·스파이크화 착용 필수"
        ),
        FishingSpot(
            id = "bw_jeju_seogwipo",
            name = "서귀포항 동방파제",
            spotType = SpotType.BREAKWATER,
            seaRegion = SeaRegion.JEJU,
            address = "제주 서귀포시 칠십리로",
            latitude = 33.2377,
            longitude = 126.5658,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.B,
            fishSpecies = listOf(FishSpecies.CUTTLEFISH, FishSpecies.BLACK_PORGY, FishSpecies.MACKEREL),
            note = "기상악화 시 출입 통제될 수 있음"
        ),
        FishingSpot(
            id = "fp_uljin_jukbyeon",
            name = "울진 죽변항 포인트",
            spotType = SpotType.FISHING_POINT,
            seaRegion = SeaRegion.EAST,
            address = "경북 울진군 죽변면",
            latitude = 37.0582,
            longitude = 129.4234,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.C,
            fishSpecies = listOf(FishSpecies.ROCKFISH, FishSpecies.FLOUNDER, FishSpecies.BLACK_PORGY),
            note = "바람 방향에 따라 내항/외항 선택 권장"
        ),
        FishingSpot(
            id = "bp_taean_anmyeondo",
            name = "태안 안면도 영목항 (선상 출조)",
            spotType = SpotType.BOAT_PORT,
            seaRegion = SeaRegion.WEST,
            address = "충남 태안군 고남면",
            latitude = 36.3941,
            longitude = 126.4307,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.B,
            fishSpecies = listOf(FishSpecies.WEBFOOT_OCTOPUS, FishSpecies.CUTTLEFISH, FishSpecies.JACOPEVER),
            note = "평생 무료 선사 홍보 참여 가능 출조항"
        ),
        FishingSpot(
            id = "bp_tongyeong_sanyang",
            name = "통영 삼덕항 (선상 출조)",
            spotType = SpotType.BOAT_PORT,
            seaRegion = SeaRegion.SOUTH,
            address = "경남 통영시 산양읍",
            latitude = 34.7972,
            longitude = 128.3749,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.A,
            fishSpecies = listOf(FishSpecies.BLACK_PORGY, FishSpecies.CUTTLEFISH, FishSpecies.SEA_BASS),
            note = "선상 예약·조황 홍보는 낚시인에서 평생 무료"
        ),
        FishingSpot(
            id = "fp_gunsan_bieung",
            name = "군산 비응항 방파제",
            spotType = SpotType.FISHING_POINT,
            seaRegion = SeaRegion.WEST,
            address = "전북 군산시 비응도동",
            latitude = 35.9369,
            longitude = 126.5295,
            cookingPolicy = CookingPolicy.PROHIBITED,
            restroomGrade = RestroomGrade.D,
            fishSpecies = listOf(FishSpecies.WEBFOOT_OCTOPUS, FishSpecies.JACOPEVER, FishSpecies.FLOUNDER),
            note = "화장실 청결도 개선 필요, 테트라포드 접근 금지"
        )
    )

    fun findById(id: String?): FishingSpot? = spots.firstOrNull { it.id == id }
}
