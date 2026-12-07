package com.kelompoklima.dumorii.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.kelompoklima.dumorii.ui.components.BottomNav
import com.kelompoklima.dumorii.ui.components.HomeTab
import com.kelompoklima.dumorii.ui.components.NavHeight
import com.kelompoklima.dumorii.ui.theme.*
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.dotPattern


// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

/**
 * Daftar bab yang di-bookmark.
 *
 * @param babs     bab yang tersimpan (default: bab ber-bookmark dari data contoh)
 * @param onBabClick dipanggil saat kartu bab diketuk
 * @param onUnsave dipanggil saat tombol "Tersimpan" diketuk (bab dihapus dari daftar)
 */
@Composable
fun TersimpanScreen(
    babs: List<Bab> = sampleBabs.filter { it.bookmarked },
    selectedTab: HomeTab = HomeTab.Materi,
    onBack: () -> Unit = {},
    onBabClick: (Bab) -> Unit = {},
    onUnsave: (Bab) -> Unit = {},
    onTabSelected: (HomeTab) -> Unit = {},
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Menyimpan daftar bookmark dalam state lokal agar langsung diperbarui saat dihapus
    val saved = remember(babs) { mutableStateListOf<Bab>().apply { addAll(babs) } }

    // Latar belakang, header, daftar bab, dan navigasi bawah
    Box(
        Modifier
            .fillMaxSize()
            .background(MapBackground)
            .dotPattern()
    ) {
        Column(Modifier.fillMaxSize()) {
            SavedHeader(onBack = onBack)

            // Tampilan ketika belum ada bab yang disimpan
            if (saved.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(bottom = NavHeight + bottomInset),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Belum ada materi yang disimpan",
                        color = Color.White,
                        fontFamily = NunitoRegular,
                        fontSize = 14.sp,
                    )
                }
            } else {
                // Menampilkan daftar bab yang sudah di-bookmark
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 58.dp,
                        bottom = NavHeight + bottomInset + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(31.dp),
                ) {
                    items(saved, key = { it.id }) { bab ->
                        SavedBabCard(
                            bab = bab,
                            onClick = { onBabClick(bab) },
                            onUnsave = {
                                saved.remove(bab)
                                onUnsave(bab)
                            },
                        )
                    }
                }
            }
        }

        // Navigasi utama aplikasi
        BottomNav(
            selected = selectedTab,
            onSelect = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

// ---------------------------------------------------------------------------
// Header: kembali, judul, ikon bookmark
// ---------------------------------------------------------------------------

@Composable
private fun SavedHeader(onBack: () -> Unit) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topInset + 12.dp, start = 14.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Tombol kembali ke halaman sebelumnya
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SavedCircleBtn)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.ArrowBack,
                contentDescription = "Kembali",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(Modifier.width(33.dp))

        Text(
            text = "Tersimpan",
            color = Color.White,
            fontFamily = RubikBold,
            fontSize = 20.sp,
            modifier = Modifier.weight(1f),
        )

        // Ikon penanda halaman bookmark
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SavedCircleBtn),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.BookmarkBorder,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Kartu bab tersimpan
// ---------------------------------------------------------------------------

@Composable
private fun SavedBabCard(
    bab: Bab,
    onClick: () -> Unit,
    onUnsave: () -> Unit,
) {
    Column(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(SavedCard)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            // Thumbnail bab
            AsyncImage(
                model = bab.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SavedThumbBg),
            )

            Spacer(Modifier.width(8.dp))

            // Informasi nomor, judul, dan status bab
            Column(Modifier.weight(1f)) {
                Text(
                    text = "BAB ${bab.number}",
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 9.sp,
                )
                Text(
                    text = bab.title,
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 21.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = bab.status.savedSubtitle(),
                    color = Color.White,
                    fontFamily = NunitoRegular,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 3.dp),
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Tombol untuk menghapus bab dari daftar bookmark
        SavedButton(onClick = onUnsave)
    }
}

// Mengubah status bab menjadi teks yang ditampilkan pada kartu
private fun BabStatus.savedSubtitle(): String = when (this) {
    BabStatus.Completed -> "Sub-bab selesai"
    BabStatus.InProgress -> "Sedang berlangsung"
    BabStatus.NotStarted -> "Belum dimulai"
    BabStatus.Locked -> "Selesaikan bab sebelumnya"
}

/** Tombol "Tersimpan" dengan efek tebal 3D di bawahnya. */
@Composable
private fun SavedButton(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(30.dp)
    ) {
        // Bayangan tombol untuk memberikan efek 3D
        Box(
            Modifier
                .fillMaxWidth()
                .height(27.dp)
                .align(Alignment.BottomCenter)
                .background(SavedBtnShadow, CircleShape)
        )

        // Tombol bookmark yang dapat ditekan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(27.dp)
                .align(Alignment.TopCenter)
                .clip(CircleShape)
                .background(SavedBtn)
                .clickable(onClick = onClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.Bookmark,
                contentDescription = null,
                tint = SavedGold,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = "Tersimpan",
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 13.sp,
            )
        }
    }
}

// Preview tampilan halaman tersimpan
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun TersimpanScreenPreview() {
    TersimpanScreen()
}