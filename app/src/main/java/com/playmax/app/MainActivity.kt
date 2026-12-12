@file:OptIn(UnstableApi::class, ExperimentalMaterial3Api::class)

package com.playmax.app

import android.content.Context
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.Uri
import android.content.Intent
import android.os.Build
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import android.media.AudioManager
import android.util.Log
import java.net.URL
import java.net.HttpURLConnection
import java.net.UnknownHostException
import java.net.SocketTimeoutException
import java.io.IOException
import org.json.JSONObject
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.SubtitleView
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.imageLoader
import coil.request.ImageRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

// ---------------------------------------------------------------- theme

private val Red = Color(0xFFE50914)
private val Bg = Color(0xFF0A0A0A)
private val Card = Color(0xFF1C1C1C)
private val Grey = Color(0xFF9A9A9A)

// ---------------------------------------------------------------- data
// To use real artwork, put an image link in `poster` (movies) or `photo` (people).
// Empty means a colour block (posters) or initials (people).

data class Person(val name: String, val role: String, val photo: String = "")

data class Episode(val id: String, val number: Int, val title: String, val url: String, val season: Int = 1, val poster: String = "", val downloadQualityUrls: Map<String, String> = emptyMap())

data class Movie(
    val id: Int,
    val title: String,
    val genre: String,
    val year: String,
    val rating: String,
    val match: Int,
    val length: String,
    val desc: String,
    val color: Color,
    val url: String,
    val trailerUrl: String = "",
    val series: Boolean,
    val langs: List<String>,
    val director: Person,
    val cast: List<Person>,
    val poster: String = "",
    val bannerImage: String = "",
    val homeBannerImage: String = "",
    val detailsBannerImage: String = "",
    val playerBannerImage: String = "",
    val continueWatchingImage: String = "",
    val comingSoonBannerImage: String = "",
    val firestoreId: String = "",
    val episodes: List<Episode> = emptyList(),
    val introEndMs: Long = 0L,
    val streamQualityUrls: Map<String, String> = emptyMap(),
    val downloadQualityUrls: Map<String, String> = emptyMap(),
    val audioChannels: String = "",
    val uploadedAtMillis: Long = 0L,
    val comingSoon: Boolean = false,
    val releaseDate: String = "",
    val newHotPublishedAtMillis: Long = 0L,
)

private fun parseIntroEndMillis(raw: Any?): Long {
    if (raw == null) return 0L
    if (raw is Number) return raw.toLong().coerceAtLeast(0L)
    val value = raw.toString().trim()
    if (value.isBlank()) return 0L
    val parts = value.split(":").mapNotNull { it.toLongOrNull() }
    if (parts.size == 2) return ((parts[0] * 60L) + parts[1]).coerceAtLeast(0L) * 1000L
    if (parts.size == 3) return ((parts[0] * 3600L) + (parts[1] * 60L) + parts[2]).coerceAtLeast(0L) * 1000L
    return value.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
}

private const val TMDB_API_KEY = "e55425032d3d0f371fc776f302e7c09b"
private const val TMDB_IMAGE_BASE = "https://image.tmdb.org/t/p/w500"

private data class TmdbPopularMovie(val title: String)

private suspend fun fetchTmdbPopularMovies(): List<TmdbPopularMovie> = withContext(Dispatchers.IO) {
    val results = mutableListOf<TmdbPopularMovie>()
    for (page in 1..5) {
        val url = URL("https://api.themoviedb.org/3/movie/popular?api_key=$TMDB_API_KEY&language=en-US&page=$page&region=IN")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("Accept", "application/json")
        }
        try {
            if (connection.responseCode !in 200..299) break
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val movies = JSONObject(body).optJSONArray("results") ?: break
            for (i in 0 until movies.length()) {
                val title = movies.optJSONObject(i)?.optString("title").orEmpty().trim()
                if (title.isNotBlank()) results.add(TmdbPopularMovie(title))
            }
        } finally {
            connection.disconnect()
        }
    }
    results.distinctBy { it.title.lowercase(Locale.ROOT) }
}

private const val BASE = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/"

// The catalogue is loaded from the existing Firebase Firestore collection `content`.
var MOVIES by mutableStateOf(emptyList<Movie>())
var catalogueLoading by mutableStateOf(true)
val selectedDashboardBannerIds = mutableStateListOf<String>()
var catalogueError by mutableStateOf<String?>(null)

private fun cleanPersonName(raw: String?): String {
    if (raw.isNullOrBlank()) return "Unknown"
    val parts = raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    return parts.distinctBy { it.lowercase(Locale.ROOT) }.joinToString(", ")
}

private fun DocumentSnapshot.toPlayMaxMovie(index: Int): Movie? {
    return try {
        fun string(vararg keys: String): String? =
            keys.firstNotNullOfOrNull { key -> get(key)?.toString()?.takeIf { it.isNotBlank() } }

        fun stringList(vararg keys: String): List<String> {
            val value = keys.firstNotNullOfOrNull { key -> get(key)?.takeIf { it !is String || it.isNotBlank() } }
                ?: return emptyList()
            return when (value) {
                is List<*> -> value.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotBlank) }
                is String -> value.split(",", "|").map { it.trim() }.filter { it.isNotBlank() }
                else -> emptyList()
            }
        }

        val title = string("title", "name") ?: return null
        val stream = string("stream_url", "streamUrl", "url", "video_url", "videoUrl") ?: ""
        val langs = stringList("languages", "audioLanguages", "audio_languages", "langs")
        val directorValue = get("director")
        val director = when (directorValue) {
            is Map<*, *> -> Person(
                cleanPersonName(directorValue["name"]?.toString() ?: directorValue["title"]?.toString() ?: "Director"),
                directorValue["role"]?.toString() ?: "Director",
                directorValue["photo"]?.toString() ?: ""
            )
            else -> Person(cleanPersonName(directorValue?.toString() ?: "Director"), "Director")
        }
        val castValue = get("cast")
        val cast = when (castValue) {
            is List<*> -> castValue.mapNotNull { item ->
                when (item) {
                    is Map<*, *> -> {
                        val name = item["name"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                        Person(cleanPersonName(name), item["character"]?.toString()?.takeIf { it.isNotBlank() } ?: item["role"]?.toString() ?: "Cast", item["photo"]?.toString() ?: "")
                    }
                    is String -> Person(cleanPersonName(item), "Cast")
                    else -> null
                }
            }
            is String -> castValue.split(",", "|").map { it.trim() }.filter { it.isNotBlank() }
                .distinctBy { it.lowercase(Locale.ROOT) }.map { Person(cleanPersonName(it), "Cast") }
            else -> emptyList()
        }
        val genreValues = stringList("genres", "genre", "category")
        val genre = genreValues.distinctBy { it.lowercase(Locale.ROOT) }.joinToString(", ").ifBlank { "Drama" }
        val palette = listOf(Color(0xFF8E2DE2), Color(0xFF1E88E5), Color(0xFFD81B60), Color(0xFF00897B), Color(0xFFF4511E), Color(0xFF6D4C41))
        Movie(
            id = index,
            title = title,
            genre = genre,
            year = string("year") ?: "",
            rating = string("rating", "certificate") ?: "U/A",
            match = (getLong("match")?.toInt() ?: 90).coerceIn(0, 100),
            length = string("length", "duration") ?: "",
            desc = string("description", "desc") ?: "",
            color = palette[index % palette.size],
            url = stream,
             trailerUrl = string("trailerDirectUrl", "trailerUrl", "trailer_url", "trailerVideoUrl") ?: "",
            series = getBoolean("series") ?: (string("type")?.contains("series", true) == true),
            langs = langs,
            director = director,
            cast = cast,
            poster = string("poster", "poster_url", "posterUrl", "thumbnail") ?: "",
            bannerImage = string("bannerImage", "banner_image", "bannerUrl", "banner_url", "heroImage") ?: "",
            homeBannerImage = string("homeBannerImage", "home_banner_image") ?: "",
            detailsBannerImage = string("detailsBannerImage", "details_banner_image") ?: "",
            playerBannerImage = string("playerBannerImage", "player_banner_image") ?: "",
            continueWatchingImage = string("continueWatchingImage", "continue_watching_image", "continueWatchingPoster") ?: "",
            comingSoonBannerImage = string("comingSoonBannerImage", "coming_soon_banner_image") ?: "",
            firestoreId = id,
            introEndMs = parseIntroEndMillis(get("introEndTime") ?: get("intro_end_time") ?: get("introEndMs") ?: get("intro_end_ms")),
            streamQualityUrls = (get("streamQualityUrls") as? Map<*, *>)?.mapNotNull { (k, v) ->
                val key = k?.toString()?.trim().orEmpty()
                val value = v?.toString()?.trim().orEmpty()
                if (key.isNotBlank() && value.isNotBlank()) key to value else null
            }?.toMap() ?: emptyMap(),
            downloadQualityUrls = (get("downloadQualityUrls") as? Map<*, *>)?.mapNotNull { (k, v) ->
                val key = k?.toString()?.trim().orEmpty()
                val value = v?.toString()?.trim().orEmpty()
                if (key.isNotBlank() && value.isNotBlank()) key to value else null
            }?.toMap() ?: emptyMap(),
            audioChannels = string("audioChannels", "audio_channels", "audioFormat") ?: "",
            comingSoon = getBoolean("comingSoon") ?: false,
            releaseDate = string("releaseDate", "release_date") ?: "",
            newHotPublishedAtMillis = when (val published = get("newHotPublishedAt")) {
                is Number -> published.toLong().let { if (it < 10_000_000_000L) it * 1000L else it }
                is java.util.Date -> published.time
                is com.google.firebase.Timestamp -> published.toDate().time
                else -> 0L
            },
            uploadedAtMillis = when (val uploaded = get("uploadedAt") ?: get("createdAt") ?: get("created_at")) {
                is Number -> uploaded.toLong().let { if (it < 10_000_000_000L) it * 1000L else it }
                is java.util.Date -> uploaded.time
                is com.google.firebase.Timestamp -> uploaded.toDate().time
                else -> 0L
            },
        )
    } catch (_: Exception) { null }
}

private fun movieById(id: Int): Movie = MOVIES.firstOrNull { it.id == id }
    ?: error("Requested Firebase movie index $id is not available.")

private fun matchesChip(m: Movie, chip: Int): Boolean {
    val languages = m.langs.map { it.trim().lowercase(Locale.ROOT) }
    return when (chip) {
        1 -> !m.series
        2 -> m.series
        3 -> languages.any { it == "telugu" || it == "te" }
        4 -> languages.any { it == "hindi" || it == "hi" }
        5 -> languages.any { it == "tamil" || it == "ta" }
        6 -> languages.any { it == "english" || it == "en" || it == "eng" }
        else -> true
    }
}

// ---------------------------------------------------------------- storage (stays on the phone)

class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("playmax", Context.MODE_PRIVATE)

    fun ids(key: String): List<Int> =
        (sp.getString(key, "") ?: "").split(",").mapNotNull { it.toIntOrNull() }

    fun setIds(key: String, v: List<Int>) {
        sp.edit().putString(key, v.joinToString(",")).apply()
    }

    fun downloadRequestId(movieId: Int): Long = sp.getLong("download_request_$movieId", -1L)
    fun saveDownloadRequestId(movieId: Int, requestId: Long) {
        sp.edit().putLong("download_request_$movieId", requestId).apply()
    }

    fun episodeDownloadRequestIds(movieId: Int): List<Long> =
        (sp.getString("episode_download_requests_$movieId", "") ?: "")
            .split(",").mapNotNull { it.toLongOrNull() }

    fun saveEpisodeDownloadRequestIds(movieId: Int, requestIds: List<Long>) {
        sp.edit().putString("episode_download_requests_$movieId", requestIds.joinToString(",")).apply()
    }

    fun pos(id: Int): Long = pos(id.toString())
    fun dur(id: Int): Long = dur(id.toString())
    fun pos(key: String): Long = sp.getLong("pos$key", 0L)
    fun dur(key: String): Long = sp.getLong("dur$key", 0L)
    fun saveProgress(id: Int, pos: Long, dur: Long) = saveProgress(id.toString(), pos, dur)
    fun saveProgress(key: String, pos: Long, dur: Long) {
        sp.edit().putLong("pos$key", pos).putLong("dur$key", dur).apply()
    }
}

// ---------------------------------------------------------------- activity

class MainActivity : ComponentActivity() {

