package com.example.kkkfishing1.data.remote

import com.example.kkkfishing1.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan

data class LiveKmaWeather(
    val baseTimeLabel: String,
    val skyLabel: String,
    val tempC: String?,
    val humidityPct: String?,
    val windSpeedMs: String?,
    val rainMm: String?
)

object KmaWeatherApi {
    private const val BASE_URL = "https://apis.data.go.kr/1360000/VilageFcstInfoService_2.0"

    fun hasApiKey(): Boolean = BuildConfig.DATA_GO_KR_API_KEY.isNotBlank()

    suspend fun fetchCurrentWeather(latitude: Double, longitude: Double): Result<LiveKmaWeather?> =
        withContext(Dispatchers.IO) {
            val key = BuildConfig.DATA_GO_KR_API_KEY
            if (key.isBlank()) {
                return@withContext Result.failure(IllegalStateException("DATA_GO_KR_API_KEY missing"))
            }
            val (nx, ny) = latLngToGrid(latitude, longitude)
            // KMA ultra-short-term observation is released ~40 minutes past the hour.
            val ncstTime = LocalDateTime.now().minusMinutes(45)
            val baseDate = ncstTime.format(DateTimeFormatter.ofPattern("yyyyMMdd", Locale.US))
            val baseTimeNcst = ncstTime.format(DateTimeFormatter.ofPattern("HH00", Locale.US))

            val fcstTime = LocalDateTime.now().minusMinutes(50)
            val fcstDate = fcstTime.format(DateTimeFormatter.ofPattern("yyyyMMdd", Locale.US))
            val baseTimeFcst = fcstTime.format(DateTimeFormatter.ofPattern("HH30", Locale.US))

            runCatching {
                val ncstUrl = "$BASE_URL/getUltraSrtNcst?serviceKey=$key&numOfRows=20&pageNo=1&dataType=JSON&base_date=$baseDate&base_time=$baseTimeNcst&nx=$nx&ny=$ny"
                val ncstMap = parseCategoryValues(httpGet(ncstUrl), "obsrValue")

                val skyValue = runCatching {
                    val fcstUrl = "$BASE_URL/getUltraSrtFcst?serviceKey=$key&numOfRows=60&pageNo=1&dataType=JSON&base_date=$fcstDate&base_time=$baseTimeFcst&nx=$nx&ny=$ny"
                    parseCategoryValues(httpGet(fcstUrl), "fcstValue")["SKY"]
                }.getOrNull()

                val pty = ncstMap["PTY"] ?: "0"
                val skyLabel = formatSkyLabel(pty, skyValue)
                val hh = baseTimeNcst.take(2)
                val mm = baseTimeNcst.drop(2)

                LiveKmaWeather(
                    baseTimeLabel = "$hh:$mm",
                    skyLabel = skyLabel,
                    tempC = ncstMap["T1H"],
                    humidityPct = ncstMap["REH"],
                    windSpeedMs = ncstMap["WSD"],
                    rainMm = ncstMap["RN1"]
                )
            }
        }

    private fun formatSkyLabel(pty: String, sky: String?): String {
        return when (pty) {
            "1", "5" -> "비"
            "2", "6" -> "비/눈"
            "3", "7" -> "눈"
            else -> when (sky) {
                "1" -> "맑음"
                "3" -> "구름많음"
                "4" -> "흐림"
                else -> "맑음"
            }
        }
    }

    private fun parseCategoryValues(rawJson: String, valueKey: String): Map<String, String> {
        val root = JSONObject(rawJson)
        val response = root.optJSONObject("response") ?: return emptyMap()
        val header = response.optJSONObject("header")
        val code = header?.optString("resultCode").orEmpty()
        if (code.isNotEmpty() && code != "00") {
            throw IllegalStateException("KMA error $code: ${header?.optString("resultMsg")}")
        }
        val items = response
            .optJSONObject("body")
            ?.optJSONObject("items")
            ?.optJSONArray("item") ?: JSONArray()

        val map = LinkedHashMap<String, String>()
        for (i in 0 until items.length()) {
            val obj = items.getJSONObject(i)
            val cat = obj.optString("category")
            val valStr = obj.optString(valueKey)
            if (cat.isNotEmpty() && valStr.isNotEmpty() && cat !in map) {
                map[cat] = valStr
            }
        }
        return map
    }

    // Official KMA Lambert Conformal Conic grid projection
    fun latLngToGrid(lat: Double, lng: Double): Pair<Int, Int> {
        val re = 6371.00877
        val grid = 5.0
        val slat1 = 30.0
        val slat2 = 60.0
        val olon = 126.0
        val olat = 38.0
        val xo = 43.0
        val yo = 136.0
        val degRad = Math.PI / 180.0

        val reScaled = re / grid
        val s1 = slat1 * degRad
        val s2 = slat2 * degRad
        val olonR = olon * degRad
        val olatR = olat * degRad

        var sn = tan(Math.PI * 0.25 + s2 * 0.5) / tan(Math.PI * 0.25 + s1 * 0.5)
        sn = ln(cos(s1) / cos(s2)) / ln(sn)
        var sf = tan(Math.PI * 0.25 + s1 * 0.5)
        sf = sf.pow(sn) * cos(s1) / sn
        var ro = tan(Math.PI * 0.25 + olatR * 0.5)
        ro = reScaled * sf / ro.pow(sn)

        var ra = tan(Math.PI * 0.25 + lat * degRad * 0.5)
        ra = reScaled * sf / ra.pow(sn)
        var theta = lng * degRad - olonR
        if (theta > Math.PI) theta -= 2.0 * Math.PI
        if (theta < -Math.PI) theta += 2.0 * Math.PI
        theta *= sn

        val x = floor(ra * sin(theta) + xo + 0.5).toInt()
        val y = floor(ro - ra * cos(theta) + yo + 0.5).toInt()
        return x to y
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
