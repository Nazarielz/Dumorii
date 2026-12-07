package com.kelompoklima.dumorii.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.ui.theme.*

// Halaman pendaftaran akun pengguna.
@Composable
fun RegisterScreen(
    isLoading: Boolean = false,
    onRegister: (email: String, name: String, password: String, confirmPassword: String) -> Unit =
        { _, _, _, _ -> },
) {
    // Menyimpan data formulir dan status visibilitas password.
    var email by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmVisible by rememberSaveable { mutableStateOf(false) }

    // Mengatur perpindahan fokus antar kolom input.
    val focusManager = LocalFocusManager.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Kerangka utama halaman autentikasi (UI asli tidak diubah).
        AuthScaffold(
            mainContent = {
                Spacer(Modifier.height(78.dp))

                // Judul dan nama aplikasi.
                Text(
                    text = "know about computers with",
                    color = Pink,
                    fontFamily = NunitoBlack,
                    fontSize = 14.sp,
                )

                Text(
                    text = "dumorii",
                    color = Color.White,
                    fontFamily = SigmarRegular,
                    fontSize = 64.sp,
                )

                Spacer(Modifier.height(166.dp))

                // Kolom untuk memasukkan alamat email.
                LabelRow("Email:", "email")
                Spacer(Modifier.height(8.dp))

                PillField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "E-mail address",
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                    onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                    trailing = { PersonIcon() },
                )

                Spacer(Modifier.height(12.dp))

                // Kolom untuk memasukkan nama panggilan.
                LabelRow("Nama panggilan:", "name")
                Spacer(Modifier.height(8.dp))

                PillField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Your name",
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                    onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                    trailing = { PersonIcon() },
                )

                Spacer(Modifier.height(12.dp))

                // Kolom untuk membuat password akun.
                LabelRow("Password:", "min. 8 karakter")
                Spacer(Modifier.height(8.dp))

                PillField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "••••••••",
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                    onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                    // Mengatur apakah password ditampilkan atau disembunyikan.
                    visualTransformation =
                        if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailing = {
                        VisibilityToggle(passwordVisible) { passwordVisible = !passwordVisible }
                    },
                )

                Spacer(Modifier.height(12.dp))

                // Kolom untuk memastikan password yang dimasukkan sudah sesuai.
                LabelRow("Konfirmasi Password:", "min. 8 karakter")
                Spacer(Modifier.height(8.dp))

                PillField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    placeholder = "••••••••",
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    // Menutup keyboard dan mengirim data ketika tombol Done ditekan.
                    onImeAction = {
                        focusManager.clearFocus()
                        if (!isLoading) {
                            onRegister(email, name, password, confirmPassword)
                        }
                    },
                    visualTransformation =
                        if (confirmVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailing = {
                        VisibilityToggle(confirmVisible) { confirmVisible = !confirmVisible }
                    },
                )

                Spacer(Modifier.height(28.dp))

                // Tombol untuk mengirim data pendaftaran.
                YellowLoginButton(
                    text = "Daftar / Sign in",
                    onClick = {
                        focusManager.clearFocus()
                        if (!isLoading) {
                            onRegister(email, name, password, confirmPassword)
                        }
                    },
                )
            },
        )

        // Overlay loading layar penuh yang memblokir semua klik selama proses daftar.
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = ProfileYellow,
                        strokeWidth = 3.dp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Menyimpan akun...",
                        color = Color.White,
                        fontFamily = RubikBold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

// Komponen ikon pengguna pada kolom input.
@Composable
private fun PersonIcon() {
    Icon(
        Icons.Outlined.PersonOutline,
        contentDescription = null,
        tint = Color(0xFF6B6B6B),
        modifier = Modifier.size(20.dp),
    )
}

// Ikon untuk menampilkan atau menyembunyikan password.
@Composable
private fun VisibilityToggle(visible: Boolean, onToggle: () -> Unit) {
    Icon(
        if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
        contentDescription = "Tampilkan password",
        tint = Color(0xFF4A4A4A),
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggle),
    )
}

// Preview halaman pendaftaran di Android Studio.
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun RegisterScreenPreview() {
    RegisterScreen()
}