    // If the app crashes, the error is saved and shown on screen the next time it opens.
    private fun showCrash(trace: String) {
        val tv = TextView(this).apply {
            text = trace
            setTextIsSelectable(true)
            setTextColor(android.graphics.Color.WHITE)
            textSize = 11f
            setPadding(24, 24, 24, 24)
        }
        val btn = Button(this).apply {
            text = "Clear error and open app"
            setOnClickListener {
                getSharedPreferences("crash", MODE_PRIVATE).edit().clear().apply()
                recreate()
            }
        }
        val scroll = ScrollView(this).apply { addView(tv) }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.BLACK)
            addView(btn)
            addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        }
        setContentView(col)
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val crashPrefs = getSharedPreferences("crash", MODE_PRIVATE)
        val last = crashPrefs.getString("trace", null)
        if (last != null) {
            showCrash(last)
            return
        }
        val old = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try {
                crashPrefs.edit().putString("trace", Log.getStackTraceString(e).take(7000)).commit()
            } catch (_: Throwable) {
            }
            old?.uncaughtException(t, e)
        }
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(primary = Red, background = Bg, surface = Bg)
            ) {
                Root()
            }
        }
        // Retry transient Firestore/network failures automatically without requiring an app restart.
        lateinit var loadCatalogue: (Int) -> Unit
        loadCatalogue = { attempt ->
            catalogueLoading = true
            try {
                FirebaseFirestore.getInstance().collection("content").get()
                    .addOnSuccessListener { snapshot ->
                        val docs = snapshot.documents
                        MOVIES = docs.mapIndexedNotNull { index, doc -> doc.toPlayMaxMovie(index) }
                        FirebaseFirestore.getInstance().collection("banners").document("dashboard").get()
                            .addOnSuccessListener { settings ->
                                val ids = settings.get("featuredMovieIds") as? List<*>
                                selectedDashboardBannerIds.clear()
                                ids?.forEach { value -> selectedDashboardBannerIds.add(value.toString()) }
                            }
                        catalogueError = if (MOVIES.isEmpty()) "No movies found in Firebase collection: content" else null
                        val seriesDocs = docs.filter { doc ->
                            val type = doc.getString("type").orEmpty()
                            doc.getBoolean("series") == true || type.contains("series", ignoreCase = true)
                        }
                        if (seriesDocs.isEmpty()) {
                            catalogueLoading = false
                        } else {
                            var pending = seriesDocs.size
                            var episodeLoadFailed = false
                            seriesDocs.forEach { doc ->
                                doc.reference.collection("episodes").get()
                                    .addOnSuccessListener { epSnapshot ->
                                        val episodes = epSnapshot.documents.mapNotNull { ep ->
                                            val url = ep.getString("url")?.trim()
                                                ?: ep.getString("videoUrl")?.trim()
                                                ?: ep.getString("video_url")?.trim()
                                                ?: ep.getString("streamUrl")?.trim()
                                                ?: ep.getString("stream_url")?.trim()
                                                ?: ""
                                            Episode(
                                                id = ep.id,
                                                number = (ep.getLong("number") ?: ep.getLong("episodeNumber") ?: ep.getLong("episode") ?: 1L).toInt(),
                                                title = ep.getString("title")?.takeIf { it.isNotBlank() }
                                                    ?: "Episode ${ep.getLong("number") ?: ep.getLong("episodeNumber") ?: 1L}",
                                                url = url,
                                                season = (ep.getLong("season") ?: ep.getLong("seasonNumber") ?: (doc.getLong("season") ?: 1L)).toInt(),
                                                poster = ep.getString("poster") ?: ep.getString("thumbnail") ?: ep.getString("image") ?: ep.getString("poster_url") ?: "",
                                                downloadQualityUrls = ((ep.get("downloadQualityUrls") ?: ep.get("download_quality_urls") ?: ep.get("downloadLinks")) as? Map<*, *>)?.mapNotNull { (key, value) ->
                                                    val quality = key?.toString()?.trim().orEmpty()
                                                    val link = value?.toString()?.trim().orEmpty()
                                                    if (quality.isNotBlank() && link.isNotBlank()) quality to link else null
                                                }?.toMap() ?: emptyMap()
                                            )
                                        }.sortedWith(compareBy<Episode> { it.season }.thenBy { it.number })
                                        MOVIES = MOVIES.map { movie -> if (movie.firestoreId == doc.id) movie.copy(episodes = episodes) else movie }
                                    }
                                    .addOnFailureListener { error ->
                                        episodeLoadFailed = true
                                        Log.w("PLAY_MAX_FIREBASE", "Could not load episodes for ${doc.id}", error)
                                    }
                                    .addOnCompleteListener {
                                        pending--
                                        if (pending == 0) {
                                            catalogueLoading = false
                                            if (episodeLoadFailed) {
                                                if (attempt < 5) {
                                                    catalogueError = "Some episodes could not load. Retrying…"
                                                    val retryDelay = (2000L * (attempt + 1).coerceAtMost(5)).coerceAtMost(10000L)
                                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                        loadCatalogue(attempt + 1)
                                                    }, retryDelay)
                                                } else {
                                                    catalogueError = "Some episodes could not load. Please reopen the app to retry."
                                                }
                                            }
                                        }
                                    }
                            }
                        }
                    }
                    .addOnFailureListener { error ->
                        catalogueLoading = false
                        catalogueError = error.localizedMessage ?: "Could not load movies from Firebase"
                        Log.w("PLAY_MAX_FIREBASE", "Catalogue load failed; scheduling retry", error)
                        if (attempt < 5) {
                            val retryDelay = (2000L * (attempt + 1).coerceAtMost(5)).coerceAtMost(10000L)
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                loadCatalogue(attempt + 1)
                            }, retryDelay)
                        } else {
                            catalogueError = "Could not load movies after 5 retries. Please reopen the app to try again."
                        }
                    }
            } catch (error: Exception) {
                catalogueLoading = false
                catalogueError = error.localizedMessage ?: "Firebase initialization failed"
                Log.w("PLAY_MAX_FIREBASE", "Catalogue initialization failed; scheduling retry", error)
                if (attempt < 5) {
                    val retryDelay = (2000L * (attempt + 1).coerceAtMost(5)).coerceAtMost(10000L)
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        loadCatalogue(attempt + 1)
                    }, retryDelay)
                } else {
                    catalogueError = "Could not load movies after 5 retries. Please reopen the app to try again."
                }
            }
        }
        loadCatalogue(0)
    }

}

private data class PlayReq(val id: Int, val trailer: Boolean = false, val episode: Episode? = null)

private fun progressKey(movie: Movie, episode: Episode?): String =
    episode?.let { "episode:${movie.firestoreId.ifBlank { movie.id.toString() }}:${it.id}" } ?: movie.id.toString()

@Composable
fun Root() {
    val context = LocalContext.current
    var splash by remember { mutableStateOf(true) }

    // Always show the branded splash first, independently of Firestore loading.
    LaunchedEffect(Unit) {
        delay(1700)
        splash = false
    }

    Box(Modifier.fillMaxSize()) {
        Crossfade(targetState = splash, label = "splash") { showSplash ->
            if (showSplash) {
                Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                    Logo(48.dp)
                }
            } else if (MOVIES.isNotEmpty() || catalogueLoading) {
                // Enter the app after the branded splash; the catalogue continues loading in the background.
                App()
            } else {
                Box(Modifier.fillMaxSize().background(Color.Black).padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(catalogueError ?: "No movies available in Firebase", color = Color.White, textAlign = TextAlign.Center)
                }
            }
        }

    }
}

private fun normalizeDownloadQuality(raw: String): String? {
    val value = raw.trim().uppercase(Locale.ROOT).replace(" ", "")
    return when {
        Regex("(^|[^0-9])1080(P|HD)?([^0-9]|$)").containsMatchIn(value) -> "1080p"
        Regex("(^|[^0-9])720(P|HD)?([^0-9]|$)").containsMatchIn(value) -> "720p"
        Regex("(^|[^0-9])480(P|HD)?([^0-9]|$)").containsMatchIn(value) -> "480p"
        else -> null
    }
}

private fun qualityRank(entry: Pair<String, String>): Int = when (entry.first) {
    "1080p" -> 3
    "720p" -> 2
    "480p" -> 1
    else -> 0
}

private suspend fun fetchPlayMaxContentLength(url: String, headers: Map<String, String>): Long? =
    withContext(Dispatchers.IO) {
        fun requestLength(method: String): Long? {
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                instanceFollowRedirects = true
                connectTimeout = 8000
                readTimeout = 8000
                headers.forEach { (name, value) -> setRequestProperty(name, value) }
                if (method == "GET") setRequestProperty("Range", "bytes=0-0")
            }
            return try {
                val status = connection.responseCode
                if (status !in 200..299) return null
                if (method == "GET") {
                    val contentRange = connection.getHeaderField("Content-Range").orEmpty()
                    Regex("/(\\d+)$").find(contentRange)?.groupValues?.get(1)?.toLongOrNull()
                        ?: connection.getHeaderFieldLong("Content-Length", -1L).takeIf { it > 0L }
                } else {
                    connection.getHeaderFieldLong("Content-Length", -1L).takeIf { it > 0L }
                }
            } catch (_: Exception) {
                null
            } finally {
                connection.disconnect()
            }
        }

        requestLength("HEAD") ?: requestLength("GET")
    }

private fun formatDownloadSize(bytes: Long): String = when {
    bytes >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024L * 1024L -> "${bytes / (1024L * 1024L)} MB"
    bytes >= 1024L -> "${bytes / 1024L} KB"
    else -> "$bytes B"
}
private fun isValidDownloadHttpUrl(value: String): Boolean = runCatching {
    val parsed = URL(value.trim())
    (parsed.protocol.equals("http", true) || parsed.protocol.equals("https", true)) && parsed.host.isNotBlank()
}.getOrDefault(false)

// ---------------------------------------------------------------- app shell

