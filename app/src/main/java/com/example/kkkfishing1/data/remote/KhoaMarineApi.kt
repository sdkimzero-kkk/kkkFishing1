package com.example.kkkfishing1.data.remote

import com.example.kkkfishing1.BuildConfig
import com.example.kkkfishing1.domain.TideEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LiveCctvItem(
    val stationName: String,
    val capturedAt: String,
    val imageUrl: String
)

data class LiveOceanObservation(
    val stationName: String,
    val observedAt: String,
    val windSpeedMs: Double?,
    val airTempC: Double?,
    val waterTempC: Double?,
    val pressureHpa: Double?,
    val tideHeightCm: Double?
)

data class FishingIndexItem(
    val placeName: String,
    val date: String,
    val noonLabel: String,
    val fishName: String,
    val tideLabel: String,
    val waveRange: String,
    val waterTempRange: String,
    val windRange: String,
    val totalIndex: String
)

object KhoaMarineApi {
    private const val TIDE_ENDPOINT =
        "https://apis.data.go.kr/1192136/tideFcstHghLw/GetTideFcstHghLwApiService"
    private const val CCTV_ENDPOINT =
        "https://apis.data.go.kr/1192136/seafogCctv/GetSeafogCctvApiService"
    private const val DT_RECENT_ENDPOINT =
        "https://apis.data.go.kr/1192136/dtRecent/GetDTRecentApiService"
    private const val FISHING_INDEX_ENDPOINT =
        "https://apis.data.go.kr/1192136/fcstFishingv2/GetFcstFishingApiServicev2"

    fun hasApiKey(): Boolean = BuildConfig.DATA_GO_KR_API_KEY.isNotBlank()

    suspend fun fetchTideForecast(obsCode: String, reqDateYyyyMmDd: String): Result<List<TideEvent>> =
        withContext(Dispatchers.IO) {
            val key = BuildConfig.DATA_GO_KR_API_KEY
            if (key.isBlank()) {
                return@withContext Result.failure(IllegalStateException("DATA_GO_KR_API_KEY missing"))
            }
            val url = "$TIDE_ENDPOINT?serviceKey=$key&obsCode=$obsCode&reqDate=$reqDateYyyyMmDd&type=json&numOfRows=10&pageNo=1"
            runCatching {
                val json = httpGet(url)
                val items = extractItemsArray(json)
                val events = mutableListOf<TideEvent>()
                for (i in 0 until items.length()) {
                    val obj = items.getJSONObject(i)
                    val predcDt = obj.optString("predcDt") // e.g. "2026-12-24 04:31"
                    val timePart = predcDt.substringAfter(' ', predcDt).take(5)
                    val heightCm = obj.optDouble("predcTdlvVl", 0.0).toInt()
                    val extrSe = obj.optString("extrSe")
                    events.add(
                        TideEvent(
                            isHighTide = extrSe == "1" || extrSe.equals("HIGH", ignoreCase = true),
                            timeText = timePart,
                            heightCm = heightCm
                        )
                    )
                }
                events.sortedBy { it.timeText }
            }
        }

    suspend fun fetchLatestSeafogCctv(): Result<List<LiveCctvItem>> =
        withContext(Dispatchers.IO) {
            val key = BuildConfig.DATA_GO_KR_API_KEY
            if (key.isBlank()) {
                return@withContext Result.failure(IllegalStateException("DATA_GO_KR_API_KEY missing"))
            }
            val url = "$CCTV_ENDPOINT?serviceKey=$key&type=json&numOfRows=60&pageNo=1"
            runCatching {
                val json = httpGet(url)
                val items = extractItemsArray(json)
                val latestByStation = LinkedHashMap<String, LiveCctvItem>()
                for (i in 0 until items.length()) {
                    val obj = items.getJSONObject(i)
                    val name = obj.optString("sfogObsvtrNm").trim()
                    val dt = obj.optString("imgDt").trim()
                    val uri = obj.optString("uri").trim()
                    if (name.isEmpty() || !uri.startsWith("https://")) continue
                    val prev = latestByStation[name]
                    if (prev == null || dt >= prev.capturedAt) {
                        latestByStation[name] = LiveCctvItem(
                            stationName = name,
                            capturedAt = dt,
                            imageUrl = uri
                        )
                    }
                }
                latestByStation.values.toList()
            }
        }

