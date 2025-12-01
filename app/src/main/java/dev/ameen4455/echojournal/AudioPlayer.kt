package dev.ameen4455.echojournal

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class AudioPlayer(val context: Context) : MediaPlayer.OnPreparedListener,
    MediaPlayer.OnCompletionListener, MediaPlayer.OnErrorListener {

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentAudioUri = MutableStateFlow<Uri?>(null)
    val currentAudioUri: StateFlow<Uri?> = _currentAudioUri.asStateFlow()

    private val _currentPosition = MutableStateFlow(0)
    val currentPosition: StateFlow<Int> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0)
    val duration: StateFlow<Int> = _duration.asStateFlow()

    val onCompletion: (() -> Unit)? = null

    private var mediaPlayer: MediaPlayer? = null
    private var timerJob: Job? = null

    fun playAudio(uri: Uri) {
        try {
            mediaPlayer?.release() // Release any existing player
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, uri)
                setOnPreparedListener(this@AudioPlayer)
                setOnCompletionListener(this@AudioPlayer)
                setOnErrorListener(this@AudioPlayer)
                prepareAsync() // Prepare asynchronously
            }
            _isPlaying.value = true
            _currentAudioUri.value = uri
        } catch (e: IOException) {
            e.printStackTrace()
            // Handle error (e.g., show a message to the user)
        }
    }

    fun pauseAudio() {
        mediaPlayer?.pause()
        _isPlaying.value = false
        stopTimer()
    }

    fun resumeAudio() {
        mediaPlayer?.start()
        _isPlaying.value = true
        startTimer()
    }

    fun stopAudio() {
        mediaPlayer?.stop()
        _isPlaying.value = false
        stopTimer()
        _currentPosition.value = 0
    }

    fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position)
        _currentPosition.value = position
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        stopTimer()
        _currentPosition.value = 0
        _duration.value = 0
    }

    override fun onPrepared(mp: MediaPlayer?) {
        mp?.start()
        _isPlaying.value = true
        _duration.value = mp?.duration ?: 0
        startTimer()
    }

    override fun onCompletion(mp: MediaPlayer?) {
        _isPlaying.value = false
        stopTimer()
        _currentPosition.value = 0
        onCompletion?.invoke()
    }

    override fun onError(mp: MediaPlayer?, what: Int, extra: Int): Boolean {
        _isPlaying.value = false
        stopTimer()
        // Handle error (e.g., show a message to the user)
        return true
    }

    private fun startTimer() {
        timerJob = CoroutineScope(Dispatchers.Main).launch {
            while (isPlaying.value) {
                _currentPosition.value = mediaPlayer?.currentPosition ?: 0
                delay(100) // Update every 100 milliseconds
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }
}