@Composable
fun App() {
    val downloadScope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val store = remember { Store(ctx) }
    val myList = remember { mutableStateListOf<Int>().apply { addAll(store.ids("list")) } }
    val downloads = remember { mutableStateListOf<Int>().apply { addAll(store.ids("dl")) } }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var chip by rememberSaveable { mutableIntStateOf(0) }
    var detailId by rememberSaveable { mutableStateOf<Int?>(null) }
    var playReq by remember { mutableStateOf<PlayReq?>(null) }
    var downloadQualityMovieId by remember { mutableStateOf<Int?>(null) }
    var selectedDownloadQuality by remember { mutableStateOf<String?>(null) }
    var qualityFileSizes by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }

    fun toast(msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

    fun toggleList(id: Int) {
        if (id in myList) {
            myList.remove(id); toast("Removed from My list")
        } else {
            myList.add(id); toast("Added to My list")
        }
        store.setIds("list", myList.toList())
    }

    fun toggleDownload(id: Int, chosenDownloadUrl: String? = null, chosenQuality: String? = null) {
        val movie = movieById(id)
        fun isHttpUrl(value: String): Boolean = runCatching {
            val parsed = URL(value.trim())
            (parsed.protocol.equals("http", true) || parsed.protocol.equals("https", true)) && parsed.host.isNotBlank()
        }.getOrDefault(false)

        if (movie.series) {
            val episodes = movie.episodes.sortedWith(compareBy<Episode> { it.season }.thenBy { it.number })
            if (episodes.isEmpty()) { toast("No episodes are available for this series"); return }
            downloadScope.launch {
                val manager = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                val originalRequestIds = store.episodeDownloadRequestIds(movie.id)
                val requestIds = originalRequestIds.toMutableList()
                val newlyQueuedIds = mutableListOf<Long>()
                var started = 0
                var skipped = 0
                try {
                    toast("Preparing all series episodes…")
                    episodes.forEach { episode ->
                        // Download only the exact quality selected in the download dialog.
                        // Never substitute another quality or the streaming URL.
                        val preferredEpisodeUrl = if (chosenQuality != null) {
                            episode.downloadQualityUrls.entries.firstOrNull {
                                normalizeDownloadQuality(it.key) == chosenQuality && isHttpUrl(it.value)
                            }?.value
                        } else {
                            episode.downloadQualityUrls.entries.firstOrNull { isHttpUrl(it.value) }?.value
                        }
                        if (preferredEpisodeUrl == null) { skipped++; return@forEach }
                        val (downloadUrl, headers) = resolvePlayMaxStream(preferredEpisodeUrl)
                        val safeSeries = movie.title.replace(Regex("[^A-Za-z0-9 ._-]"), "_").trim().ifBlank { "Series" }
                        val episodeCode = "S%02dE%02d".format(Locale.US, episode.season.coerceAtLeast(1), episode.number.coerceAtLeast(1))
                        val safeEpisodeTitle = episode.title.replace(Regex("[^A-Za-z0-9 ._-]"), " ").replace(Regex("\\s+"), " ").trim()
                        val fileBase = "$safeSeries - $episodeCode" +
                            if (safeEpisodeTitle.isNotBlank() && !safeEpisodeTitle.equals(episodeCode, true)) " - $safeEpisodeTitle" else ""
                        val filename = "$fileBase - PLAY MAX.mkv"
                        val request = android.app.DownloadManager.Request(android.net.Uri.parse(downloadUrl))
                            .setTitle("$safeSeries $episodeCode")
                            .setDescription("PLAY MAX • ${episode.season} season • Episode ${episode.number}")
                            .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            .setAllowedOverMetered(true).setAllowedOverRoaming(false).setMimeType("video/x-matroska")
                            .setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_MOVIES, "PLAY MAX/$safeSeries/$filename")
                        headers.forEach { (name, value) -> request.addRequestHeader(name, value) }
                        val requestId = manager.enqueue(request)
                        requestIds.add(requestId)
                        newlyQueuedIds.add(requestId)
                        started++
                        store.saveEpisodeDownloadRequestIds(movie.id, requestIds)
                    }
                    if (requestIds.isNotEmpty() && movie.id !in downloads) { downloads.add(movie.id); store.setIds("dl", downloads.toList()) }
                    when {
                        started == 0 -> toast("No valid episode download links found")
                        skipped > 0 -> {
                            toast("$started episodes queued • $skipped skipped (invalid links)")
                            tab = 4
                            detailId = null
                        }
                        else -> {
                            toast("Download started")
                            tab = 4
                            detailId = null
                        }
                    }
                } catch (error: Exception) {
                    // Roll back only the requests created by this attempt; keep any earlier episode downloads.
                    if (newlyQueuedIds.isNotEmpty()) {
                        runCatching { manager.remove(*newlyQueuedIds.toLongArray()) }
                    }
                    store.saveEpisodeDownloadRequestIds(movie.id, originalRequestIds)
                    if (originalRequestIds.isEmpty()) {
                        downloads.remove(movie.id)
                        store.setIds("dl", downloads.toList())
                    }
                    Log.e("PLAY_MAX_DOWNLOAD", "Series download setup failed for ${movie.title}", error)
                    toast("Series download could not be prepared. No partial episode downloads were left queued.")
                }
            }
            return
        }

        // Use the selected quality's download URL only. Streaming URLs are never used here.
        val selectedDownload = if (chosenQuality != null) {
            movie.downloadQualityUrls.entries.firstOrNull {
                normalizeDownloadQuality(it.key) == chosenQuality && isHttpUrl(it.value)
            }?.value
        } else {
            movie.downloadQualityUrls.entries.firstOrNull { isHttpUrl(it.value) }?.value
        }
        val sourceUrl = chosenDownloadUrl?.takeIf(::isHttpUrl) ?: selectedDownload
        if (sourceUrl == null) { toast("A valid HTTP/HTTPS download link is not available"); return }
        downloadScope.launch {
            try {
                toast("Preparing download…")
                val (downloadUrl, headers) = resolvePlayMaxStream(sourceUrl)
                val parsed = URL(downloadUrl)
                val sourceName = fetchPlayMaxSourceFilename(downloadUrl, headers) ?: parsed.path.substringAfterLast("/", "").takeIf { it.contains('.') }
                val rawBaseName = (sourceName ?: movie.title).substringBeforeLast('.', (sourceName ?: movie.title))
                // Drop any uploader/group prefix before the actual movie title (e.g. "Tamil MBN - ").
                // Keep the movie title and the useful release/quality details that follow it.
                val movieTitle = movie.title.trim()
                val titleStart = rawBaseName.indexOf(movieTitle, ignoreCase = true)
                val titleBasedName = if (titleStart >= 0) rawBaseName.substring(titleStart) else rawBaseName
                val cleanedBaseName = titleBasedName.replace(Regex("(?i)https?://\\S+|www\\.\\S+"), " ")
                    .replace(Regex("(?i)\\b[a-z0-9-]+\\.(com|net|org|in|io|to)\\b"), " ")
                    .replace(Regex("(?i)@[A-Za-z0-9_]+"), " ").replace(Regex("(?i)\\b\\d+(?:\\.\\d+)?\\s*(GB|GiB|MB|MiB)\\b"), " ")
                    .replace(Regex("[\\[\\]{}()]")) { it.value }.replace(Regex("\\s+[-_.]\\s*$"), "")
                    .replace(Regex("\\s+"), " ").trim(' ', '-', '_', '.').ifBlank { movie.title.trim().ifBlank { "Movie" } }
                val safeBaseName = cleanedBaseName.replace(Regex("[^A-Za-z0-9 ._-]"), "_").replace(Regex("\\s+"), " ").trim()
                val taggedBaseName = if (safeBaseName.endsWith("- PLAY MAX", true)) safeBaseName else "$safeBaseName - PLAY MAX"
                // Preserve the actual supported video container extension when it is advertised by the source.
                val sourceExtension = (sourceName ?: parsed.path.substringAfterLast("/", ""))
                    .substringAfterLast('.', "").lowercase(Locale.US)
                val videoExtension = if (sourceExtension in setOf("mkv", "mp4")) sourceExtension else "mkv"
                val request = android.app.DownloadManager.Request(android.net.Uri.parse(downloadUrl)).setTitle(movie.title)
                    .setDescription("PLAY MAX download").setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setAllowedOverMetered(true).setAllowedOverRoaming(false).setMimeType(if (videoExtension == "mp4") "video/mp4" else "video/x-matroska")
                    .setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_MOVIES, "PLAY MAX/$taggedBaseName.$videoExtension")
                headers.forEach { (name, value) -> request.addRequestHeader(name, value) }
                val requestId = (ctx.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager).enqueue(request)
                store.saveDownloadRequestId(id, requestId)
                if (id !in downloads) { downloads.add(id); store.setIds("dl", downloads.toList()) }
                toast("Download started")
                // Keep the system DownloadManager job running and take the user to the in-app Downloads tab.
                tab = 4
                detailId = null
            } catch (error: Exception) { Log.e("PLAY_MAX_DOWNLOAD", "Could not resolve download for ${movie.title}", error); toast(error.localizedMessage ?: "Could not prepare this download link") }
        }
    }
    BackHandler(enabled = playReq == null && detailId != null) { detailId = null }
    BackHandler(enabled = playReq == null && detailId == null && tab != 0) { tab = 0 }

    val req = playReq
    val did = detailId

    Box(Modifier.fillMaxSize().background(Bg)) {
        when {
            req != null -> PlayerScreen(
                m = movieById(req.id),
                trailer = req.trailer,
                episode = req.episode,
                store = store,
                onNext = {
                    if (!req.trailer) {
                        val current = movieById(req.id)
                        val orderedEpisodes = current.episodes.sortedWith(compareBy<Episode> { it.season }.thenBy { it.number })
                        val currentIndex = orderedEpisodes.indexOfFirst { it.id == req.episode?.id }
                        val nextIndex = currentIndex + 1
                        if (req.episode != null && nextIndex in orderedEpisodes.indices) {
                            playReq = PlayReq(req.id, false, orderedEpisodes[nextIndex])
                        } else if (req.episode != null) {
                            toast("No next episode available")
                        } else {
                            toast("Next movie is not available here")
                        }
                    }
                },
                onExit = { playReq = null }
            )

            did != null -> DetailScreen(
                m = movieById(did),
                inList = did in myList,
                downloaded = did in downloads,
                onBack = { detailId = null },
                onPlay = { trailer, episode -> playReq = PlayReq(did, trailer, episode) },
                onList = { toggleList(did) },
                onDownload = { downloadQualityMovieId = did },
                onOpen = { detailId = it },
                onShare = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, movieById(did).title)
                        putExtra(Intent.EXTRA_TEXT, "Check out ${movieById(did).title} on PLAY MAX.")
                    }
                    ctx.startActivity(Intent.createChooser(share, "Share movie"))
                }
            )

            else -> Column(Modifier.fillMaxSize().statusBarsPadding()) {
                Box(Modifier.weight(1f)) {
                    when (tab) {
                        0 -> HomeScreen(
                            store = store,
                            chip = chip,
                            onChip = { chip = it },
                            inList = { it in myList },
                            onOpen = { detailId = it },
                            onPlay = { playReq = PlayReq(it) },
                            onPlayEpisode = { movieId, ep -> playReq = PlayReq(movieId, false, ep) },
                            onList = { toggleList(it) }
                        )

                        1 -> SearchScreen { detailId = it }
                        2 -> NewHotScreen(onOpen = { detailId = it })

                        3 -> TitleGrid("My list", MOVIES.filter { it.id in myList }, "Add movies and series with + to see them here") { detailId = it }
                        else -> DownloadsScreen(
                            movies = MOVIES.filter { it.id in downloads },
                            store = store,
                            onRemove = { movieId ->
                                downloads.remove(movieId)
                                store.setIds("dl", downloads.toList())
                            }
                        )
                    }
                }
                BottomNav(tab) { tab = it }
            }
        }
        val qualityMovieId = downloadQualityMovieId
        if (qualityMovieId != null) {
            val qualityMovie = movieById(qualityMovieId)
            val qualityEntries = if (qualityMovie.series) {
                // Offer a resolution only when every episode has that resolution.
                // This prevents a single series download from silently mixing qualities.
                val episodeMaps = qualityMovie.episodes.map { it.downloadQualityUrls }
                val commonKeys = episodeMaps.firstOrNull()?.keys.orEmpty().filter { qualityKey ->
                    episodeMaps.all { episodeMap ->
                        episodeMap.keys.any { candidateKey ->
                            normalizeDownloadQuality(candidateKey) == normalizeDownloadQuality(qualityKey)
                        }
                    }
                }
                commonKeys.mapNotNull { qualityKey ->
                    val matchingEntry = episodeMaps.firstOrNull()?.entries?.firstOrNull { entry ->
                        normalizeDownloadQuality(entry.key) == normalizeDownloadQuality(qualityKey)
                    }
                    matchingEntry?.let { entry -> entry.key to entry.value }
                }
            } else qualityMovie.downloadQualityUrls.entries.map { it.key to it.value }
            val validQualityLinks = qualityEntries.mapNotNull { entry ->
                val quality = normalizeDownloadQuality(entry.first) ?: return@mapNotNull null
                if (isValidDownloadHttpUrl(entry.second)) quality to entry.second.trim() else null
            }.distinctBy { it.first }.sortedBy { qualityRank(it) }
            val options = validQualityLinks.map { Triple(it.first, it.second, true) }
            LaunchedEffect(qualityMovieId, options) {
                qualityFileSizes = emptyMap()
                val measured = mutableMapOf<String, Long>()
                for ((quality, link, _) in options) {
                    val bytes = runCatching {
                        if (qualityMovie.series) {
                            var total = 0L
                            var complete = true
                            qualityMovie.episodes.forEach { episode ->
                                val episodeUrl = episode.downloadQualityUrls.entries.firstOrNull {
                                    normalizeDownloadQuality(it.key) == quality && isValidDownloadHttpUrl(it.value)
                                }?.value
                                if (episodeUrl == null) { complete = false } else {
                                    val (resolved, headers) = resolvePlayMaxStream(episodeUrl)
                                    val size = fetchPlayMaxContentLength(resolved, headers)
                                    if (size == null) complete = false else total += size
                                }
                            }
                            if (complete && total > 0L) total else null
                        } else {
                            val (resolved, headers) = resolvePlayMaxStream(link)
                            fetchPlayMaxContentLength(resolved, headers)
                        }
                    }.getOrNull()
                    if (bytes != null && bytes > 0L) {
                        measured[quality] = bytes
                        qualityFileSizes = measured.toMap()
                    }
                }
            }
            Dialog(
                onDismissRequest = { downloadQualityMovieId = null; selectedDownloadQuality = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = Color(0xFF1C1C1C)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Box(Modifier.width(54.dp).height(5.dp).clip(RoundedCornerShape(50)).background(Color(0xFF666666)))
                            }
                            Spacer(Modifier.height(28.dp))
                            Text("Download Quality", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text("Select download quality for ${qualityMovie.title}", color = Color(0xFFBDBDBD), fontSize = 15.sp)
                            Spacer(Modifier.height(18.dp))
                            if (options.isEmpty()) {
                                Text("No download links are available.", color = Grey, fontSize = 14.sp, modifier = Modifier.padding(vertical = 20.dp))
                            } else {
                                options.forEachIndexed { index, (label, url, _) ->
                                    val quality = normalizeDownloadQuality(label) ?: label
                                    val selected = (selectedDownloadQuality ?: options.firstOrNull()?.first)?.let { normalizeDownloadQuality(it) ?: it } == quality
                                    val displayName = when (quality) {
                                        "480p" -> "Standard (SD)"
                                        "720p" -> "High (HD)"
                                        "1080p" -> "Full HD (1080p)"
                                        else -> label
                                    }
                                    val description = when (quality) {
                                        "480p" -> "Saves storage, downloads fastest"
                                        "720p" -> "Recommended balance"
                                        "1080p" -> "Best picture quality"
                                        else -> "Available download quality"
                                    }
                                    Row(
                                        Modifier.fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { selectedDownloadQuality = quality }
                                            .padding(vertical = 13.dp, horizontal = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            Modifier.size(30.dp).border(
                                                width = if (selected) 0.dp else 2.dp,
                                                color = if (selected) Red else Color(0xFF999999),
                                                shape = CircleShape
                                            ).background(if (selected) Red else Color.Transparent, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Black, modifier = Modifier.size(19.dp))
                                        }
                                        Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                            val actualSize = qualityFileSizes[quality]?.let(::formatDownloadSize)
                                            Text(if (actualSize != null) "$displayName • $actualSize" else displayName, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                            Spacer(Modifier.height(4.dp))
                                            Text(description, color = Color(0xFFBDBDBD), fontSize = 14.sp)
                                        }
                                    }
                                    if (index != options.lastIndex) Spacer(Modifier.height(2.dp))
                                }
                            }
                            Spacer(Modifier.height(24.dp))
                            val activeQuality = selectedDownloadQuality ?: options.firstOrNull()?.first?.let { normalizeDownloadQuality(it) ?: it }
                            val selectedEntry = options.firstOrNull { (key, _, _) -> (normalizeDownloadQuality(key) ?: key) == activeQuality }
                            androidx.compose.material3.Button(
                                onClick = {
                                    if (selectedEntry != null) {
                                        downloadQualityMovieId = null
                                        selectedDownloadQuality = null
                                        toggleDownload(qualityMovieId, selectedEntry.second, normalizeDownloadQuality(selectedEntry.first))
                                    }
                                },
                                enabled = selectedEntry != null,
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Red, disabledContainerColor = Color(0xFF555555)),
                                shape = RoundedCornerShape(7.dp)
                            ) {
                                Text("Download", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = { downloadQualityMovieId = null; selectedDownloadQuality = null },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            ) {
                                Text("Cancel", color = Color(0xFFBDBDBD), fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNav(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        "Home" to Icons.Filled.Home,
        "Search" to Icons.Filled.Search,
        "New & Hot" to Icons.Filled.LocalFireDepartment,
        "My list" to Icons.Filled.Favorite,
        "Downloads" to Icons.Filled.Download
    )
    NavigationBar(
        containerColor = Color(0xD9101010),
        modifier = Modifier.border(
            width = 0.7.dp,
            color = Color(0x24FFFFFF)
        )
    ) {
        items.forEachIndexed { i, (label, icon) ->
            NavigationBarItem(
                selected = selected == i,
                onClick = { onSelect(i) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 10.sp, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    indicatorColor = Color(0xFF2A2A2A),
                    unselectedIconColor = Color(0xFF777777),
                    unselectedTextColor = Color(0xFF777777)
                )
            )
        }
    }
}

// ---------------------------------------------------------------- shared pieces

@Composable
fun Logo(height: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(height).clip(RoundedCornerShape(height * 0.25f)).background(Red),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(height * 0.72f))
        }
        Spacer(Modifier.width(height * 0.28f))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = Color.White)) { append("PLAY ") }
                withStyle(SpanStyle(color = Red)) { append("MAX") }
            },
            fontSize = (height.value * 0.76f).sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun PlayMaxDemoPlaceholder(
    accent: Color,
    modifier: Modifier = Modifier,
    compactTopLeft: Boolean = false,
    compactTopRight: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "placeholderShimmer")
    val shimmerX by transition.animateFloat(
        initialValue = -1f, targetValue = 2f,
        animationSpec = infiniteRepeatable(animation = tween(2800), repeatMode = RepeatMode.Restart),
        label = "shimmerX"
    )
    BoxWithConstraints(modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF0B0B0B))) {
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(
            colors = listOf(Color(0xFFE50914).copy(alpha = 0.22f), Color.Transparent),
            center = Offset(Float.POSITIVE_INFINITY, 0f), radius = 900f
        )))
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(
            colors = listOf(Color(0xFF241011), Color(0xFF0B0B0B)),
            start = Offset.Zero, end = Offset(500f, 900f)
        )))
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.07f), Color.Transparent),
            start = Offset(shimmerX * 900f, 0f), end = Offset(shimmerX * 900f + 260f, 900f)
        )))
        Box(Modifier.fillMaxSize().padding(1.dp).border(0.5.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(6.dp)))
        if (compactTopRight) {
            Row(
                Modifier.align(Alignment.TopEnd).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.size(22.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFFE50914))
                    .border(0.5.dp, Color.White.copy(alpha = 0.13f), RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Black)) { append("PLAY") }
                    withStyle(SpanStyle(color = Color(0xFFE50914), fontWeight = FontWeight.Black)) { append("MAX") }
                }, fontSize = 11.sp, maxLines = 1)
            }
        } else if (compactTopLeft) {
            Row(
                Modifier.align(Alignment.TopStart).padding(9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFE50914))
                    .border(0.5.dp, Color.White.copy(alpha = 0.13f), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                }
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Black)) { append("PLAY") }
                    withStyle(SpanStyle(color = Color(0xFFE50914), fontWeight = FontWeight.Black)) { append("MAX") }
                }, fontSize = 8.5.sp, maxLines = 1)
            }
        } else {
            // Keep the original Demo V6 proportions; shrink only when a narrow poster
            // card cannot contain the complete logo, so no part of PLAY MAX is clipped.
            val logoFit = minOf(1f, maxWidth.value / 132f)
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp * logoFit)) {
                Box(Modifier.size(54.dp * logoFit).clip(RoundedCornerShape(13.dp * logoFit)).background(Color(0xFFE50914))
                    .border(1.dp * logoFit, Color.White.copy(alpha = 0.13f), RoundedCornerShape(13.dp * logoFit)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp * logoFit))
                }
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 3.sp * logoFit)) { append("PLAY") }
                    withStyle(SpanStyle(color = Color(0xFFE50914), fontWeight = FontWeight.Black, letterSpacing = 3.sp * logoFit)) { append(" MAX") }
                }, fontSize = 19.sp * logoFit, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
