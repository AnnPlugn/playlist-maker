package ru.yandex.practicum.playlistmaker.data
import android.content.Context
import android.media.*
import android.os.Build
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.yandex.practicum.playlistmaker.domain.*
/** Streams the selected store preview; never substitutes another recording. */
class PreviewPlaybackController(context: Context) : PlaybackController {
    private val audio=context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mutable=MutableStateFlow(PlaybackState())
    override val state=mutable.asStateFlow()
    private val handler=Handler(Looper.getMainLooper())
    private var player: MediaPlayer?=null
    private var selected: Track?=null
    private var released=false
    private val listener=AudioManager.OnAudioFocusChangeListener { if(it!=AudioManager.AUDIOFOCUS_GAIN) pause() }
    private val attributes=AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val request=if(Build.VERSION.SDK_INT>=26) AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attributes).setOnAudioFocusChangeListener(listener).build() else null
    private val timeout=Runnable { fail() }
    private val tick=object: Runnable {
        override fun run() {
            val p=player ?: return
            if(mutable.value.playing) { mutable.value=mutable.value.copy(position=p.currentPosition); handler.postDelayed(this,200) }
        }
    }
    override fun prepare(track: Track) {
        if(released || selected?.id==track.id && !mutable.value.failed) return
        handler.removeCallbacks(timeout)
        pause(); player?.release(); player=null; selected=track
        if(!track.previewUrl.startsWith("https://")) {mutable.value=PlaybackState(failed=true);return}
        mutable.value=PlaybackState(loading=true)
        try {
            val current=MediaPlayer(); player=current
            current.setAudioAttributes(attributes)
            current.setOnPreparedListener { p -> if(player===p && !released) {
                handler.removeCallbacks(timeout)
                mutable.value=PlaybackState(duration=p.duration.coerceAtLeast(1),ready=true)
            }}
            current.setOnCompletionListener { p -> if(player===p) {
                mutable.value=mutable.value.copy(playing=false,position=0);p.seekTo(0);abandonFocus()
            }}
            current.setOnErrorListener { p,_,_ -> if(player===p) fail();true }
            current.setDataSource(track.previewUrl)
            current.prepareAsync();handler.postDelayed(timeout,20000)
        } catch(_: Exception) {fail()}
    }
    private fun fail() {
        handler.removeCallbacks(timeout);handler.removeCallbacks(tick)
        player?.release();player=null;abandonFocus()
        mutable.value=PlaybackState(failed=true)
    }
    @Suppress("DEPRECATION")
    override fun toggle() {
        if(mutable.value.failed) {selected?.let(::prepare);return}
        val p=player ?: return
        if(!mutable.value.ready) return
        if(mutable.value.playing) {pause();return}
        val granted=if(Build.VERSION.SDK_INT>=26) audio.requestAudioFocus(request!!) else audio.requestAudioFocus(listener,AudioManager.STREAM_MUSIC,AudioManager.AUDIOFOCUS_GAIN)
        if(granted!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return
        try {p.start();mutable.value=mutable.value.copy(playing=true);handler.post(tick)} catch(_: IllegalStateException) {fail()}
    }
    override fun pause() {
        if(mutable.value.playing) player?.pause()
        mutable.value=mutable.value.copy(playing=false);handler.removeCallbacks(tick);abandonFocus()
    }
    override fun seek(position: Int) {
        if(mutable.value.ready) {
            val value=position.coerceIn(0,mutable.value.duration)
            player?.seekTo(value);mutable.value=mutable.value.copy(position=value)
        }
    }
    @Suppress("DEPRECATION") private fun abandonFocus() {
        if(Build.VERSION.SDK_INT>=26) audio.abandonAudioFocusRequest(request!!) else audio.abandonAudioFocus(listener)
    }
    override fun release() {pause();released=true;handler.removeCallbacksAndMessages(null);player?.release();player=null}
}
