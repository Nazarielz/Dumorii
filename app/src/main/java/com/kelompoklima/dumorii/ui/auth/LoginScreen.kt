package com.kelompoklima.dumorii.ui.auth

// Import komponen dasar Jetpack Compose.
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions

// Import ikon dan komponen teks.
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.Text

// Import pengelolaan state.
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

// Import pengaturan tampilan dan posisi elemen.
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager

// Import pengaturan teks, keyboard, dan preview.
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Import tema aplikasi.
import com.kelompoklima.dumorii.ui.theme.*

// ---------------------------------------------------------------------------
// HALAMAN LOGIN
// ---------------------------------------------------------------------------

// Menampilkan halaman login dan menyediakan callback untuk setiap aksi.
@Composable
fun LoginScreen(
    onLogin: (user: String, password: String) -> Unit = { _, _ -> },
    onForgotPassword: () -> Unit = {},
    onRegister: () -> Unit = {},
) {
    // Menyimpan data input dan kondisi visibilitas password.
    var user by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    // Mengatur perpindahan fokus dan penutupan keyboard.
    val focusManager = LocalFocusManager.current

    // Kerangka utama halaman autentikasi.
    AuthScaffold(
        mainContent = {
            Spacer(Modifier.height(78.dp))

            // Menampilkan slogan dan nama aplikasi.
            Text(
                text = "know about computers with",
                color = Pink,
                fontFamily = NunitoBlack,
                fontSize = 14.sp
            )

            Text(
                text = "dumorii",
                color = Color.White,
                fontFamily = SigmarRegular,
                fontSize = 64.sp
            )

            Spacer(Modifier.height(166.dp))

            // ----- USER -----

            // Label dan kolom input username atau email.
            LabelRow("User:", "email")
            Spacer(Modifier.height(8.dp))

            PillField(
                value = user,
                onValueChange = { user = it },
                placeholder = "E-mail address or Octobyte ID",
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,

                // Berpindah ke kolom password saat tombol Next ditekan.
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },

                trailing = {
                    Icon(
                        Icons.Outlined.PersonOutline,
                        contentDescription = null,
                        tint = Color(0xFF6B6B6B),
                        modifier = Modifier.size(20.dp),
                    )
                },
            )

            Spacer(Modifier.height(16.dp))

            // ----- PASSWORD -----

            // Label dan kolom input password.
            LabelRow("Password:", "min. 8 karakter")
            Spacer(Modifier.height(8.dp))

            PillField(
                value = password,
                onValueChange = { password = it },
                placeholder = "••••••••",
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,

                // Menutup keyboard dan menjalankan proses login.
                onImeAction = {
                    focusManager.clearFocus()
                    onLogin(user, password)
                },

                // Mengatur apakah password ditampilkan atau disembunyikan.
                visualTransformation =
                    if (passwordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),

                // Ikon untuk mengubah visibilitas password.
                trailing = {
                    Icon(
                        if (passwordVisible) Icons.Outlined.VisibilityOff
                        else Icons.Outlined.Visibility,
                        contentDescription = "Tampilkan password",
                        tint = Color(0xFF4A4A4A),
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .clickable { passwordVisible = !passwordVisible },
                    )
                },
            )

            Spacer(Modifier.height(12.dp))

            // Tombol untuk membuka halaman lupa password.
            Text(
                text = "Lupa Password? →",
                color = InkMaroon,
                fontFamily = NunitoRegular,
                fontSize = 12.sp,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onForgotPassword)
                    .padding(end = 4.dp),
            )

            Spacer(Modifier.height(14.dp))

            // Tombol utama untuk menjalankan proses login.
            YellowLoginButton(onClick = { onLogin(user, password) })
        },

        extraContent = {
            Spacer(Modifier.height(28.dp))

            // Tombol untuk berpindah ke halaman pendaftaran.
            SmallYellowPill(text = "Belum punya akun ?", onClick = onRegister)
        },
    )
}

// ---------------------------------------------------------------------------
// BACKGROUND HALAMAN LOGIN
// ---------------------------------------------------------------------------

/**
- Menggambar background login menggunakan Canvas,
- dengan kombinasi warna dan bentuk lengkungan dekoratif.
 */
