package com.gauravraj.gapb.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gauravraj.gapb.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    loggedInPhone: String,
    vibrationEnabled: Boolean,
    onToggleVibration: (Boolean) -> Unit,
    onUpdatePin: (String) -> Unit,
    onShareApk: () -> Unit,
    onBack: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var pinSavedMessage by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GapbTextPrimary)
                    }
                },
                title = { Text("GAPB Settings", fontWeight = FontWeight.Bold, color = GapbTextPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GapbSurface)
            )
        },
        containerColor = GapbBgDark
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = GapbSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Account", color = GapbEmerald, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Phone: $loggedInPhone", color = GapbTextPrimary, fontSize = 16.sp)
                    Text("End-to-End Encryption (ECDH + AES-256-GCM) Active", color = GapbTextSecondary, fontSize = 12.sp)
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = GapbSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Message Vibration", color = GapbTextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("Vibrate on Online & Offline messages", color = GapbTextSecondary, fontSize = 12.sp)
                    }
                    Switch(checked = vibrationEnabled, onCheckedChange = onToggleVibration)
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = GapbSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = GapbEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Chat Lock PIN", color = GapbTextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4) pinInput = it },
                        label = { Text("Set 4-digit PIN (Default: 1234)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (pinInput.length == 4) {
                                onUpdatePin(pinInput)
                                pinSavedMessage = true
                                pinInput = ""
                            }
                        }
                    ) {
                        Text("Save Lock PIN")
                    }
                    if (pinSavedMessage) {
                        Text("PIN updated securely!", color = GapbEmerald, fontSize = 12.sp)
                    }
                }
            }

            Button(
                onClick = onShareApk,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share GAPB App (.apk) with Friends", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Developer Credit Card inside Settings as requested
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = GapbCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = GapbEmerald)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Made by Gaurav Raj",
                            color = GapbEmerald,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "GAPB v1.0.0 • Secure Online & Offline Messenger",
                            color = GapbTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
