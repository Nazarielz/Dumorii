package com.kelompoklima.dumorii.ui.profil

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.dotPattern
import com.kelompoklima.dumorii.ui.theme.*

// Model item kredit & sumber aset
private data class CreditAssetItem(
    val category: String,
    val title: String,
    val creator: String,
    val displayUrl: String,
    val fullUrl: String,
    val icon: ImageVector,
)

@Composable
fun CreditLicenseScreen(
    onBack: () -> Unit = {},
) {
    val context = LocalContext.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val creditItems = listOf(
        CreditAssetItem(
            category = "TIPOGRAFI",
            title = "Font",
            creator = "Google Fonts",
            displayUrl = "fonts.google.com",
            fullUrl = "https://fonts.google.com",
            icon = Icons.Outlined.FontDownload,
        ),
        CreditAssetItem(
            category = "AUDIO & SFX",
            title = "SFX & Audio Game",
            creator = "Pixabay & Suno AI",
            displayUrl = "pixabay.com",
            fullUrl = "https://pixabay.com",
            icon = Icons.Outlined.VolumeUp,
        ),
        CreditAssetItem(
            category = "DESAIN & UI",
            title = "Desain UI & Ilustrasi",
            creator = "Dzulfickry Ismail",
            displayUrl = "figma.com",
            fullUrl = "https://www.figma.com",
            icon = Icons.Outlined.Brush,
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MapBackground)
            .dotPattern()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = topInset + 16.dp, bottom = bottomInset + 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header: Tombol Kembali + Judul Kredit/Lisensi
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ProfileRow)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Text(
                    text = "Kredit/Lisensi",
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 18.sp,
                )
            }

            Spacer(Modifier.height(28.dp))

            // Kartu kontainer utama (selaras dengan SettingsCard)
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(36.dp))
                    .background(ProfileCard)
                    .padding(horizontal = 12.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                creditItems.forEach { item ->
                    CreditRow(
                        item = item,
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.fullUrl))
                            context.startActivity(intent)
                        },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Dumorii v1.0.0",
                color = Color.White.copy(alpha = 0.45f),
                fontFamily = NunitoRegular,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun CreditRow(
    item: CreditAssetItem,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(ProfileRow)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Ikon lingkaran
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(ProfileIconCircle, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = ProfileGold,
                modifier = Modifier.size(21.dp),
            )
        }

        Spacer(Modifier.width(12.dp))

        // Kategori, Judul, Kreator, dan Link Web
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.category,
                color = ProfileYellow,
                fontFamily = RubikBold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.title,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 15.sp,
            )
            Text(
                text = item.creator,
                color = Color.White.copy(alpha = 0.85f),
                fontFamily = NunitoRegular,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.displayUrl,
                color = ProfileGold,
                fontFamily = NunitoRegular,
                fontSize = 12.sp,
            )
        }

        Icon(
            imageVector = Icons.Rounded.OpenInNew,
            contentDescription = "Buka tautan",
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun CreditLicenseScreenPreview() {
    CreditLicenseScreen()
}