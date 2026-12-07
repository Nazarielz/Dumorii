package com.kelompoklima.dumorii.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// Warna latar utama aplikasi Dumorii.
val MapBackground = Color(0xFF2A0508)

// Warna titik-titik pada latar belakang.
private val DotColor = Color(0xFF3F1117)

// Extension Modifier untuk membuat pola titik-titik.
fun Modifier.dotPattern(): Modifier = drawWithCache {
    // Mengatur jarak antar titik.
    val step = 16.dp.toPx()

    // Mengambil ukuran area gambar.
    val canvasWidth = size.width
    val canvasHeight = size.height

    // Membuat daftar koordinat titik.
    val points = buildList {
        var y = step / 2

        // Mengatur posisi titik secara vertikal.
        while (y < canvasHeight) {
            var x = step / 2

            // Mengatur posisi titik secara horizontal.
            while (x < canvasWidth) {
                add(Offset(x, y))
                x += step
            }

            y += step
        }
    }

    // Menggambar pola titik pada latar belakang.
    onDrawBehind {
        drawPoints(
            points,
            PointMode.Points,
            DotColor,
            2.dp.toPx(),
            StrokeCap.Round
        )
    }
}

// Menggabungkan warna dasar dan pola titik menjadi satu Modifier.
fun Modifier.appBackground(): Modifier =
    this.background(MapBackground).dotPattern()

// Preview untuk melihat tampilan latar belakang.
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun BackgroundPreview() {
    Box(Modifier.fillMaxSize().appBackground())
}