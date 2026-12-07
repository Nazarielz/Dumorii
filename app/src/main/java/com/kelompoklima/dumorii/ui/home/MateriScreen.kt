package com.kelompoklima.dumorii.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.kelompoklima.dumorii.R
import com.kelompoklima.dumorii.ui.theme.*
import kotlin.math.roundToInt
import com.kelompoklima.dumorii.ui.components.BottomNav
import com.kelompoklima.dumorii.ui.components.HomeTab
import com.kelompoklima.dumorii.ui.components.NavHeight
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.dotPattern

// ---------------------------------------------------------------------------
// Model
// ---------------------------------------------------------------------------

// Kategori untuk menyaring daftar materi.
enum class MateriCategory(val label: String) {
    Semua("Semua"),
    KonsepDasar("Konsep Dasar"),
    KonsepLanjut("Konsep Lanjut"),
}

// Status pengerjaan setiap bab.
enum class BabStatus { Completed, InProgress, NotStarted, Locked }

/**
 * @param thumbnail resource drawable (Int), File, atau URL (String) dari backend
 */

// Menyimpan informasi setiap bab materi.
data class Bab(
    val id: Int,
    val number: Int,
    val title: String,
    val status: BabStatus,
    val category: MateriCategory,
    val thumbnail: Any? = null,
    val bookmarked: Boolean = false,
)

// Data contoh = persis seperti desain. Nanti diganti dari backend.
val sampleBabs = listOf(
    Bab(1, 1, "Pengenalan Komputer", BabStatus.Completed, MateriCategory.KonsepDasar,
        R.drawable.img_bab_1, bookmarked = true),
    Bab(2, 2, "Perangkat Keras", BabStatus.InProgress, MateriCategory.KonsepDasar,
        R.drawable.img_bab_2, bookmarked = false),
    Bab(3, 3, "Dasar-dasar Penggunaan", BabStatus.InProgress, MateriCategory.KonsepDasar,
        R.drawable.img_bab_3, bookmarked = true),
)



// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

@Composable
fun MateriScreen(
    babs: List<Bab> = sampleBabs,
    progress: Float = 0.65f,
    selectedTab: HomeTab = HomeTab.Materi,
    onBabClick: (Bab) -> Unit = {},
    onBookmarkToggle: (Bab, Boolean) -> Unit = { _, _ -> },
    onTabSelected: (HomeTab) -> Unit = {},
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Menyimpan kategori yang sedang dipilih.
    var category by rememberSaveable { mutableStateOf(MateriCategory.Semua) }

    // Status bookmark lokal (awalnya dari data). Nanti simpan ke backend lewat callback.
    val bookmarks = remember(babs) {
        mutableStateMapOf<Int, Boolean>().apply { babs.forEach { put(it.id, it.bookmarked) } }
    }

    // Menampilkan bab sesuai kategori yang dipilih.
    val visible = babs.filter { category == MateriCategory.Semua || it.category == category }

    Box(
        Modifier
            .fillMaxSize()
            .background(MapBackground)
            .dotPattern()
    ) {
        Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(Modifier.height(20.dp))

            // Filter kategori materi.
            LazyRow(
                contentPadding = PaddingValues(horizontal = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(MateriCategory.entries) { c ->
                    FilterChip(
                        label = c.label,
                        icon = if (c == MateriCategory.Semua) Icons.Rounded.GridView
                        else Icons.Outlined.Psychology,
                        selected = c == category,
                        onClick = { category = c },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Daftar kartu materi dan progres belajar.
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = NavHeight + bottomInset + 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item { HeroCard(progress) }

                items(visible, key = { it.id }) { bab ->
                    val marked = bookmarks[bab.id] ?: false
                    BabCard(
                        bab = bab,
                        bookmarked = marked,
                        onBookmark = {
                            bookmarks[bab.id] = !marked
                            onBookmarkToggle(bab, !marked)
                        },
                        onClick = { onBabClick(bab) },
                    )
                }
            }
        }

        // Navigasi utama di bagian bawah layar.
        BottomNav(
            selected = selectedTab,
            onSelect = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

// ---------------------------------------------------------------------------
// Filter chip
// ---------------------------------------------------------------------------

// Tombol filter untuk memilih kategori materi.
@Composable
private fun FilterChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val face = if (selected) SoftYellow else ChipColor
    val shadow = if (selected) SoftYellowShadow else ChipShadow
    val content = if (selected) BrownText else Color.White
    val iconTint = if (selected) BrownText else GoldIcon

    Box(Modifier.padding(bottom = 3.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .background(shadow, CircleShape)
        )
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(face)
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            Text(label, color = content, fontFamily = RubikBold, fontSize = 13.sp)
        }
    }
}

// ---------------------------------------------------------------------------
// Kartu "Pusat Materi Belajar"
// ---------------------------------------------------------------------------

// Menampilkan judul halaman dan ringkasan progres belajar.
@Composable
private fun HeroCard(progress: Float) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(listOf(HeroStart, HeroEnd)))
            .padding(start = 16.dp, end = 26.dp, top = 17.dp, bottom = 17.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            // Label modul edukasi.
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(TagBg)
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.MenuBook,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text("Modul Edukasi", color = Color.White, fontFamily = RubikBold, fontSize = 9.sp)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Pusat Materi Belajar",
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 24.sp,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Selesaikan bab taktik untuk membuka booster legendaris!",
                color = Color.White,
                fontFamily = NunitoRegular,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(0.8f),
            )
        }

        // Indikator persentase penyelesaian materi.
        ProgressRing(progress)
    }
}

