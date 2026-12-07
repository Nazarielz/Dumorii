package com.kelompoklima.dumorii.ui.auth

// Import komponen gambar dan background.
import androidx.compose.foundation.Image
import androidx.compose.foundation.background

// Import pendeteksi sentuhan layar.
import androidx.compose.foundation.gestures.detectTapGestures

// Import komponen tata letak.
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn

// Import pengelolaan Composable dan state.
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// Import pengaturan tampilan dan posisi elemen.
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent

// Import pengaturan density, fokus keyboard, dan gambar.
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource

// Import pengaturan ukuran tampilan.
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Import resource gambar dan warna aplikasi.
import com.kelompoklima.dumorii.R
import com.kelompoklima.dumorii.ui.theme.Pink

// Import fungsi matematika untuk perhitungan skala.
import kotlin.math.min
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// UKURAN DESAIN ASLI
// ---------------------------------------------------------------------------

// Ukuran acuan desain berdasarkan rancangan Figma.
private const val DesignWidth = 402f
private const val DesignHeight = 874f

// ---------------------------------------------------------------------------
// KERANGKA UTAMA HALAMAN AUTENTIKASI
// ---------------------------------------------------------------------------

/**
 * Kerangka utama yang digunakan bersama oleh halaman Login dan Register.
 * Mengatur tampilan responsif, posisi konten, dan interaksi keyboard.
 */
@Composable
fun AuthScaffold(
    modifier: Modifier = Modifier,
    keyboardMargin: Dp = 16.dp,
    mainContent: @Composable ColumnScope.() -> Unit,
    extraContent: @Composable ColumnScope.() -> Unit = {},
) {
    // Mengatur fokus input dan mengambil informasi ukuran layar.
    val focusManager = LocalFocusManager.current
    val baseDensity = LocalDensity.current
    val imeInsets = WindowInsets.ime

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(Pink)

            // Menutup keyboard ketika pengguna mengetuk area layar.
            .pointerInput(Unit) {
                detectTapGestures {
                    focusManager.clearFocus()
                }
            }
    ) {

        // Menghitung skala berdasarkan ukuran layar agar sesuai desain.
        val scale = min(
            constraints.maxWidth / (DesignWidth * baseDensity.density),
            constraints.maxHeight / (DesignHeight * baseDensity.density),
        ).coerceIn(0.5f, 1.3f)

        // Menerapkan density baru agar ukuran komponen mengikuti skala.
        CompositionLocalProvider(
            LocalDensity provides Density(baseDensity.density * scale, baseDensity.fontScale)
        ) {

            // Menyimpan posisi bawah konten utama untuk perhitungan keyboard.
            var anchorBottom by remember { mutableIntStateOf(0) }

            Box(
                Modifier
                    .fillMaxSize()

                    // Menggeser konten ke atas jika tertutup keyboard.
                    .liftAboveKeyboard(imeInsets, keyboardMargin) { anchorBottom }
            ) {

                // Menampilkan dekorasi background dan maskot autentikasi.
                AuthDecorations()

                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = DesignWidth.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {

                        // Menampilkan konten utama Login atau Register.
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()

                                // Mencatat posisi bawah konten utama.
                                .onGloballyPositioned {
                                    anchorBottom =
                                        (it.positionInParent().y + it.size.height).roundToInt()
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            content = mainContent,
                        )

                        // Menampilkan konten tambahan di bawah konten utama.
                        extraContent()
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// MODIFIER UNTUK MENGGESER TAMPILAN KETIKA KEYBOARD MUNCUL
// ---------------------------------------------------------------------------

/**
 * Menggeser seluruh tampilan ke atas agar konten utama
 * tetap terlihat ketika keyboard muncul.
 */
private fun Modifier.liftAboveKeyboard(
    imeInsets: WindowInsets,
    margin: Dp,
    anchorBottom: () -> Int,
): Modifier = layout { measurable, constraints ->

    // Mengukur komponen berdasarkan batas ukuran yang tersedia.
    val placeable = measurable.measure(constraints)

    layout(placeable.width, placeable.height) {

        // Menentukan posisi bagian atas keyboard.
        val keyboardTop = constraints.maxHeight - imeInsets.getBottom(this@layout)

        // Menghitung jarak pergeseran jika konten tertutup keyboard.
        val shift = (anchorBottom() + margin.roundToPx() - keyboardTop).coerceAtLeast(0)

        // Menggeser konten ke atas sesuai hasil perhitungan.
        placeable.place(0, -shift)
    }
}

// ---------------------------------------------------------------------------
// DEKORASI HALAMAN AUTENTIKASI
// ---------------------------------------------------------------------------

/**
 * Menampilkan dekorasi yang digunakan bersama oleh halaman Login dan Register,
 * seperti background, tentakel, dan maskot gurita.
 */
@Composable
internal fun AuthDecorations() {
    Box(Modifier.fillMaxSize()) {

        // Background utama halaman autentikasi.
        LoginBackground(Modifier.fillMaxSize())

        // Gambar tentakel pada bagian bawah layar.
        Image(
            painter = painterResource(R.drawable.img_tentacle),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
        )

        // Gambar maskot gurita pada bagian kanan atas.
        Image(
            painter = painterResource(R.drawable.img_octopus),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(y = 160.dp)
                .width(155.dp),
        )
    }
}