fun DemoAsyncImage(
    model: Any?,
    contentDescription: String?,
    contentScale: ContentScale,
    modifier: Modifier,
    accent: Color = Color(0xFF7A2448),
    compactTopLeft: Boolean = false,
    compactTopRight: Boolean = false
) {
    val painter = rememberAsyncImagePainter(model = model)
    val imageReady = painter.state is AsyncImagePainter.State.Success
    Box(modifier.clip(RoundedCornerShape(6.dp))) {
        androidx.compose.foundation.Image(
            painter = painter,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize()
        )
        if (!imageReady) {
            PlayMaxDemoPlaceholder(accent, Modifier.fillMaxSize(), compactTopLeft, compactTopRight)
        }
    }
}

@Composable
fun PosterLoadingAsyncImage(
    model: Any?,
    contentDescription: String?,
    contentScale: ContentScale,
    modifier: Modifier,
    accent: Color = Color(0xFF7A2448)
) {
    DemoAsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        accent = accent
    )
}

@Composable
fun Poster(m: Movie, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick)
    ) {
        if (m.poster.isNotEmpty()) {
            PosterLoadingAsyncImage(
                model = m.poster,
                contentDescription = m.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(colorStops = arrayOf(0.45f to Color.Transparent, 1f to Color(0xD0000000)))
            )
        )
        Text("P", color = Red, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, modifier = Modifier.padding(start = 7.dp, top = 4.dp))
        val streamKeys = m.streamQualityUrls.keys.map { it.trim().uppercase(Locale.ROOT) }
        val downloadKeys = m.downloadQualityUrls.keys.map { it.trim().uppercase(Locale.ROOT) }
        val allQualityKeys = streamKeys + downloadKeys
        val has4k = allQualityKeys.any { it == "4K" || it.contains("2160") }
        val hasHd = allQualityKeys.any { it.contains("1080") || it.contains("720") || it == "HD" }
        val has51 = m.audioChannels.contains("5.1", ignoreCase = true)
        val isNew = m.uploadedAtMillis > 0L &&
            System.currentTimeMillis() - m.uploadedAtMillis in 0L..(30L * 24L * 60L * 60L * 1000L)
        val badges = buildList {
            if (has4k) add("4K")
            if (hasHd) add("HD")
            if (has51) add("5.1")
            if (isNew) add("NEW")
        }
        if (badges.isNotEmpty()) {
            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                badges.forEach { label ->
                    Text(
                        label,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (label == "NEW") Color(0xFFE50914) else Color(0xCC171717))
                            .border(0.6.dp, Color(0x66FFFFFF), RoundedCornerShape(3.dp))
                            .padding(horizontal = 4.dp, vertical = 3.dp)
                    )
                }
            }
        }
        Text(
            m.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, lineHeight = 14.sp,
            maxLines = 2,
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(7.dp)
        )
    }
}

@Composable
fun Avatar(p: Person, size: Dp) {
    val colors = listOf(Color(0xFF5B6CFF), Color(0xFFE5484D), Color(0xFF12A594), Color(0xFFF5A524), Color(0xFF9B5DE5), Color(0xFF00A3C4))
    val bgc = colors[kotlin.math.abs(p.name.hashCode()) % colors.size]
    val initials = p.name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")
    Box(Modifier.size(size).clip(CircleShape).background(bgc), contentAlignment = Alignment.Center) {
        Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.34f).sp)
        if (p.photo.isNotEmpty()) {
            DemoAsyncImage(model = p.photo, contentDescription = p.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(), accent = Red)
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 14.dp, top = 20.dp, bottom = 10.dp))
}

@Composable
fun Shelf(title: String, list: List<Movie>, onOpen: (Int) -> Unit) {
    if (list.isEmpty()) return
    Column {
        SectionTitle(title)
        LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list) { m -> Poster(m, Modifier.width(108.dp).height(160.dp)) { onOpen(m.id) } }
        }
    }
}

