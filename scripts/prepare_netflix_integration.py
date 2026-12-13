from pathlib import Path
import subprocess
import zipfile

BASE = "40ac9159e15f8ca0683609baea5d36e63c2b9a4f"
APP_PATH = "app/src/main/java/com/playmax/app/MainActivity.kt"
SOURCE_ROOT = Path("integration/PLAY_MAX_Netflix_UI_Integration/app/src/main/java/com/playmax/app")
TARGET_ROOT = Path("extracted/PLAY_MAX_FIREBASE_COMPOSE_SOURCE/app/src/main/java/com/playmax/app")

base = subprocess.check_output(["git", "show", f"{BASE}:{APP_PATH}"], text=True)
with zipfile.ZipFile("PLAY_MAX_Netflix_UI_Integration_Source.zip") as z:
    z.extractall("integration")
with zipfile.ZipFile("PLAY_MAX_FIREBASE_COMPOSE_SOURCE_FIRESTORE_ONLY_UPDATED.zip") as z:
    z.extractall("extracted")

integration = (SOURCE_ROOT / "MainActivity.kt").read_text()

signature = "fun PlayerScreen(m: Movie, trailer: Boolean, episode: Episode?, store: Store, onNext: () -> Unit, onExit: () -> Unit) {"
signature_new = "fun PlayerScreen(m: Movie, trailer: Boolean, episode: Episode?, store: Store, onNext: () -> Unit, onSelectEpisode: (Episode) -> Unit, onExit: () -> Unit) {"
assert base.count(signature) == 1
base = base.replace(signature, signature_new, 1)

old_call = "                onExit = { playReq = null }\n            )"
new_call = """                onSelectEpisode = { selectedEpisode ->
                    playReq = PlayReq(req.id, false, selectedEpisode)
                },
                onExit = { playReq = null }
            )"""
assert base.count(old_call) == 1
base = base.replace(old_call, new_call, 1)

height_import = "import androidx.compose.foundation.layout.height\n"
assert height_import in base
base = base.replace(height_import, height_import + "import androidx.compose.foundation.layout.heightIn\n", 1)

new_start = integration.index("    var showEpisodesPanel by remember { mutableStateOf(false) }")
new_end = integration.index("\n}\n\n@Composable\nfun PlayerAction", new_start)
new_player_ui = integration[new_start:new_end]

old_start = base.index(
    "    Box(\n        Modifier.fillMaxSize().background(Color.Black).pointerInput(locked, panel, screenSizePanel) {",
    base.index("fun PlayerScreen")
)
old_end = base.index("\n}\n\n@Composable\nfun PlayerAction", old_start)
base = base[:old_start] + new_player_ui + base[old_end:]

# Remove legacy PLAY MAX player-only controls/helpers left below the old PlayerScreen.
legacy_constants = """private val SPEEDS = listOf(1f, 1.25f, 1.5f, 2f, 0.75f)
private val SUB_SIZES = listOf("Small" to 0.8f, "Medium" to 1.1f, "Large" to 1.5f)
private val QUALITIES = listOf("Auto" to Int.MAX_VALUE, "1080p" to 1080, "720p" to 720, "480p" to 480)

"""
assert base.count(legacy_constants) == 1
base = base.replace(legacy_constants, "", 1)
legacy_helpers_start = base.index("\n@Composable\nfun PlayerAction")
legacy_helpers_end = base.index("\nprivate fun ExoPlayer.pick", legacy_helpers_start)
base = base[:legacy_helpers_start] + base[legacy_helpers_end:]
legacy_audio_helpers = base.index("\nprivate fun langName", base.index("private fun isTeluguAudio"))
base = base[:legacy_audio_helpers] + "\n"
assert "fun PlayerAction(" not in base and "fun PanelHeader(" not in base and "fun PanelOption(" not in base


assert "delay(1700)" in base, "Build #260 splash timing was unexpectedly changed"
assert "Prefer Telugu once when this media" in base, "Build #260 Telugu auto-audio selection was lost"
assert "FirebaseFirestore.getInstance().collection(\"content\")" in base
assert "player.prepare()" in base
assert "player.release()" in base

