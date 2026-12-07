package com.kelompoklima.dumorii.ui.auth

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompoklima.dumorii.data.remote.UserItem
import com.kelompoklima.dumorii.repository.DumoriiRepository
import com.kelompoklima.dumorii.repository.NetworkDumoriiRepository
import kotlinx.coroutines.launch
import java.security.MessageDigest
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kelompoklima.dumorii.di.DefaultAppContainer

// ViewModel untuk mengelola autentikasi (login, register), sesi user, dan pembaruan profil
class AuthViewModel(
    private val repository: DumoriiRepository = NetworkDumoriiRepository()
) : ViewModel() {

    // Status proses jaringan/autentikasi yang sedang berjalan
    var isLoading by mutableStateOf(false)
        private set

    // Data pengguna yang sedang masuk (null jika belum login / sudah logout)
    var currentUser by mutableStateOf<UserItem?>(null)
        private set

    // Mengubah teks password menjadi kode acak SHA-256 (64 karakter)
    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Proses Pendaftaran (Register) ke Oracle APEX melalui Repository
    fun register(
        email: String,
        name: String,
        password: String,
        confirmPassword: String,
        onSuccess: (UserItem) -> Unit,
        onError: (String) -> Unit
    ) {
        if (isLoading) return

        val cleanEmail = email.trim()
        val cleanName = name.trim()

        // Validasi input wajib, format email, panjang password, dan kecocokan konfirmasi
        when {
            cleanEmail.isEmpty() || cleanName.isEmpty() || password.isEmpty() -> {
                onError("Semua kolom wajib diisi")
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                onError("Format email tidak valid (contoh: nama@gmail.com)")
                return
            }
            password.length < 8 -> {
                onError("Password minimal 8 karakter")
                return
            }
            password != confirmPassword -> {
                onError("Konfirmasi password tidak cocok")
                return
            }
        }

        viewModelScope.launch {
            isLoading = true
            try {
                // 1. Cek apakah email sudah pernah didaftarkan
                val users = repository.getUsers()
                if (users.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
                    onError("Email sudah terdaftar, silakan login")
                    return@launch
                }

                // 2. Buat Octobyte ID otomatis & hash password sebelum dikirim
                val generatedUsername = cleanEmail.substringBefore("@").lowercase()
                val hashedPassword = hashPassword(password)

                val newUser = UserItem(
                    username = generatedUsername,
                    email = cleanEmail,
                    password = hashedPassword,
                    displayName = cleanName
                )

                // 3. Simpan user baru ke tabel USERS dan pastikan ID-nya terambil
                var createdUser = repository.insertUser(newUser) ?: newUser
                if (createdUser.id == null) {
                    val refreshedUsers = repository.getUsers()
                    createdUser = refreshedUsers.firstOrNull {
                        it.email.equals(cleanEmail, ignoreCase = true)
                    } ?: createdUser
                }

                // 4. Pastikan 5 Bab & 5 Level (Level 1 unlocked, Level 2-5 locked) selesai tersimpan dulu
                createdUser.id?.let { newUserId ->
                    try {
                        repository.seedInitialDataForUser(newUserId)
                    } catch (e: Exception) {
                        android.util.Log.e("DUMORII_SEED", "Gagal mengisi data awal user baru: ${e.message}")
                    }
                }

                currentUser = createdUser
                onSuccess(createdUser)
            } catch (e: Exception) {
                onError("Koneksi gagal: ${e.message}")
            } finally {
                // Pastikan indikator loading mati setelah proses selesai
                isLoading = false
            }
        }
    }

    // Proses Masuk (Login) dengan mencocokkan hash SHA-256
    fun login(
        userInput: String,
        password: String,
        onSuccess: (UserItem) -> Unit,
        onError: (String) -> Unit
    ) {
        if (isLoading) return

        val cleanInput = userInput.trim()

        // Pastikan input email/username dan password tidak kosong
        if (cleanInput.isEmpty() || password.isEmpty()) {
            onError("Email/ID dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            isLoading = true
            try {
                // Ambil daftar user & cocokkan email/username serta hash password
                val users = repository.getUsers()
                val hashedInput = hashPassword(password)

                val matchedUser = users.find {
                    (it.email.equals(cleanInput, ignoreCase = true) ||
                            it.username.equals(cleanInput, ignoreCase = true)) &&
                            it.password == hashedInput
                }

                if (matchedUser != null) {
                    currentUser = matchedUser
                    onSuccess(matchedUser)
                } else {
                    onError("Email/ID atau password salah")
                }
            } catch (e: Exception) {
                onError("Koneksi gagal: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    // Memperbarui nama tampilan dan email user ke Oracle APEX
    fun updateProfile(
        newDisplayName: String,
        newEmail: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = currentUser ?: return
        val userId = user.id ?: return
        val cleanName = newDisplayName.trim()
        val cleanEmail = newEmail.trim()

        // Validasi nama, email tidak kosong, dan format email
        if (cleanName.isEmpty() || cleanEmail.isEmpty()) {
            onError("Nama dan email tidak boleh kosong")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            onError("Format email tidak valid (contoh: nama@gmail.com)")
            return
        }

        viewModelScope.launch {
            isLoading = true
            try {
                val updatedUser = user.copy(
                    displayName = cleanName,
                    email = cleanEmail
                )
                val savedUser = repository.updateUser(userId, updatedUser) ?: updatedUser
                currentUser = savedUser
                onSuccess()
            } catch (e: Exception) {
                onError("Koneksi gagal: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    // Memperbarui foto profil user di state & Oracle APEX
    fun updatePhoto(
        newPhotoPath: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val user = currentUser ?: return
        val userId = user.id ?: return
        val updatedUser = user.copy(photoUrl = newPhotoPath)

        // Langsung perbarui UI agar perubahan foto langsung terlihat
        currentUser = updatedUser

        viewModelScope.launch {
            try {
                // Sinkronkan path foto profil ke server
                val savedUser = repository.updateUser(userId, updatedUser)
                if (savedUser != null) {
                    currentUser = savedUser
                    onSuccess()
                } else {
                    onError("Foto tersimpan lokal, gagal sinkron server")
                }
            } catch (e: Exception) {
                onError("Foto tersimpan lokal: ${e.message}")
            }
        }
    }

    // Mengubah password user di Oracle APEX dengan validasi SHA-256
    fun changePassword(
        currentPassword: String,
        newPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = currentUser ?: return
        val userId = user.id ?: return

        // Cek password lama & panjang minimal password baru
        if (hashPassword(currentPassword) != user.password) {
            onError("Password saat ini salah")
            return
        }
        if (newPassword.length < 8) {
            onError("Password baru minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            isLoading = true
            try {
                val updatedUser = user.copy(password = hashPassword(newPassword))
                val savedUser = repository.updateUser(userId, updatedUser) ?: updatedUser
                currentUser = savedUser
                onSuccess()
            } catch (e: Exception) {
                onError("Koneksi gagal: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    // Memulihkan data sesi user yang tersimpan secara lokal
    fun restoreSession(user: UserItem) {
        currentUser = user
    }

    // Menghapus data user aktif saat keluar dari akun
    fun logout() {
        currentUser = null
    }

    // Factory untuk membuat instance AuthViewModel dengan repository dari AppContainer
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = DefaultAppContainer()
                AuthViewModel(repository = container.dumoriiRepository)
            }
        }
    }
}