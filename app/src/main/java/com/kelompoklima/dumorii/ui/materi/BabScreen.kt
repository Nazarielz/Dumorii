package com.kelompoklima.dumorii.ui.materi

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.kelompoklima.dumorii.R
import com.kelompoklima.dumorii.ui.components.BottomNav
import com.kelompoklima.dumorii.ui.components.HomeTab
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.NavHeight
import com.kelompoklima.dumorii.ui.components.dotPattern
import com.kelompoklima.dumorii.ui.theme.MateriBodyFont
import com.kelompoklima.dumorii.ui.theme.MateriBannerDepth
import com.kelompoklima.dumorii.ui.theme.MateriBannerText
import com.kelompoklima.dumorii.ui.theme.MateriBannerTop
import com.kelompoklima.dumorii.ui.theme.MateriButtonBg
import com.kelompoklima.dumorii.ui.theme.MateriChevron
import com.kelompoklima.dumorii.ui.theme.MateriGold
import com.kelompoklima.dumorii.ui.theme.MateriHighlight
import com.kelompoklima.dumorii.ui.theme.RubikBold

// ---------------------------------------------------------------------------
// Model
// ---------------------------------------------------------------------------

// Jenis blok konten yang dapat ditampilkan di dalam materi.
sealed interface MateriBlock {
    // Paragraf dengan bagian awal opsional yang diberi warna kuning.
    data class Paragraph(val text: String, val lead: String = "") : MateriBlock

    // Subjudul untuk membagi pembahasan materi.
    data class Heading(val text: String) : MateriBlock

    // Poin daftar dengan tanda bullet.
    data class Bullet(val text: String) : MateriBlock
}

// Menyimpan judul dropdown beserta daftar isi materinya.
data class MateriSection(
    val title: String,
    val blocks: List<MateriBlock>,
)

/**
 * Satu bab materi. BabScreen yang sama dipakai untuk semua bab,
 * yang berbeda hanya datanya.
 */

// Menyimpan informasi lengkap sebuah bab.
data class MateriBab(
    val id: Int,
    val chapterLabel: String,
    val title: String,
    @DrawableRes val image: Int,
    val sections: List<MateriSection>,
)

// Data contoh. Nanti diganti dari database.
val sampleMateriSections = listOf(
    MateriSection(
        title = "Otak Komputer: Arsitektur & Cara Kerja CPU",
        blocks = listOf(
            MateriBlock.Paragraph(
                lead = "Central Processing Unit (CPU)",
                text = " adalah sirkuit terpadu berupa kepingan tipis silikon mikro yang bertindak " +
                        "sebagai pusat komando dan otak utama dari setiap perangkat pintar, mulai dari " +
                        "konsol game, laptop, hingga ponsel di genggamanmu.",
            ),
            MateriBlock.Heading("1. Pengertian CPU"),
            MateriBlock.Paragraph(
                "CPU merupakan perangkat keras yang berfungsi menjalankan instruksi, melakukan " +
                        "perhitungan, dan mengatur jalannya proses di dalam komputer. Semakin baik " +
                        "kemampuan CPU, semakin cepat komputer dapat menjalankan berbagai tugas."
            ),
            MateriBlock.Heading("2. Komponen Utama CPU"),
            MateriBlock.Bullet("Control Unit (CU): Mengatur jalannya instruksi dan mengendalikan kerja komponen komputer."),
            MateriBlock.Bullet("Arithmetic Logic Unit (ALU): Melakukan operasi hitung dan perbandingan logika."),
            MateriBlock.Bullet("Register: Menyimpan data sementara yang sedang diproses oleh CPU."),
        ),
    ),
    MateriSection(
        title = "Memori Komputer: RAM & ROM",
        blocks = listOf(
            MateriBlock.Paragraph(
                lead = "RAM",
                text = " menyimpan data sementara selama komputer menyala, sedangkan ROM " +
                        "menyimpan instruksi dasar yang tidak hilang saat komputer dimatikan.",
            ),
        ),
    ),
)