@Composable
fun FilledButton(text: String, icon: ImageVector, bg: Color, fg: Color, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.clip(RoundedCornerShape(6.dp)).background(bg).clickable(onClick = onClick).padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

// ---------------------------------------------------------------- home

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    store: Store,
    chip: Int,
    onChip: (Int) -> Unit,
    inList: (Int) -> Boolean,
    onOpen: (Int) -> Unit,
    onPlay: (Int) -> Unit,
    onPlayEpisode: (Int, Episode) -> Unit,
    onList: (Int) -> Unit
) {
    var tmdbPopularTitles by remember { mutableStateOf<List<TmdbPopularMovie>>(emptyList()) }
    LaunchedEffect(Unit) {
        tmdbPopularTitles = runCatching { fetchTmdbPopularMovies() }.getOrDefault(emptyList())
    }
    val tmdbTopMovies = tmdbPopularTitles.mapNotNull { popular ->
        MOVIES.firstOrNull { it.title.trim().equals(popular.title.trim(), ignoreCase = true) && !it.comingSoon }
    }.distinctBy { it.id }.take(10)
    val chips = listOf("All", "Movies", "Series", "Telugu", "Hindi", "Tamil", "English")
    // Coming Soon titles belong only in New & Hot, never in the regular Movies/Series catalogue.
    val shown = MOVIES.filter { matchesChip(it, chip) }
    val selectedHeroes = selectedDashboardBannerIds.mapNotNull { id ->
        MOVIES.firstOrNull { it.firestoreId == id }
    }
    val heroes = if (selectedHeroes.isNotEmpty()) selectedHeroes else shown.take(6)
    val imageContext = LocalContext.current
    LaunchedEffect(heroes) {
        heroes.forEach { movie ->
            val artwork = movie.homeBannerImage.ifBlank { movie.poster.ifBlank { movie.detailsBannerImage } }
            if (artwork.isNotBlank()) {
                imageContext.imageLoader.enqueue(ImageRequest.Builder(imageContext).data(artwork).build())
            }
        }
    }
    val heroWidth = (LocalConfiguration.current.screenWidthDp - 28).coerceAtLeast(280).dp
    val heroListState = rememberLazyListState()
    LaunchedEffect(heroes) {
        if (heroes.size > 1) {
            while (true) {
                delay(5000)
                val next = (heroListState.firstVisibleItemIndex + 1) % heroes.size
                heroListState.animateScrollToItem(next)
            }
        }
    }
    // Continue Watching must not disappear when a category chip is selected.
    val continueList = MOVIES.filter { store.pos(it.id) > 5_000 && store.dur(it.id) > 0 }
    val episodeContinueList = MOVIES.flatMap { movie ->
        movie.episodes.filter { ep ->
            val key = progressKey(movie, ep)
            store.pos(key) > 5_000 && store.dur(key) > 0
        }.map { ep -> movie to ep }
    }

    LazyColumn(Modifier.fillMaxSize()) {
        stickyHeader {
            Column(
                Modifier.fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xD91A1A1A), Color(0xB80A0A0A))
                        )
                    )
                    .border(width = 0.7.dp, color = Color(0x26FFFFFF))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { Logo(30.dp) }
                    Icon(Icons.Filled.Cast, contentDescription = "Cast", tint = Color.White)
                }
                Row(Modifier.padding(top = 12.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    chips.forEachIndexed { i, label ->
                        val on = chip == i
                        Text(
                            label,
                            color = if (on) Color.Black else Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (on) Color.White else Color.Transparent)
                                .border(1.dp, if (on) Color.White else Color(0xFF777777), RoundedCornerShape(20.dp))
                                .clickable { onChip(i) }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
        item {
            LazyRow(
                state = heroListState,
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(heroes, key = { it.id }) { movie ->
                    Box(
                        Modifier.width(heroWidth).height(430.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpen(movie.id) }
                    ) {
                        val homeArtwork = movie.homeBannerImage.ifBlank { movie.poster.ifBlank { movie.detailsBannerImage } }
                        if (homeArtwork.isNotBlank()) {
                            DemoAsyncImage(
                                model = homeArtwork,
                                contentDescription = "${movie.title} home banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                accent = movie.color
                            )
                        }
                        Box(Modifier.fillMaxSize().background(
                            Brush.verticalGradient(colorStops = arrayOf(
                                0f to Color(0x11000000),
                                0.42f to Color(0x22000000),
                                0.70f to Color(0x99000000),
                                1f to Bg
                            ))
                        ))
                        Column(
                            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                movie.title,
                                color = Color.White,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 34.sp,
                                maxLines = 2
                            )
                            Text(
                                listOf(movie.genre, "Drama", movie.year).filter { it.isNotBlank() }.distinct().joinToString(" • "),
                                color = Color(0xFFDDDDDD), fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledButton("Play", Icons.Filled.PlayArrow, Color.White, Color.Black, Modifier.weight(1f)) {
                                    onPlay(movie.id)
                                }
                                FilledButton(
                                    "My list", if (inList(movie.id)) Icons.Filled.Check else Icons.Filled.Add,
                                    Color(0x55FFFFFF), Color.White, Modifier.weight(1f)
                                ) { onList(movie.id) }
                            }
                        }
                    }
                }
            }
            if (heroes.size > 1) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        heroes.forEachIndexed { index, _ ->
                            Box(
                                Modifier.width(if (index == 0) 18.dp else 6.dp).height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (index == heroListState.firstVisibleItemIndex) Red else Color(0x66FFFFFF))
                            )
                        }
                    }
                }
            }
        }
        if (continueList.isNotEmpty() || episodeContinueList.isNotEmpty()) {
            item { SectionTitle("Continue watching") }
            if (continueList.isNotEmpty()) {
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(continueList) { m ->
                            val savedPos = store.pos(m.id)
                            val savedDur = store.dur(m.id).coerceAtLeast(1L)
                            val frac = (savedPos.toFloat() / savedDur).coerceIn(0f, 1f)
                            Column(Modifier.width(156.dp)) {
                                Box(
                                    Modifier.fillMaxWidth().height(88.dp).clip(RoundedCornerShape(6.dp)).background(m.color)
                                        .clickable { onPlay(m.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val continueImage = m.continueWatchingImage
                                    if (continueImage.isNotBlank()) {
                                        DemoAsyncImage(
                                            model = continueImage,
                                            contentDescription = "${m.title} Continue Watching thumbnail",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                            accent = m.color,
                                            compactTopLeft = true
                                        )
                                    }
                                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x11000000), Color(0x55000000)))))
                                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0x66000000)).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    }
                                    Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(3.dp).background(Color(0x55FFFFFF))) {
                                        Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(Red))
                                    }
                                }
                                Text(m.title, color = Color(0xFFCCCCCC), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
            }
            if (episodeContinueList.isNotEmpty()) {
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(episodeContinueList) { (m, ep) ->
                            val key = progressKey(m, ep)
                            val savedPos = store.pos(key)
                            val savedDur = store.dur(key).coerceAtLeast(1L)
                            val frac = (savedPos.toFloat() / savedDur).coerceIn(0f, 1f)
                            Column(Modifier.width(156.dp)) {
                                Box(
                                    Modifier.fillMaxWidth().height(88.dp).clip(RoundedCornerShape(6.dp)).background(m.color)
                                        .clickable { onPlayEpisode(m.id, ep) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val image = ep.poster.ifBlank {
                                        m.continueWatchingImage.ifBlank {
                                            m.poster.ifBlank {
                                                m.detailsBannerImage.ifBlank { m.homeBannerImage.ifBlank { m.bannerImage } }
                                            }
                                        }
                                    }
                                    if (image.isNotBlank()) DemoAsyncImage(
                                        model = image,
                                        contentDescription = "${m.title} ${ep.title}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        accent = m.color,
                                        compactTopLeft = true
                                    )
                                    Box(Modifier.fillMaxSize().background(Color(0x44000000)))
                                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0x66000000)).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    }
                                    Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(3.dp).background(Color(0x55FFFFFF))) {
                                        Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(Red))
                                    }
                                }
                                Text(m.title, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp), maxLines = 1)
                                Text("S${ep.season} • E${ep.number}  ${ep.title}", color = Color(0xFFAAAAAA), fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
        item { Shelf("Trending now", shown, onOpen) }
        item {
            if (tmdbTopMovies.isNotEmpty()) Column {
                SectionTitle("TMDB Popular in India")
                LazyRow(contentPadding = PaddingValues(horizontal = 14.dp)) {
                    items(tmdbTopMovies.size) { k ->
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "${k + 1}",
                                maxLines = 1,
                                softWrap = false,
                                style = TextStyle(
                                    color = Color(0xFF6B6B6B), fontSize = 110.sp, fontWeight = FontWeight.ExtraBold,
                                    drawStyle = Stroke(width = 8f)
                                ),
                                modifier = Modifier.width(if (k + 1 == 10) 132.dp else 70.dp)
                            )
                            Poster(tmdbTopMovies[k], Modifier.width(96.dp).height(140.dp)) { onOpen(tmdbTopMovies[k].id) }
                            Spacer(Modifier.width(6.dp))
                        }
                    }
                }
            }
        }
        item { Shelf("Web series", shown.filter { it.series }, onOpen) }
        item {
            val newestFirst = shown.sortedByDescending { movie ->
                movie.uploadedAtMillis.takeIf { it > 0L } ?: movie.newHotPublishedAtMillis
            }
            Shelf("New releases", newestFirst, onOpen)
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

// ---------------------------------------------------------------- search, my list, downloads, new & hot

private data class DownloadUiState(
    val status: Int = android.app.DownloadManager.STATUS_PENDING,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = -1L,
    val reason: Int = 0
)

private fun readDownloadState(context: Context, requestId: Long): DownloadUiState {
    if (requestId < 0L) return DownloadUiState()
    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
    val query = android.app.DownloadManager.Query().setFilterById(requestId)
    return try {
        manager.query(query)?.use { cursor ->
            if (!cursor.moveToFirst()) return DownloadUiState(
                status = android.app.DownloadManager.STATUS_FAILED
            )
            DownloadUiState(
                status = cursor.getInt(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_STATUS)),
                downloadedBytes = cursor.getLong(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                totalBytes = cursor.getLong(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
                reason = cursor.getInt(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_REASON))
            )
        } ?: DownloadUiState()
    } catch (_: Exception) {
        DownloadUiState(status = android.app.DownloadManager.STATUS_FAILED)
    }
}

private fun aggregateDownloadStates(states: List<DownloadUiState>): DownloadUiState {
    if (states.isEmpty()) return DownloadUiState(status = android.app.DownloadManager.STATUS_FAILED)
    val downloaded = states.sumOf { it.downloadedBytes.coerceAtLeast(0L) }
    val knownTotals = states.filter { it.totalBytes > 0L }.sumOf { it.totalBytes }
    val allFinished = states.all {
        it.status == android.app.DownloadManager.STATUS_SUCCESSFUL ||
            it.status == android.app.DownloadManager.STATUS_FAILED
    }
    val status = when {
        states.all { it.status == android.app.DownloadManager.STATUS_SUCCESSFUL } -> android.app.DownloadManager.STATUS_SUCCESSFUL
        allFinished -> android.app.DownloadManager.STATUS_FAILED
        states.any { it.status == android.app.DownloadManager.STATUS_RUNNING } -> android.app.DownloadManager.STATUS_RUNNING
        states.any { it.status == android.app.DownloadManager.STATUS_PAUSED } -> android.app.DownloadManager.STATUS_PAUSED
        else -> android.app.DownloadManager.STATUS_PENDING
    }
    return DownloadUiState(status, downloaded, if (knownTotals > 0L) knownTotals else -1L)
}

@Composable
fun DownloadsScreen(movies: List<Movie>, store: Store, onRemove: (Int) -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Text(
            "Downloads",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 22.dp, top = 18.dp, bottom = 22.dp)
        )
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF1C1C1C)).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Downloads", color = Color(0xFFE5E5E5), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(7.dp))
            Text("• Managed by Android", color = Color(0xFFAAAAAA), fontSize = 14.sp)
        }

        if (movies.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Downloaded titles appear here",
                    color = Color(0xFF888888),
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 18.dp)
            ) {
                items(movies, key = { it.id }) { movie ->
                    val episodeRequestIds = store.episodeDownloadRequestIds(movie.id)
                    val requestIds = if (movie.series && episodeRequestIds.isNotEmpty()) episodeRequestIds else listOf(store.downloadRequestId(movie.id))
                    var state by remember(movie.id, requestIds) {
                        mutableStateOf(aggregateDownloadStates(requestIds.map { readDownloadState(context, it) }))
                    }
                    LaunchedEffect(movie.id, requestIds) {
                        while (true) {
                            val current = requestIds.map { readDownloadState(context, it) }
                            state = aggregateDownloadStates(current)
                            if (current.isNotEmpty() && current.all {
                                it.status == android.app.DownloadManager.STATUS_SUCCESSFUL ||
                                    it.status == android.app.DownloadManager.STATUS_FAILED
                            }) break
                            delay(700)
                        }
                    }
                    val complete = state.status == android.app.DownloadManager.STATUS_SUCCESSFUL
                    val failed = state.status == android.app.DownloadManager.STATUS_FAILED
                    val progressPercent = if (state.totalBytes > 0L) {
                        (state.downloadedBytes.coerceAtLeast(0L).toDouble() * 100.0 / state.totalBytes.toDouble()).coerceIn(0.0, 100.0)
                    } else 0.0
                    val percent = progressPercent.toInt()
                    val progressLabel = String.format(Locale.US, "%.1f%%", progressPercent)
                    val downloadedLabel = if (state.downloadedBytes > 0L && state.totalBytes > 0L) {
                        String.format(Locale.US, "%.1f / %.1f MB", state.downloadedBytes / 1_048_576.0, state.totalBytes / 1_048_576.0)
                    } else if (state.downloadedBytes > 0L) {
                        String.format(Locale.US, "%.1f MB downloaded", state.downloadedBytes / 1_048_576.0)
                    } else ""
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = movie.poster,
                            contentDescription = movie.title,
                            modifier = Modifier.size(width = 112.dp, height = 82.dp).clip(RoundedCornerShape(9.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            Modifier.weight(1f).padding(start = 15.dp, end = 10.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(movie.title.trim().lowercase(Locale.ROOT).split(Regex("\\s+")).joinToString(" ") { word -> word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() } }, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                            Spacer(Modifier.height(5.dp))
                            val sizeLabel = if (state.totalBytes > 0L) {
                                String.format(Locale.US, "%.2f GB", state.totalBytes / 1_073_741_824.0)
                            } else movie.length
                            val statusLabel = when {
                                complete -> "Downloaded"
                                failed -> "Download failed"
                                state.status == android.app.DownloadManager.STATUS_RUNNING -> "Downloading • $progressLabel"
                                else -> "Waiting to download"
                            }
                            Text(
                                listOf(downloadedLabel, sizeLabel, statusLabel).filter { it.isNotBlank() }.distinct().joinToString(" • "),
                                color = Color(0xFFAAAAAA),
                                fontSize = 13.sp,
                                maxLines = 2
                            )
                            if (!complete && !failed && state.status == android.app.DownloadManager.STATUS_RUNNING) {
                                Spacer(Modifier.height(8.dp))
                                Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF444444))) {
                                    Box(
                                        Modifier.fillMaxWidth(percent / 100f).height(4.dp)
                                            .clip(RoundedCornerShape(4.dp)).background(Red)
                                    )
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                Modifier.size(42.dp).clip(CircleShape)
                                    .background(if (complete) Color(0xFF183B27) else Color(0xFF242424)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (complete) {
                                    Icon(Icons.Filled.Check, contentDescription = "Downloaded", tint = Color(0xFF55D887), modifier = Modifier.size(25.dp))
                                } else if (failed) {
                                    Icon(Icons.Filled.Close, contentDescription = "Download failed", tint = Color(0xFFFF7777), modifier = Modifier.size(22.dp))
                                } else {
                                    Text(if (state.status == android.app.DownloadManager.STATUS_RUNNING) progressLabel else "…", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(
                                onClick = {
                                    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                                    val unfinishedIds = requestIds.distinct().filter { requestId ->
                                        val status = readDownloadState(context, requestId).status
                                        status == android.app.DownloadManager.STATUS_PENDING ||
                                            status == android.app.DownloadManager.STATUS_RUNNING ||
                                            status == android.app.DownloadManager.STATUS_PAUSED
                                    }
                                    if (unfinishedIds.isNotEmpty()) {
                                        runCatching { manager.remove(*unfinishedIds.toLongArray()) }
                                    }
                                    // Clear saved request IDs, but never delete completed files.
                                    store.saveDownloadRequestId(movie.id, -1L)
                                    store.saveEpisodeDownloadRequestIds(movie.id, emptyList())
                                    onRemove(movie.id)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove from Downloads", tint = Color(0xFFBBBBBB), modifier = Modifier.size(21.dp))
                            }
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF222222)))
                }
            }
        }
    }
}

@Composable
fun TitleGrid(title: String, list: List<Movie>, empty: String, onOpen: (Int) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(14.dp))
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(empty, color = Grey, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(32.dp))
            }
        } else {
            PosterGrid(list, onOpen)
        }
    }
}

@Composable
fun PosterGrid(list: List<Movie>, onOpen: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(list) { m -> Poster(m, Modifier.fillMaxWidth().aspectRatio(0.68f)) { onOpen(m.id) } }
    }
}

@Composable
fun SearchScreen(onOpen: (Int) -> Unit) {
    var q by rememberSaveable { mutableStateOf("") }
    // Coming Soon titles belong only in New & Hot until they are published.
    val result = MOVIES.filter { movie ->
        q.isBlank() ||
            movie.title.contains(q.trim(), ignoreCase = true) ||
            movie.genre.contains(q.trim(), ignoreCase = true) ||
            movie.director.name.contains(q.trim(), ignoreCase = true) ||
            movie.cast.any { person -> person.name.contains(q.trim(), ignoreCase = true) } ||
            movie.langs.any { language -> language.contains(q.trim(), ignoreCase = true) } ||
            movie.year.contains(q.trim(), ignoreCase = true)
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = q,
            onValueChange = { q = it },
            singleLine = true,
            placeholder = { Text("Search title, actor, director, language or genre", color = Grey) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Grey) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Red, unfocusedBorderColor = Color(0xFF333333),
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedContainerColor = Color(0xFF2A2A2A), unfocusedContainerColor = Color(0xFF2A2A2A),
                cursorColor = Red
            ),
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 16.dp)
        )
        Text(
            if (q.isBlank()) "Top searches" else "Results",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 20.dp, bottom = 0.dp)
        )
        if (result.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No results", color = Grey) }
        } else {
            PosterGrid(result, onOpen)
        }
    }
}