// Membuat lingkaran progres dengan animasi.
@Composable
private fun ProgressRing(progress: Float, modifier: Modifier = Modifier) {
    // Cincin terisi dengan animasi saat layar dibuka
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(progress) { target = progress.coerceIn(0f, 1f) }
    val sweep by animateFloatAsState(target, tween(900), label = "ring")

    Box(modifier.size(68.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            val diameter = size.minDimension - stroke
            val topLeft = Offset(stroke / 2, stroke / 2)

            drawCircle(color = RingInner, radius = diameter / 2)
            drawArc(
                color = RingTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(stroke),
            )
            drawArc(
                color = SoftYellow,
                startAngle = -90f,
                sweepAngle = 360f * sweep,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(progress * 100).roundToInt()}%",
                color = SoftYellow,
                fontFamily = RubikBold,
                fontSize = 18.sp,
            )
            Text(
                text = "Selesai",
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 10.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Kartu Bab
// ---------------------------------------------------------------------------

// Menampilkan informasi, status, dan tombol aksi untuk setiap bab.
@Composable
private fun BabCard(
    bab: Bab,
    bookmarked: Boolean,
    onBookmark: () -> Unit,
    onClick: () -> Unit,
) {
    val locked = bab.status == BabStatus.Locked

    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 13.dp) // ruang untuk badge bookmark yang menonjol ke atas
            .alpha(if (locked) 0.6f else 1f)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(CardColor)
                .clickable(enabled = !locked, onClick = onClick)
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                // Gambar thumbnail bab.
                AsyncImage(
                    model = bab.thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(TagBg),
                )

                Spacer(Modifier.width(8.dp))

                Column(Modifier.weight(1f)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "BAB ${bab.number}",
                            color = Color.White,
                            fontFamily = RubikBold,
                            fontSize = 10.sp,
                        )
                        if (bab.status == BabStatus.Completed) DoneBadge()
                    }
                    Text(
                        text = bab.title,
                        color = Color.White,
                        fontFamily = RubikBold,
                        fontSize = 20.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = bab.status.subtitle(),
                        color = Color.White,
                        fontFamily = NunitoRegular,
                        fontSize = 12.sp,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Tombol disesuaikan dengan status pengerjaan bab.
            when (bab.status) {
                BabStatus.Completed -> PillButton(
                    text = "Ulas Bab",
                    face = BtnDark,
                    shadow = BtnDarkShadow,
                    contentColor = Color.White,
                    height = 28.dp,
                    fontSize = 13.sp,
                    icon = Icons.Rounded.Replay,
                    onClick = onClick,
                )

                BabStatus.InProgress -> PillButton(
                    text = "Lanjutkan Belajar",
                    face = SoftYellow,
                    shadow = SoftYellowShadow,
                    contentColor = BrownText,
                    height = 34.dp,
                    fontSize = 14.sp,
                    onClick = onClick,
                )

                BabStatus.NotStarted -> PillButton(
                    text = "Mulai Belajar",
                    face = SoftYellow,
                    shadow = SoftYellowShadow,
                    contentColor = BrownText,
                    height = 34.dp,
                    fontSize = 14.sp,
                    onClick = onClick,
                )

                BabStatus.Locked -> PillButton(
                    text = "Terkunci",
                    face = BtnDark,
                    shadow = BtnDarkShadow,
                    contentColor = Color(0xFF9A8A8E),
                    height = 34.dp,
                    fontSize = 14.sp,
                    icon = Icons.Rounded.Lock,
                    enabled = false,
                    onClick = {},
                )
            }
        }

        // Tombol bookmark pada bagian atas kartu.
        BookmarkBadge(
            bookmarked = bookmarked,
            onClick = onBookmark,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-9).dp, y = (-13).dp),
        )
    }
}

// Mengubah status bab menjadi teks keterangan.
private fun BabStatus.subtitle(): String = when (this) {
    BabStatus.Completed -> "Sub-bab selesai"
    BabStatus.InProgress -> "Sedang berlangsung"
    BabStatus.NotStarted -> "Belum dimulai"
    BabStatus.Locked -> "Selesaikan bab sebelumnya"
}

// Badge yang muncul ketika bab sudah selesai.
@Composable
private fun DoneBadge() {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(DoneBadge)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Rounded.Star,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(11.dp),
        )
        Spacer(Modifier.width(3.dp))
        Text("Selesai", color = Color.White, fontFamily = RubikBold, fontSize = 10.sp)
    }
}

// Tombol untuk menambah atau menghapus bookmark bab.
@Composable
private fun BookmarkBadge(
    bookmarked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(TagBg)
            .border(3.dp, MapBackground, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (bookmarked) "Hapus bookmark" else "Tambah bookmark",
            tint = if (bookmarked) SoftYellow else Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Tombol pil dengan "tebal" 3D di bawahnya, gaya yang sama dengan layar lain. */

// Komponen tombol dengan efek bayangan untuk tampilan 3D.
@Composable
private fun PillButton(
    text: String,
    face: Color,
    shadow: Color,
    contentColor: Color,
    height: Dp,
    fontSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Box(modifier.fillMaxWidth().height(height + 3.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .background(shadow, CircleShape)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.TopCenter)
                .clip(CircleShape)
                .background(face)
                .clickable(enabled = enabled, onClick = onClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(text, color = contentColor, fontFamily = RubikBold, fontSize = fontSize)
        }
    }
}

// Preview untuk melihat tampilan layar materi di Android Studio.
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun MateriScreenPreview() {
    MateriScreen()
}