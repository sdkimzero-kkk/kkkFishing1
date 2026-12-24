package com.example.kkkfishing1.data.repository

import com.example.kkkfishing1.data.model.PaidCatchReport
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.data.model.YoutubePromo
import com.example.kkkfishing1.domain.ParsedYoutubeLink

interface PromoRepository {
    suspend fun fetchPaidCatches(): Result<List<PaidCatchReport>>
    suspend fun createPaidCatch(
        author: UserProfile,
        parkName: String,
        seaRegion: SeaRegion,
        fishSpecies: List<FishSpecies>,
        summary: String,
        contactInfo: String
    ): Result<PaidCatchReport>
    suspend fun deletePaidCatch(reportId: String): Result<Unit>

    suspend fun fetchYoutubePromos(): Result<List<YoutubePromo>>
    suspend fun createYoutubePromo(
        author: UserProfile,
        parsedLink: ParsedYoutubeLink
    ): Result<YoutubePromo>
    suspend fun deleteYoutubePromo(promoId: String): Result<Unit>
}