TARGET_ROOT.mkdir(parents=True, exist_ok=True)
(TARGET_ROOT / "MainActivity.kt").write_text(base)
for filename in ("NetflixPlayerScreen.kt", "AudioSubtitlesDialog.kt"):
    (TARGET_ROOT / filename).write_bytes((SOURCE_ROOT / filename).read_bytes())

print("Clean integration prepared from exact Build #260 MainActivity.")
print("Preserved Root splash, Firebase catalogue loading, Telugu auto-audio, stream prepare, progress save/restore, lifecycle and release.")
print("Replaced only the old PlayerScreen UI and added the episode-selection callback.")

player_path = TARGET_ROOT / "NetflixPlayerScreen.kt"
player = player_path.read_text()

old_sig = """    onBackClick: () -> Unit,
    onNextEpisodeClick: () -> Unit = {},
    onEpisodesClick: () -> Unit = {}
)"""
new_sig = """    onBackClick: () -> Unit,
    onNextEpisodeClick: () -> Unit = {},
    onEpisodesClick: () -> Unit = {},
    showEpisodesButton: Boolean = true,
    showNextEpisodeButton: Boolean = true,
    showLoadingPoster: Boolean = false,
    loadingPosterUrl: String = "",
    loadingPosterAccent: Color = Color.Black
)"""
assert player.count(old_sig) == 1
player = player.replace(old_sig, new_sig, 1)

old_playing = "    var isPlaying by remember { mutableStateOf(true) }"
new_playing = old_playing + "\n    var videoAspectRatio by remember { mutableFloatStateOf(16f / 9f) }"
assert player.count(old_playing) == 1
player = player.replace(old_playing, new_playing, 1)

listener_old = """            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }"""
listener_new = """            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                if (videoSize.height > 0) {
                    val aspect = videoSize.width.toFloat() * videoSize.pixelWidthHeightRatio / videoSize.height
                    if (aspect.isFinite() && aspect > 0f) videoAspectRatio = aspect
                }
            }"""
assert player.count(listener_old) == 1
player = player.replace(listener_old, listener_new, 1)

root_old = """    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)"""
root_new = """    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)"""
assert player.count(root_old) == 1
player = player.replace(root_old, root_new, 1)

surface_anchor = """    ) {
        // 1. ExoPlayer Surface"""
surface_new = """    ) {
        val screenAspect = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else videoAspectRatio
        val fittedVideoWidth = if (screenAspect > videoAspectRatio) maxHeight * videoAspectRatio else maxWidth
        val fittedVideoHeight = if (screenAspect > videoAspectRatio) maxHeight else maxWidth / videoAspectRatio
        val videoLeftInset = (maxWidth - fittedVideoWidth) / 2
        val videoTopInset = (maxHeight - fittedVideoHeight) / 2

        // 1. ExoPlayer Surface"""
assert player.count(surface_anchor) == 1
player = player.replace(surface_anchor, surface_new, 1)

lock_anchor = "        // 2. Screen Locked Mode"
poster_and_watermark = """        if (showLoadingPoster && loadingPosterUrl.isNotBlank()) {
            DemoAsyncImage(
                model = loadingPosterUrl,
                contentDescription = "PLAY MAX loading poster",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize().background(Color.Black),
                accent = loadingPosterAccent
            )
        }
        Box(
            Modifier.offset(
                x = videoLeftInset + fittedVideoWidth - 92.dp,
                y = videoTopInset + 12.dp
            ).width(82.dp).height(18.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                "PLAY MAX",
                color = Color.White.copy(alpha = 0.58f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
        }

        // 2. Screen Locked Mode"""
assert player.count(lock_anchor) == 1
player = player.replace(lock_anchor, poster_and_watermark, 1)

episodes_old = """                        BottomMenuButton(
                            icon = Icons.Outlined.VideoLibrary,
                            label = "Episodes",
                            onClick = onEpisodesClick
                        )"""
episodes_new = """                        if (showEpisodesButton) {
                            BottomMenuButton(
                                icon = Icons.Outlined.VideoLibrary,
                                label = "Episodes",
                                onClick = onEpisodesClick
                            )
                        }"""
assert player.count(episodes_old) == 1
player = player.replace(episodes_old, episodes_new, 1)

