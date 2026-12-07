package com.kelompoklima.dumorii.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompoklima.dumorii.R
import com.kelompoklima.dumorii.data.remote.BabItem
import com.kelompoklima.dumorii.data.remote.LevelItem
import com.kelompoklima.dumorii.data.remote.QuestionItem
import com.kelompoklima.dumorii.repository.DumoriiRepository
import com.kelompoklima.dumorii.repository.NetworkDumoriiRepository
import com.kelompoklima.dumorii.ui.games.PictureOption
import com.kelompoklima.dumorii.ui.games.samplePictureOptions
import com.kelompoklima.dumorii.ui.materi.MateriBab
import com.kelompoklima.dumorii.ui.materi.MateriBlock
import com.kelompoklima.dumorii.ui.materi.MateriSection
import com.kelompoklima.dumorii.ui.materi.sampleBabList
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kelompoklima.dumorii.di.DefaultAppContainer
import org.json.JSONArray

// ViewModel utama yang mengelola state level, bab materi, soal game, & sinkronisasi data
class DumoriiViewModel(
    private val repository: DumoriiRepository = NetworkDumoriiRepository()
) : ViewModel() {

    // Status loading untuk indikator proses data
    var isLoading by mutableStateOf(false)
        private set

    var isInitialLoading by mutableStateOf(false)
        private set

    // Data mentah bab milik user aktif & cache seluruh bab dari server
    var rawBabs by mutableStateOf<List<BabItem>>(emptyList())
        private set

    private var allBabsCache by mutableStateOf<List<BabItem>>(emptyList())

    // Data mentah level user aktif & daftar soal game
    var rawLevels by mutableStateOf<List<LevelItem>>(emptyList())
        private set

    var questions by mutableStateOf<List<QuestionItem>>(emptyList())
        private set

    // ID user yang sedang aktif di sesi data ini
    private var currentActiveUserId by mutableIntStateOf(-1)

    // State sesi permainan aktif (nyawa, level aktif, & progres soal 0f..1f)
    var activeLevelNumber by mutableIntStateOf(1)
        private set

    var lives by mutableIntStateOf(3)
        private set

    var gameProgress by mutableFloatStateOf(0f)
        private set

    // Pengaturan suara game
    var soundEnabled by mutableStateOf(true)

    // Memuat seluruh data milik user dari Oracle APEX secara paralel melalui Repository
    fun loadUserData(
        userId: Int,
        cachedStatuses: Map<Int, String> = emptyMap(),
        onLevelsSynced: (Map<Int, String>) -> Unit = {}
    ) {
        currentActiveUserId = userId

        // Terapkan cache status level lebih dulu agar UI cepat tampil
        if (cachedStatuses.isNotEmpty()) {
            applyCachedLevels(cachedStatuses)
        }

        isLoading = true
        if (rawBabs.isEmpty()) {
            isInitialLoading = true
        }

        viewModelScope.launch {
            try {
                coroutineScope {
                    // Ambil data levels, babs, dan questions secara paralel
                    val levelsDeferred = async { repository.getLevelsByUser(userId) }
                    val babsDeferred = async { repository.getAllBabs() }
                    val questionsDeferred = async { repository.getQuestions() }

                    val userLevels = levelsDeferred.await()
                    val fetchedBabs = babsDeferred.await()
                    val fetchedQuestions = questionsDeferred.await()

                    // 1. Proses & gabungkan status level user (1..5) dengan data lokal/server
                    if (userLevels.isNotEmpty()) {
                        val previousLocalByNum = rawLevels.associateBy { it.levelNumber ?: 0 }
                        val serverByNum = userLevels.associateBy { it.levelNumber ?: 0 }

                        val mergedLevels = (1..5).map { num ->
                            val srv = serverByNum[num]
                            val loc = previousLocalByNum[num]
                            val template = sampleLevels.firstOrNull { it.id == num }
                            val localStatus = cachedStatuses[num] ?: loc?.status
                            val bestStatus = resolveHighestStatus(srv?.status, localStatus)

                            (srv ?: loc ?: LevelItem(
                                id = null,
                                userId = userId,
                                levelNumber = num,
                                xFraction = template?.xFraction ?: 0.5f,
                                yDp = template?.y?.value ?: (100f + (num - 1) * 140f),
                                status = if (num == 1) "unlocked" else "locked"
                            )).copy(
                                xFraction = template?.xFraction ?: 0.5f,
                                yDp = template?.y?.value ?: (100f + (num - 1) * 140f),
                                status = bestStatus
                            )
                        }
                        rawLevels = mergedLevels

                        val statusMap = mergedLevels.associate {
                            (it.levelNumber ?: 0) to (it.status ?: "locked")
                        }
                        onLevelsSynced(statusMap)
                    } else {
                        // Jika belum ada level di server, buat default level 1..5 lalu simpan ke server
                        val defaultLevels = (1..5).map { num ->
                            val template = sampleLevels.firstOrNull { it.id == num }
                            val status = cachedStatuses[num] ?: if (num == 1) "unlocked" else "locked"
                            LevelItem(
                                id = null,
                                userId = userId,
                                levelNumber = num,
                                xFraction = template?.xFraction ?: 0.5f,
                                yDp = template?.y?.value ?: (100f + (num - 1) * 140f),
                                status = status
                            )
                        }
                        rawLevels = defaultLevels
                        onLevelsSynced(defaultLevels.associate { (it.levelNumber ?: 0) to (it.status ?: "locked") })

                        defaultLevels.forEach { item ->
                            repository.insertLevel(item)?.let { saved ->
                                rawLevels = rawLevels.map {
                                    if (it.levelNumber == saved.levelNumber) saved else it
                                }
                            }
                        }
                    }

                    // 2. Proses & gabungkan data Babs (Materi) milik user aktif
                    if (fetchedBabs.isNotEmpty()) {
                        allBabsCache = fetchedBabs
                        val serverUserBabs = fetchedBabs
                            .filter { it.userId == userId }
                            .sortedBy { it.number }

                        val previousLocalByNum = rawBabs.associateBy { it.number }
                        val serverByNum = serverUserBabs.associateBy { it.number }

                        rawBabs = (1..5).mapNotNull { num ->
                            val srv = serverByNum[num]
                            val loc = previousLocalByNum[num]
                            when {
                                srv != null && loc != null -> srv.copy(
                                    status = resolveHighestBabStatus(srv.status, loc.status),
                                    isBookmarked = if (loc.isBookmarked.equals("Y", true)) "Y" else srv.isBookmarked
                                )
                                srv != null -> srv
                                loc != null -> loc
                                else -> null
                            }
                        }
                    }

                    // 3. Simpan daftar soal game bila berhasil diambil
                    if (fetchedQuestions.isNotEmpty()) {
                        questions = fetchedQuestions
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("DUMORII_DATA", "Gagal memuat data user: ${e.message}")
            } finally {
                // Pastikan indikator loading selalu berhenti setelah proses selesai
                isLoading = false
                isInitialLoading = false
            }
        }
    }

    // Memilih status level tertinggi agar progres yang sudah tercapai tidak mundur
    private fun resolveHighestStatus(statusA: String?, statusB: String?): String {
        fun rank(s: String?): Int = when (s?.lowercase()) {
            "completed" -> 3
            "unlocked", "current" -> 2
            else -> 1
        }
        return if (rank(statusB) > rank(statusA)) statusB!! else (statusA ?: "locked")
    }

    // Memilih status bab tertinggi agar progres belajar/buka bab tetap terjaga
    private fun resolveHighestBabStatus(statusA: String?, statusB: String?): String {
        fun rank(s: String?): Int = when (s?.lowercase()) {
            "completed" -> 4
            "unlocked", "in_progress" -> 3
            "not_started" -> 2
            else -> 1
        }
        return if (rank(statusB) > rank(statusA)) statusB!! else (statusA ?: "locked")
    }

    // Mengubah data tabel LEVELS menjadi LevelNode untuk HomeScreen (selalu lengkap 1..5 & koordinat rapi)
    fun getUiLevels(): List<LevelNode> {
        val byNumber = rawLevels
            .groupBy { it.levelNumber ?: 0 }
            .mapValues { (_, list) ->
                list.maxByOrNull { item ->
                    when (item.status?.lowercase()) {
                        "completed" -> 3
                        "unlocked", "current" -> 2
                        else -> 1
                    }
                }!!
            }

        return (1..5).map { levelNum ->
            val item = byNumber[levelNum]
            val template = sampleLevels.firstOrNull { it.id == levelNum }
            val state = when (item?.status?.lowercase()) {
                "completed" -> LevelState.Completed
                "unlocked", "current" -> LevelState.Current
                else -> if (levelNum == 1 && item == null) LevelState.Current else LevelState.Locked
            }
            LevelNode(
                id = levelNum,
                xFraction = template?.xFraction ?: 0.5f,
                y = template?.y ?: (100.dp + ((levelNum - 1) * 140).dp),
                state = state,
                type = if (levelNum == 5) LevelType.Final else LevelType.Normal
            )
        }
    }

    // Mengubah data tabel BABS menjadi model Bab untuk MateriScreen & TersimpanScreen (selalu lengkap 1..5)
    fun getUiBabs(): List<Bab> {
        if (rawBabs.isEmpty()) return sampleBabs

        val byNumber = rawBabs
            .groupBy { it.number }
            .mapValues { (_, list) ->
                list.maxByOrNull { item ->
                    when (item.status.lowercase()) {
                        "completed" -> 4
                        "unlocked", "in_progress" -> 3
                        "not_started" -> 2
                        else -> 1
                    }
                }!!
            }

        return (1..5).map { babNumber ->
            val item = byNumber[babNumber]
            val template = sampleBabs.firstOrNull { it.number == babNumber }

            val status = when (item?.status?.lowercase()) {
                "completed" -> BabStatus.Completed
                "unlocked", "in_progress" -> BabStatus.InProgress
                "not_started" -> BabStatus.NotStarted
                else -> if (babNumber == 1 && item == null) BabStatus.NotStarted else BabStatus.Locked
            }

            val category = when (item?.category?.lowercase()) {
                "konsep dasar", "hardware", "software" -> MateriCategory.KonsepDasar
                "konsep lanjut", "network", "security" -> MateriCategory.KonsepLanjut
                else -> template?.category ?: MateriCategory.KonsepDasar
            }

            // Pilih gambar thumbnail sesuai nomor bab
            val thumbnailRes = when (babNumber) {
                1 -> R.drawable.img_bab_1
                2 -> R.drawable.img_bab_2
                3 -> R.drawable.img_bab_3
                4 -> R.drawable.img_bab_1
                5 -> R.drawable.img_bab_2
                else -> R.drawable.img_bab_1
            }

            Bab(
                id = item?.id ?: babNumber,
                number = babNumber,
                title = item?.title ?: template?.title ?: "Bab $babNumber",
                status = status,
                category = category,
                thumbnail = thumbnailRes,
                bookmarked = item?.isBookmarked.equals("Y", ignoreCase = true)
            )
        }
    }

    // Membentuk detail MateriBab (header + dropdown sub-bab dari CONTENT) untuk BabScreen
    fun getMateriBab(babNumber: Int): MateriBab {
        val dbBab = rawBabs.firstOrNull { it.number == babNumber }
        val template = sampleBabList.firstOrNull { it.id == babNumber }

        // Cari konten terpanjang yang tersedia di cache sebagai cadangan bila konten user masih pendek
        val masterContent = allBabsCache
            .filter { it.number == babNumber && !it.content.isNullOrBlank() }
            .maxByOrNull { it.content?.length ?: 0 }
            ?.content

        val chosenContent = when {
            (dbBab?.content?.length ?: 0) >= 600 -> dbBab?.content
            (masterContent?.length ?: 0) >= 600 -> masterContent
            else -> dbBab?.content
        }

        val babTitle = dbBab?.title ?: template?.title ?: "Materi Bab $babNumber"
        val imageRes = when (babNumber) {
            1 -> R.drawable.img_materi_cpu
            2 -> R.drawable.img_cpu
            3 -> R.drawable.img_ram
            4 -> R.drawable.img_monitor
            5 -> R.drawable.img_mouse
            else -> R.drawable.img_materi_cpu
        }

        val parsedSections = parseContentToSections(chosenContent)
        val isDetailedContent = parsedSections.size >= 2 && (chosenContent?.length ?: 0) >= 600

        // Gunakan template bawaan jika konten dari server belum lengkap
        val finalSections = if (isDetailedContent) {
            parsedSections
        } else {
            template?.sections ?: parsedSections
        }

        return MateriBab(
            id = babNumber,
            chapterLabel = "OCTOBYTE · BAB $babNumber",
            title = babTitle,
            image = imageRes,
            sections = finalSections.ifEmpty {
                listOf(
                    MateriSection(
                        title = babTitle,
                        blocks = listOf(MateriBlock.Paragraph("Konten materi belum tersedia."))
                    )
                )
            }
        )
    }

    // Memecah teks mentah CONTENT menjadi beberapa bagian (section & block UI) berdasarkan marker
    private fun parseContentToSections(rawContent: String?): List<MateriSection> {
        if (rawContent.isNullOrBlank()) return emptyList()

        val sections = mutableListOf<MateriSection>()
        var currentTitle: String? = null
        val currentBlocks = mutableListOf<MateriBlock>()

        rawContent.lines().forEach { rawLine ->
            val line = rawLine.trim()
            when {
                line.isEmpty() -> Unit

                // Judul bagian baru ditandai dengan ===Judul===
                line.startsWith("===") && line.endsWith("===") && line.length > 6 -> {
                    if (currentTitle != null) {
                        sections.add(MateriSection(currentTitle, currentBlocks.toList()))
                        currentBlocks.clear()
                    }
                    currentTitle = line.removePrefix("===").removeSuffix("===").trim()
                }

                // Sub-judul di dalam bagian
                line.startsWith("## ") -> {
                    currentBlocks.add(MateriBlock.Heading(line.removePrefix("## ").trim()))
                }

                // Butir daftar (bullet)
                line.startsWith("- ") -> {
                    currentBlocks.add(MateriBlock.Bullet(line.removePrefix("- ").trim()))
                }

                // Paragraf biasa atau paragraf dengan awalan label sebelum tanda ':'
                else -> {
                    val colonIndex = line.indexOf(':')
                    if (colonIndex in 1..30) {
                        val lead = line.substring(0, colonIndex)
                        val rest = line.substring(colonIndex)
                        currentBlocks.add(MateriBlock.Paragraph(text = rest, lead = lead))
                    } else {
                        currentBlocks.add(MateriBlock.Paragraph(text = line))
                    }
                }
            }
        }

        if (currentTitle != null) {
            sections.add(MateriSection(currentTitle, currentBlocks.toList()))
        }

        return sections
    }

    // Menghitung rasio progres bab yang sudah selesai (0f..1f)
    fun getMateriProgress(): Float {
        val list = getUiBabs()
        if (list.isEmpty()) return 0f
        val completed = list.count { it.status == BabStatus.Completed }
        return completed.toFloat() / list.size.toFloat()
    }

    // Menyimpan perubahan status bookmark bab (lokal dulu lalu sinkron ke Repository)
    fun toggleBookmark(babId: Int, isBookmarked: Boolean) {
        val flag = if (isBookmarked) "Y" else "N"
        val baseList = ensureCompleteBabList(currentActiveUserId.takeIf { it > 0 })
        val updatedList = baseList.map { item ->
            if ((item.id ?: item.number) == babId || item.number == babId) {
                item.copy(isBookmarked = flag)
            } else {
                item
            }
        }
        rawBabs = updatedList

        val target = updatedList.firstOrNull { (it.id ?: it.number) == babId || it.number == babId } ?: return
        viewModelScope.launch {
            try {
                val dbId = target.id
                if (dbId != null) {
                    repository.updateBab(dbId, target)
                } else if (target.userId > 0) {
                    repository.insertBab(target)?.let { saved ->
                        rawBabs = rawBabs.map { if (it.number == saved.number) saved else it }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("DUMORII_DATA", "Gagal update bookmark: ${e.message}")
            }
        }
    }

    // Menandai bab selesai & membuka bab berikutnya melalui Repository
    fun completeBab(babNumber: Int, userId: Int? = null) {
        val effectiveUserId = userId ?: currentActiveUserId.takeIf { it > 0 }
        val currentUiList = getUiBabs()
        val targetUi = currentUiList.firstOrNull { it.number == babNumber } ?: return
        if (targetUi.status == BabStatus.Completed) return

        val baseList = ensureCompleteBabList(effectiveUserId)

        val updatedList = baseList.map { item ->
            when (item.number) {
                babNumber -> item.copy(status = "completed")
                babNumber + 1 -> if (item.status.equals("locked", ignoreCase = true)) {
                    item.copy(status = "unlocked")
                } else {
                    item
                }
                else -> item
            }
        }
        rawBabs = updatedList

        viewModelScope.launch {
            try {
                updatedList.filter { it.number == babNumber || it.number == babNumber + 1 }.forEach { bab ->
                    val dbId = bab.id
                    if (dbId != null) {
                        repository.updateBab(dbId, bab)
                    } else if (bab.userId > 0) {
                        repository.insertBab(bab)?.let { saved ->
                            rawBabs = rawBabs.map { if (it.number == saved.number) saved else it }
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("DUMORII_DATA", "Gagal update progres bab: ${e.message}")
            }
        }
    }

    // Memastikan daftar BabItem selalu lengkap 1..5 sebelum diubah atau dikirim ke server
    private fun ensureCompleteBabList(userId: Int?): List<BabItem> {
        val currentUiList = getUiBabs()
        return currentUiList.map { uiBab ->
            rawBabs.firstOrNull { it.number == uiBab.number } ?: BabItem(
                id = null,
                userId = userId ?: 0,
                number = uiBab.number,
                title = uiBab.title,
                category = if (uiBab.category == MateriCategory.KonsepLanjut) "Konsep Lanjut" else "Konsep Dasar",
                status = when (uiBab.status) {
                    BabStatus.Completed -> "completed"
                    BabStatus.InProgress, BabStatus.NotStarted -> "unlocked"
                    BabStatus.Locked -> "locked"
                },
                isBookmarked = if (uiBab.bookmarked) "Y" else "N",
                content = "-"
            )
        }
    }

    // -----------------------------------------------------------------------
    // LOGIKA GAME & SOAL (NYAWA, PROGRES SOAL, & BUKA LEVEL)
    // -----------------------------------------------------------------------

    // Menginisialisasi ulang nyawa & progres saat memulai level tertentu
    fun startLevel(levelNumber: Int) {
        activeLevelNumber = levelNumber
        lives = 3
        gameProgress = 0f
    }

    // Memperbarui progres permainan dengan batas aman 0f sampai 1f
    fun advanceGameProgress(newProgress: Float) {
        gameProgress = newProgress.coerceIn(0f, 1f)
    }

    // Mengambil soal yang cocok dengan level aktif & tipe game (dengan fallback tipe game serupa)
    fun getQuestionForGameType(gameType: String): QuestionItem? {
        return questions.lastOrNull {
            it.levelId == activeLevelNumber && it.gameType.equals(gameType, ignoreCase = true)
        } ?: questions.firstOrNull { it.gameType.equals(gameType, ignoreCase = true) }
    }

    // Mengubah string JSON array atau teks terpisah koma menjadi List<String> opsi jawaban
    fun parseOptionsJson(optionsJson: String?): List<String> {
        if (optionsJson.isNullOrBlank()) return emptyList()
        val trimmed = optionsJson.trim()
        return try {
            if (trimmed.startsWith("[")) {
                val array = JSONArray(trimmed)
                List(array.length()) { index -> array.getString(index).trim() }
            } else {
                trimmed.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // Memetakan kata kunci nama/jenis hardware ke resource drawable lokal
    @DrawableRes
    fun resolveHardwareDrawable(keyword: String?, fallback: Int = R.drawable.img_ram): Int {
        val key = keyword?.lowercase().orEmpty()
        return when {
            "cpu" in key || "processor" in key -> R.drawable.img_cpu
            "ram" in key || "memori" in key -> R.drawable.img_ram
            "monitor" in key || "layar" in key || "visual" in key -> R.drawable.img_monitor
            "mouse" in key || "kursor" in key -> R.drawable.img_mouse
            "gpu" in key || "grafis" in key -> R.drawable.img_gpu
            "ssd" in key || "penyimpanan" in key -> R.drawable.img_ssd
            "keyboard" in key || "ketik" in key -> R.drawable.img_keyboard
            "speaker" in key || "suara" in key -> R.drawable.img_speaker
            "headphone" in key || "suara2" in key -> R.drawable.img_headphone
            "motherboard" in key || "mobo" in key -> R.drawable.img_motherboard
            "mic" in key || "suara3" in key -> R.drawable.img_mic
            else -> fallback
        }
    }

    // Menyusun daftar opsi gambar (PictureOption) untuk game tebak gambar & memastikan jawaban benar disertakan
    fun buildPictureOptions(
        optionsJson: String?,
        requiredAnswer: String? = null
    ): List<PictureOption> {
        val parsed = parseOptionsJson(optionsJson).toMutableList()
        val labels = if (parsed.isEmpty()) {
            val base = samplePictureOptions.map { it.label }.toMutableList()
            if (!requiredAnswer.isNullOrBlank() &&
                base.none { it.equals(requiredAnswer.trim(), ignoreCase = true) }
            ) {
                base[base.lastIndex] = requiredAnswer.trim()
            }
            base
        } else {
            if (!requiredAnswer.isNullOrBlank() &&
                parsed.none { it.equals(requiredAnswer.trim(), ignoreCase = true) }
            ) {
                if (parsed.size >= 4) parsed[parsed.lastIndex] = requiredAnswer.trim()
                else parsed.add(requiredAnswer.trim())
            }
            parsed
        }

        return labels.mapIndexed { idx, label ->
            val fallbackRes = when (idx) {
                0 -> R.drawable.img_cpu
                1 -> R.drawable.img_ram
                2 -> R.drawable.img_monitor
                else -> R.drawable.img_mouse
            }
            PictureOption(
                id = "opt_$idx",
                image = resolveHardwareDrawable(label, fallbackRes),
                label = label
            )
        }
    }

    // Memeriksa jawaban user dan mengurangi nyawa (minimal 0) jika salah
    fun verifyAnswer(userAnswer: String, correctAnswer: String?): Boolean {
        if (correctAnswer.isNullOrBlank()) return true
        val isCorrect = userAnswer.trim().equals(correctAnswer.trim(), ignoreCase = true)
        if (!isCorrect) {
            lives = (lives - 1).coerceAtLeast(0)
        }
        return isCorrect
    }

    // Menandai level aktif selesai & otomatis membuka level berikutnya melalui Repository
    fun completeActiveLevel(onUpdated: (Map<Int, String>) -> Unit = {}) {
        val currentNum = activeLevelNumber
        val effectiveUserId = currentActiveUserId.takeIf { it > 0 }

        val baseList = ensureCompleteLevelList(effectiveUserId)

        val updatedList = baseList.map { lvl ->
            val num = lvl.levelNumber ?: 0
            when {
                num == currentNum -> lvl.copy(status = "completed")
                num == currentNum + 1 && lvl.status.equals("locked", ignoreCase = true) ->
                    lvl.copy(status = "unlocked")
                else -> lvl
            }
        }
        rawLevels = updatedList

        val statusMap = updatedList.associate {
            (it.levelNumber ?: 0) to (it.status ?: "locked")
        }
        onUpdated(statusMap)

        viewModelScope.launch {
            try {
                updatedList
                    .filter { it.levelNumber == currentNum || it.levelNumber == currentNum + 1 }
                    .forEach { lvl ->
                        val dbId = lvl.id
                        if (dbId != null) {
                            repository.updateLevel(dbId, lvl)
                        } else if ((lvl.userId ?: 0) > 0) {
                            repository.insertLevel(lvl)?.let { saved ->
                                rawLevels = rawLevels.map {
                                    if (it.levelNumber == saved.levelNumber) saved else it
                                }
                            }
                        }
                    }
            } catch (e: Exception) {
                android.util.Log.e("DUMORII_DATA", "Gagal simpan status level: ${e.message}")
            }
        }
    }

    // Memastikan daftar level selalu lengkap 1..5 sebelum diperbarui atau disimpan
    private fun ensureCompleteLevelList(userId: Int?): List<LevelItem> {
        val currentUiList = getUiLevels()
        return (1..5).map { num ->
            val existing = rawLevels.firstOrNull { it.levelNumber == num }
            if (existing != null) {
                existing
            } else {
                val uiNode = currentUiList.firstOrNull { it.id == num }
                val template = sampleLevels.firstOrNull { it.id == num }
                LevelItem(
                    id = null,
                    userId = userId ?: 0,
                    levelNumber = num,
                    xFraction = template?.xFraction ?: 0.5f,
                    yDp = template?.y?.value ?: (100f + (num - 1) * 140f),
                    status = when (uiNode?.state) {
                        LevelState.Completed -> "completed"
                        LevelState.Current -> "unlocked"
                        else -> if (num == 1) "unlocked" else "locked"
                    }
                )
            }
        }
    }

    // Menerapkan status level dari cache lokal ke rawLevels
    fun applyCachedLevels(cachedStatuses: Map<Int, String>) {
        if (cachedStatuses.isEmpty()) return

        if (rawLevels.isNotEmpty()) {
            rawLevels = rawLevels.map { lvl ->
                val num = lvl.levelNumber ?: return@map lvl
                val cachedStatus = cachedStatuses[num]
                if (cachedStatus != null) lvl.copy(status = cachedStatus) else lvl
            }
        } else {
            rawLevels = (1..5).map { num ->
                val template = sampleLevels.firstOrNull { it.id == num }
                val cachedStatus = cachedStatuses[num] ?: if (num == 1) "unlocked" else "locked"
                LevelItem(
                    id = null,
                    userId = currentActiveUserId.takeIf { it > 0 },
                    levelNumber = num,
                    xFraction = template?.xFraction ?: 0.5f,
                    yDp = template?.y?.value ?: (100f + (num - 1) * 140f),
                    status = cachedStatus
                )
            }
        }
    }

    // Mereset seluruh state data saat logout atau ganti akun
    fun clearData() {
        rawBabs = emptyList()
        allBabsCache = emptyList()
        rawLevels = emptyList()
        questions = emptyList()
        currentActiveUserId = -1
        isLoading = false
        isInitialLoading = false
        lives = 3
        activeLevelNumber = 1
        gameProgress = 0f
    }

    // Factory untuk membuat instance DumoriiViewModel dengan repository dari AppContainer
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = DefaultAppContainer()
                DumoriiViewModel(repository = container.dumoriiRepository)
            }
        }
    }
}