@Composable
fun NewHotScreen(onOpen: (Int) -> Unit) {
    val now = System.currentTimeMillis()
    val twoDaysMs = 2L * 24L * 60L * 60L * 1000L
    val items = MOVIES.filter { movie ->
        !movie.series && (movie.comingSoon ||
            (movie.newHotPublishedAtMillis > 0L && now - movie.newHotPublishedAtMillis in 0L..twoDaysMs))
    }.sortedByDescending { maxOf(it.newHotPublishedAtMillis, it.uploadedAtMillis) }.take(1)
    LazyColumn(Modifier.fillMaxSize()) {
        item { Text("New & Hot", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(14.dp)) }
        if (items.isEmpty()) {
            item { Text("No upcoming movies right now.", color = Grey, modifier = Modifier.padding(16.dp)) }
        }
        items(items, key = { it.firestoreId.ifBlank { it.id.toString() } }) { m ->
            Column(Modifier.padding(horizontal = 14.dp).padding(bottom = 22.dp)) {
                Box(
                    Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(8.dp)).background(m.color).clickable { onOpen(m.id) }
                ) {
                    val bannerArtwork = if (m.comingSoon) m.comingSoonBannerImage else m.poster
                    if (bannerArtwork.isNotEmpty()) {
                        PosterLoadingAsyncImage(model = bannerArtwork, contentDescription = m.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(), accent = m.color)
                    }
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colorStops = arrayOf(0.5f to Color.Transparent, 1f to Color(0xCC000000)))))
                    Text(m.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.BottomStart).padding(12.dp))
                }
                Column(Modifier.padding(top = 10.dp)) {
                    Text(if (m.comingSoon) "Coming ${m.releaseDate}" else "Recently released", color = Grey, fontSize = 12.sp)
                    Text("${m.genre} • ${m.year}", color = Color(0xFFCCCCCC), fontSize = 13.sp, modifier = Modifier.padding(top = 3.dp))
                }
            }
        }
    }
}
// ---------------------------------------------------------------- details

@Composable
fun DetailScreen(
    m: Movie,
    inList: Boolean,
    downloaded: Boolean,
    onBack: () -> Unit,
    onPlay: (Boolean, Episode?) -> Unit,
    onList: () -> Unit,
    onDownload: () -> Unit,
    onOpen: (Int) -> Unit,
    onShare: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(240.dp).background(m.color)) {
            val detailArtwork = m.detailsBannerImage
            if (detailArtwork.isNotBlank()) {
                DemoAsyncImage(model = detailArtwork, contentDescription = "${m.title} banner", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(), accent = m.color, compactTopRight = true)
            } else {
                PlayMaxDemoPlaceholder(m.color, Modifier.fillMaxSize(), compactTopRight = true)
            }
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colorStops = arrayOf(0f to Color(0x66000000), 0.4f to Color.Transparent, 1f to Bg))))
            IconButton(
                onClick = onBack,
                // Keep the back button below the Android status bar so it remains easy to tap.
                modifier = Modifier.statusBarsPadding().padding(10.dp).size(40.dp).clip(CircleShape).background(Color(0x88000000))
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) }
            Box(
                Modifier.align(Alignment.Center).size(64.dp).clip(CircleShape).background(Color(0x66000000))
                    .border(2.dp, Color.White, CircleShape).clickable { onPlay(false, m.episodes.firstOrNull()) },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(38.dp)) }
        }
        Column(Modifier.padding(horizontal = 14.dp)) {
            Text(m.title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Row(Modifier.padding(top = 8.dp, bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${m.match}% MATCH",
                    color = Color(0xFF46D369),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    modifier = Modifier.clip(RoundedCornerShape(5.dp))
                        .background(Color(0x2228C76F))
                        .border(0.7.dp, Color(0x6646D369), RoundedCornerShape(5.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                )
                Text(m.year, color = Grey, fontSize = 13.sp)
                Text(m.rating, color = Grey, fontSize = 11.sp, modifier = Modifier.border(1.dp, Color(0xFF777777)).padding(horizontal = 5.dp))
                Text(m.length, color = Grey, fontSize = 13.sp)
                Text("HD", color = Grey, fontSize = 10.sp, modifier = Modifier.border(1.dp, Color(0xFF777777)).padding(horizontal = 4.dp))
            }
            FilledButton("Play", Icons.Filled.PlayArrow, Color.White, Color.Black, Modifier.fillMaxWidth()) { onPlay(false, m.episodes.firstOrNull()) }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledButton(
                    if (downloaded) "Downloaded" else "Download",
                    if (downloaded) Icons.Filled.Check else Icons.Filled.Download,
                    Color(0xFF2A2A2A), Color.White, Modifier.weight(1f), onDownload
                )
                FilledButton("Trailer", Icons.Filled.Movie, Color(0xFF2A2A2A), Color.White, Modifier.weight(1f)) { onPlay(true, null) }
            }
            Text(m.desc, color = Color(0xFFDDDDDD), fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 16.dp, bottom = 14.dp))
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.clickable { onList() }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (inList) Icons.Filled.Check else Icons.Filled.Add, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(if (inList) "In My list" else "Add to My list", color = Color.White, fontSize = 14.sp)
                }
                Row(Modifier.clickable { onShare() }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Share, contentDescription = "Share", tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Share", color = Color.White, fontSize = 14.sp)
                }
            }

            if (m.series) {
                val orderedEpisodes = m.episodes.sortedWith(compareBy<Episode> { it.season }.thenBy { it.number })
                val seasons = orderedEpisodes.map { it.season }.distinct().sorted()
                var selectedSeason by rememberSaveable(m.id) {
                    mutableIntStateOf(seasons.firstOrNull() ?: 1)
                }
                SubHeading("Seasons")
                if (seasons.isEmpty()) {
                    Text("No episodes available yet.", color = Grey, fontSize = 13.sp)
                } else {
                    // Season selectors stay side by side; tapping one reveals its
                    // episodes vertically below, inside this same series details page.
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        seasons.forEach { season ->
                            val selected = selectedSeason == season
                            Box(
                                Modifier.clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) Red else Color(0xFF242424))
                                    .border(1.dp, if (selected) Red else Color(0xFF444444), RoundedCornerShape(8.dp))
                                    .clickable { selectedSeason = season }
                                    .padding(horizontal = 20.dp, vertical = 11.dp)
                            ) {
                                Text(
                                    "Season $season",
                                    color = Color.White,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                    orderedEpisodes.filter { it.season == selectedSeason }.forEach { ep ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onPlay(false, ep) }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.width(128.dp).height(72.dp).clip(RoundedCornerShape(6.dp)).background(m.color)
                                    .then(if (ep.url.isNotBlank()) Modifier.clickable { onPlay(false, ep) } else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                val episodeArtwork = ep.poster.ifBlank {
                                    m.continueWatchingImage.ifBlank {
                                        m.poster.ifBlank {
                                            m.detailsBannerImage.ifBlank { m.homeBannerImage.ifBlank { m.bannerImage } }
                                        }
                                    }
                                }
                                if (episodeArtwork.isNotBlank()) {
                                    DemoAsyncImage(
                                        model = episodeArtwork,
                                        contentDescription = "${ep.title} thumbnail",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        accent = m.color,
                                        compactTopLeft = true
                                    )
                                }
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Play ${ep.title}", tint = Color.White)
                            }
                            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                                Text("Episode ${ep.number}: ${ep.title}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(if (ep.url.isNotBlank()) "Season $selectedSeason" else "Season $selectedSeason • Video link pending", color = Grey, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            }

            SubHeading("Director")
            PersonItem(m.director)

            SubHeading("Cast")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                m.cast.forEach { PersonItem(it) }
            }

            if (m.genre.isNotBlank()) Text("Genres: ${m.genre.split(",").map { it.trim() }.filter { it.isNotBlank() }.distinctBy { it.lowercase(Locale.ROOT) }.joinToString(", ")}", color = Grey, fontSize = 12.sp, modifier = Modifier.padding(top = 18.dp))
            if (m.langs.isNotEmpty()) Text("Languages: ${m.langs.distinctBy { it.trim().lowercase(Locale.ROOT) }.joinToString(", ")}", color = Grey, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))

            SubHeading("More like this")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MOVIES.filter { it.id != m.id }) { o -> Poster(o, Modifier.width(108.dp).height(160.dp)) { onOpen(o.id) } }
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
fun SubHeading(text: String) {
    Text(text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp, bottom = 10.dp))
}

