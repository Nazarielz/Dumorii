package com.kelompoklima.dumorii.ui.profil

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.ui.theme.*

// Kartu pengaturan profil
@Composable
fun SettingsCard(
    sound: Boolean,
    onSound: (Boolean) -> Unit,
    onInfoCredit: () -> Unit,
    pinnedCount: Int,
    onSecurity: () -> Unit,
    onSaved: () -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(36.dp))
            .background(ProfileCard)
            .padding(start = 4.dp, end = 4.dp, top = 16.dp, bottom = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Pengaturan efek suara dan musik
        SettingRow(
            icon = Icons.Outlined.VolumeUp,
            title = "Sound FX & Musik",
            subtitle = "Efek suara arcade saat belajar",
            onClick = { onSound(!sound) },
        ) {
            YellowSwitch(checked = sound, onCheckedChange = onSound)
        }

        Spacer(Modifier.height(12.dp))

        // Menu informasi & kredit lisensi
        SettingRow(
            icon = Icons.Outlined.Info,
            title = "Info / Kredit",
            subtitle = "Lisensi aset, audio & pustaka",
            onClick = onInfoCredit,
        ) {
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(Modifier.height(12.dp))

        // Menu keamanan akun
        SettingRow(
            icon = Icons.Outlined.ManageAccounts,
            title = "Keamanan Akun",
            subtitle = "Email, kata sandi",
            onClick = onSecurity,
        ) {
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(Modifier.height(12.dp))

        // Menu materi yang disimpan
        SettingRow(
            icon = Icons.Rounded.Bookmark,
            title = "Tersimpan",
            subtitle = "$pinnedCount materi di-pin",
            onClick = onSaved,
        )

        Spacer(Modifier.height(44.dp))

        // Tombol keluar dari akun
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onLogout)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.Logout,
                contentDescription = null,
                tint = Color.Red,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Keluar dari Akun",
                color = Color.Red,
                fontFamily = RubikBold,
                fontSize = 12.sp,
            )
        }
    }
}

// Baris pengaturan dengan ikon, judul, dan komponen tambahan
@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(ProfileRow)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Ikon pengaturan
        Box(
            Modifier
                .size(36.dp)
                .background(ProfileIconCircle, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = ProfileGold, modifier = Modifier.size(19.dp))
        }

        Spacer(Modifier.width(12.dp))

        // Judul dan keterangan pengaturan
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontFamily = RubikBold, fontSize = 14.sp)
            Text(subtitle, color = Color.White, fontFamily = NunitoRegular, fontSize = 12.sp)
        }

        trailing()
    }
}

// Saklar kuning dengan animasi perubahan warna dan posisi
@Composable
private fun YellowSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val track by animateColorAsState(
        if (checked) YellowTop else SwitchOffTrack, tween(200), label = "track"
    )
    val knob by animateColorAsState(
        if (checked) SwitchOnKnob else SwitchOffKnob, tween(200), label = "knob"
    )
    val knobX by animateDpAsState(
        if (checked) 25.dp else 3.dp, tween(200), label = "knobX"
    )

    // Tampilan saklar yang dapat diaktifkan atau dinonaktifkan
    Box(
        Modifier
            .size(48.dp, 26.dp)
            .clip(CircleShape)
            .background(track)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = knobX)
                .size(20.dp)
                .background(knob, CircleShape)
        )
    }
}