package com.playmax.app

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.google.android.gms.cast.framework.CastButtonFactory
import androidx.mediarouter.app.MediaRouteButton
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

val NetflixRed = Color(0xFFE50914)

@OptIn(UnstableApi::class)
@Composable
fun NetflixVideoPlayer(
    exoPlayer: ExoPlayer,
    introEndMs: Long = 0L,
    episodeTitle: String,
    showTitle: String,
    onBackClick: () -> Unit,
    onNextEpisodeClick: () -> Unit = {},
    onEpisodesClick: () -> Unit = {},
    showEpisodesButton: Boolean = true,
    showNextEpisodeButton: Boolean = true,
) {
    // The ExoPlayer is owned by PLAY MAX PlayerScreen. This UI must never prepare or release it.
    val context = LocalContext.current
    val activity = context as? Activity

    var isPlaying by remember(exoPlayer) { mutableStateOf(exoPlayer.isPlaying) }
    var videoAspectRatio by remember { mutableFloatStateOf(16f / 9f) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var totalDuration by remember { mutableLongStateOf(0L) }
    var areControlsVisible by remember { mutableStateOf(true) }
    var isScreenLocked by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var showSkipIntro by remember { mutableStateOf(false) }
    var showAudioSubtitlesDialog by remember { mutableStateOf(false) }
    // The More menu selects tracks on this same existing ExoPlayer instance.
    var showQualityDialog by remember { mutableStateOf(false) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }

    var brightness by remember(activity) { mutableFloatStateOf(activity?.window?.attributes?.screenBrightness?.let { if (it < 0f) 0.55f else it.coerceIn(0.05f, 1f) } ?: 0.55f) }
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volume by remember {
        mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume)
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                if (videoSize.height > 0) {
                    val aspect = videoSize.width.toFloat() * videoSize.pixelWidthHeightRatio / videoSize.height
                    if (aspect.isFinite() && aspect > 0f) videoAspectRatio = aspect
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    LaunchedEffect(exoPlayer, isScrubbing, introEndMs) {
        while (true) {
            if (!isScrubbing) currentPosition = exoPlayer.currentPosition.coerceAtLeast(0L)
            totalDuration = exoPlayer.duration.coerceAtLeast(0L)
            showSkipIntro = introEndMs > 0L && currentPosition in 2000L until introEndMs
            delay(300)
        }
    }

    LaunchedEffect(areControlsVisible, isPlaying, isScrubbing) {
        if (areControlsVisible && isPlaying && !isScreenLocked && !isScrubbing) {
            delay(4000)
            areControlsVisible = false
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                areControlsVisible = !areControlsVisible
            }
    ) {
        val screenAspect = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else videoAspectRatio
        val fittedVideoWidth = if (screenAspect > videoAspectRatio) maxHeight * videoAspectRatio else maxWidth
        val fittedVideoHeight = if (screenAspect > videoAspectRatio) maxHeight else maxWidth / videoAspectRatio
        val videoLeftInset = (maxWidth - fittedVideoWidth) / 2
        val videoTopInset = (maxHeight - fittedVideoHeight) / 2

        // 1. ExoPlayer Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    this.resizeMode = resizeMode
                    subtitleView?.apply {
                        setApplyEmbeddedStyles(true)
                        setStyle(
                            CaptionStyleCompat(
                                android.graphics.Color.WHITE,
                                android.graphics.Color.argb(180, 0, 0, 0),
                                android.graphics.Color.TRANSPARENT,
                                CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                                android.graphics.Color.BLACK,
                                null
                            )
                        )
                    }
                }
            },
            update = { playerView ->
                playerView.resizeMode = resizeMode
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Screen Locked Mode
        if (isScreenLocked) {
            AnimatedVisibility(
                visible = areControlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp)
            ) {
                Surface(
                    onClick = { isScreenLocked = false },
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Screen Locked • Tap to Unlock", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
            return@BoxWithConstraints
        }

        // 3. Exact Netflix Controls Overlay
        AnimatedVisibility(
            visible = areControlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.88f),
                            0.18f to Color.Black.copy(alpha = 0.28f),
                            0.78f to Color.Black.copy(alpha = 0.28f),
                            1.0f to Color.Black.copy(alpha = 0.92f)
                        )
                    )
            ) {
                // --- TOP BAR (Matching Demo Photo) ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBackClick, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = episodeTitle,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = showTitle,
                                color = Color(0xFFB3B3B3),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }

                    // Top Right Icons: Cast, Lock, Subtitles, More (3 dots)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AndroidView(
                            factory = { viewContext ->
                                MediaRouteButton(viewContext).apply {
                                    CastButtonFactory.setUpMediaRouteButton(viewContext, this)
                                    contentDescription = "Cast to device"
                                }
                            },
                            modifier = Modifier.size(38.dp)
                        )
                        IconButton(onClick = { isScreenLocked = true }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Outlined.Lock, contentDescription = "Lock", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        IconButton(onClick = { showAudioSubtitlesDialog = true }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Outlined.Subtitles, contentDescription = "Subtitles", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        IconButton(onClick = { showQualityDialog = true }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Default.MoreHoriz, contentDescription = "More", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                }

                // --- LEFT PILL BRIGHTNESS SLIDER ---
                NetflixVerticalPillSlider(
                    value = brightness,
                    icon = Icons.Outlined.WbSunny,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 24.dp),
                    onValueChange = { newBrightness ->
                        brightness = newBrightness.coerceIn(0.05f, 1f)
                        activity?.window?.attributes = activity?.window?.attributes?.apply {
                            screenBrightness = brightness
                        }
                    }
                )

                // --- RIGHT PILL VOLUME SLIDER ---
                NetflixVerticalPillSlider(
                    value = volume,
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 24.dp),
                    onValueChange = { newVol ->
                        volume = newVol.coerceIn(0f, 1f)
                        audioManager.setStreamVolume(
                            AudioManager.STREAM_MUSIC,
                            (volume * maxVolume).roundToInt().coerceIn(0, maxVolume),
                            0
                        )
                    }
                )

                // --- CENTER CONTROLS (Custom Double-Arrow 10s Rings + Center Play/Pause) ---
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(84.dp)
                ) {
                    NetflixSeek10Button(
                        isForward = false,
                        onClick = {
                            exoPlayer.seekTo((exoPlayer.currentPosition - 10000).coerceAtLeast(0L))
                        }
                    )

                    // Semi-transparent circular Play/Pause button
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.42f))
                            .clickable {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    NetflixSeek10Button(
                        isForward = true,
                        onClick = {
                            exoPlayer.seekTo(exoPlayer.currentPosition + 10000)
                        }
                    )
                }

                // --- BOTTOM SECTION (Skip Intro + Thin Red SeekBar + Bottom Action Bar) ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    // Skip Intro Button (Right-aligned above SeekBar)
                    if (showSkipIntro) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Surface(
                                onClick = {
                                    exoPlayer.seekTo(introEndMs)
                                    showSkipIntro = false
                                },
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF1F1F1F).copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Skip Intro",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    // Thin Custom Netflix Red SeekBar with Timestamps
                    val displayPosition = if (isScrubbing && totalDuration > 0) {
                        (scrubFraction * totalDuration).toLong()
                    } else {
                        currentPosition
                    }
                    val progress = if (totalDuration > 0) {
                        if (isScrubbing) scrubFraction else (currentPosition.toFloat() / totalDuration).coerceIn(0f, 1f)
                    } else 0f

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatTime(displayPosition),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        NetflixThinRedSeekBar(
                            progress = progress,
                            onSeekChange = { fraction ->
                                isScrubbing = true
                                scrubFraction = fraction
                            },
                            onSeekFinished = {
                                if (totalDuration > 0) {
                                    exoPlayer.seekTo((scrubFraction * totalDuration).toLong())
                                }
                                isScrubbing = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp)
                        )

                        val remaining = (totalDuration - displayPosition).coerceAtLeast(0L)
                        Text(
                            text = "-${formatTime(remaining)}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Bottom Action Bar (Exact 6 items from Demo Photo)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomMenuButton(
                            icon = Icons.Outlined.Speed,
                            label = "Speed (${playbackSpeed}x)"
                        ) {
                            playbackSpeed = when (playbackSpeed) {
                                1.0f -> 1.25f
                                1.25f -> 1.5f
                                1.5f -> 2.0f
                                else -> 1.0f
                            }
                            exoPlayer.setPlaybackSpeed(playbackSpeed)
                        }

                        if (showEpisodesButton) {
                            BottomMenuButton(
                                icon = Icons.Outlined.VideoLibrary,
                                label = "Episodes",
                                onClick = onEpisodesClick
                            )
                        }

                        BottomMenuButton(
                            icon = Icons.Outlined.Subtitles,
                            label = "Audio & Subtitles"
                        ) {
                            showAudioSubtitlesDialog = true
                        }

                        if (showNextEpisodeButton) {
                            BottomMenuButton(
                                icon = Icons.Default.SkipNext,
                                label = "Next Episode",
                                onClick = onNextEpisodeClick
                            )
                        }

                        // Highlighted Pill Screen Lock Button
                        Surface(
                            onClick = { isScreenLocked = true },
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = "Screen Lock",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Screen Lock",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        BottomMenuButton(
                            icon = Icons.Outlined.Fullscreen,
                            label = if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) "Zoom" else "Fit"
                        ) {
                            resizeMode = if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) {
                                AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            } else {
                                AspectRatioFrameLayout.RESIZE_MODE_FIT
                            }
                        }
                    }
                }
            }
        }

        if (showQualityDialog) {
            Dialog(onDismissRequest = { showQualityDialog = false }) {
                Surface(
                    color = Color(0xF0181818),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            text = "Video Quality",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .heightIn(max = 320.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            TextButton(
                                onClick = {
                                    exoPlayer.trackSelectionParameters =
                                        exoPlayer.trackSelectionParameters.buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, false)
                                            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                                            .build()
                                    showQualityDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Auto (Recommended)", color = Color.White)
                            }

                            var qualityOptionsFound = false
                            exoPlayer.currentTracks.groups.forEach { group ->
                                if (group.type == C.TRACK_TYPE_VIDEO) {
                                    for (trackIndex in 0 until group.length) {
                                        val format = group.getTrackFormat(trackIndex)
                                        if (group.isTrackSupported(trackIndex) && format.height > 0) {
                                            qualityOptionsFound = true
                                            val quality = "${format.height}p"
                                            TextButton(
                                                onClick = {
                                                    exoPlayer.trackSelectionParameters =
                                                        exoPlayer.trackSelectionParameters.buildUpon()
                                                            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, false)
                                                            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                                                            .addOverride(
                                                                TrackSelectionOverride(
                                                                    group.mediaTrackGroup,
                                                                    trackIndex
                                                                )
                                                            )
                                                            .build()
                                                    showQualityDialog = false
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(quality, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                            if (!qualityOptionsFound) {
                                Text(
                                    "No manual quality options are available for this video.",
                                    color = Color.LightGray,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                        TextButton(
                            onClick = { showQualityDialog = false },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Close", color = NetflixRed)
                        }
                    }
                }
            }
        }

        if (showAudioSubtitlesDialog) {
            AudioSubtitlesDialog(
                exoPlayer = exoPlayer,
                onDismiss = { showAudioSubtitlesDialog = false }
            )
        }
    }
}

/**
 * Custom thin red Netflix SeekBar matching the demo screenshot
 */
@Composable
fun NetflixThinRedSeekBar(
    progress: Float,
    onSeekChange: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var barWidth by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .height(28.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onSeekChange(fraction)
                    onSeekFinished()
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { change, _ ->
                        change.consume()
                        val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onSeekChange(fraction)
                    },
                    onDragEnd = { onSeekFinished() },
                    onDragCancel = { onSeekFinished() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            barWidth = size.width
            val centerY = size.height / 2f
            val trackHeight = 3.dp.toPx()
            val thumbRadius = 7.dp.toPx()
            val activeX = (progress.coerceIn(0f, 1f)) * size.width

            // Inactive gray track
            drawLine(
                color = Color.White.copy(alpha = 0.35f),
                start = Offset(0f, centerY),
                end = Offset(size.width, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )

            // Active Netflix Red track
            drawLine(
                color = NetflixRed,
                start = Offset(0f, centerY),
                end = Offset(activeX, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )

            // Solid Netflix Red thumb circle
            drawCircle(
                color = NetflixRed,
                radius = thumbRadius,
                center = Offset(activeX, centerY)
            )
        }
    }
}

/**
 * Custom Netflix 10s Rewind/Forward circular icon with "10" inside
 */
@Composable
fun NetflixSeek10Button(
    isForward: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(44.dp)) {
            val strokeWidth = 2.2.dp.toPx()
            val radius = size.minDimension / 2f - strokeWidth
            val center = Offset(size.width / 2f, size.height / 2f)

            // Open circular arc
            drawArc(
                color = Color.White,
                startAngle = if (isForward) -65f else 245f,
                sweepAngle = if (isForward) 295f else -295f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Double arrow tip at top
            val tipX = center.x + (if (isForward) 4.dp.toPx() else -4.dp.toPx())
            val tipY = center.y - radius
            val dir = if (isForward) 1f else -1f

            drawLine(
                color = Color.White,
                start = Offset(tipX - 5.dp.toPx() * dir, tipY - 4.dp.toPx()),
                end = Offset(tipX, tipY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(tipX - 5.dp.toPx() * dir, tipY + 4.dp.toPx()),
                end = Offset(tipX, tipY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
        Text(
            text = "10",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

/**
 * Left/Right Pill Brightness & Volume Slider matching the demo screenshot
 */
@Composable
fun NetflixVerticalPillSlider(
    value: Float,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit
) {
    // Keep the latest value/callback during a continuous drag. Capturing the
    // initial value in pointerInput(Unit) caused the slider to stop updating.
    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    Column(
        modifier = modifier
            .width(38.dp)
            .height(176.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black.copy(alpha = 0.48f))
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        val fraction = (1f - offset.y / size.height).coerceIn(0f, 1f)
                        latestOnValueChange(fraction)
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        val delta = -dragAmount / size.height.toFloat()
                        latestOnValueChange((latestValue + delta).coerceIn(0f, 1f))
                    }
                )
            }
            .padding(vertical = 13.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))

        Box(
            modifier = Modifier
                .width(4.dp)
                .height(114.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.28f)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(value.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun BottomMenuButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(7.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
