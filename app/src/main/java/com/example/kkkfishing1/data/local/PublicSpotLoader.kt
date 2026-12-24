package com.example.kkkfishing1.data.local

import android.content.Context
import com.example.kkkfishing1.data.model.CookingPolicy
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.FishingSpot
import com.example.kkkfishing1.data.model.NearbyRestroom
import com.example.kkkfishing1.data.model.RestroomGrade
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.SpotType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object PublicSpotLoader {
    private const val ASSET_FILE = "fishing_spots_public.json"

    @Volatile
    private var cachedSpots: List<FishingSpot>? = null

    @Volatile
    private var cachedRestrooms: List<NearbyRestroom>? = null

    suspend fun loadAllSpots(context: Context): List<FishingSpot> = withContext(Dispatchers.IO) {
        cachedSpots?.let { return@withContext it }
        val loaded = runCatching { parseAssets(context) }.getOrNull()
        val merged = if (loaded != null) {
            cachedRestrooms = loaded.second
            SpotCatalog.spots + loaded.first
        } else {
            SpotCatalog.spots
        }
        cachedSpots = merged
        merged
    }

    fun getCachedRestrooms(): List<NearbyRestroom> = cachedRestrooms.orEmpty()

    fun findSpotById(id: String?): FishingSpot? {
        if (id == null) return null
        return cachedSpots?.firstOrNull { it.id == id } ?: SpotCatalog.findById(id)
    }

    private fun parseAssets(context: Context): Pair<List<FishingSpot>, List<NearbyRestroom>> {
        val raw = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)

        val restroomsArray = root.optJSONArray("restrooms")
        val restroomById = HashMap<String, NearbyRestroom>()
        val allRestrooms = ArrayList<NearbyRestroom>()
        if (restroomsArray != null) {
            for (i in 0 until restroomsArray.length()) {
                val obj = restroomsArray.getJSONObject(i)
                val rr = NearbyRestroom(
                    id = obj.optString("id"),
                    name = obj.optString("name"),
                    address = obj.optString("addr"),
                    latitude = obj.optDouble("lat"),
                    longitude = obj.optDouble("lng"),
                    distanceMeters = 0,
                    openTime = obj.optString("openTime"),
                    hasCctv = obj.optBoolean("cctv", false),
                    hasBell = obj.optBoolean("bell", false),
                    hasDiaper = obj.optBoolean("diaper", false)
                )
                restroomById[rr.id] = rr
                allRestrooms.add(rr)
            }
        }

        val spotsArray = root.optJSONArray("spots")
        val spots = ArrayList<FishingSpot>()
        if (spotsArray != null) {
            for (i in 0 until spotsArray.length()) {
                val obj = spotsArray.getJSONObject(i)
                val publicType = obj.optString("type")
                val rrLinks = obj.optJSONArray("restrooms")
                val nearby = ArrayList<NearbyRestroom>()
                if (rrLinks != null) {
                    for (j in 0 until rrLinks.length()) {
                        val link = rrLinks.getJSONObject(j)
                        val base = restroomById[link.optString("id")] ?: continue
                        nearby.add(base.copy(distanceMeters = link.optInt("distM", 0)))
                    }
                }
                val rawFish = obj.optString("fish")
                val region = SeaRegion.fromFirestore(obj.optString("region")) ?: SeaRegion.OTHER
                val noteParts = listOf(
                    obj.optString("facility").takeIf { it.isNotBlank() }?.let { "편의시설: $it" },
                    obj.optString("safety").takeIf { it.isNotBlank() }?.let { "안전시설: $it" }
                ).filterNotNull()

                spots.add(
                    FishingSpot(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        spotType = SpotType.FISHING_POINT,
                        seaRegion = region,
                        address = obj.optString("addr"),
                        latitude = obj.optDouble("lat"),
                        longitude = obj.optDouble("lng"),
                        isNationalPark = false,
                        cookingPolicy = CookingPolicy.PROHIBITED,
                        restroomGrade = estimateRestroomGrade(nearby),
                        fishSpecies = mapFishSpecies(rawFish),
                        note = noteParts.joinToString("\n"),
                        phone = obj.optString("phone"),
                        fee = obj.optString("fee"),
                        publicType = publicType,
                        rawFishText = rawFish,
                        nearbyRestrooms = nearby
                    )
                )
            }
        }

        return spots to allRestrooms
    }

    private fun estimateRestroomGrade(nearby: List<NearbyRestroom>): RestroomGrade {
        if (nearby.isEmpty()) return RestroomGrade.NONE
        val best = nearby.first()
        val score = (if (best.hasCctv) 1 else 0) +
            (if (best.hasBell) 1 else 0) +
            (if (best.hasDiaper) 1 else 0)
        return when {
            score >= 3 -> RestroomGrade.A
            score == 2 -> RestroomGrade.B
            score == 1 -> RestroomGrade.C
            else -> RestroomGrade.C
        }
    }

    private fun mapFishSpecies(raw: String): List<FishSpecies> {
        if (raw.isBlank()) return emptyList()
        val list = ArrayList<FishSpecies>()
        if (raw.contains("감성돔")) list.add(FishSpecies.BLACK_PORGY)
        if (raw.contains("볼락")) list.add(FishSpecies.ROCKFISH)
        if (raw.contains("광어") || raw.contains("도다리")) list.add(FishSpecies.FLOUNDER)
        if (raw.contains("고등어")) list.add(FishSpecies.MACKEREL)
        if (raw.contains("우럭")) list.add(FishSpecies.JACOPEVER)
        if (raw.contains("농어")) list.add(FishSpecies.SEA_BASS)
        if (raw.contains("쭈꾸미") || raw.contains("주꾸미")) list.add(FishSpecies.WEBFOOT_OCTOPUS)
        if (raw.contains("갑오징어")) list.add(FishSpecies.CUTTLEFISH)
        return list.distinct().take(5)
    }
}
