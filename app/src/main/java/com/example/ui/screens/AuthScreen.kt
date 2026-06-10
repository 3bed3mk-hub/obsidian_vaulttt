package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianRed
import com.example.ui.theme.ObsidianRedDim
import com.example.ui.theme.PrimPurple
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.TransparentPurpleBorder
import com.example.ui.theme.VaultCardBg
import com.example.ui.theme.WhiteSelected
import com.example.ui.viewmodel.AuthState
import com.example.ui.viewmodel.SecureSessionViewModel
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    viewModel: SecureSessionViewModel,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val authState by viewModel.authState.collectAsState()
    var enteredPasscode by remember { mutableStateOf("") }
    val maxPasscodeLength = 5

    // Automatically trigger navigation after successful validation
    LaunchedEffect(authState) {
        if (authState is AuthState.Granted) {
            delay(1000) // Keep the beautiful ACCESS GRANTED state briefly
            onAuthSuccess()
        }
    }

    // Handles key presses on digit view
    val onDigitClick: (String) -> Unit = { digit ->
        if (enteredPasscode.length < maxPasscodeLength && authState !is AuthState.Verifying) {
            enteredPasscode += digit
            if (enteredPasscode.length == maxPasscodeLength) {
                viewModel.verifyPassword(enteredPasscode)
            }
        }
    }

    val onBackSpaceClick: () -> Unit = {
        if (enteredPasscode.isNotEmpty() && authState !is AuthState.Verifying) {
            enteredPasscode = enteredPasscode.dropLast(1)
            viewModel.resetAuth()
        }
    }

    val onClearClick: () -> Unit = {
        if (authState !is AuthState.Verifying) {
            enteredPasscode = ""
            viewModel.resetAuth()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(24.dp)
            .testTag("auth_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            // Lock Option / Badge Header using Obsidian Glass shape
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x1AFFFFFF))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(GlassBorder, AccentPurple.copy(alpha = 0.3f))
                        ),
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (authState is AuthState.Granted) Icons.Default.LockOpen else Icons.Default.Lock,
                    contentDescription = "Lock Secure",
                    tint = when (authState) {
                        is AuthState.Granted -> AccentPurple
                        is AuthState.Denied -> ObsidianRed
                        else -> AccentPurple
                    },
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Enter Master Key",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = WhiteSelected,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Enter the 5-digit credentials to unlock the vault",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = MutedSlateText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Display of premium glass code bullets
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until maxPasscodeLength) {
                    val hasDigit = i < enteredPasscode.length
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(
                                if (hasDigit) {
                                    Brush.linearGradient(listOf(SparkPurple, PrimPurple))
                                } else {
                                    Brush.radialGradient(listOf(Color(0xFF202025), Color(0xFF121215)))
                                }
                            )
                            .border(
                                1.dp,
                                if (hasDigit) SparkPurple else GlassBorder,
                                CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Dynamic secure status banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when (authState) {
                            is AuthState.Granted -> Color(0x3334D399) // Glass mint green
                            is AuthState.Denied -> Color(0x33F87171)  // Glass light ruby red
                            else -> Color(0x1FFFFFFF)               // Translucent glass white
                        }
                    )
                    .border(
                        1.dp,
                        when (authState) {
                            is AuthState.Granted -> Color(0xFF34D399)
                            is AuthState.Denied -> ObsidianRed
                            else -> TransparentPurpleBorder
                        },
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (authState) {
                    is AuthState.Idle -> {
                        Text(
                            text = "Awaiting credentials...",
                            fontSize = 13.sp,
                            color = WhiteSelected.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.testTag("auth_status_idle")
                        )
                    }
                    is AuthState.Verifying -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = AccentPurple,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Deriving cryptographic keys...",
                                fontSize = 13.sp,
                                color = AccentPurple,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("auth_status_verifying")
                            )
                        }
                    }
                    is AuthState.Granted -> {
                        Text(
                            text = "Access Granted",
                            fontSize = 14.sp,
                            color = Color(0xFF34D399),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.testTag("auth_status_granted")
                        )
                    }
                    is AuthState.Denied -> {
                        Text(
                            text = "Invalid credentials. Try again.",
                            fontSize = 14.sp,
                            color = ObsidianRed,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("auth_status_denied")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Premium Tactile Interactive Numpad
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "BACK")
                )

                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        row.forEach { char ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0x1FFFFFFF))
                                    .border(
                                        1.dp,
                                        if (char == "C" || char == "BACK") Color(0x14FFFFFF) else TransparentPurpleBorder.copy(alpha = 0.12f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        when (char) {
                                            "C" -> onClearClick()
                                            "BACK" -> onBackSpaceClick()
                                            else -> onDigitClick(char)
                                        }
                                    }
                                    .testTag("numpad_$char"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (char == "BACK") {
                                    Icon(
                                        imageVector = Icons.Default.Backspace,
                                        contentDescription = "Backspace",
                                        tint = WhiteSelected,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = char,
                                        fontSize = 20.sp,
                                        color = if (char == "C") ObsidianRed else AccentPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