next_old = """                        BottomMenuButton(
                            icon = Icons.Default.SkipNext,
                            label = "Next Episode",
                            onClick = onNextEpisodeClick
                        )"""
next_new = """                        if (showNextEpisodeButton) {
                            BottomMenuButton(
                                icon = Icons.Default.SkipNext,
                                label = "Next Episode",
                                onClick = onNextEpisodeClick
                            )
                        }"""
assert player.count(next_old) == 1
player = player.replace(next_old, next_new, 1)

# The player root container is BoxWithConstraints now, so keep the lock-mode early return label in sync.
assert player.count("return@Box") == 1
player = player.replace("return@Box", "return@BoxWithConstraints", 1)


# Replace the decorative Cast/More placeholders: remove unsupported Cast and make More open quality options.
player = player.replace(
    "import androidx.compose.ui.viewinterop.AndroidView\n",
    "import androidx.compose.ui.viewinterop.AndroidView\nimport androidx.compose.ui.window.Dialog\n",
    1
)
player = player.replace(
    "    var showAudioSubtitlesDialog by remember { mutableStateOf(false) }",
    "    var showAudioSubtitlesDialog by remember { mutableStateOf(false) }\n    var showMoreOptions by remember { mutableStateOf(false) }\n    var selectedQuality by remember { mutableStateOf(\"Auto\") }",
    1
)
cast_button = """                        IconButton(onClick = { /* Cast Action */ }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Outlined.Cast, contentDescription = "Cast", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
"""
assert player.count(cast_button) == 1
player = player.replace(cast_button, "", 1)
more_old = """                        IconButton(onClick = { /* More Options */ }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Default.MoreHoriz, contentDescription = "More", tint = Color.White, modifier = Modifier.size(24.dp))
                        }"""
more_new = """                        IconButton(onClick = { showMoreOptions = true }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Default.MoreHoriz, contentDescription = "More options", tint = Color.White, modifier = Modifier.size(24.dp))
                        }"""
assert player.count(more_old) == 1
player = player.replace(more_old, more_new, 1)
dialog_anchor = "        if (showAudioSubtitlesDialog) {"
quality_dialog = """        if (showMoreOptions) {
            val qualityOptions = listOf("Auto" to Int.MAX_VALUE, "1080p" to 1080, "720p" to 720, "480p" to 480)
            Dialog(onDismissRequest = { showMoreOptions = false }) {
                Surface(
                    color = Color(0xF0181818),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.width(300.dp)
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("More Options", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("Video Quality", color = NetflixRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        qualityOptions.forEach { (label, height) ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                            .setMaxVideoSize(Int.MAX_VALUE, height).build()
                                        selectedQuality = label
                                        showMoreOptions = false
                                    }.padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, color = Color.White, modifier = Modifier.weight(1f))
                                if (selectedQuality == label) Icon(Icons.Default.Check, contentDescription = "Selected", tint = NetflixRed)
                            }
                        }
                    }
                }
            }
        }

        if (showAudioSubtitlesDialog) {"""
assert player.count(dialog_anchor) == 1
player = player.replace(dialog_anchor, quality_dialog, 1)

player_path.write_text(player)

main_path = TARGET_ROOT / "MainActivity.kt"
main = main_path.read_text()
old_call = """            onNextEpisodeClick = onNext,
            onEpisodesClick = { showEpisodesPanel = true }
        )"""
new_call = """            onNextEpisodeClick = onNext,
            onEpisodesClick = { showEpisodesPanel = true },
            showEpisodesButton = m.series && m.episodes.isNotEmpty(),
            showNextEpisodeButton = m.series && episode != null && !trailer,
            showLoadingPoster = !firstFrameRendered,
            loadingPosterUrl = m.playerBannerImage.ifBlank { m.poster.ifBlank { m.detailsBannerImage.ifBlank { m.homeBannerImage } } },
            loadingPosterAccent = m.color
        )"""
assert main.count(old_call) == 1
main_path.write_text(main.replace(old_call, new_call, 1))

print("Preserved the existing PLAY MAX loading poster and inset PLAY MAX watermark.")
print("Episodes/Next Episode controls are now shown only for valid series playback.")