@Composable
fun LoginBackground(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        // Menyesuaikan ukuran gambar dengan ukuran layar.
        val sx = size.width / 402f
        val sy = density

        drawRect(Pink)

        // Membuat bentuk lengkungan utama berwarna Maroon.
        val dark = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, 245f * sy)
            cubicTo(360f * sx, 335f * sy, 270f * sx, 330f * sy, 205f * sx, 312f * sy)
            cubicTo(160f * sx, 302f * sy, 125f * sx, 270f * sy, 100f * sx, 279f * sy)
            cubicTo(55f * sx, 268f * sy, 10f * sx, 325f * sy, 0f, 378f * sy)
            close()
        }

        drawPath(dark, Maroon)

        // Menambahkan lingkaran sebagai dekorasi background.
        drawCircle(Pink, 40f * sy, Offset(45f * sx, 22f * sy))
        drawCircle(Pink, 50f * sy, Offset(325f * sx, 30f * sy))
        drawCircle(Pink, 12f * sy, Offset(221f * sx, 18f * sy))
        drawCircle(Pink, 28f * sy, Offset(35f * sx, 280f * sy))
    }
}

// ---------------------------------------------------------------------------
// KOMPONEN LABEL INPUT
// ---------------------------------------------------------------------------

/**
- Menampilkan label dan petunjuk di atas kolom input.
- Label berada di kiri dan petunjuk berada di kanan.
 */
@Composable
fun LabelRow(label: String, hint: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = InkMaroon,
            fontFamily = RubikBold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
        )

        Text(
            text = hint,
            color = InkMaroon,
            fontFamily = NunitoRegular,
            fontSize = 10.sp,
        )
    }
}

// ---------------------------------------------------------------------------
// KOMPONEN KOLOM INPUT
// ---------------------------------------------------------------------------

/**
- Membuat kolom input berbentuk pil dengan efek bayangan.
- Dapat digunakan untuk input username maupun password.
 */
@Composable
fun PillField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    trailing: @Composable () -> Unit,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
) {
    Box(Modifier.fillMaxWidth().height(48.dp)) {

        // Lapisan bawah sebagai bayangan kolom input.
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.BottomCenter)
                .background(FieldShadow, CircleShape)
        )

        // Permukaan utama kolom input.
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.TopCenter)
                .background(FieldWhite, CircleShape)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = visualTransformation,

                // Mengatur jenis keyboard dan tombol aksi.
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
                keyboardActions = KeyboardActions(onAny = { onImeAction() }),

                textStyle = TextStyle(
                    color = Color(0xFF222222),
                    fontFamily = NunitoRegular,
                    fontSize = 13.sp,
                ),
                cursorBrush = SolidColor(InkMaroon),
                modifier = Modifier.fillMaxSize(),

                // Mengatur placeholder, teks input, dan ikon tambahan.
                decorationBox = { inner ->
                    Row(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {

                            // Placeholder hanya muncul ketika kolom kosong.
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    placeholder,
                                    color = HintGray,
                                    fontFamily = NunitoRegular,
                                    fontSize = 12.sp,
                                )
                            }

                            inner()
                        }

                        trailing()
                    }
                },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// KOMPONEN TOMBOL LOGIN
// ---------------------------------------------------------------------------

/**
- Membuat tombol login berwarna kuning dengan gradasi dan bayangan 3D.
 */
@Composable
fun YellowLoginButton(
    text: String = "Masuk / Log in",
    onClick: () -> Unit
) {
    val shape = CircleShape

    Box(Modifier.width(280.dp).height(58.dp)) {

        // Lapisan bawah sebagai efek bayangan tombol.
        Box(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .align(Alignment.BottomCenter)
                .shadow(
                    elevation = 14.dp,
                    shape = shape,
                    ambientColor = YellowTop,
                    spotColor = YellowTop,
                )
                .background(YellowShadow, shape)
        )

        // Permukaan tombol dengan warna gradasi.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .align(Alignment.TopCenter)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(YellowTop, YellowBottom)))
                .clickable(onClick = onClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.RocketLaunch,
                contentDescription = null,
                tint = YellowText,
                modifier = Modifier.size(22.dp),
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = text,
                color = YellowText,
                fontFamily = RubikBold,
                fontSize = 20.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// KOMPONEN TOMBOL KECIL BERBENTUK PIL
// ---------------------------------------------------------------------------

/**
- Membuat tombol kecil berbentuk pil dengan efek bayangan.
- Digunakan untuk tombol menuju halaman pendaftaran.
 */
@Composable
fun SmallYellowPill(text: String, onClick: () -> Unit) {
    Box(Modifier.padding(bottom = 3.dp)) {

        // Lapisan bayangan tombol.
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .background(YellowShadow, CircleShape)
        )

        // Permukaan tombol yang dapat diklik.
        Text(
            text = text,
            color = YellowText,
            fontFamily = RubikBold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            modifier = Modifier
                .clip(CircleShape)
                .background(YellowTop, CircleShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 5.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// PREVIEW HALAMAN LOGIN
// ---------------------------------------------------------------------------

// Menampilkan halaman login di Android Studio tanpa menjalankan aplikasi.
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun LoginScreenPreview() {
    LoginScreen()
}