// Daftar bab contoh. Nanti diganti dari database.
val sampleBabList = listOf(
    MateriBab(
        id = 1,
        chapterLabel = "OCTOBYTE · BAB 1",
        title = "Pengenalan Komputer",
        image = R.drawable.img_materi_cpu,
        sections = sampleMateriSections,
    ),
    MateriBab(
        id = 2,
        chapterLabel = "OCTOBYTE · BAB 2",
        title = "Perangkat Keras",
        image = R.drawable.img_materi_cpu, // TODO: ganti dengan gambar bab 2
        sections = listOf(
            MateriSection(
                title = "Judul dropdown bab 2",
                blocks = listOf(
                    MateriBlock.Paragraph("Isi paragraf bab 2..."),
                    MateriBlock.Heading("1. Sub judul"),
                    MateriBlock.Bullet("Poin pertama"),
                ),
            ),
        ),
    ),
    // Bab 3, 4, dst tinggal ditambah di sini
)

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------
private val HeaderRowHeight = 56.dp
/**
 * Layar detail satu bab materi (dropdown per topik).
 * Satu layar untuk semua bab: cukup ganti [bab].
 */
@Composable
fun BabScreen(
    bab: MateriBab = sampleBabList.first(),
    photoModel: Any? = null,
    @DrawableRes avatarRes: Int = R.drawable.img_avatar_monkey,
    initialBookmarked: Boolean = false,
    selectedTab: HomeTab = HomeTab.Materi,
    onBack: () -> Unit = {},
    onBookmarkChange: (Boolean) -> Unit = {},
    onBabCompleted: () -> Unit = {},
    onAvatarClick: () -> Unit = {},
    onTabSelected: (HomeTab) -> Unit = {},
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Menyimpan status bookmark dan dropdown yang sedang terbuka.
    var bookmarked by rememberSaveable(bab.id) { mutableStateOf(initialBookmarked) }
    var expanded by rememberSaveable(bab.id) { mutableIntStateOf(0) }

    // Mencatat indeks sub-bab yang sudah dibuka user (index 0 terbuka otomatis)
    val openedSections = remember(bab.id) {
        mutableStateSetOf<Int>().apply { if (bab.sections.isNotEmpty()) add(0) }
    }
    var completionTriggered by rememberSaveable(bab.id) { mutableStateOf(false) }

    LaunchedEffect(openedSections.size, bab.sections.size) {
        if (!completionTriggered && bab.sections.isNotEmpty() && openedSections.size >= bab.sections.size) {
            completionTriggered = true
            onBabCompleted()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MapBackground)
            .dotPattern()
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Memberi ruang agar konten tidak tertutup header.
            Spacer(Modifier.height(topInset + 12.dp + HeaderRowHeight + 8.dp))

            // Gambar utama bab materi.
            Image(
                painter = painterResource(bab.image),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp),
            )

            Spacer(Modifier.height(10.dp))

            // Menampilkan seluruh bagian materi dalam bentuk dropdown.
            bab.sections.forEachIndexed { index, section ->
                val isOpen = expanded == index

                SectionHeader(
                    title = section.title,
                    expanded = isOpen,
                    onClick = {
                        val nextState = if (isOpen) -1 else index
                        expanded = nextState
                        if (nextState != -1) {
                            openedSections.add(index)
                        }
                    },
                )

                // Isi dropdown muncul dan menghilang dengan animasi.
                AnimatedVisibility(
                    visible = isOpen,
                    enter = expandVertically(tween(250)) + fadeIn(tween(250)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(200)),
                ) {
                    SectionBody(section.blocks)
                }

                Spacer(Modifier.height(14.dp))
            }

            Spacer(Modifier.height(NavHeight + bottomInset + 24.dp))
        }

        // Header berisi tombol kembali, judul bab, bookmark, dan avatar.
        MateriHeader(
            chapterLabel = bab.chapterLabel,
            title = bab.title,
            photoModel = photoModel,
            avatarRes = avatarRes,
            bookmarked = bookmarked,
            onBack = onBack,
            onBookmark = {
                bookmarked = !bookmarked
                onBookmarkChange(bookmarked)
            },
            onAvatarClick = onAvatarClick,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        // Navigasi utama di bagian bawah layar.
        BottomNav(
            selected = selectedTab,
            onSelect = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

// ---------------------------------------------------------------------------
// Header: kembali, judul bab, bookmark, avatar
// ---------------------------------------------------------------------------

// Mengatur tampilan header halaman materi.
@Composable
private fun MateriHeader(
    chapterLabel: String,
    title: String,
    photoModel: Any?,
    @DrawableRes avatarRes: Int,
    bookmarked: Boolean,
    onBack: () -> Unit,
    onBookmark: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val resolvedAvatar: Any = photoModel?.takeIf { it !is String || it.isNotBlank() } ?: avatarRes

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MapBackground)
            .padding(top = topInset + 12.dp, bottom = 8.dp, start = 13.dp, end = 12.dp)
            .height(HeaderRowHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Tombol kembali ke halaman sebelumnya.
        HeaderCircleButton(onClick = onBack) {
            Icon(
                Icons.Rounded.ArrowBack,
                contentDescription = "Kembali",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                text = chapterLabel,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                maxLines = 1,
            )
            Text(
                text = title,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.width(8.dp))

        // Tombol untuk menyimpan atau menghapus bookmark.
        HeaderCircleButton(onClick = onBookmark) {
            Icon(
                imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (bookmarked) "Hapus dari tersimpan" else "Simpan materi",
                tint = if (bookmarked) MateriGold else Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(Modifier.width(8.dp))

        // Avatar profil yang menyesuaikan foto aktif pengguna.
        AsyncImage(
            model = resolvedAvatar,
            contentDescription = "Profil",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(45.dp)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape)
                .clickable(onClick = onAvatarClick),
        )
    }
}

// Tombol berbentuk lingkaran pada header.
@Composable
private fun HeaderCircleButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MateriButtonBg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

// ---------------------------------------------------------------------------
// Dropdown: banner kuning + isi
// ---------------------------------------------------------------------------

// Banner judul dropdown yang dapat dibuka dan ditutup.
@Composable
private fun SectionHeader(
    title: String,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    // Mengatur rotasi panah sesuai kondisi dropdown.
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(250),
        label = "chevron",
    )
    val shape = RoundedCornerShape(26.dp)

    Box(
        Modifier
            .padding(horizontal = 12.dp)
            .fillMaxWidth()
            .padding(bottom = 5.dp)
    ) {
        // Lapisan bawah (efek tebal 3D).
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 5.dp)
                .background(MateriBannerDepth, shape)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .clip(shape)
                .background(MateriBannerTop)
                .clickable(onClick = onClick)
                .padding(start = 18.dp, end = 64.dp, top = 12.dp, bottom = 12.dp),
        ) {
            Text(
                text = title,
                color = MateriBannerText,
                fontFamily = RubikBold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                modifier = Modifier.align(Alignment.CenterStart),
            )
        }

        // Panah yang berputar ketika dropdown dibuka.
        DropdownChevron(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 20.dp, bottom = 5.dp)
                .size(28.dp, 20.dp)
                .rotate(rotation),
        )
    }
}

