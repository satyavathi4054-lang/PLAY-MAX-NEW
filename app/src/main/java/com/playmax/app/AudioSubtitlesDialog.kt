package com.playmax.app

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.media3.common.C
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import java.util.Locale

data class TrackOption(
    val label: String,
    val group: Tracks.Group,
    val trackIndex: Int,
    val isSelected: Boolean
)

@OptIn(UnstableApi::class)
@Composable
fun AudioSubtitlesDialog(
    exoPlayer: ExoPlayer,
    onDismiss: () -> Unit
) {
    val tracks = exoPlayer.currentTracks

    val audioOptions = remember(tracks) {
        buildList {
            for (group in tracks.groups) {
                if (group.type == C.TRACK_TYPE_AUDIO) {
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        val langName = format.language?.let { Locale.forLanguageTag(it).displayLanguage }
                            ?.takeIf { it.isNotBlank() } ?: "Audio ${size + 1}"
                        val channelInfo = when (format.channelCount) {
                            6 -> " (5.1)"
                            2 -> " (Stereo)"
                            else -> ""
                        }
                        add(
                            TrackOption(
                                label = format.label ?: "$langName$channelInfo",
                                group = group,
                                trackIndex = i,
                                isSelected = group.isTrackSelected(i)
                            )
                        )
                    }
                }
            }
        }
    }

    val subtitleOptions = remember(tracks) {
        buildList {
            for (group in tracks.groups) {
                if (group.type == C.TRACK_TYPE_TEXT) {
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        val langName = format.language?.let { Locale.forLanguageTag(it).displayLanguage }
                            ?.takeIf { it.isNotBlank() } ?: "Subtitle ${size + 1}"
                        add(
                            TrackOption(
                                label = format.label ?: langName,
                                group = group,
                                trackIndex = i,
                                isSelected = group.isTrackSelected(i)
                            )
                        )
                    }
                }
            }
        }
    }

    val isSubtitleOff = subtitleOptions.none { it.isSelected }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.82f),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF181818)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Audio & Subtitles",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AUDIO",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        if (audioOptions.isEmpty()) {
                            Text("No extra audio tracks", color = Color.LightGray, fontSize = 13.sp)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(audioOptions) { option ->
                                    TrackItemRow(
                                        title = option.label,
                                        selected = option.isSelected,
                                        onClick = {
                                            exoPlayer.trackSelectionParameters =
                                                exoPlayer.trackSelectionParameters
                                                    .buildUpon()
                                                    .setOverrideForType(
                                                        TrackSelectionOverride(
                                                            option.group.mediaTrackGroup,
                                                            listOf(option.trackIndex)
                                                        )
                                                    )
                                                    .build()
                                            onDismiss()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SUBTITLES",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            item {
                                TrackItemRow(
                                    title = "Off",
                                    selected = isSubtitleOff,
                                    onClick = {
                                        exoPlayer.trackSelectionParameters =
                                            exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                                .build()
                                        onDismiss()
                                    }
                                )
                            }

                            items(subtitleOptions) { option ->
                                TrackItemRow(
                                    title = option.label,
                                    selected = option.isSelected,
                                    onClick = {
                                        exoPlayer.trackSelectionParameters =
                                            exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                                .setOverrideForType(
                                                    TrackSelectionOverride(
                                                        option.group.mediaTrackGroup,
                                                        listOf(option.trackIndex)
                                                    )
                                                )
                                                .build()
                                        onDismiss()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackItemRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (selected) Color.White.copy(alpha = 0.12f) else Color.Transparent,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = if (selected) Color.White else Color.LightGray,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = NetflixRed,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