    suspend fun fetchRecentObservation(obsCode: String): Result<LiveOceanObservation?> =
        withContext(Dispatchers.IO) {
            val key = BuildConfig.DATA_GO_KR_API_KEY
            if (key.isBlank()) {
                return@withContext Result.failure(IllegalStateException("DATA_GO_KR_API_KEY missing"))
            }
            val url = "$DT_RECENT_ENDPOINT?serviceKey=$key&obsCode=$obsCode&type=json&numOfRows=1&pageNo=1"
            runCatching {
                val json = httpGet(url)
                val items = extractItemsArray(json)
                if (items.length() == 0) return@runCatching null
                val obj = items.getJSONObject(0)
                fun optNum(field: String): Double? {
                    if (!obj.has(field) || obj.isNull(field)) return null
                    val v = obj.optDouble(field)
                    return if (v.isNaN()) null else v
                }
                LiveOceanObservation(
                    stationName = obj.optString("obsvtrNm"),
                    observedAt = obj.optString("obsrvnDt"),
                    windSpeedMs = optNum("wspd"),
                    airTempC = optNum("artmp"),
                    waterTempC = optNum("wtem"),
                    pressureHpa = optNum("atmpr"),
                    tideHeightCm = optNum("bscTdlvHgt")
                )
            }
        }

    suspend fun fetchFishingIndex(gubun: String = "갯바위", maxRows: Int = 20): Result<List<FishingIndexItem>> =
        withContext(Dispatchers.IO) {
            val key = BuildConfig.DATA_GO_KR_API_KEY
            if (key.isBlank()) {
                return@withContext Result.failure(IllegalStateException("DATA_GO_KR_API_KEY missing"))
            }
            val encodedGubun = URLEncoder.encode(gubun, "UTF-8")
            val url = "$FISHING_INDEX_ENDPOINT?serviceKey=$key&type=json&gubun=$encodedGubun&numOfRows=$maxRows&pageNo=1"
            runCatching {
                val json = httpGet(url)
                val items = extractItemsArray(json)
                val out = mutableListOf<FishingIndexItem>()
                for (i in 0 until items.length()) {
                    val obj = items.getJSONObject(i)
                    val place = obj.optString("seafsPstnNm").trim()
                    if (place.isEmpty()) continue
                    val minWave = obj.optDouble("minWvhgt")
                    val maxWave = obj.optDouble("maxWvhgt")
                    val minTemp = obj.optDouble("minWtem")
                    val maxTemp = obj.optDouble("maxWtem")
                    val minWind = obj.optDouble("minWspd")
                    val maxWind = obj.optDouble("maxWspd")
                    fun fmtRange(a: Double, b: Double, unit: String): String {
                        if (a.isNaN() || b.isNaN()) return "-"
                        return if (a == b) "${a}${unit}" else "${a}~${b}${unit}"
                    }
                    out.add(
                        FishingIndexItem(
                            placeName = place,
                            date = obj.optString("predcYmd"),
                            noonLabel = obj.optString("predcNoonSeCd"),
                            fishName = obj.optString("seafsTgfshNm"),
                            tideLabel = obj.optString("tdlvHrCn"),
                            waveRange = fmtRange(minWave, maxWave, "m"),
                            waterTempRange = fmtRange(minTemp, maxTemp, "°C"),
                            windRange = fmtRange(minWind, maxWind, "m/s"),
                            totalIndex = obj.optString("totalIndex")
                        )
                    )
                }
                out
            }
        }

    private fun extractItemsArray(rawJson: String): JSONArray {
        val root = JSONObject(rawJson)
        val header = root.optJSONObject("header")
        val code = header?.optString("resultCode").orEmpty()
        if (code.isNotEmpty() && code != "00") {
            throw IllegalStateException("KHOA error $code: ${header?.optString("resultMsg")}")
        }
        val body = root.optJSONObject("body") ?: return JSONArray()
        val itemsObj = body.optJSONObject("items") ?: return JSONArray()
        val rawItem = itemsObj.opt("item") ?: return JSONArray()
        return when (rawItem) {
            is JSONArray -> rawItem
            is JSONObject -> JSONArray().put(rawItem)
            else -> JSONArray()
        }
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        } finally {
            conn.disconnect()
        }
    }
}