/** Panah dropdown biasa (chevron ke bawah). Berputar 180° saat dropdown terbuka. */
@Composable
private fun DropdownChevron(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.08f, h * 0.15f)
            lineTo(w * 0.50f, h * 0.85f)
            lineTo(w * 0.92f, h * 0.15f)
        }
        drawPath(
            path = path,
            color = MateriChevron,
            style = Stroke(
                width = 5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

// Menampilkan isi materi berdasarkan jenis bloknya.
@Composable
private fun SectionBody(blocks: List<MateriBlock>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 31.dp, end = 24.dp, top = 12.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        blocks.forEach { block ->
            when (block) {
                // Paragraf dengan bagian awal berwarna kuning.
                is MateriBlock.Paragraph -> Text(
                    text = buildAnnotatedString {
                        if (block.lead.isNotEmpty()) {
                            withStyle(SpanStyle(color = MateriHighlight)) { append(block.lead) }
                        }
                        append(block.text)
                    },
                    color = Color.White,
                    fontFamily = MateriBodyFont,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                )

                // Subjudul materi.
                is MateriBlock.Heading -> Text(
                    text = block.text,
                    color = MateriHighlight,
                    fontFamily = MateriBodyFont,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )

                // Daftar materi dengan tanda bullet.
                is MateriBlock.Bullet -> Row(Modifier.padding(start = 6.dp)) {
                    Text(
                        text = "•",
                        color = Color.White,
                        fontFamily = MateriBodyFont,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = block.text,
                        color = Color.White,
                        fontFamily = MateriBodyFont,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

// Preview halaman detail bab materi.
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun BabScreenPreview() {
    BabScreen()
}