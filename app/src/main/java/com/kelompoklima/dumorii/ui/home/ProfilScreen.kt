package com.kelompoklima.dumorii.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.ui.components.BottomNav
import com.kelompoklima.dumorii.ui.components.HomeTab
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.NavHeight
import com.kelompoklima.dumorii.ui.components.dotPattern
import com.kelompoklima.dumorii.ui.profil.EditProfileDialog
import com.kelompoklima.dumorii.ui.profil.ProfileHeader
import com.kelompoklima.dumorii.ui.profil.SecurityDialog
import com.kelompoklima.dumorii.ui.profil.SettingsCard
import com.kelompoklima.dumorii.ui.theme.*

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

@Composable
fun ProfileScreen(
    name: String = "Bintang Petualang",
    username: String = "petualang_id",
    email: String = "",
    registeredEmail: String = "",
    photoModel: Any? = null,
    soundEnabled: Boolean = true,
    pinnedCount: Int = 0,
    selectedTab: HomeTab = HomeTab.Profil,
    onPhotoPicked: (Uri) -> Unit = {},
    onSoundChange: (Boolean) -> Unit = {},
    onInfoCreditClick: () -> Unit = {},
    onSecurityClick: () -> Unit = {},
    onForgotPassword: () -> Unit = {},
    onEditProfile: (String, String) -> Unit = { _, _ -> },
    onChangePassword: (String, String) -> Unit = { _, _ -> },
    onSavedClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    onTabSelected: (HomeTab) -> Unit = {},
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Menyimpan status pengaturan, foto lokal sementara, dan dialog.
    var sound by rememberSaveable { mutableStateOf(soundEnabled) }
    var activePhoto by remember(photoModel) { mutableStateOf(photoModel) }
    var showEdit by rememberSaveable { mutableStateOf(false) }
    var showSecurity by rememberSaveable { mutableStateOf(false) }

    // Pemilih foto bawaan Android (tanpa izin tambahan).
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            activePhoto = uri
            onPhotoPicked(uri)
        }
    }

    // Membuka galeri untuk memilih gambar profil.
    val launchPicker = {
        picker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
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
            // Header profil asli Anda (banner blur + avatar + tombol edit).
            ProfileHeader(
                name = name,
                username = username,
                photoModel = activePhoto,
                onAvatarClick = launchPicker,
                onEditClick = { showEdit = true },
            )

            Spacer(Modifier.height(17.dp))

            Text(
                text = "PENGATURAN & INFO",
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 13.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 28.dp),
            )

            Spacer(Modifier.height(28.dp))

            // Pengaturan suara, info/kredit, keamanan, bookmark, dan logout.
            SettingsCard(
                sound = sound,
                onSound = { sound = it; onSoundChange(it) },
                onInfoCredit = onInfoCreditClick,
                pinnedCount = pinnedCount,
                onSecurity = {
                    showSecurity = true
                    onSecurityClick()
                },
                onSaved = onSavedClick,
                onLogout = onLogout,
            )

            Spacer(Modifier.height(NavHeight + bottomInset + 24.dp))
        }

        // Navigasi utama di bagian bawah layar.
        BottomNav(
            selected = selectedTab,
            onSelect = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        // Lapisan gelap di belakang dialog mana pun.
        if (showEdit || showSecurity) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
            )
        }

        // Dialog untuk mengubah nama, email, dan foto profil.
        if (showEdit) {
            EditProfileDialog(
                initialName = name,
                initialEmail = email,
                photoModel = activePhoto,
                onChangePhoto = launchPicker,
                onDismiss = { showEdit = false },
                onSave = { newName, newEmail ->
                    onEditProfile(newName, newEmail)
                    showEdit = false
                },
            )
        }

        // Dialog untuk pengaturan keamanan dan perubahan password.
        if (showSecurity) {
            SecurityDialog(
                registeredEmail = registeredEmail,
                onDismiss = { showSecurity = false },
                onForgotPassword = onForgotPassword,
                onSubmit = { current, new ->
                    onChangePassword(current, new)
                    showSecurity = false
                },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Preview
// ---------------------------------------------------------------------------

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun ProfileScreenPreview() {
    ProfileScreen()
}