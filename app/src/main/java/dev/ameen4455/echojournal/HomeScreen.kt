package dev.ameen4455.echojournal

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.ameen4455.echojournal.database.EntryEntity
import dev.ameen4455.echojournal.ui.theme.BGGradient
import dev.ameen4455.echojournal.ui.theme.ButtonGradient
import dev.ameen4455.echojournal.ui.theme.EchoJournalTheme
import dev.ameen4455.echojournal.ui.theme.Primary40
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val homeViewModel: HomeViewModel = koinViewModel()
    val entries by homeViewModel.entries.collectAsState(initial = emptyList())

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(
            title = { Text("Your EchoJournal") },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
    }, floatingActionButton = {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(
                    shape = CircleShape,
                    spotColor = Primary40,
                    ambientColor = Primary40, // Shadow color
                    elevation = 10.dp // Blur radius for the shadow
                )
                .background(
                    brush = ButtonGradient, shape = CircleShape
                ) // Gradient background
                .clickable( // Add ripple effect manually
                    interactionSource = remember { MutableInteractionSource() },
                    indication = rememberRipple(
                        bounded = true, radius = 24.dp
                    ) // Customize ripple size
                ) {
                    homeViewModel.toggleBottomSheet(true)
                }, contentAlignment = Alignment.Center // Center icon in the box
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "IconButton Add",
                tint = Color.White // Icon color
            )
        }

    }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BGGradient)
        ) {
            Column(modifier = Modifier.padding(innerPadding)) {
                FeedSection(
                    entries = entries,
                    audioPlayer = homeViewModel.audioPlayer,
                    onPlayAudio = { uri -> homeViewModel.playAudio(uri) },
                    onDeleteAudio = { entry ->
                        homeViewModel.deleteEntry(entry)
                    },
                    modifier = Modifier.padding(horizontal = 15.dp)
                )
            }
        }
    }

    MyBottomSheet(bottomSheetState = homeViewModel.bottomSheetState,
        onDismiss = { homeViewModel.toggleBottomSheet(false) })
}

@Composable
fun FeedSection(
    audioPlayer: AudioPlayer,
    entries: List<EntryEntity>,
    onPlayAudio: (Uri) -> Unit,
    onDeleteAudio: (EntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "TODAY", modifier = Modifier.padding(horizontal = 15.dp)
        )
        LazyColumn {
            itemsIndexed(entries) { index, entry ->
                EntryCard(
                    first = index == 0,
                    last = index == entries.lastIndex,
                    audioItem = entry,
                    onPlayAudio = onPlayAudio,
                    onDeleteAudio = onDeleteAudio,
                    audioPlayer = audioPlayer)
            }
        }
    }
}

@Composable
fun EntryCard(
    first: Boolean = false,
    last: Boolean = false,
    audioItem: EntryEntity,
    onPlayAudio: (Uri) -> Unit,
    onDeleteAudio: (EntryEntity) -> Unit,
    audioPlayer: AudioPlayer,
    ) {
    Row(modifier = Modifier.height(IntrinsicSize.Max)) {
        Column(
            modifier = Modifier
                .width(intrinsicSize = IntrinsicSize.Min)
                .padding(end = 10.dp)
        ) {
            Box {
                Box(
                    modifier = if (last) Modifier
                        .height(20.dp)
                        .fillMaxWidth() else Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(1.dp) // Line thickness
                            .then(
                                if (first) Modifier.padding(top = 20.dp) else Modifier
                            )
                            .fillMaxSize() // Make it fill the available height
                            .background(Color.LightGray), // Set line color
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.stressed_active),
                    contentDescription = "Stressed Active Icon",
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .size(32.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(bottom = 10.dp)) {
            Card(modifier = Modifier.fillMaxWidth()) {
                AudioListItem(
                    audioPlayer =audioPlayer,
                    audioItem = audioItem, onPlayAudio = onPlayAudio, onDeleteAudio = onDeleteAudio
                )
            }
        }
    }
}

@Composable
fun AudioListItem(
    audioPlayer: AudioPlayer,
    audioItem: EntryEntity,
    onPlayAudio: (Uri) -> Unit,
    onDeleteAudio: (EntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPlaying by audioPlayer.isPlaying.collectAsState()
    val currentPosition by audioPlayer.currentPosition.collectAsState()
    //val duration by audioPlayer.duration.collectAsState() // No need to collect from audioPlayer
    val duration = audioItem.duration // Get duration from the database
    var sliderPosition by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(key1 = currentPosition, key2 = duration) {
        if (duration > 0) {
            sliderPosition = currentPosition.toFloat() / duration.toFloat()
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (isPlaying) {
                    audioPlayer.pauseAudio()
                } else if (currentPosition > 0) {
                    audioPlayer.resumeAudio()
                } else {
                    onPlayAudio(Uri.parse(audioItem.audioFilePath))
                }
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = audioItem.title)
            // Add Slider for audio control
            Slider(
                value = sliderPosition,
                onValueChange = { newValue ->
                    sliderPosition = newValue
                },
                onValueChangeFinished = {
                    val seekPosition = (sliderPosition * duration).toInt()
                    audioPlayer.seekTo(seekPosition)
                },
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(inactiveTrackColor = Color.Cyan)
            )
            Text(text = "Playing: $isPlaying")
        }
        IconButton(onClick = {
            onDeleteAudio(audioItem)
        }) {
            Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EchoJournalTheme {
//        FeedSection()
    }
}