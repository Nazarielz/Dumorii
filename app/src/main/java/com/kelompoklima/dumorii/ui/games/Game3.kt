package com.kelompoklima.dumorii.ui.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.R
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.dotPattern
import com.kelompoklima.dumorii.ui.theme.*



// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

/**
 * Tampilan permainan dengan tipe soal mengetik jawaban.
 * Pengguna melihat gambar dan petunjuk, kemudian mengetik nama benda tersebut.
 *
 * @param hint          teks petunjuk untuk membantu menjawab soal
 * @param illustration  gambar yang ditampilkan; secara default menggunakan gambar RAM
 * @param onCheck       fungsi yang dijalankan ketika tombol Periksa ditekan,
 *                      dengan membawa jawaban yang sudah diketik pengguna
 */
@Composable
fun GameTypeScreen(
    title: String = "Apa nama benda ini",
    instruction: String = "Sebutkan nama bendanya",
    hint: String = "Benda ini berguna untuk menyimpan data sementara",
    placeholder: String = "Ketik nama perangkatnya...",
    initialAnswer: String = "",
    lives: Int = 3,
    progress: Float = 0.85f,
    illustration: @Composable () -> Unit = {
        // Menampilkan gambar RAM sebagai ilustrasi soal secara default.
        Image(
            painter = painterResource(R.drawable.img_ram),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(205.dp, 147.dp),
        )
    },
    onClose: () -> Unit = {},
    onCheck: (answer: String) -> Unit = {},
) {
    // Mengambil ukuran area status bar dan navigation bar perangkat.
    // Nilai ini digunakan agar konten tidak tertutup oleh bagian sistem Android.
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Menyimpan teks jawaban yang sedang diketik pengguna.
    // rememberSaveable membantu mempertahankan jawaban saat konfigurasi layar berubah.
    var answer by rememberSaveable { mutableStateOf(initialAnswer) }

    // FocusRequester digunakan untuk mengatur fokus pada kolom input.
    val focusRequester = remember { FocusRequester() }

    // Mengambil pengelola fokus keyboard dari sistem Compose.
    // Nantinya digunakan untuk menyembunyikan keyboard.
    val focusManager = LocalFocusManager.current

    // Box menjadi wadah utama seluruh tampilan permainan.
    Box(
        Modifier
            .fillMaxSize()
            .background(MapBackground)
            .dotPattern()
    ) {
        // Column menyusun seluruh konten secara vertikal.
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = topInset + 8.dp)
        ) {
            // Menampilkan tombol keluar, progress bar, dan jumlah nyawa.
            TypeTopBar(progress = progress, lives = lives, onClose = onClose)

            Spacer(Modifier.height(20.dp))

            // Judul utama pertanyaan.
            Text(
                text = title,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 22.sp,
                modifier = Modifier.padding(start = 27.dp),
            )

            Spacer(Modifier.height(3.dp))

            // Instruksi singkat mengenai apa yang harus dilakukan pengguna.
            Text(
                text = instruction,
                color = Color.White,
                fontFamily = NunitoRegular,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 27.dp),
            )

            Spacer(Modifier.height(6.dp))

            // Menampilkan ilustrasi atau gambar soal di bagian tengah layar.
            // Gambar dapat diganti melalui parameter illustration.
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) { illustration() }

            Spacer(Modifier.height(25.dp))

            // Kartu yang berisi petunjuk untuk membantu pengguna menjawab soal.
            Column(
                modifier = Modifier
                    .padding(horizontal = 17.dp)
                    .fillMaxWidth()
                    .heightIn(min = 111.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(TypeCard)
                    .padding(start = 12.dp, end = 20.dp, top = 14.dp, bottom = 18.dp),
            ) {
                // Label untuk bagian petunjuk.
                Text(
                    text = "PETUNJUK KATA:",
                    color = TypeLabel,
                    fontFamily = RubikBold,
                    fontSize = 9.sp,
                    letterSpacing = 0.3.sp,
                )
                Spacer(Modifier.height(12.dp))

                // Menampilkan isi petunjuk sesuai parameter hint.
                Text(
                    text = hint,
                    color = TypeHintText,
                    fontFamily = RubikBold,
                    fontSize = 16.sp,
                    lineHeight = 26.sp,
                    modifier = Modifier.padding(start = 29.dp),
                )
            }

            Spacer(Modifier.height(9.dp))

            // Kolom untuk mengetik jawaban.
            // Bentuk sudut kolom input dibuat membulat.
            val inputShape = RoundedCornerShape(32.dp)
            Box(
                modifier = Modifier
                    .padding(horizontal = 17.dp)
                    .fillMaxWidth()
                    .height(257.dp)
                    .clip(inputShape)
                    .background(TypeCard)
                    // Jika area kolom diklik, fokus input akan langsung aktif.
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { focusRequester.requestFocus() }
                    .padding(horizontal = 15.dp, vertical = 22.dp),
            ) {
                // BasicTextField digunakan sebagai kolom input teks.
                BasicTextField(
                    // Mengambil teks jawaban yang sedang tersimpan.
                    value = answer,

                    // Memperbarui nilai answer setiap kali pengguna mengetik.
                    onValueChange = { answer = it },

                    // Mengatur tampilan teks yang diketik.
                    textStyle = TextStyle(
                        color = Color.White,
                        fontFamily = RubikBold,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                    ),

                    // Mengatur warna kursor saat pengguna mengetik.
                    cursorBrush = SolidColor(TypeYellow),

                    // Mengatur perilaku keyboard.
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),

                    // Ketika tombol Done pada keyboard ditekan,
                    // fokus input dihilangkan sehingga keyboard dapat ditutup.
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),

                    // Membuat kolom input memenuhi area yang tersedia
                    // dan menghubungkannya dengan FocusRequester.
                    modifier = Modifier
                        .fillMaxSize()
                        .focusRequester(focusRequester),

                    // Mengatur tampilan teks petunjuk ketika kolom masih kosong.
                    decorationBox = { innerTextField ->
                        Box {
                            if (answer.isEmpty()) {
                                // Placeholder hanya muncul jika belum ada jawaban.
                                Text(
                                    text = placeholder,
                                    color = TypePlaceholder,
                                    fontFamily = RubikBold,
                                    fontSize = 16.sp,
                                )
                            }

                            // Menampilkan kolom input teks yang sebenarnya.
                            innerTextField()
                        }
                    },
                )
            }

            // Memberikan ruang tambahan di bagian bawah
            // agar konten tidak tertutup oleh navigation bar dan tombol Periksa.
            Spacer(Modifier.height(bottomInset + 100.dp))
        }

        // Tombol Periksa diletakkan di bagian bawah layar.
        TypeCheckButton(
            // Tombol hanya aktif jika pengguna sudah mengetik jawaban
            // dan jawabannya bukan sekadar spasi.
            enabled = answer.isNotBlank(),

            // Aksi yang dijalankan ketika tombol Periksa ditekan.
            onClick = {
                // Menghilangkan fokus agar keyboard tertutup.
                focusManager.clearFocus()

                // Mengirim jawaban ke fungsi onCheck.
                // trim() menghapus spasi di awal dan akhir jawaban.
                onCheck(answer.trim())
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 33.dp, end = 33.dp, bottom = 12.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// Top bar: tutup, progres, nyawa
// ---------------------------------------------------------------------------

@Composable
private fun TypeTopBar(
    progress: Float,
    lives: Int,
    onClose: () -> Unit,
) {
    // Membuat animasi perubahan progress bar.
    // Nilai progress dibatasi antara 0 sampai 1.
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "progress",
    )

    // Row menyusun tombol keluar, progress bar, dan indikator nyawa secara horizontal.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Tombol untuk keluar dari permainan.
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Keluar",
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }

        Spacer(Modifier.width(8.dp))

        // Bagian background progress bar.
        Box(
            Modifier
                .weight(1f)
                .height(14.dp)
                .clip(CircleShape)
                .background(TypeTrack)
                .border(1.5.dp, TypeTrackBorder, CircleShape)
                .padding(2.dp)
        ) {
            // Bagian progress yang terisi.
            // Lebarnya mengikuti nilai animatedProgress.
            // Warna menggunakan gradasi dari TypePink ke TypeYellow.
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(TypePink, TypeYellow)))
            )
        }

        Spacer(Modifier.width(10.dp))

        // Indikator jumlah nyawa pengguna.
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White)
                .padding(horizontal = 11.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Ikon hati sebagai simbol nyawa.
            Icon(
                Icons.Rounded.Favorite,
                contentDescription = "Nyawa",
                tint = TypeHeart,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))

            // Menampilkan jumlah nyawa saat ini.
            Text(
                text = "$lives",
                color = TypeHeart,
                fontFamily = RubikBold,
                fontSize = 13.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Tombol Periksa
// ---------------------------------------------------------------------------

@Composable
private fun TypeCheckButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Box menjadi wadah tombol beserta bayangannya.
    Box(
        modifier = modifier
            // Mengatur transparansi berdasarkan status aktif tombol.
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .padding(bottom = 3.dp)
    ) {
        // Membuat bayangan tombol dengan posisi sedikit lebih rendah.
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .background(TypeYellowShadow, CircleShape)
        )

        // Tampilan utama tombol Periksa.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(CircleShape)
                .background(TypeYellow)
                // Tombol tidak dapat diklik jika enabled bernilai false.
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            // Teks yang ditampilkan pada tombol.
            Text(
                text = "Periksa",
                color = TypeBrown,
                fontFamily = RubikBold,
                fontSize = 16.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Preview
// ---------------------------------------------------------------------------

// Preview untuk melihat tampilan awal GameTypeScreen di Android Studio.
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GameTypeScreenPreview() {
    GameTypeScreen()
}

// Preview untuk melihat tampilan ketika kolom jawaban sudah terisi.
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GameTypeScreenFilledPreview() {
    GameTypeScreen(initialAnswer = "RAM")
}