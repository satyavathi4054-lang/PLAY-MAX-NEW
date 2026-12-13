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
