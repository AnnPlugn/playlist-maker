package ru.yandex.practicum.playlistmaker.data
import android.content.Context
import android.media.*
import android.os.Build
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.domain.*
class DemoPlaybackController(context: Context) : PlaybackController {
    private val audio=context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mutable=MutableStateFlow(PlaybackState())
    override val state=mutable.asStateFlow()
    private val handler=Handler(Looper.getMainLooper())
    private val listener=AudioManager.OnAudioFocusChangeListener { if(it!=AudioManager.AUDIOFOCUS_GAIN) pause() }
    private val request=if(Build.VERSION.SDK_INT>=26) AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
        .setOnAudioFocusChangeListener(listener).build() else null
    private var player: MediaPlayer?=MediaPlayer.create(context,R.raw.demo_preview)?.apply {
        setOnCompletionListener { mutable.value=mutable.value.copy(playing=false,position=0); seekTo(0); abandonFocus() }
        setOnErrorListener { _,_,_ -> mutable.value=mutable.value.copy(failed=true,playing=false); abandonFocus(); true }
    }
    init { if(player==null) mutable.value=mutable.value.copy(failed=true) else mutable.value=mutable.value.copy(duration=player!!.duration) }
    private val tick=object: Runnable {
        override fun run() {
            val p=player ?: return
            if(mutable.value.playing) { mutable.value=mutable.value.copy(position=p.currentPosition); handler.postDelayed(this,150) }
        }
    }
    @Suppress("DEPRECATION")
    override fun toggle() {
        val p=player ?: return
        if(mutable.value.failed) return
        if(mutable.value.playing) {pause();return}
        val granted=if(Build.VERSION.SDK_INT>=26) audio.requestAudioFocus(request!!) else audio.requestAudioFocus(listener,AudioManager.STREAM_MUSIC,AudioManager.AUDIOFOCUS_GAIN)
        if(granted!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return
        p.start(); mutable.value=mutable.value.copy(playing=true); handler.post(tick)
    }
    override fun pause() { if(mutable.value.playing) player?.pause(); mutable.value=mutable.value.copy(playing=false); handler.removeCallbacks(tick); abandonFocus() }
    override fun seek(position: Int) { if(!mutable.value.failed) {player?.seekTo(position); mutable.value=mutable.value.copy(position=position)} }
    @Suppress("DEPRECATION")
    private fun abandonFocus() { if(Build.VERSION.SDK_INT>=26) audio.abandonAudioFocusRequest(request!!) else audio.abandonAudioFocus(listener) }
    override fun release() {pause();player?.release();player=null}
}
