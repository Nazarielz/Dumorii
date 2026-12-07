package com.kelompoklima.dumorii.ui.auth

import android.content.Context
import com.kelompoklima.dumorii.data.remote.UserItem

// Mengelola sesi login, cache status level, dan file foto profil di SharedPreferences / penyimpanan lokal
class SessionManager(context: Context) {

    // Penyimpanan SharedPreferences privat khusus sesi user Dumorii
    private val prefs = context.getSharedPreferences("dumorii_user_session", Context.MODE_PRIVATE)

    // Menyalin foto yang dipilih dari galeri ke penyimpanan internal aplikasi agar permanen
    fun saveProfilePhotoFromUri(context: Context, uri: android.net.Uri): String? {
        return try {
            val fileName = "profile_avatar_${System.currentTimeMillis()}.jpg"
            val destFile = java.io.File(context.filesDir, fileName)
            // Salin stream gambar dari URI ke file internal aplikasi
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            val savedPath = destFile.absolutePath
            // Simpan path file lokal ke preferences agar tetap terbaca setelah restart
            prefs.edit().putString("photo_url", savedPath).apply()
            savedPath
        } catch (e: Exception) {
            android.util.Log.e("DUMORII_SESSION", "Gagal menyalin foto profil: ${e.message}")
            null
        }
    }

    // Menyimpan data akun ke penyimpanan lokal saat login berhasil atau profil diubah
    fun saveUser(user: UserItem) {
        prefs.edit().apply {
            putInt("id", user.id ?: -1)
            putString("username", user.username)
            putString("email", user.email)
            putString("password", user.password)
            putString("display_name", user.displayName)
            putString("photo_url", user.photoUrl)
            apply()
        }
    }

    // Mengambil data akun yang tersimpan (null jika belum pernah login / sudah logout)
    fun getSavedUser(): UserItem? {
        val id = prefs.getInt("id", -1)
        if (id == -1) return null

        // Pastikan field inti akun tersedia sebelum membentuk UserItem
        val username = prefs.getString("username", null) ?: return null
        val email = prefs.getString("email", null) ?: return null
        val password = prefs.getString("password", null) ?: return null

        return UserItem(
            id = id,
            username = username,
            email = email,
            password = password,
            displayName = prefs.getString("display_name", null),
            photoUrl = prefs.getString("photo_url", null)
        )
    }

    // Menyimpan status setiap level (misal: "1:completed,2:completed,3:unlocked") ke lokal
    fun saveLevelStatuses(userId: Int, statuses: Map<Int, String>) {
        val serialized = statuses.entries.joinToString(",") { "${it.key}:${it.value}" }
        prefs.edit().putString("level_statuses_$userId", serialized).apply()
    }

    // Mengambil cache status level terakhir yang tersimpan di HP
    fun getLevelStatuses(userId: Int): Map<Int, String> {
        val raw = prefs.getString("level_statuses_$userId", null) ?: return emptyMap()
        // Ubah string "level:status,..." kembali menjadi Map<Int, String>
        return raw.split(",")
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val levelNum = parts[0].toIntOrNull()
                    if (levelNum != null) levelNum to parts[1] else null
                } else null
            }
            .toMap()
    }

    // Menghapus sesi lokal saat user menekan tombol Logout
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}