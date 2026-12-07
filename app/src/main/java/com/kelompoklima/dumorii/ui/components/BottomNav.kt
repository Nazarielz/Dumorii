package com.kelompoklima.dumorii.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.ui.theme.*

// Menentukan pilihan halaman pada Bottom Navigation.
enum class HomeTab { Beranda, Materi, Profil }

// Menentukan tinggi Bottom Navigation.
val NavHeight = 74.dp

// Warna dasar bagian bawah navigasi.
private val NavBackground = Color(0xFF1E0509)

// Bottom Navigation untuk berpindah antarhalaman.
@Composable
fun BottomNav(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {

        // Gradasi transparan sebagai efek pudar di atas navigasi.
        Box(
            Modifier
                .fillMaxWidth()
                .height(18.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(NavBackground.copy(alpha = 0f), NavBackground)
                    )
                )
        )

        // Menampilkan tiga pilihan halaman secara horizontal.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavBackground)
                .navigationBarsPadding()
                .height(NavHeight - 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItem(
                label = "Beranda",
                icon = Icons.Outlined.Home,
                selected = selected == HomeTab.Beranda,
                onClick = { onSelect(HomeTab.Beranda) },
                modifier = Modifier.weight(1f),
            )

            NavItem(
                label = "Materi",
                icon = Icons.Outlined.MenuBook,
                selected = selected == HomeTab.Materi,
                onClick = { onSelect(HomeTab.Materi) },
                modifier = Modifier.weight(1f),
            )

            NavItem(
                label = "Profil",
                icon = Icons.Outlined.PersonOutline,
                selected = selected == HomeTab.Profil,
                onClick = { onSelect(HomeTab.Profil) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

// Komponen untuk menampilkan satu item navigasi.
@Composable
private fun NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center,
    ) {
        // Tampilan khusus untuk tab yang sedang aktif.
        if (selected) {
            Box(Modifier.padding(bottom = 3.dp)) {

                // Bayangan di bawah pil kuning.
                Box(
                    Modifier
                        .matchParentSize()
                        .offset(y = 3.dp)
                        .background(YellowShadow, CircleShape)
                )

                // Pil kuning berisi ikon dan nama halaman aktif.
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(YellowTop, YellowBottom)))
                        .clickable(onClick = onClick)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = YellowText,
                        modifier = Modifier.size(22.dp)
                    )

                    Text(
                        label,
                        color = YellowText,
                        fontFamily = RubikBold,
                        fontSize = 14.sp
                    )
                }
            }

        } else {
            // Tampilan tab yang tidak sedang aktif.
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onClick)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )

                Text(
                    label,
                    color = Color.White,
                    fontFamily = NunitoRegular,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// Preview Bottom Navigation dengan tab Beranda sebagai pilihan aktif.
@Preview(showBackground = true, backgroundColor = 0xFF2A0508, widthDp = 402)
@Composable
private fun BottomNavPreview() {
    BottomNav(selected = HomeTab.Beranda, onSelect = {})
}