@Composable
fun PersonItem(p: Person) {
    Column(Modifier.width(78.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(p, 64.dp)
        Text(p.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, lineHeight = 14.sp, modifier = Modifier.padding(top = 7.dp))
        Text(p.role, color = Grey, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------- player



/** Reads the source's advertised filename without downloading the media body. */
private suspend fun fetchPlayMaxSourceFilename(url: String, headers: Map<String, String>): String? =
    withContext(Dispatchers.IO) {
        fun filenameFrom(connection: HttpURLConnection): String? {
            val disposition = connection.getHeaderField("Content-Disposition").orEmpty()
            val encoded = Regex("(?i)filename\\*=UTF-8''([^;]+)").find(disposition)?.groupValues?.getOrNull(1)
            val plain = Regex("(?i)filename\\s*=\\s*\\\"?([^;\\\"]+)").find(disposition)?.groupValues?.getOrNull(1)
            val value = encoded ?: plain ?: return null
            return runCatching { java.net.URLDecoder.decode(value.trim().trim('"'), "UTF-8") }
                .getOrNull()?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
        }
        var result: String? = null
        for (method in listOf("HEAD", "GET")) {
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                instanceFollowRedirects = true
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Range", "bytes=0-0")
                headers.forEach { (name, value) -> setRequestProperty(name, value) }
            }
            try {
                val status = connection.responseCode
                if (status in 200..299 || status == 206) result = filenameFrom(connection)
                if (result != null) break
            } catch (_: Exception) {
                // Try the next lightweight header request; the actual download remains untouched.
            } finally {
                connection.disconnect()
            }
        }
        result
    }

// Resolve direct media URLs and common video-host wrapper pages.
// Host-specific formats can be added here without changing the Admin App.
private suspend fun resolvePlayMaxStream(source: String): Pair<String, Map<String, String>> =
    withContext(Dispatchers.IO) {
        val trimmed = source.trim()
        require(trimmed.startsWith("https://", true) || trimmed.startsWith("http://", true)) {
            "Invalid video URL: enter a full http:// or https:// link"
        }
        val parsed = URL(trimmed)
        val userAgent = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36"
        val baseHeaders = mapOf(
            "User-Agent" to userAgent,
            "Referer" to "${parsed.protocol}://${parsed.host}/"
        )
        val mediaPattern = Regex("""(?i)\.(mp4|m4v|mkv|webm|mov|ts|m3u8|mpd)(?:$|\?)""")
        if (mediaPattern.containsMatchIn(parsed.path)) return@withContext trimmed to baseHeaders

        val connection = (parsed.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("User-Agent", userAgent)
            setRequestProperty("Accept", "text/html,application/json,video/*,application/vnd.apple.mpegurl,application/dash+xml,application/octet-stream,*/*")
            setRequestProperty("Referer", "${parsed.protocol}://${parsed.host}/")
        }
        try {
            val status = connection.responseCode
            require(status in 200..299) { "Video link HTTP $status" }
            val finalUrl = connection.url
            val type = connection.contentType.orEmpty().substringBefore(';').trim().lowercase(Locale.ROOT)
            val finalPath = runCatching { URL(finalUrl.toString()).path }.getOrDefault(parsed.path)
            val disposition = connection.getHeaderField("Content-Disposition").orEmpty()
            val isMediaType = type.startsWith("video/") || type.startsWith("audio/") ||
                type.contains("mpegurl") || type.contains("dash+xml")
            val isMediaPath = mediaPattern.containsMatchIn(finalPath) || mediaPattern.containsMatchIn(disposition)
            if (isMediaType || isMediaPath) {
                return@withContext finalUrl.toString() to mapOf("User-Agent" to userAgent, "Referer" to trimmed)
            }

            // Read only a bounded HTML/JSON response; never download the video body into memory.
            val body = connection.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (total < 512 * 1024) {
                    val count = input.read(buffer, 0, minOf(buffer.size, 512 * 1024 - total))
                    if (count <= 0) break
                    out.write(buffer, 0, count)
                    total += count
                }
                out.toString(Charsets.UTF_8.name())
            }
            val looksLikeHtml = type.contains("text/html") ||
                body.trimStart().startsWith("<") ||
                type.contains("json") || body.trimStart().startsWith("{")
            if (!looksLikeHtml) {
                if (type == "application/octet-stream" || type.isBlank()) {
                    return@withContext finalUrl.toString() to mapOf("User-Agent" to userAgent, "Referer" to trimmed)
                }
                throw IllegalStateException("Unsupported video response type: ${type.ifBlank { "unknown" }}")
            }

            fun cleanCandidate(raw: String?): String? {
                val value = raw?.trim()?.replace("&amp;", "&")?.replace("&#x26;", "&")
                    ?.trim('"', '\'', ' ')
                    ?.takeIf { it.isNotBlank() && !it.startsWith("javascript:", true) && !it.startsWith("data:", true) }
                    ?: return null
                return runCatching { URL(finalUrl, value).toString() }.getOrNull()
            }

            val candidates = mutableListOf<String>()
            // StreamTG and similar hosts that expose a JSON page-data script.
            Regex("""(?is)<script[^>]*id=["']page-data["'][^>]*>(.*?)</script>""")
                .find(body)?.groupValues?.get(1)?.let { rawJson ->
                    runCatching {
                        val json = JSONObject(rawJson.trim())
                        listOf("downloadUrl", "videoUrl", "video_url", "file", "src", "url")
                            .forEach { key -> cleanCandidate(json.optString(key).takeIf { it.isNotBlank() })?.let(candidates::add) }
                    }
                }
            // Common HTML player tags and social/video metadata.
            val htmlPatterns = listOf(
                Regex("""(?is)<source[^>]+src=["']([^"']+)["']"""),
                Regex("""(?is)<video[^>]+src=["']([^"']+)["']"""),
                Regex("""(?is)<meta[^>]+(?:property|name)=["'](?:og:video(?::url)?|twitter:player:stream)["'][^>]+content=["']([^"']+)["']"""),
                Regex("""(?is)<meta[^>]+content=["']([^"']+)["'][^>]+(?:property|name)=["'](?:og:video(?::url)?|twitter:player:stream)["']""")
            )
            htmlPatterns.forEach { pattern ->
                pattern.findAll(body).forEach { match ->
                    cleanCandidate(match.groupValues.getOrNull(1))?.let(candidates::add)
                }
            }
            // Common JavaScript/JSON player configuration keys.
            val jsonPatterns = listOf(
                Regex("""(?i)["'](?:downloadUrl|videoUrl|video_url|file|src|hls|dash)["']\s*:\s*["']([^"']+)["']"""),
                Regex("""(?i)\b(?:file|src|videoUrl|downloadUrl)\s*:\s*["']([^"']+)["']""")
            )
            jsonPatterns.forEach { pattern ->
                pattern.findAll(body).forEach { match ->
                    cleanCandidate(match.groupValues.getOrNull(1))?.let(candidates::add)
                }
            }

            val direct = candidates.firstOrNull { candidate ->
                mediaPattern.containsMatchIn(runCatching { URL(candidate).path }.getOrDefault(candidate))
            } ?: candidates.firstOrNull()
            if (direct != null) {
                return@withContext direct to mapOf("User-Agent" to userAgent, "Referer" to finalUrl.toString())
            }

            throw IllegalStateException(
                "This hosting page did not expose a playable video URL. It may require JavaScript, login, or a host-specific resolver."
            )
        } finally {
            connection.disconnect()
        }
    }

private val SPEEDS = listOf(1f, 1.25f, 1.5f, 2f, 0.75f)
private val SUB_SIZES = listOf("Small" to 0.8f, "Medium" to 1.1f, "Large" to 1.5f)
private val QUALITIES = listOf("Auto" to Int.MAX_VALUE, "1080p" to 1080, "720p" to 720, "480p" to 480)

@Composable
fun PlayerScreen(m: Movie, trailer: Boolean, episode: Episode?, store: Store, onNext: () -> Unit, onExit: () -> Unit) {
    val ctx = LocalContext.current
    val activity = ctx as ComponentActivity

    // Player-only brightness: restore the exact previous window setting on exit.
    DisposableEffect(Unit) {
        val originalScreenBrightness = activity.window.attributes.screenBrightness
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val controller = WindowInsetsControllerCompat(activity.window, activity.window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            val restoredAttrs = activity.window.attributes
            restoredAttrs.screenBrightness = originalScreenBrightness
            activity.window.attributes = restoredAttrs
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller.show(WindowInsetsCompat.Type.systemBars())
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val streamUrl = if (trailer) m.trailerUrl else (episode?.url ?: m.url)
    val playbackTitle = episode?.title ?: m.title
    val playbackProgressKey = progressKey(m, episode)
    val player = remember(m.id, episode?.id, trailer, streamUrl) {
        val http = DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(true)
        ExoPlayer.Builder(ctx, DefaultRenderersFactory(ctx)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)
            .setEnableDecoderFallback(true))
            .setMediaSourceFactory(DefaultMediaSourceFactory(http))
            .setSeekBackIncrementMs(10_000)
            .setSeekForwardIncrementMs(10_000)
            .build()
    }

    DisposableEffect(player, activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) player.pause()
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    var isPlaying by remember { mutableStateOf(false) }
    var resolvingStream by remember(m.id, episode?.id, trailer, streamUrl) { mutableStateOf(true) }
    var retryStream by remember(m.id, episode?.id, trailer, streamUrl) { mutableIntStateOf(0) }
    var firstFrameRendered by remember(m.id, episode?.id, trailer, streamUrl) { mutableStateOf(false) }
    var playerError by remember(m.id, episode?.id, trailer, streamUrl) { mutableStateOf<String?>(null) }
    LaunchedEffect(streamUrl, retryStream) {
        resolvingStream = true
        playerError = null
        firstFrameRendered = false
        try {
            if (streamUrl.isBlank()) {
                throw IllegalStateException(if (trailer) "Trailer direct video URL is not set for this title" else "Video URL is empty")
            }
            val (resolvedUrl, headers) = resolvePlayMaxStream(streamUrl)
            val http = DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setDefaultRequestProperties(headers)
            player.setMediaSource(DefaultMediaSourceFactory(http).createMediaSource(MediaItem.fromUri(resolvedUrl)))
            if (!trailer) {
                val saved = store.pos(playbackProgressKey)
                if (saved > 0) player.seekTo(saved)
            }
            player.prepare()
            player.playWhenReady = true
        } catch (e: Exception) {
            val root = generateSequence(e as Throwable?) { it.cause }.lastOrNull() ?: e
            playerError = when (root) {
                is UnknownHostException -> "Video server cannot be reached (DNS error). The hosting domain may be offline or unavailable."
                is SocketTimeoutException -> "Video server took too long to respond. Please try again later."
                is IOException -> "Network error while opening the video link: ${root.message ?: "connection failed"}"
                else -> e.message?.takeIf { it.isNotBlank() } ?: "Unable to resolve video URL"
            }
            Log.e("PLAY_MAX_PLAYER", "Stream resolution failed for $playbackTitle: ${streamUrl.substringBefore('?')}", e)
        } finally {
            resolvingStream = false
        }
    }

    var pos by remember { mutableLongStateOf(0L) }
    var dur by remember { mutableLongStateOf(0L) }
    var tracks by remember { mutableStateOf(Tracks.EMPTY) }
    var autoAudioSelectionDone by remember(streamUrl) { mutableStateOf(false) }
    var showCtl by remember { mutableStateOf(true) }
    var locked by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    var screenSizePanel by remember { mutableStateOf(false) }
    var screenSizeMode by rememberSaveable(m.id) { mutableIntStateOf(2) }
    var touch by remember { mutableIntStateOf(0) }
    var speedIdx by remember { mutableIntStateOf(0) }
    var subSizeIdx by remember { mutableIntStateOf(1) }
    var maxH by remember { mutableIntStateOf(Int.MAX_VALUE) }
    var textOff by remember { mutableStateOf(false) }
    var seeking by remember { mutableStateOf(false) }
    var seekValue by remember { mutableStateOf(0f) }
    var dtap by remember { mutableIntStateOf(0) }
    var dtapTick by remember { mutableIntStateOf(0) }
    var adjustmentLabel by remember { mutableStateOf("") }
    var adjustmentValue by remember { mutableIntStateOf(0) }
    var adjustmentTick by remember { mutableIntStateOf(0) }
    var activeAdjustment by remember { mutableStateOf("") }
    LaunchedEffect(adjustmentTick) {
        if (activeAdjustment.isNotEmpty()) {
            delay(1800)
            activeAdjustment = ""
        }
    }
    val audioManager = remember(ctx) { ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    var brightnessLevel by remember { mutableStateOf(0.5f) }
    var volumeLevel by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        val screenBrightness = activity.window.attributes.screenBrightness
        brightnessLevel = if (screenBrightness < 0f) 0.5f else screenBrightness
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        volumeLevel = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onTracksChanged(t: Tracks) { tracks = t }
            override fun onRenderedFirstFrame() { firstFrameRendered = true }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                val details = generateSequence(error as Throwable?) { it.cause }
                    .take(6)
                    .mapNotNull { cause ->
                        when (cause) {
                            is androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException ->
                                "HTTP ${cause.responseCode}"
                            is androidx.media3.datasource.HttpDataSource.InvalidContentTypeException ->
                                "Unsupported content type: ${cause.contentType}"
                            else -> cause.message?.takeIf { it.isNotBlank() && it != error.message }
                        }
                    }
                    .distinct()
                    .joinToString(" • ")
                val rootCause = generateSequence(error as Throwable?) { it.cause }.lastOrNull()
                val readableError = if (rootCause is NullPointerException) {
                    "The hosting page returned an invalid or unsupported video stream. Use a direct MP4/HLS/DASH video URL or a supported host link."
                } else {
                    details.ifBlank { error.message ?: "Unknown source error" }
                }
                playerError = listOf(error.errorCodeName, readableError)
                    .filter { it.isNotBlank() }.joinToString(": ")
                Log.e("PLAY_MAX_PLAYER", "Playback failed for movieId=${m.id}, title=$playbackTitle, code=${error.errorCodeName}, uri=${streamUrl.substringBefore('?')}", error)
                firstFrameRendered = false
                showCtl = true
            }
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) showCtl = true
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            if (!trailer) {
                val d = player.duration
                val p = player.currentPosition
                if (d > 0) {
                    store.saveProgress(playbackProgressKey, if (p > d * 0.95) 0L else p, d)
                }
            }
            player.release()
        }
    }

    // Prefer Telugu once when this media item's audio tracks become available.
    // The one-shot flag prevents later track updates from overriding a manual choice.
    LaunchedEffect(streamUrl, tracks) {
        if (autoAudioSelectionDone) return@LaunchedEffect
        val audioGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
        if (audioGroups.isEmpty()) return@LaunchedEffect
        val teluguTrack = audioGroups.asSequence()
            .flatMap { group -> (0 until group.length).asSequence().map { index -> group to index } }
            .firstOrNull { (group, index) ->
                group.isTrackSupported(index) && isTeluguAudio(group.getTrackFormat(index))
            }
        autoAudioSelectionDone = true
        if (teluguTrack != null) player.pick(teluguTrack.first, teluguTrack.second)
    }

    LaunchedEffect(player) {
        while (true) {
            if (!seeking) pos = player.currentPosition
            dur = player.duration.coerceAtLeast(0)
            delay(400)
        }
    }

    LaunchedEffect(showCtl, isPlaying, panel, touch) {
        if (showCtl && isPlaying && !panel) {
            delay(3200)
            showCtl = false
        }
    }

    LaunchedEffect(dtapTick) {
        if (dtapTick > 0) {
            delay(500)
            dtap = 0
        }
    }
    LaunchedEffect(adjustmentTick) {
        if (adjustmentTick > 0) {
            delay(900)
            adjustmentLabel = ""
        }
    }

    BackHandler {
        if (screenSizePanel) screenSizePanel = false else if (panel) panel = false else onExit()
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black).pointerInput(locked, panel, screenSizePanel) {
            detectTapGestures(
                onTap = {
                    if (!panel && !screenSizePanel) {
                        activeAdjustment = ""
                        showCtl = !showCtl
                        touch++
                    }
                },
                onDoubleTap = { offset ->
                    if (!locked && !panel && !screenSizePanel) {
                        val left = offset.x < size.width / 2f
                        if (left) player.seekBack() else player.seekForward()
                        dtap = if (left) -1 else 1
                        dtapTick++
                    }
                }
            )
        }
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { c ->
                PlayerView(c).apply {
                    useController = false
                    this.player = player
                }
            },
            update = { v ->
                // AndroidView may retain its View when Next Episode changes the player.
                // Always attach the current ExoPlayer instance to the retained PlayerView.
                if (v.player !== player) v.player = player
                v.resizeMode = when (screenSizeMode) {
                    1 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    2 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    3 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
                v.subtitleView?.apply {
                    // Clean subtitle overlay: transparent box, readable outlined text, raised from bottom.
                    setApplyEmbeddedStyles(false)
                    setStyle(
                        CaptionStyleCompat(
                            android.graphics.Color.WHITE,
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                            CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
                            android.graphics.Color.BLACK,
                            null
                        )
                    )
                    // Keep one fixed subtitle baseline in Auto/Fit, Fill, Zoom and Stretch.
                    // Dynamic letterbox offsets made captions jump toward the centre in Auto.
                    setBottomPaddingFraction(0.17f)
                    setFractionalTextSize(SubtitleView.DEFAULT_TEXT_SIZE_FRACTION * SUB_SIZES[subSizeIdx].second * 1.12f)
                }
            }
        )
        // Keep the selected landscape banner visible until ExoPlayer renders the first video frame.
        // Fall back to the episode/movie poster for older catalogue entries without a banner.
        val playbackPoster = m.playerBannerImage.ifBlank { m.poster.ifBlank { m.detailsBannerImage.ifBlank { m.homeBannerImage } } }
        if (!firstFrameRendered && playbackPoster.isNotBlank()) {
            DemoAsyncImage(
                model = playbackPoster,
                contentDescription = "${m.title} poster",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().background(Color.Black),
                accent = m.color
            )
        }
        if (playerError != null) {
            Column(
                Modifier.align(Alignment.Center).padding(24.dp)
                    .clip(RoundedCornerShape(12.dp)).background(Color(0xE6000000)).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Unable to play this video", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(playerError ?: "Playback error", color = Color(0xFFCCCCCC), fontSize = 12.sp, maxLines = 3, modifier = Modifier.padding(top = 8.dp, bottom = 14.dp))
                FilledButton("Retry", Icons.Filled.PlayArrow, Color.White, Color.Black, Modifier.fillMaxWidth()) {
                    playerError = null
                    firstFrameRendered = false
                    retryStream++
                }
            }
        }

        // Vertical swipe adjusts only the rail on the touched half; it never reveals player controls.
        Box(
            Modifier.fillMaxSize().pointerInput(locked, panel, screenSizePanel) {
                var side = 0
                detectVerticalDragGestures(
                    onDragStart = { point ->
                        side = if (point.x < size.width / 2f) -1 else 1
                        if (!locked && !panel && !screenSizePanel) {
                            showCtl = false
                            activeAdjustment = if (side < 0) "Brightness" else "Volume"
                            adjustmentTick++
                        }
                    },
                    onVerticalDrag = { change, dragAmount ->
                        if (!locked && !panel && !screenSizePanel) {
                            change.consume()
                            showCtl = false
                            activeAdjustment = if (side < 0) "Brightness" else "Volume"
                            val step = (-dragAmount / size.height.toFloat()).coerceIn(-0.08f, 0.08f)
                            if (side < 0) {
                                val attrs = activity.window.attributes
                                val current = if (attrs.screenBrightness < 0f) 0.5f else attrs.screenBrightness
                                val next = (current + step * 2.2f).coerceIn(0.02f, 1f)
                                attrs.screenBrightness = next
                                activity.window.attributes = attrs
                                brightnessLevel = next
                            } else {
                                val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                val next = (currentVolume + (step * maxVolume * 2.2f)).toInt().coerceIn(0, maxVolume)
                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
                                volumeLevel = next.toFloat() / maxVolume
                            }
                            adjustmentTick++
                        }
                    }
                )
            }
        )
        // No popup percentage panel: the persistent white side rails show levels.

        // Double tap indicator
        if (dtap != 0) {
            Column(
                Modifier.align(if (dtap < 0) Alignment.CenterStart else Alignment.CenterEnd)
                    .padding(horizontal = 60.dp)
                    .clip(CircleShape).background(Color(0x44FFFFFF)).padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(if (dtap < 0) Icons.Filled.Replay10 else Icons.Filled.Forward10, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                Text("10 seconds", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Fixed, separate side rails: brightness on the far left, volume on the far right.
        Box(Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = !showCtl && activeAdjustment == "Brightness" && !panel && !screenSizePanel,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(Modifier.width(8.dp).height(142.dp).clip(CircleShape).background(Color(0x66888888))) {
                        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            .fillMaxHeight(brightnessLevel.coerceIn(0.02f, 1f))
                            .clip(CircleShape).background(Color.White))
                    }
                    Icon(Icons.Filled.WbSunny, contentDescription = "Brightness", tint = Color.White, modifier = Modifier.size(25.dp))
                }
            }
            AnimatedVisibility(
                visible = !showCtl && activeAdjustment == "Volume" && !panel && !screenSizePanel,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 14.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(Modifier.width(8.dp).height(142.dp).clip(CircleShape).background(Color(0x66888888))) {
                        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            .fillMaxHeight(volumeLevel.coerceIn(0.02f, 1f))
                            .clip(CircleShape).background(Color.White))
                    }
                    Icon(Icons.Filled.VolumeUp, contentDescription = "Volume", tint = Color.White, modifier = Modifier.size(25.dp))
                }
            }
        }

        // PLAY MAX reference player layout supplied by the user.
        AnimatedVisibility(visible = showCtl && !locked && !panel, enter = fadeIn(), exit = fadeOut()) {
            Box(Modifier.fillMaxSize()) {
                // Reference-matched header: back, title/episode, lock and settings.
                Row(
                    Modifier.align(Alignment.TopCenter).fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0x99000000), Color.Transparent)))
                        .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onExit, modifier = Modifier.size(42.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(m.title.lowercase().replaceFirstChar { it.titlecase() }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        if (episode != null && !trailer) {
                            Text("S${episode.season}:E${episode.number} • ${episode.title.lowercase().replaceFirstChar { it.titlecase() }}", color = Color(0xFFCCCCCC), fontSize = 14.sp, maxLines = 1)
                        }
                    }
                    IconButton(onClick = { locked = true; showCtl = false }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = "Lock player controls", tint = Color.White, modifier = Modifier.size(25.dp))
                    }
                    IconButton(onClick = { panel = true; showCtl = true; touch++ }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Filled.Tune, contentDescription = "Player settings", tint = Color.White, modifier = Modifier.size(27.dp))
                    }
                }

                // Large centred 10-second rewind / play-pause / forward controls.
                Row(
                    Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(68.dp)
                ) {
                    IconButton(onClick = { player.seekBack(); touch++ }, modifier = Modifier.size(64.dp)) {
                        Icon(Icons.Filled.Replay10, contentDescription = "Rewind 10 seconds", tint = Color.White, modifier = Modifier.size(58.dp))
                    }
                    Box(
                        Modifier.size(78.dp).clip(CircleShape).background(Color.White)
                            .clickable { if (player.isPlaying) player.pause() else player.play(); touch++ },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Play or pause",
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    IconButton(onClick = { player.seekForward(); touch++ }, modifier = Modifier.size(64.dp)) {
                        Icon(Icons.Filled.Forward10, contentDescription = "Forward 10 seconds", tint = Color.White, modifier = Modifier.size(58.dp))
                    }
                }

                // Progress bar and bottom action strip.
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6000000))))
                        .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(fmt(pos), color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(end = 8.dp))
                        Slider(
                            value = if (seeking) seekValue else if (dur > 0) pos.toFloat() / dur else 0f,
                            onValueChange = { seeking = true; seekValue = it; touch++ },
                            onValueChangeFinished = {
                                player.seekTo((seekValue * dur).toLong())
                                pos = (seekValue * dur).toLong()
                                seeking = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFE50914), activeTrackColor = Color(0xFFE50914),
                                inactiveTrackColor = Color(0xFF777777)
                            ),
                            track = { sliderState ->
                                SliderDefaults.Track(
                                    sliderState = sliderState,
                                    modifier = Modifier.height(3.dp),
                                    colors = SliderDefaults.colors(
                                        activeTrackColor = Color(0xFFE50914),
                                        inactiveTrackColor = Color(0xFF777777)
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f).height(24.dp)
                        )
                        Text(fmt(dur), color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
                    }

                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Reference-matched bottom row: Speed, Audio, Lock, Fit/Zoom.
                        PlayerAction(Icons.Filled.Speed, "Speed (${SPEEDS[speedIdx]}x)") {
                            speedIdx = (speedIdx + 1) % SPEEDS.size
                            player.setPlaybackSpeed(SPEEDS[speedIdx]); touch++
                        }
                        PlayerAction(Icons.Filled.Subtitles, "Audio & Subtitles") { panel = true; touch++ }
                        PlayerAction(Icons.Filled.Lock, "Lock") { locked = true; showCtl = false }
                        PlayerAction(Icons.Filled.Movie, "Fit / Zoom") { screenSizePanel = true; touch++ }
                        if (episode != null && !trailer) {
                            PlayerAction(Icons.Filled.SkipNext, "Next Ep.") { onNext() }
                        }
                    }
                }

            }
        }

        // Lock
        if (locked && showCtl) {
            Row(
                Modifier.align(Alignment.Center).clip(CircleShape).background(Color(0xAA000000))
                    .clickable { locked = false; touch++ }.padding(horizontal = 22.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.LockOpen, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Tap to unlock", color = Color.White, fontSize = 14.sp)
            }
        }

        if (screenSizePanel) {
            Column(
                Modifier.align(Alignment.CenterEnd).padding(end = 24.dp)
                    .width(220.dp).clip(RoundedCornerShape(16.dp))
                    .background(Color(0xF0181818)).border(1.dp, Color(0xFF444444), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Screen Size", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
                listOf("Fit (Auto)", "Fill", "Zoom", "Stretch").forEachIndexed { index, label ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                            .background(if (screenSizeMode == index) Red else Color(0xFF292929))
                            .clickable {
                                screenSizeMode = index
                                screenSizePanel = false
                                touch++
                            }.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        if (screenSizeMode == index) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White)
                    }
                }
            }
        }

        // Audio, subtitles, quality
        if (panel) {
            val audio = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
                .flatMap { group -> (0 until group.length).map { index -> Triple(group, index, group.getTrackFormat(index)) } }
                .sortedBy { (_, _, format) -> if (isTeluguAudio(format)) 0 else 1 }
            val text = tracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
            Box(Modifier.fillMaxSize().background(Color(0xF0000000)).clickable(enabled = false) {}) {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 18.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xF5222222), Color(0xF50A0A0A))))
                        .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(18.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Audio & Subtitles", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { panel = false }) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White) }
                    }
                    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(36.dp)) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            PanelHeader("Audio")
                            if (audio.isEmpty()) PanelOption("Default", true) {}
                            audio.forEach { (g, i, format) ->
                                val supported = g.isTrackSupported(i)
                                val label = audioLabel(format)
                                PanelOption(
                                    if (supported) label else "$label (Not supported on this device)",
                                    g.isTrackSelected(i),
                                    enabled = supported
                                ) {
                                    if (supported) {
                                        player.pick(g, i)
                                        panel = false
                                    }
                                }
                            }
                        }
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            PanelHeader("Subtitles")
                            PanelOption("Off", textOff || text.none { it.isSelected }) {
                                player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
                                textOff = true; panel = false
                            }
                            text.forEach { g ->
                                for (i in 0 until g.length) {
                                    PanelOption(subtitleLabel(g.getTrackFormat(i)), g.isTrackSelected(i) && !textOff) {
                                        player.pick(g, i); textOff = false; panel = false
                                    }
                                }
                            }
                            PanelHeader("Subtitle size")
                            SUB_SIZES.forEachIndexed { k, (label, _) ->
                                PanelOption(label, subSizeIdx == k) { subSizeIdx = k }
                            }
                        }
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            PanelHeader("Quality")
                            QUALITIES.forEach { (label, h) ->
                                PanelOption(label, maxH == h) {
                                    maxH = h
                                    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                                        .setMaxVideoSize(Int.MAX_VALUE, h).build()
                                    panel = false
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        Text(label, color = Color.White, fontSize = 14.sp, maxLines = 1, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PanelHeader(text: String) {
    Text(text, color = Color(0xFFE50914), fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp, bottom = 7.dp))
}

@Composable
fun PanelOption(label: String, selected: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) Color(0x33E50914) else Color(0x22111111))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(28.dp)) {
            if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = Red, modifier = Modifier.size(20.dp))
        }
        Text(label, color = if (!enabled) Color(0xFF777777) else if (selected) Color.White else Grey, fontSize = 15.sp)
    }
}

