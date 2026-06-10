package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crypto.FileCryptoEngine
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianRed
import com.example.ui.theme.PrimPurple
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.TransparentPurpleBorder
import com.example.ui.theme.VaultCardBg
import com.example.ui.theme.WhiteSelected
import com.example.ui.viewmodel.SecureSessionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: SecureSessionViewModel,
    onNavigateToEncryptText: () -> Unit,
    onNavigateToDecryptText: () -> Unit,
    onNavigateToEncryptFile: () -> Unit,
    onNavigateToDecryptFile: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionKey by viewModel.sessionKey.collectAsState()

    // 0 = Encrypt Tab, 1 = Decrypt Tab
    var activeTab by remember { mutableIntStateOf(0) }

    // Encryption States
    var plaintextToEncrypt by remember { mutableStateOf("") }
    var encryptedOutputHex by remember { mutableStateOf("") }

    // Decryption States
    var cipherInputHex by remember { mutableStateOf("") }
    var decryptedOutputPlaintext by remember { mutableStateOf("") }
    var isDecryptionError by remember { mutableStateOf(false) }

    // Standard high-performance copy executor with absolute correct feedback message
    val copyTextToClipboard = { textValue: String ->
        if (textValue.isNotEmpty()) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Vault Secure Payload", textValue)
            clipboard.setPrimaryClip(clip)
            viewModel.triggerNotification("Copied to clipboard")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0x13FFFFFF), RoundedCornerShape(8.dp))
                                .border(1.dp, TransparentPurpleBorder.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = AccentPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "OBSIDIAN VAULT",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = WhiteSelected,
                            letterSpacing = 1.sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.clearSession()
                            onLogout()
                        },
                        modifier = Modifier.testTag("dashboard_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Log Out Secure",
                            tint = AccentPurple
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBg
                ),
                modifier = Modifier.border(0.dp, Color.Transparent)
            )
        },
        containerColor = ObsidianBg,
        modifier = modifier.testTag("dashboard_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Elegant modern Glass Segmented Tab Row
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x0AFFFFFF))
                    .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (activeTab == 0) Color(0x1F7C3AED) else Color.Transparent)
                            .border(
                                1.dp,
                                if (activeTab == 0) TransparentPurpleBorder else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { activeTab = 0 }
                            .testTag("btn_encrypt_text"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Encrypt",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == 0) AccentPurple else MutedSlateText
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (activeTab == 1) Color(0x1F7C3AED) else Color.Transparent)
                            .border(
                                1.dp,
                                if (activeTab == 1) TransparentPurpleBorder else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { activeTab = 1 }
                            .testTag("btn_decrypt_text"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Decrypt",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == 1) AccentPurple else MutedSlateText
                        )
                    }
                }
            }

            // Crossfade transition between panels
            Crossfade(targetState = activeTab, label = "tab_transition") { tabIndex ->
                if (tabIndex == 0) {
                    // Encryption Layout Screen
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = VaultCardBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "SECURE MESSAGE TO COVERT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentPurple,
                                    letterSpacing = 1.sp
                                )

                                OutlinedTextField(
                                    value = plaintextToEncrypt,
                                    onValueChange = { plaintextToEncrypt = it },
                                    placeholder = {
                                        Text(
                                            "Type private message or password details to shield...",
                                            color = MutedSlateText.copy(alpha = 0.8f),
                                            fontSize = 14.sp
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .testTag("encrypt_plaintext_input"),
                                    textStyle = TextStyle(
                                        fontSize = 14.sp,
                                        color = WhiteSelected
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SparkPurple,
                                        unfocusedBorderColor = Color(0x1F94A3B8),
                                        focusedContainerColor = Color(0x0D000000),
                                        unfocusedContainerColor = Color(0x0D000000)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Button(
                                    onClick = {
                                        val key = sessionKey
                                        if (key == null) {
                                            viewModel.triggerNotification("Key locked. Re-authenticate.")
                                        } else if (plaintextToEncrypt.isBlank()) {
                                            viewModel.triggerNotification("Enter text to encrypt.")
                                        } else {
                                            try {
                                                val dataBytes = plaintextToEncrypt.toByteArray(Charsets.UTF_8)
                                                val sealBytes = FileCryptoEngine.encrypt(dataBytes, key)
                                                encryptedOutputHex = FileCryptoEngine.bytesToHex(sealBytes)
                                                viewModel.triggerNotification("Text successfully secure-encrypted!")
                                            } catch (e: Exception) {
                                                viewModel.triggerNotification("Encryption error occurred.")
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimPurple,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("encrypt_btn_action"),
                                    enabled = plaintextToEncrypt.isNotEmpty()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Encrypt Plaintext",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Encrypted output card
                        AnimatedVisibility(visible = encryptedOutputHex.isNotEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0x0DFFFFFF)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, TransparentPurpleBorder, RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = "PROTECTED ENCRYPTED HEX STREAM",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SparkPurple,
                                        letterSpacing = 1.sp
                                    )

                                    SelectionContainer {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0x12000000), RoundedCornerShape(10.dp))
                                                .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                text = "STREAM::$encryptedOutputHex",
                                                color = AccentPurple,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.testTag("encrypt_result_text")
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Button(
                                            onClick = { copyTextToClipboard("STREAM::$encryptedOutputHex") },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0x26C084FC),
                                                contentColor = AccentPurple
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .border(1.dp, TransparentPurpleBorder, RoundedCornerShape(10.dp))
                                                .testTag("encrypt_copy_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy Content",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Copy", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, "STREAM::$encryptedOutputHex")
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "Share Cipher Text"))
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0x0DFFFFFF),
                                                contentColor = WhiteSelected
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                                                .testTag("encrypt_share_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = "Share",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Share", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Decryption Layout Screen
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = VaultCardBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "ENCRYPTED VAULT PAYLOAD",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentPurple,
                                    letterSpacing = 1.sp
                                )

                                OutlinedTextField(
                                    value = cipherInputHex,
                                    onValueChange = {
                                        cipherInputHex = it
                                        isDecryptionError = false
                                        decryptedOutputPlaintext = ""
                                    },
                                    placeholder = {
                                        Text(
                                            "Paste the cipher code block (STREAM::HEX or raw sequence)...",
                                            color = MutedSlateText.copy(alpha = 0.8f),
                                            fontSize = 14.sp
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .testTag("decrypt_cipher_input"),
                                    textStyle = TextStyle(
                                        fontSize = 13.sp,
                                        color = AccentPurple
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SparkPurple,
                                        unfocusedBorderColor = Color(0x1F94A3B8),
                                        focusedContainerColor = Color(0x0D000000),
                                        unfocusedContainerColor = Color(0x0D000000)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Button(
                                    onClick = {
                                        val key = sessionKey
                                        val rawText = cipherInputHex.trim()
                                        if (key == null) {
                                            viewModel.triggerNotification("Key locked. Re-authenticate.")
                                        } else if (rawText.isBlank()) {
                                            viewModel.triggerNotification("Enter encrypted code.")
                                        } else {
                                            try {
                                                isDecryptionError = false
                                                val hexStream = if (rawText.contains("::")) {
                                                    rawText.split("::").last()
                                                } else {
                                                    rawText
                                                }
                                                val encryptedBytes = FileCryptoEngine.hexToBytes(hexStream)
                                                val rawBytes = FileCryptoEngine.decrypt(encryptedBytes, key)
                                                decryptedOutputPlaintext = String(rawBytes, Charsets.UTF_8)
                                                viewModel.triggerNotification("Code decrypted successfully!")
                                            } catch (e: Exception) {
                                                isDecryptionError = true
                                                viewModel.triggerNotification("Decryption failed. Confirm password.")
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimPurple,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("decrypt_btn_action"),
                                    enabled = cipherInputHex.isNotEmpty()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LockOpen,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Decrypt Code",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Decrypted Output Container
                        AnimatedVisibility(visible = decryptedOutputPlaintext.isNotEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0x1410B981)), // Emerald highlight
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0x3310B981), RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = "DECRYPTED SECURE PLAINTEXT",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF34D399),
                                        letterSpacing = 1.sp
                                    )

                                    SelectionContainer {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0x12000000), RoundedCornerShape(10.dp))
                                                .border(1.dp, Color(0x2610B981), RoundedCornerShape(10.dp))
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                text = decryptedOutputPlaintext,
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp,
                                                modifier = Modifier.testTag("decrypt_result_text")
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = { copyTextToClipboard(decryptedOutputPlaintext) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0x2610B981),
                                            contentColor = Color(0xFF34D399)
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .border(1.dp, Color(0x4010B981), RoundedCornerShape(10.dp))
                                            .testTag("decrypt_copy_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy Plaintext",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy Plaintext", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Error Decryption layout
                        AnimatedVisibility(visible = isDecryptionError) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0x1AEF4444)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0x40EF4444), RoundedCornerShape(16.dp))
                            ) {
                                Text(
                                    text = "Decompression or signature failed. Confirm that the master key and the pasted code segment are correct.",
                                    color = ObsidianRed,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

