package dev.ameen4455.echojournal

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ameen4455.echojournal.database.AppDatabase
import dev.ameen4455.echojournal.database.EntryEntity
import kotlinx.coroutines.launch
import java.io.File

data class BottomSheetUiState(
    val isRecording: Boolean = false,
    val bottomSheetVisible: Boolean = false
)

class HomeViewModel(
    private val audioRecorder: AudioRecorder,
    val audioPlayer: AudioPlayer,
    private val appDatabase: AppDatabase
) : ViewModel() {
    private var _bottomSheetState by mutableStateOf(BottomSheetUiState())
    val bottomSheetState: BottomSheetUiState get() = _bottomSheetState
    val isPlaying = audioPlayer.isPlaying
    val currentAudioUri = audioPlayer.currentAudioUri
    val duration = audioPlayer.duration

    val entries = appDatabase.entryDao().getAllEntries()

    fun toggleBottomSheet(visible: Boolean) {
        _bottomSheetState = _bottomSheetState.copy(bottomSheetVisible = visible)
    }

    fun startRecording(context: Context) {
        _bottomSheetState = _bottomSheetState.copy(isRecording = true)
        audioRecorder.startRecording()

        val intent = Intent(context, RecordingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun stopRecording(context: Context) {
        val audioFile = audioRecorder.stopRecording()

        val intent = Intent(context, RecordingService::class.java).apply {
            action = RecordingService.ACTION_STOP
        }

        context.startService(intent)

        _bottomSheetState = _bottomSheetState.copy(isRecording = false)
        if (audioFile != null) {
            saveAudioToDatabase(audioFile)
        }
    }

    fun playAudio(uri: Uri) {
        audioPlayer.playAudio(uri)
    }

    fun pauseAudio() {
        audioPlayer.pauseAudio()
    }

    fun resumeAudio() {
        audioPlayer.resumeAudio()
    }

    fun stopAudio() {
        audioPlayer.stopAudio()
    }

    fun deleteEntry(entry: EntryEntity) {
        viewModelScope.launch {
            appDatabase.entryDao().delete(entry)
        }
    }

    private fun saveAudioToDatabase(audioFile: File) {
        viewModelScope.launch {
            val uri = Uri.fromFile(audioFile)
            val title = audioFile.name
            // Get duration before saving
            val duration = getAudioDuration(uri)
            val audioUri = EntryEntity(title = title, audioFilePath = uri.toString(), duration = duration)
            appDatabase.entryDao().insert(audioUri)
        }
    }

    private fun getAudioDuration(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(audioPlayer.context, uri)
            val durationString = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            durationString?.toLongOrNull() ?: 0
        } catch (e: Exception) {
            e.printStackTrace()
            0
        } finally {
            retriever.release()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}