private fun ExoPlayer.pick(group: Tracks.Group, index: Int) {
    trackSelectionParameters = trackSelectionParameters.buildUpon()
        .setTrackTypeDisabled(group.type, false)
        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, index))
        .build()
}

private fun isTeluguAudio(f: Format): Boolean {
    val code = f.language.orEmpty().trim().lowercase(Locale.ROOT)
        .substringBefore('-').substringBefore('_')
    if (code == "te" || code == "tel") return true
    return f.label.orEmpty().contains("Telugu", ignoreCase = true)
}

private fun langName(f: Format): String {
    // Prefer the actual language metadata; container/encoder labels often contain uploader names.
    val code = f.language?.takeIf { it.isNotBlank() && !it.equals("und", true) }
    val fromCode = code?.let { Locale.forLanguageTag(it).getDisplayLanguage(Locale.ENGLISH) }
        ?.takeIf { it.isNotBlank() && !it.equals("und", true) }
    if (fromCode != null) return fromCode.replaceFirstChar { it.uppercase() }

    val raw = f.label.orEmpty()
    val known = listOf("Tamil", "Telugu", "English", "Hindi", "Malayalam", "Kannada")
    return known.firstOrNull { raw.contains(it, ignoreCase = true) } ?: "Unknown"
}

private fun audioLabel(f: Format): String {
    val language = langName(f)
    val brand = when (language) {
        "Telugu", "Tamil", "English", "Hindi", "Malayalam", "Kannada" -> "Play Max $language"
        else -> "Play Max $language"
    }
    val channels = when (f.channelCount) {
        1 -> "1.0"
        2 -> "2.0"
        6 -> "5.1"
        8 -> "7.1"
        else -> ""
    }
    return if (channels.isNotBlank() && brand != "Unknown") "$brand - $channels" else brand
}

private fun subtitleLabel(f: Format): String {
    // Never expose uploader, website, or legacy branding from container track labels.
    // Use the parsed language only; unknown tracks receive a neutral PLAY MAX label.
    val language = langName(f)
    return when (language) {
        "Telugu", "Tamil", "English", "Hindi", "Malayalam", "Kannada" -> "Play Max $language"
        else -> "Play Max Subtitle"
    }
}

private fun fmt(ms: Long): String {
    val s = (ms.coerceAtLeast(0) / 1000).toInt()
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%d:%02d".format(m, sec)
}
