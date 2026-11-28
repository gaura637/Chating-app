package com.gauravraj.gapb

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.gauravraj.gapb.data.ChatMessage
import com.gauravraj.gapb.data.ChatThread
import com.gauravraj.gapb.data.ConnectionMode
import com.gauravraj.gapb.network.NearbyChatManager
import com.gauravraj.gapb.notifications.NotificationHelper
import com.gauravraj.gapb.security.ChatLockManager
import com.gauravraj.gapb.security.E2EEncryptionManager
import com.gauravraj.gapb.ui.screens.ChatDetailScreen
import com.gauravraj.gapb.ui.screens.HomeChatListScreen
import com.gauravraj.gapb.ui.screens.LoginScreen
import com.gauravraj.gapb.ui.screens.SettingsScreen
import com.gauravraj.gapb.ui.theme.GAPBTheme
import com.gauravraj.gapb.utils.ShareAppHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : FragmentActivity() {

    private lateinit var lockManager: ChatLockManager
    private lateinit var nearbyManager: NearbyChatManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lockManager = ChatLockManager(this)
        nearbyManager = NearbyChatManager(this)

        setContent {
            GAPBTheme {
                GapbAppRoot(
                    activity = this,
                    lockManager = lockManager,
                    nearbyManager = nearbyManager
                )
            }
        }
    }
}

