package com.example.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.example.data.model.AspectMode
import com.example.data.model.ChannelEntity
import com.example.data.model.DetectedVideoTrack
import com.example.data.model.QualityPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LivePlayerUiState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isMuted: Boolean = false,
    val errorMessage: String? = null,
    val activeVideoWidth: Int = 0,
    val activeVideoHeight: Int = 0,
    val availableTracks: List<DetectedVideoTrack> = emptyList(),
    val selectedPreset: QualityPreset = QualityPreset.AUTO,
    val selectedTrackKey: String? = null,
    val aspectMode: AspectMode = AspectMode.FIT,
    val currentStreamUrl: String = ""
) {
    val activeQualityBadge: String
        get() = when {
            activeVideoHeight >= 1080 -> "1080p FHD"
            activeVideoHeight >= 720 -> "720p HD"
            activeVideoHeight >= 480 -> "480p SD"
            activeVideoHeight > 0 -> "${activeVideoHeight}p"
            else -> selectedPreset.shortBadge
        }
}

@OptIn(UnstableApi::class)
class LiveStreamController(context: Context) {

    private val appContext = context.applicationContext
    private val trackSelector = DefaultTrackSelector(appContext)
    private val httpDataSourceFactory = DefaultHttpDataSource.Factory()
        .setUserAgent("NileLive-Android/1.0 (ExoPlayer)")
        .setConnectTimeoutMs(15_000)
        .setReadTimeoutMs(20_000)
        .setAllowCrossProtocolRedirects(true)

    val player: ExoPlayer = ExoPlayer.Builder(appContext)
        .setTrackSelector(trackSelector)
        .setMediaSourceFactory(DefaultMediaSourceFactory(httpDataSourceFactory))
        .build()

    private val _uiState = MutableStateFlow(LivePlayerUiState())
    val uiState: StateFlow<LivePlayerUiState> = _uiState.asStateFlow()

    private var currentChannel: ChannelEntity? = null
    private var latestVideoTrackGroups: List<Tracks.Group> = emptyList()

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            _uiState.update {
                it.copy(
                    isBuffering = buffering,
                    errorMessage = if (playbackState == Player.STATE_READY) null else it.errorMessage
                )
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.width > 0 && videoSize.height > 0) {
                _uiState.update {
                    it.copy(
                        activeVideoWidth = videoSize.width,
                        activeVideoHeight = videoSize.height
                    )
                }
            }
        }

        override fun onTracksChanged(tracks: Tracks) {
            val videoGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_VIDEO }
            latestVideoTrackGroups = videoGroups
            val parsedTracks = mutableListOf<DetectedVideoTrack>()
            videoGroups.forEachIndexed { groupIdx, group ->
                for (trackIdx in 0 until group.length) {
                    if (group.isTrackSupported(trackIdx)) {
                        val format = group.getTrackFormat(trackIdx)
                        parsedTracks.add(
                            DetectedVideoTrack(
                                groupIndex = groupIdx,
                                trackIndex = trackIdx,
                                width = format.width,
                                height = format.height,
                                bitrate = format.bitrate,
                                isSelected = group.isTrackSelected(trackIdx)
                            )
                        )
                    }
                }
            }
            val sorted = parsedTracks
                .distinctBy { "${it.height}_${it.bitrate}" }
                .sortedByDescending { it.height * 10_000 + it.bitrate }
            _uiState.update { it.copy(availableTracks = sorted) }
        }

        override fun onPlayerError(error: PlaybackException) {
            val friendlyMessage = when (error.errorCode) {
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                    "تعذر الاتصال بالبث المباشر. تحقق من اتصال الإنترنت أو جرّب جودة أقل."
                PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
                PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                    "رابط البث غير متاح حالياً من المصدر (رمز الخطأ ${error.errorCode})."
                PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
                PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED ->
                    "تنسيق البث غير مدعوم أو يتطلب رابط HLS/DASH صالحاً."
                else ->
                    "حدث خطأ أثناء تشغيل البث المباشر. أعد المحاولة أو بدّل الجودة."
            }
            _uiState.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = friendlyMessage
                )
            }
        }
    }

    init {
        player.addListener(listener)
        player.playWhenReady = true
    }

    fun playChannel(channel: ChannelEntity, initialPreset: QualityPreset = QualityPreset.AUTO) {
        currentChannel = channel
        val targetUrl = channel.urlForPreset(initialPreset)
        _uiState.update {
            it.copy(
                selectedPreset = initialPreset,
                selectedTrackKey = null,
                errorMessage = null,
                isBuffering = true,
                availableTracks = emptyList(),
                activeVideoWidth = 0,
                activeVideoHeight = 0,
                currentStreamUrl = targetUrl
            )
        }
        applyPresetConstraints(initialPreset)
        loadUrl(targetUrl)
    }

    fun selectQualityPreset(preset: QualityPreset) {
        val channel = currentChannel ?: return
        val newUrl = channel.urlForPreset(preset)
        val currentUrl = _uiState.value.currentStreamUrl

        _uiState.update {
            it.copy(
                selectedPreset = preset,
                selectedTrackKey = null,
                errorMessage = null
            )
        }
        applyPresetConstraints(preset)

        if (newUrl != currentUrl) {
            _uiState.update {
                it.copy(
                    isBuffering = true,
                    currentStreamUrl = newUrl
                )
            }
            loadUrl(newUrl)
        }
    }

    fun selectDetectedTrack(track: DetectedVideoTrack) {
        val group = latestVideoTrackGroups.getOrNull(track.groupIndex) ?: return
        val override = TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex)
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            .addOverride(override)
            .setMaxVideoSize(Int.MAX_VALUE, Int.MAX_VALUE)
            .setMaxVideoBitrate(Int.MAX_VALUE)
            .build()
        _uiState.update {
            it.copy(
                selectedTrackKey = "${track.groupIndex}:${track.trackIndex}",
                selectedPreset = QualityPreset.AUTO
            )
        }
    }

    fun reloadStream() {
        val url = _uiState.value.currentStreamUrl
        if (url.isNotBlank()) {
            _uiState.update { it.copy(errorMessage = null, isBuffering = true) }
            loadUrl(url)
        }
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_IDLE) {
                player.prepare()
            }
            player.play()
        }
    }

    fun toggleMute() {
        val currentlyMuted = _uiState.value.isMuted
        player.volume = if (currentlyMuted) 1f else 0f
        _uiState.update { it.copy(isMuted = !currentlyMuted) }
    }

    fun cycleAspectMode() {
        val modes = AspectMode.entries
        val next = modes[(_uiState.value.aspectMode.ordinal + 1) % modes.size]
        _uiState.update { it.copy(aspectMode = next) }
    }

    private fun applyPresetConstraints(preset: QualityPreset) {
        val builder = player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
        if (preset == QualityPreset.AUTO) {
            builder.setMaxVideoSize(Int.MAX_VALUE, Int.MAX_VALUE)
            builder.setMaxVideoBitrate(Int.MAX_VALUE)
        } else {
            builder.setMaxVideoSize(Int.MAX_VALUE, preset.maxHeight)
            builder.setMaxVideoBitrate(preset.maxBitrate)
        }
        player.trackSelectionParameters = builder.build()
    }

    private fun loadUrl(url: String) {
        val itemBuilder = MediaItem.Builder().setUri(url)
        when {
            url.contains(".m3u8", ignoreCase = true) ->
                itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            url.contains(".mpd", ignoreCase = true) ->
                itemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
        }
        player.setMediaItem(itemBuilder.build())
        player.prepare()
        player.play()
    }

    fun release() {
        player.removeListener(listener)
        player.release()
    }
}
