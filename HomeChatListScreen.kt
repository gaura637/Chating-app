package com.gauravraj.gapb.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gauravraj.gapb.data.ChatThread
import com.gauravraj.gapb.data.ConnectionMode
import com.gauravraj.gapb.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeChatListScreen(
    chats: List<ChatThread>,
    mode: ConnectionMode,
    onToggleMode: () -> Unit,
    onOpenChat: (ChatThread) -> Unit,
    onToggleLock: (ChatThread) -> Unit,
    onOpenSettings: () -> Unit,
    onShareApp: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("GAPB", fontWeight = FontWeight.ExtraBold, color = GapbEmerald)
                        Text(
                            text = if (mode == ConnectionMode.ONLINE) "Online Mode • E2EE" else "Offline P2P Mesh",
                            fontSize = 11.sp,
                            color = GapbTextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GapbBgDark),
                actions = {
                    AssistChip(
                        onClick = onToggleMode,
                        label = {
                            Text(
                                if (mode == ConnectionMode.ONLINE) "Online" else "Offline",
                                fontSize = 12.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (mode == ConnectionMode.ONLINE) Icons.Default.Wifi else Icons.Default.WifiOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (mode == ConnectionMode.ONLINE) GapbEmerald else GapbCyan
                            )
                        }
                    )
                    IconButton(onClick = onShareApp) {
                        Icon(Icons.Default.Share, contentDescription = "Share App", tint = GapbTextPrimary)
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = GapbTextPrimary)
                    }
                }
            )
        },
        containerColor = GapbBgDark
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chats) { chat ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = GapbSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChat(chat) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GapbCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chat.name.take(1).uppercase(),
                                color = GapbEmerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = chat.name,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GapbTextPrimary,
                                    fontSize = 16.sp
                                )
                                if (chat.isLocked) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = GapbEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (chat.isLocked) "Locked Chat • Tap to unlock" else chat.lastMessage,
                                color = GapbTextSecondary,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(chat.timestamp, color = GapbTextSecondary, fontSize = 11.sp)
                            IconButton(
                                onClick = { onToggleLock(chat) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = if (chat.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                    contentDescription = "Toggle Lock",
                                    tint = if (chat.isLocked) GapbEmerald else GapbTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
