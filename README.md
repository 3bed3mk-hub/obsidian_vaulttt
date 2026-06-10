# Obsidian Vault 🖧

An immersive, premium, offline-first cybersecurity encryption utility for Android, styled with a high-fidelity dark terminal aesthetic inspired by modern cybersecurity tools.

## 🔒 Cryptographic Specifications
Obsidian Vault is fully offline and provides industrial-grade encryption matching the robust standard Python cryptography algorithms:
*   **Encryption Mode:** AES-256-GCM (Galois/Counter Mode) with Galois integrity tags.
*   **Key Derivation (KDF):** PBKDF2WithHmacSHA256 with `250,000` iterations.
*   **Nonce Handling:** 12-byte secure random salt nonces.
*   **Temporary Salt:** `"FEDERAL_SECURE_MATRIX_v1"`
*   **Data Encoding:** UTF-8 character arrays.

---

## 🛠️ Project Architecture

This application conforms to the modern **Model-View-ViewModel (MVVM)** architecture structure:

1.  **`com.example.crypto` (Model / Engine):** Contains the core mathematical algorithms:
    *   `SecuritySubsystem.kt` - Derives AES secret keys securely using PBKDF2.
    *   `FileCryptoEngine.kt` - Processes block bytes, encodes/decodes hex payloads, and performs GCM envelope encryptions.
2.  **`com.example.ui.viewmodel`:**
    *   `SecureSessionViewModel.kt` - Manages active derived keys, live-updating terminal action logs, SAF file picker stages, and notifications.
3.  **`com.example.ui.screens` (View Layer):**
    *   `SplashScreen` - Cybernetic kernel initialization sequence typewriter.
    *   `AuthScreen` - Multi-key tactile password entry pad.
    *   `DashboardScreen` - Hub showing quick status insights and terminal logs.
    *   `EncryptTextScreen` & `DecryptTextScreen` - Real-time text cryptology streams.
    *   `EncryptFileScreen` & `DecryptFileScreen` - File-system safe binary operations using SAF.
    *   `AboutScreen` - Visual read-out of security rules and parameters.

---

## 🚀 Installation & Build Instructions

1.  Open the project directory inside **Android Studio**.
2.  Maintain standard Gradle synchronization using Kotlin DSL (`build.gradle.kts`).
3.  Minimum SDK required: **Android SDK 26 (Android 8.0)**.
4.  Run or build using the standard Debug build variant config on an emulator or physical device.
5.  Enter clearance Master Password: **`78011`** to bypass tactical gates!
