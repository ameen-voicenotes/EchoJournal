package dev.ameen4455.echojournal

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBottomSheet(
    bottomSheetState: BottomSheetUiState,
    onDismiss: () -> Unit,
    homeViewModel: HomeViewModel = koinViewModel()
) {
    val context = LocalContext.current

    if (bottomSheetState.bottomSheetVisible) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = onDismiss, sheetState = sheetState
        ) {
            BottomSheetContent(
                bottomSheetState = bottomSheetState,
                onStartRecording = { homeViewModel.startRecording(context) },
                onStopRecording = { homeViewModel.stopRecording(context) },
                onCancel = onDismiss
            )
        }
    }
}

@Composable
fun BottomSheetContent(
    modifier: Modifier = Modifier,
    bottomSheetState: BottomSheetUiState,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onCancel: () -> Unit
) {
    var showPermissionDialog by remember { mutableStateOf(false) }
    var permissionDenialReason by remember { mutableStateOf("") }
    var hasAudioPermission by remember { mutableStateOf(false) }
    var hasNotificationPermission by remember { mutableStateOf(true) } // Default true for older Android
    val context = LocalContext.current

    val requestMultiplePermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            hasAudioPermission = permissions[Manifest.permission.RECORD_AUDIO] ?: false
            hasNotificationPermission = permissions[Manifest.permission.POST_NOTIFICATIONS] ?: true

            if (hasAudioPermission && hasNotificationPermission) {
                onStartRecording()
            } else {
                permissionDenialReason = buildString {
                    if (!hasAudioPermission) append("Audio Recording")
                    if (!hasAudioPermission && !hasNotificationPermission) append(" & ")
                    if (!hasNotificationPermission) append("Notifications")
                }
                showPermissionDialog = true
            }
        }
    )

    LaunchedEffect(key1 = Unit) {
        hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Notifications don't need permission on older versions
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Record your thoughts",
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 20.sp
        )
        Spacer(modifier = Modifier.padding(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundedIconButton(
                icon = Icons.Filled.Close,
                backgroundColor = Color(0xFFFFE0E0), // Light red
                iconColor = Color.Red,
                onClick = onCancel
            )
            RoundedIconButton(
                icon = if (bottomSheetState.isRecording) Icons.Filled.Check else Icons.Filled.Mic,
                backgroundColor = Color(0xFFE0E0E0), // Light gray
                iconColor = Color.Black,
                onClick = {
                    if (bottomSheetState.isRecording) {
                        onStopRecording()
                    } else {
                        if (hasAudioPermission && hasNotificationPermission) {
                            onStartRecording()
                        } else {
                            val permissionsToRequest = mutableListOf(
                                Manifest.permission.RECORD_AUDIO
                            )
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            requestMultiplePermissionsLauncher.launch(
                                permissionsToRequest.toTypedArray()
                            )
                        }
                    }
                },
                modifier = Modifier.size(64.dp) // Larger size for mic button
            )
            RoundedIconButton(
                icon = Icons.Filled.PlayArrow,
                backgroundColor = Color(0xFFE0E0E0), // Light gray
                iconColor = Color.Black,
                onClick = {
                    // Play audio logic
                }
            )
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Permissions Required") },
            text = {
                Text("The following permissions are needed:\n\n$permissionDenialReason\n\nPlease grant these permissions to use this feature.")
            },
            confirmButton = {
                Button(onClick = {
                    showPermissionDialog = false
                    val permissionsToRequest = mutableListOf(
                        Manifest.permission.RECORD_AUDIO
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    requestMultiplePermissionsLauncher.launch(
                        permissionsToRequest.toTypedArray()
                    )
                }) {
                    Text("Grant Permissions")
                }
            },
            dismissButton = {
                Button(onClick = { showPermissionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun RoundedIconButton(
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.size(48.dp)
) {
    Column(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
    }
}