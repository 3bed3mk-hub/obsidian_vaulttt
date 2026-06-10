package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crypto.FileCryptoEngine
import com.example.crypto.SecuritySubsystem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class AuthState {
    object Idle : AuthState()
    object Verifying : AuthState()
    object Granted : AuthState()
    object Denied : AuthState()
}

data class ConsoleLog(
    val timestamp: String,
    val level: String,
    val message: String
)

class SecureSessionViewModel : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _sessionKey = MutableStateFlow<ByteArray?>(null)
    val sessionKey: StateFlow<ByteArray?> = _sessionKey.asStateFlow()

    private val _consoleLogs = MutableStateFlow<List<ConsoleLog>>(emptyList())
    val consoleLogs: StateFlow<List<ConsoleLog>> = _consoleLogs.asStateFlow()

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent: SharedFlow<String> = _snackbarEvent.asSharedFlow()

    // Loaded file state for Encryption/Decryption UI
    val selectedEncryptUri = MutableStateFlow<Uri?>(null)
    val selectedEncryptName = MutableStateFlow("")
    val selectedEncryptSize = MutableStateFlow(0L)

    val selectedDecryptUri = MutableStateFlow<Uri?>(null)
    val selectedDecryptName = MutableStateFlow("")
    val selectedDecryptSize = MutableStateFlow(0L)

    init {
        addLog("SYSTEM", "CORE KERNEL ONLINE - OBSTACLE DETECTION ACTIVE")
        addLog("SYSTEM", "AES-256-GCM SUBSYSTEM INTEGRATED")
    }

    fun addLog(level: String, message: String) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val timeStr = sdf.format(Date())
        val newLog = ConsoleLog(timeStr, level.uppercase(), message)
        _consoleLogs.value = _consoleLogs.value + newLog
    }

    fun triggerNotification(message: String) {
        viewModelScope.launch {
            _snackbarEvent.emit(message)
        }
    }

    fun verifyPassword(password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Verifying
            addLog("AUTH", "ATTEMPTING OPERATOR CLEARANCE AUTHENTICATION...")
            delay(1200) // Simulating cryptoprocessor access delay

            val correctPassword = "78011"
            if (password == correctPassword) {
                _authState.value = AuthState.Granted
                addLog("AUTH", "OPERATOR CLEARANCE GRANTED [LEVEL 4]")
                
                // Derive key in background securely
                try {
                    val key = SecuritySubsystem.getMasterKey(password)
                    _sessionKey.value = key
                    addLog("CRYPTO", "DERIVED AES-256 SESSION KEY SUCCESSFULLY")
                    addLog("SYSTEM", "SECURE DATA COMMUNICATIONS PORT OPENED")
                } catch (e: Exception) {
                    addLog("CRITICAL", "PBKDF2 KEY DERIVATION FAILURE: ${e.message}")
                    _authState.value = AuthState.Denied
                }
            } else {
                _authState.value = AuthState.Denied
                addLog("WARN", "ACCESS DENIED - AUTHORIZATION SIGNATURE INVALID")
            }
        }
    }

    fun resetAuth() {
        _authState.value = AuthState.Idle
    }

    fun clearSession() {
        _sessionKey.value = null
        _authState.value = AuthState.Idle
        selectedEncryptUri.value = null
        selectedEncryptName.value = ""
        selectedEncryptSize.value = 0L
        selectedDecryptUri.value = null
        selectedDecryptName.value = ""
        selectedDecryptSize.value = 0L
        addLog("SYSTEM", "OPERATOR TERMINATED ACTIVE SESSION. KEYS CLEARED")
    }

    // SAF File selection loading
    fun loadFileForEncryption(context: Context, uri: Uri) {
        val details = getFileNameAndSize(context, uri)
        selectedEncryptUri.value = uri
        selectedEncryptName.value = details.first
        selectedEncryptSize.value = details.second
        addLog("SYS", "STAGED FOR ENCRYPTION: ${details.first} (${formatSize(details.second)})")
    }

    fun loadFileForDecryption(context: Context, uri: Uri) {
        val details = getFileNameAndSize(context, uri)
        selectedDecryptUri.value = uri
        selectedDecryptName.value = details.first
        selectedDecryptSize.value = details.second
        addLog("SYS", "STAGED FOR DECRYPTION: ${details.first} (${formatSize(details.second)})")
    }

    fun clearSelectedEncryptFile() {
        selectedEncryptUri.value = null
        selectedEncryptName.value = ""
        selectedEncryptSize.value = 0L
    }

    fun clearSelectedDecryptFile() {
        selectedDecryptUri.value = null
        selectedDecryptName.value = ""
        selectedDecryptSize.value = 0L
    }

    private fun getFileNameAndSize(context: Context, uri: Uri): Pair<String, Long> {
        var name = "untitled.dat"
        var size = 0L
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) {
                        name = cursor.getString(nameIndex) ?: name
                    }
                    if (sizeIndex != -1) {
                        size = cursor.getLong(sizeIndex)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SecureSessionViewModel", "Error reading file meta query", e)
        }
        return Pair(name, size)
    }

    fun formatSize(sizeInBytes: Long): String {
        if (sizeInBytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(sizeInBytes.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format(Locale.US, "%.2f %s", sizeInBytes / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
    }
}
