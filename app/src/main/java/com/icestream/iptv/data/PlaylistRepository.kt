package com.icestream.iptv.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

data class PlaylistSource(
    val id: String,
    val title: String,
    val url: String
)

object PlaylistSources {

    private const val BASE = "https://iptv-org.github.io/iptv"

    val global = PlaylistSource("global", "همه شبکه‌ها", "$BASE/index.m3u")
    val persian = PlaylistSource("fas", "فارسی", "$BASE/languages/fas.m3u")

    val categories = listOf(
        PlaylistSource("news", "خبری", "$BASE/categories/news.m3u"),
        PlaylistSource("sports", "ورزشی", "$BASE/categories/sports.m3u"),
        PlaylistSource("movies", "فیلم و سینما", "$BASE/categories/movies.m3u"),
        PlaylistSource("music", "موسیقی", "$BASE/categories/music.m3u"),
        PlaylistSource("kids", "کودک", "$BASE/categories/kids.m3u"),
        PlaylistSource("documentary", "مستند", "$BASE/categories/documentary.m3u"),
        PlaylistSource("entertainment", "سرگرمی", "$BASE/categories/entertainment.m3u"),
        PlaylistSource("religious", "مذهبی", "$BASE/categories/religious.m3u"),
        PlaylistSource("science", "علمی", "$BASE/categories/science.m3u"),
        PlaylistSource("cooking", "آشپزی", "$BASE/categories/cooking.m3u"),
        PlaylistSource("travel", "سفر", "$BASE/categories/travel.m3u"),
        PlaylistSource("relax", "آرامش", "$BASE/categories/relax.m3u")
    )

    val countries = listOf(
        PlaylistSource("ir", "ایران", "$BASE/countries/ir.m3u"),
        PlaylistSource("tr", "ترکیه", "$BASE/countries/tr.m3u"),
        PlaylistSource("ae", "امارات", "$BASE/countries/ae.m3u"),
        PlaylistSource("sa", "عربستان", "$BASE/countries/sa.m3u"),
        PlaylistSource("us", "آمریکا", "$BASE/countries/us.m3u"),
        PlaylistSource("gb", "انگلیس", "$BASE/countries/gb.m3u"),
        PlaylistSource("fr", "فرانسه", "$BASE/countries/fr.m3u"),
        PlaylistSource("de", "آلمان", "$BASE/countries/de.m3u"),
        PlaylistSource("it", "ایتالیا", "$BASE/countries/it.m3u"),
        PlaylistSource("es", "اسپانیا", "$BASE/countries/es.m3u"),
        PlaylistSource("ca", "کانادا", "$BASE/countries/ca.m3u"),
        PlaylistSource("ru", "روسیه", "$BASE/countries/ru.m3u"),
        PlaylistSource("in", "هند", "$BASE/countries/in.m3u"),
        PlaylistSource("jp", "ژاپن", "$BASE/countries/jp.m3u"),
        PlaylistSource("kr", "کره", "$BASE/countries/kr.m3u")
    )
}

object PlaylistRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun load(source: PlaylistSource): List<Channel> = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(source.url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body?.string() ?: throw IOException("پاسخ خالی از سرور")
            M3UParser.parse(body)
        }
    }
}
