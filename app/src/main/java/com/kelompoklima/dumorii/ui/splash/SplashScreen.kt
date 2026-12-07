package com.kelompoklima.dumorii.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

// Mengatur font khusus untuk logo Dumorii
private val DumoriiFont = FontFamily(
    Font(R.font.sigmar_regular)
)

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    // Menunggu 1 detik sebelum melanjutkan ke halaman berikutnya
    LaunchedEffect(Unit) {
        delay(1.seconds)
        onFinished()
    }

    // Tampilan awal aplikasi
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF92112F)),
        contentAlignment = Alignment.Center
    ) {
        // Menampilkan nama aplikasi di tengah layar
        Text(
            text = "dumorii",
            fontFamily = DumoriiFont,
            color = Color.White,
            fontSize = 48.sp
        )
    }
}