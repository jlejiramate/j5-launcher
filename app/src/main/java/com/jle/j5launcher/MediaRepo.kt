package com.jle.j5launcher

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Whatever app is playing (Spotify, YouTube Music, YouTube, Netflix…) shows up here automatically. */
object MediaRepo {
    var title by mutableStateOf("")
    var artist by mutableStateOf("")
    var art by mutableStateOf<Bitmap?>(null)
    var playing by mutableStateOf(false)
    var pkg by mutableStateOf("")
    var position by mutableStateOf(0L)
    var duration by mutableStateOf(0L)
    var lastTitle by mutableStateOf("")
    var lastArtist by mutableStateOf("")

    private var controller: MediaController? = null
    private var started = false

    fun hasAccess(ctx: Context): Boolean {
        val flat = Settings.Secure.getString(ctx.contentResolver, "enabled_notification_listeners") ?: return false
        return flat.contains(ctx.packageName)
    }

    private val cb = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) = read()
        override fun onPlaybackStateChanged(state: PlaybackState?) = read()
        override fun onSessionDestroyed() { controller = null; read() }
    }

    fun start(ctx: Context) {
        if (started || !hasAccess(ctx)) return
        val msm = ctx.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
        val cn = ComponentName(ctx, MediaListenerService::class.java)
        try {
            pick(msm.getActiveSessions(cn))
            msm.addOnActiveSessionsChangedListener({ list -> pick(list ?: emptyList()) }, cn)
            started = true
        } catch (_: SecurityException) { }
    }

    private fun pick(list: List<MediaController>) {
        val best = list.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING } ?: list.firstOrNull()
        if (best?.sessionToken != controller?.sessionToken) {
            controller?.unregisterCallback(cb)
            controller = best
            best?.registerCallback(cb)
        }
        read()
    }

    private fun read() {
        val c = controller
        val md = c?.metadata
        title = md?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: ""
        artist = md?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: md?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST) ?: ""
        art = md?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART) ?: md?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        duration = md?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        val st = c?.playbackState
        playing = st?.state == PlaybackState.STATE_PLAYING
        position = st?.position ?: 0L
        pkg = c?.packageName ?: pkg
        if (title.isNotEmpty()) { lastTitle = title; lastArtist = artist }
    }

    fun tick() { controller?.playbackState?.let { position = it.position + if (playing) (android.os.SystemClock.elapsedRealtime() - it.lastPositionUpdateTime) * it.playbackSpeed.toLong() else 0L } }

    fun playPause() { val t = controller?.transportControls ?: return; if (playing) t.pause() else t.play() }
    fun next() { controller?.transportControls?.skipToNext() }
    fun prev() { controller?.transportControls?.skipToPrevious() }
    fun resume() { controller?.transportControls?.play() }
    val hasSession get() = controller != null
}