@Composable
fun GapbAppRoot(
    activity: FragmentActivity,
    lockManager: ChatLockManager,
    nearbyManager: NearbyChatManager
) {
    var loggedInPhone by remember { mutableStateOf(lockManager.getLoggedInPhone()) }
    var currentScreen by remember { mutableStateOf("home") }
    var connectionMode by remember { mutableStateOf(ConnectionMode.ONLINE) }
    var vibrationEnabled by remember { mutableStateOf(lockManager.isVibrationEnabled()) }

    val sessionKey = remember { E2EEncryptionManager.generateDemoSessionKey() }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
            perms.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms.add(Manifest.permission.BLUETOOTH_SCAN)
            perms.add(Manifest.permission.BLUETOOTH_CONNECT)
            perms.add(Manifest.permission.BLUETOOTH_ADVERTISE)
        }
        permissionLauncher.launch(perms.toTypedArray())
    }

    var chats by remember {
        mutableStateOf(
            listOf(
                ChatThread("c1", "Aarav Sharma", "+91 9876543210", "Hey, online & encrypted!", "10:15 AM", lockManager.isChatLocked("c1")),
                ChatThread("c2", "Priya Verma", "+91 9123456780", "Offline mesh ready?", "09:42 AM", lockManager.isChatLocked("c2"), isOfflinePeer = true)
            )
        )
    }

    var messagesByChat by remember {
        mutableStateOf(
            mapOf(
                "c1" to listOf(
                    ChatMessage("m1", "c1", "Aarav Sharma", "", "Hey! GAPB E2EE chat is live.", "10:15 AM", isFromMe = false)
                ),
                "c2" to listOf(
                    ChatMessage("m2", "c2", "Priya Verma", "", "Connect nearby to chat offline!", "09:42 AM", isFromMe = false, mode = ConnectionMode.OFFLINE_P2P)
                )
            )
        )
    }

    var selectedChat by remember { mutableStateOf<ChatThread?>(null) }
    var pinDialogTarget by remember { mutableStateOf<ChatThread?>(null) }
    var pinInput by remember { mutableStateOf("") }

    if (loggedInPhone == null) {
        LoginScreen(
            onLoginSuccess = { phone ->
                lockManager.setLoggedInPhone(phone)
                loggedInPhone = phone
            }
        )
        return
    }

    if (pinDialogTarget != null) {
        AlertDialog(
            onDismissRequest = { pinDialogTarget = null; pinInput = "" },
            title = { Text("Unlock ${pinDialogTarget?.name}") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4) pinInput = it },
                    label = { Text("Enter 4-digit PIN (Default: 1234)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (lockManager.verifyPin(pinInput)) {
                        selectedChat = pinDialogTarget
                        currentScreen = "chat"
                        pinDialogTarget = null
                        pinInput = ""
                    }
                }) {
                    Text("Unlock")
                }
            }
        )
    }

    when (currentScreen) {
        "home" -> HomeChatListScreen(
            chats = chats,
            mode = connectionMode,
            onToggleMode = {
                connectionMode = if (connectionMode == ConnectionMode.ONLINE) {
                    nearbyManager.startOfflineMesh(loggedInPhone ?: "GAPB_User")
                    ConnectionMode.OFFLINE_P2P
                } else {
                    nearbyManager.stopOfflineMesh()
                    ConnectionMode.ONLINE
                }
            },
            onOpenChat = { chat ->
                if (chat.isLocked) {
                    if (lockManager.canUseBiometric(activity)) {
                        lockManager.promptBiometricUnlock(
                            activity = activity,
                            chatName = chat.name,
                            onSuccess = {
                                selectedChat = chat
                                currentScreen = "chat"
                            },
                            onFallbackToPin = { pinDialogTarget = chat }
                        )
                    } else {
                        pinDialogTarget = chat
                    }
                } else {
                    selectedChat = chat
                    currentScreen = "chat"
                }
            },
            onToggleLock = { chat ->
                val newLocked = !chat.isLocked
                lockManager.setChatLocked(chat.id, newLocked)
                chats = chats.map { if (it.id == chat.id) it.copy(isLocked = newLocked) else it }
            },
            onOpenSettings = { currentScreen = "settings" },
            onShareApp = { ShareAppHelper.shareInstalledApk(activity) }
        )

        "chat" -> {
            val chat = selectedChat ?: return
            ChatDetailScreen(
                chat = chat,
                messages = messagesByChat[chat.id].orEmpty(),
                mode = connectionMode,
                onBack = { currentScreen = "home" },
                onSendMessage = { plainText ->
                    val encrypted = E2EEncryptionManager.encryptText(plainText, sessionKey)
                    val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                    val newMsg = ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        chatId = chat.id,
                        senderName = "Me",
                        encryptedPayload = encrypted,
                        plainPreview = plainText,
                        timestamp = time,
                        isFromMe = true,
                        mode = connectionMode
                    )
                    messagesByChat = messagesByChat + (chat.id to (messagesByChat[chat.id].orEmpty() + newMsg))
                    chats = chats.map { if (it.id == chat.id) it.copy(lastMessage = plainText, timestamp = time) else it }

                    if (connectionMode == ConnectionMode.OFFLINE_P2P) {
                        nearbyManager.connectedEndpoints.value.keys.forEach { endpointId ->
                            nearbyManager.sendEncryptedOfflineMessage(endpointId, plainText)
                        }
                    }
                    NotificationHelper.triggerVibration(activity)
                },
                onAttachFile = { uri ->
                    val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                    val fileMsg = ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        chatId = chat.id,
                        senderName = "Me",
                        encryptedPayload = "",
                        plainPreview = "Shared a file",
                        timestamp = time,
                        isFromMe = true,
                        attachmentName = uri.lastPathSegment ?: "document",
                        mode = connectionMode
                    )
                    messagesByChat = messagesByChat + (chat.id to (messagesByChat[chat.id].orEmpty() + fileMsg))
                }
            )
        }

        "settings" -> SettingsScreen(
            loggedInPhone = loggedInPhone ?: "",
            vibrationEnabled = vibrationEnabled,
            onToggleVibration = {
                vibrationEnabled = it
                lockManager.setVibrationEnabled(it)
            },
            onUpdatePin = { lockManager.savePin(it) },
            onShareApk = { ShareAppHelper.shareInstalledApk(activity) },
            onBack = { currentScreen = "home" }
        )
    }
}
