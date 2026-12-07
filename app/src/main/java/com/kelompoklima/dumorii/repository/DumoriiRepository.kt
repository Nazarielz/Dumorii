package com.kelompoklima.dumorii.repository

import com.kelompoklima.dumorii.data.remote.ApiClient
import com.kelompoklima.dumorii.data.remote.ApiService
import com.kelompoklima.dumorii.data.remote.BabItem
import com.kelompoklima.dumorii.data.remote.LevelItem
import com.kelompoklima.dumorii.data.remote.QuestionItem
import com.kelompoklima.dumorii.data.remote.UserItem
import com.kelompoklima.dumorii.ui.home.sampleLevels
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

// Kontrak operasi data utama aplikasi (memudahkan penggantian implementasi & unit test)
interface DumoriiRepository {
    // Operasi data pengguna (login, daftar, edit profil)
    suspend fun getUsers(): List<UserItem>
    suspend fun insertUser(user: UserItem): UserItem?
    suspend fun updateUser(id: Int, user: UserItem): UserItem?

    // Operasi data level permainan per pengguna
    suspend fun getLevelsByUser(userId: Int): List<LevelItem>
    suspend fun insertLevel(level: LevelItem): LevelItem?
    suspend fun updateLevel(id: Int, level: LevelItem): Boolean

    // Operasi data bab materi pembelajaran
    suspend fun getAllBabs(): List<BabItem>
    suspend fun insertBab(bab: BabItem): BabItem?
    suspend fun updateBab(id: Int, bab: BabItem): Boolean

    // Pengambilan soal game & pembuatan data awal saat akun baru dibuat
    suspend fun getQuestions(): List<QuestionItem>
    suspend fun seedInitialDataForUser(newUserId: Int)
}

// Implementasi repository yang mengambil & mengirim data ke Oracle APEX via Retrofit
class NetworkDumoriiRepository(
    private val apiService: ApiService = ApiClient.instance
) : DumoriiRepository {

    // Mengambil seluruh data user dari server; lempar error jika gagal
    override suspend fun getUsers(): List<UserItem> {
        val response = apiService.getUsers()
        if (!response.isSuccessful) throw Exception("Gagal mengambil data user (${response.code()})")
        return response.body()?.items.orEmpty()
    }

    // Mendaftarkan user baru ke server; lempar error jika gagal
    override suspend fun insertUser(user: UserItem): UserItem? {
        val response = apiService.insertUser(user)
        if (!response.isSuccessful) throw Exception("Gagal mendaftar (${response.code()})")
        return response.body()
    }

    // Memperbarui data profil user berdasarkan ID; lempar error jika gagal
    override suspend fun updateUser(id: Int, user: UserItem): UserItem? {
        val response = apiService.updateUser(id, user)
        if (!response.isSuccessful) throw Exception("Gagal memperbarui profil (${response.code()})")
        return response.body()
    }

    // Mengambil daftar level milik user tertentu dan mengurutkannya berdasarkan nomor level
    override suspend fun getLevelsByUser(userId: Int): List<LevelItem> {
        val response = apiService.getLevels()
        if (!response.isSuccessful) return emptyList()
        return response.body()?.items.orEmpty()
            .filter { it.userId == userId }
            .sortedBy { it.levelNumber ?: 0 }
    }

    // Menambahkan data level baru ke server; kembalikan null jika gagal
    override suspend fun insertLevel(level: LevelItem): LevelItem? {
        val response = apiService.insertLevel(level)
        return if (response.isSuccessful) response.body() else null
    }

    // Mengupdate progres/status level berdasarkan ID; kembalikan true jika sukses
    override suspend fun updateLevel(id: Int, level: LevelItem): Boolean {
        return apiService.updateLevel(id, level).isSuccessful
    }

    // Mengambil semua data bab materi dari server
    override suspend fun getAllBabs(): List<BabItem> {
        val response = apiService.getBabs()
        return if (response.isSuccessful) response.body()?.items.orEmpty() else emptyList()
    }

    // Menambahkan data bab baru ke server; kembalikan null jika gagal
    override suspend fun insertBab(bab: BabItem): BabItem? {
        val response = apiService.insertBab(bab)
        return if (response.isSuccessful) response.body() else null
    }

    // Mengupdate status/bookmark/konten bab berdasarkan ID; kembalikan true jika sukses
    override suspend fun updateBab(id: Int, bab: BabItem): Boolean {
        return apiService.updateBab(id, bab).isSuccessful
    }

    // Mengambil seluruh daftar soal game dari server
    override suspend fun getQuestions(): List<QuestionItem> {
        val response = apiService.getQuestions()
        return if (response.isSuccessful) response.body()?.items.orEmpty() else emptyList()
    }

    // Membuat 5 bab materi & 5 level awal secara paralel untuk pengguna baru
    override suspend fun seedInitialDataForUser(newUserId: Int) {
        // Judul dan kategori bawaan untuk bab 1 sampai 5
        val defaultTitles = mapOf(
            1 to ("Pengenalan Hardware Komputer" to "Konsep Dasar"),
            2 to ("Unit Pemrosesan & Memori" to "Konsep Dasar"),
            3 to ("Media Penyimpanan Data" to "Konsep Dasar"),
            4 to ("Perangkat Input, Output, dan Pengolah Grafis" to "Konsep Lanjut"),
            5 to ("Manajemen Daya, Perakitan, dan Troubleshooting" to "Konsep Lanjut")
        )

        coroutineScope {
            // Kirim data awal 5 bab secara bersamaan (bab 1 terbuka, sisanya terkunci)
            val babJobs = (1..5).map { babNum ->
                async {
                    val (title, category) = defaultTitles[babNum]!!
                    apiService.insertBab(
                        BabItem(
                            userId = newUserId,
                            number = babNum,
                            title = title,
                            category = category,
                            status = if (babNum == 1) "unlocked" else "locked",
                            isBookmarked = "N",
                            content = "-"
                        )
                    )
                }
            }

            // Kirim data awal 5 level secara bersamaan sesuai koordinat template
            val levelJobs = sampleLevels.map { template ->
                async {
                    apiService.insertLevel(
                        LevelItem(
                            userId = newUserId,
                            levelNumber = template.id,
                            xFraction = template.xFraction,
                            yDp = template.y.value,
                            status = if (template.id == 1) "unlocked" else "locked"
                        )
                    )
                }
            }

            // Tunggu seluruh proses insert bab dan level selesai
            (babJobs + levelJobs).awaitAll()
        }
    }
}