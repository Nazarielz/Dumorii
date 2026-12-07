package com.kelompoklima.dumorii.ui.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.theme.*

// ---------------------------------------------------------------------------
// Header: banner + foto + nama
// ---------------------------------------------------------------------------

@Composable
fun ProfileHeader(
    name: String,
    username: String,
    photoModel: Any?,
    onAvatarClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // Banner profil sebagai latar belakang header
    Box(
        Modifier
            .fillMaxWidth()
            .height(205.dp)
    ) {
        if (photoModel != null) {
            // Banner otomatis menyesuaikan foto profil yang dipilih & diberi efek blur
            AsyncImage(
                model = photoModel,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(8.dp),
            )
            // Lapisan gelap tipis agar kontras teks & tombol tetap nyaman dibaca
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
        } else {
            // Banner default saat user belum memasang foto profil
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF4A1822), Color(0xFF320E15))
                        )
                    )
            )
        }

        // Bayangan tipis di atas supaya ikon status bar tetap terbaca
        Box(
            Modifier
                .fillMaxWidth()
                .height(topInset + 16.dp)
                .background(Brush.verticalGradient(listOf(Color(0x66000000), Color.Transparent)))
        )

        // Pudar ke warna latar di bagian bawah banner
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, MapBackground)))
        )

        // Tombol untuk membuka dialog edit profil
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = topInset, end = 19.dp)
                .padding(bottom = 3.dp)
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .offset(y = 3.dp)
                    .background(ProfileYellowShadow, CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(50.dp, 26.dp)
                    .clip(CircleShape)
                    .background(ProfileYellow)
                    .clickable(onClick = onEditClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = "Edit profil",
                    tint = ProfileBrown,
                    modifier = Modifier.size(15.dp),
                )
            }
        }

        // Foto profil dan informasi nama pengguna
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 66.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Foto profil yang dapat diketuk untuk mengganti foto
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFF5A4A4E))
                    .border(3.dp, Color.White, CircleShape)
                    .clickable(onClick = onAvatarClick),
                contentAlignment = Alignment.Center,
            ) {
                if (photoModel != null) {
                    AsyncImage(
                        model = photoModel,
                        contentDescription = "Foto profil. Ketuk untuk mengganti",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    // Ikon profil default standar
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = "Foto profil default. Ketuk untuk mengganti",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(30.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Menampilkan nama dan username dalam satu kartu
            Box(Modifier.padding(bottom = 3.dp)) {
                Box(
                    Modifier
                        .matchParentSize()
                        .offset(y = 3.dp)
                        .background(ProfileNamePillShadow, RoundedCornerShape(20.dp))
                )
                Column(
                    modifier = Modifier
                        .widthIn(min = 232.dp, max = 320.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ProfileNamePill)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = name,
                        color = Color.White,
                        fontFamily = RubikBold,
                        fontSize = 22.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "@$username",
                        color = Color(0xFFE8D5D5),
                        fontFamily = NunitoRegular,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}