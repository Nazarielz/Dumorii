package com.kelompoklima.dumorii.ui.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.R
import com.kelompoklima.dumorii.ui.theme.*
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.dotPattern

// ---------------------------------------------------------------------------
// SCREEN
// ---------------------------------------------------------------------------

/**
 * Menampilkan halaman permainan untuk menyusun kepanjangan atau terjemahan kata.
 *
 * @param title             Judul pertanyaan permainan.
 * @param instruction       Petunjuk mengenai cara memainkan permainan.
 * @param prompt            Kata atau pertanyaan yang harus dijawab.
 * @param options           Daftar pilihan jawaban berupa kepingan kata.
 * @param initialSelected  Indeks kepingan yang sudah dipilih sejak awal.
 * @param lives             Jumlah nyawa yang dimiliki pemain.
 * @param progress          Nilai progres permainan dalam bentuk angka 0 sampai 1.
 * @param onClose           Fungsi yang dijalankan ketika tombol keluar ditekan.
 * @param onCheck           Fungsi yang dijalankan ketika tombol Periksa ditekan.
 *                         Mengirimkan jawaban yang sudah disusun pemain.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameScreen(
    title: String = "Kepanjangan kalimat ini",
    instruction: String = "Sentuh kepingan kata untuk menyusun terjemahan",
    prompt: String = "CPU",
    options: List<String> = listOf(
        "Central Prosses Unit",
        "Center Processing Unique",
        "Central Processing Unit",
    ),
    initialSelected: List<Int> = emptyList(),
    lives: Int = 3,
    progress: Float = 0.14f,
    onClose: () -> Unit = {},
    onCheck: (answer: String) -> Unit = {},
) {

    // Mengambil ukuran area status bar Android bagian atas.
    // Digunakan agar konten tidak tertutup oleh jam dan ikon status bar.
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // Mengambil ukuran area Navigation Bar Android bagian bawah.
    // Digunakan agar tombol Periksa tidak tertutup navigasi sistem.
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Menyimpan daftar indeks kepingan kata yang sedang dipilih pemain.
    // remember membuat nilai tetap tersimpan selama Composable masih aktif.
    // mutableStateOf membuat tampilan diperbarui ketika nilai selected berubah.
    var selected by remember { mutableStateOf(initialSelected) }

    // Box menjadi wadah utama seluruh tampilan permainan.
    Box(
        Modifier
            .fillMaxSize()
            // Memberikan warna latar belakang utama aplikasi.
            .background(MapBackground)
            // Menambahkan pola titik-titik pada latar belakang.
            .dotPattern()
    ) {

        // Column menyusun komponen permainan secara vertikal.
        Column(
            Modifier
                .fillMaxSize()
                // Memberikan jarak dari status bar Android.
                .padding(top = topInset + 8.dp)
        ) {

            // Menampilkan bagian atas permainan:
            // tombol keluar, progres permainan, dan jumlah nyawa.
            GameTopBar(
                progress = progress,
                lives = lives,
                onClose = onClose,
            )

            Spacer(Modifier.height(18.dp))

            // Menampilkan judul pertanyaan permainan.
            Text(
                text = title,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 20.sp,
                modifier = Modifier.padding(start = 21.dp),
            )

            Spacer(Modifier.height(2.dp))

            // Menampilkan petunjuk mengenai cara menjawab pertanyaan.
            Text(
                text = instruction,
                color = Color.White,
                fontFamily = NunitoRegular,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 21.dp),
            )

            Spacer(Modifier.height(24.dp))

            // ---------------------------------------------------------------
            // MASKOT DAN BALON KATA
            // ---------------------------------------------------------------

            // Row menempatkan gambar maskot dan balon kata secara horizontal.
            Row(
                modifier = Modifier.padding(start = 30.dp),
                verticalAlignment = Alignment.Top,
            ) {

                // Menampilkan gambar maskot monyet dari folder drawable.
                Image(
                    painter = painterResource(R.drawable.img_game_monkey),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(82.dp, 115.dp),
                )

                // Memberikan jarak antara maskot dan balon kata.
                Spacer(Modifier.width(10.dp))

                // Menampilkan balon kata yang berisi pertanyaan.
                SpeechBubble(
                    text = prompt,
                    modifier = Modifier.padding(top = 35.dp),
                )
            }

            Spacer(Modifier.height(9.dp))

            // ---------------------------------------------------------------
            // AREA JAWABAN
            // ---------------------------------------------------------------

            // Column digunakan sebagai wadah untuk kepingan jawaban.
            Column(Modifier.padding(horizontal = 21.dp)) {

                // FlowRow menyusun kepingan jawaban secara otomatis.
                // Jika ruang horizontal tidak cukup, kepingan akan pindah baris.
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        // Memberikan tinggi minimal agar area jawaban tetap tersedia.
                        .heightIn(min = 45.dp),
                    // Jarak horizontal antar kepingan jawaban.
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    // Jarak vertikal antarbaris kepingan.
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {

                    // Mengambil seluruh indeks kepingan yang sudah dipilih.
                    selected.forEach { index ->

                        // Menampilkan kepingan kata yang sudah dipilih.
                        WordChip(
                            text = options[index],

                            // Ketika kepingan ditekan, indeksnya dihapus dari selected.
                            // Dengan demikian, kata tersebut kembali tersedia
                            // di bagian bank kepingan kata.
                            onClick = { selected = selected - index },
                        )
                    }
                }

                Spacer(Modifier.height(7.dp))

                // Garis pembatas antara area jawaban dan bagian lainnya.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(GameDivider)
                )
            }

            Spacer(Modifier.height(77.dp))

            // ---------------------------------------------------------------
            // BANK KEPINGAN KATA
            // ---------------------------------------------------------------

            // Menampilkan seluruh pilihan kata yang dapat digunakan pemain.
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 21.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {

                // Mengambil setiap pilihan kata beserta indeksnya.
                options.forEachIndexed { index, word ->

                    // Memeriksa apakah kepingan kata sudah dipilih.
                    // Jika indeks ditemukan di selected, berarti kata sudah digunakan.
                    val isUsed = index in selected

                    // Menampilkan kepingan kata.
                    WordChip(
                        text = word,

                        // Jika sudah dipilih, kepingan ditampilkan sebagai slot kosong.
                        ghost = isUsed,

                        // Ketika kepingan belum digunakan dan ditekan,
                        // indeksnya ditambahkan ke daftar selected.
                        onClick = { if (!isUsed) selected = selected + index },
                    )
                }
            }
        }

        // ---------------------------------------------------------------
        // TOMBOL PERIKSA
        // ---------------------------------------------------------------

        // Tombol untuk mengirim jawaban yang sudah disusun pemain.
        CheckButton(
            // Tombol hanya aktif jika pemain sudah memilih minimal satu kata.
            enabled = selected.isNotEmpty(),

            // Menggabungkan kata-kata yang dipilih menjadi satu kalimat.
            // joinToString(" ") memberikan spasi di antara setiap kata.
            // options[it] mengambil teks berdasarkan indeks yang dipilih.
            onClick = { onCheck(selected.joinToString(" ") { options[it] }) },

            modifier = Modifier
                // Menempatkan tombol di bagian bawah layar.
                .align(Alignment.BottomCenter)
                .padding(
                    start = 33.dp,
                    end = 33.dp,
                    // Memberikan jarak dari Navigation Bar Android.
                    bottom = bottomInset + 12.dp
                ),
        )
    }
}

// ---------------------------------------------------------------------------
// TOP BAR: TUTUP, PROGRES, DAN NYAWA
// ---------------------------------------------------------------------------

/**
 * Membuat bagian atas halaman permainan.
 *
 * Terdiri dari:
 * 1. Tombol keluar permainan.
 * 2. Progress bar untuk menunjukkan perkembangan permainan.
 * 3. Informasi jumlah nyawa pemain.
 */
@Composable
private fun GameTopBar(
    progress: Float,
    lives: Int,
    onClose: () -> Unit,
) {

    // Membuat animasi perubahan nilai progress bar.
    // Nilai progres bergerak secara halus selama 400 milidetik.
    // coerceIn membatasi nilai agar tetap berada antara 0 dan 1.
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "progress",
    )

    // Row menyusun tombol keluar, progress bar, dan nyawa secara horizontal.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        // ---------------------------------------------------------------
        // TOMBOL KELUAR
        // ---------------------------------------------------------------

        Box(
            Modifier
                .size(32.dp)
                // Membuat area tombol berbentuk lingkaran.
                .clip(CircleShape)
                // Menjalankan onClose ketika tombol ditekan.
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {

            // Ikon silang untuk keluar dari permainan.
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Keluar",
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }

        Spacer(Modifier.width(8.dp))

        // ---------------------------------------------------------------
        // BAR PROGRES
        // ---------------------------------------------------------------

        // Wadah utama progress bar.
        Box(
            Modifier
                // Menggunakan sisa ruang horizontal yang tersedia.
                .weight(1f)
                .height(14.dp)
                // Membuat bentuk progress bar menjadi bulat.
                .clip(CircleShape)
                // Memberikan warna dasar pada progress bar.
                .background(GameTrack)
                // Memberikan garis tepi pada progress bar.
                .border(1.5.dp, GameTrackBorder, CircleShape)
                // Memberikan jarak antara garis tepi dan isi progress bar.
                .padding(2.dp)
        ) {

            // Bagian isi progress bar yang menunjukkan perkembangan permainan.
            Box(
                Modifier
                    .fillMaxHeight()
                    // Lebar mengikuti nilai animatedProgress.
                    // Contohnya 0.5 berarti progress bar terisi 50%.
                    .fillMaxWidth(animatedProgress)
                    .clip(CircleShape)
                    // Memberikan gradasi warna merah muda ke kuning.
                    .background(Brush.horizontalGradient(listOf(GamePink, GameYellow)))
            )
        }

        Spacer(Modifier.width(10.dp))

        // ---------------------------------------------------------------
        // INFORMASI NYAWA
        // ---------------------------------------------------------------

        // Row digunakan untuk menampilkan ikon hati dan jumlah nyawa.
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White)
                .padding(horizontal = 11.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            // Ikon hati sebagai simbol nyawa pemain.
            Icon(
                Icons.Rounded.Favorite,
                contentDescription = "Nyawa",
                tint = GameHeart,
                modifier = Modifier.size(16.dp),
            )

            Spacer(Modifier.width(4.dp))

            // Menampilkan jumlah nyawa dalam bentuk teks.
            Text(
                text = "$lives",
                color = GameHeart,
                fontFamily = RubikBold,
                fontSize = 13.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// BALON UCAPAN MASKOT
// ---------------------------------------------------------------------------

// Menentukan lebar bagian ekor balon ucapan.
private val BubbleTailWidth = 9.dp

/**
 * Membuat balon ucapan yang menampilkan kata atau pertanyaan.
 *
 * @param text     Teks yang ditampilkan di dalam balon.
 * @param modifier Modifier tambahan untuk mengatur posisi dan tampilan.
 */
@Composable
private fun SpeechBubble(text: String, modifier: Modifier = Modifier) {

    // Membuat bentuk balon menggunakan BubbleShape.
    // Bentuk ini memiliki sudut membulat dan ekor kecil di sisi kiri.
    val shape = BubbleShape(radius = 14.dp, tailWidth = BubbleTailWidth, tailHeight = 14.dp)

    // Box menjadi wadah utama balon ucapan.
    Box(
        modifier = modifier
            .height(50.dp)
            .widthIn(min = 70.dp)
            // Memotong tampilan mengikuti bentuk balon.
            .clip(shape)
            // Memberikan warna latar belakang balon.
            .background(GameBubble)
            // Memberikan garis tepi pada balon.
            .border(1.5.dp, GameBubbleBorder, shape)
            // Memberikan jarak untuk teks di dalam balon.
            // Padding kiri juga memperhitungkan lebar bagian ekor.
            .padding(start = BubbleTailWidth + 14.dp, end = 14.dp),
        contentAlignment = Alignment.Center,
    ) {

        // Membuat garis putus-putus di bawah teks.
        Box(
            Modifier.drawBehind {

                // Menentukan posisi garis sedikit di bawah area teks.
                val y = size.height + 1.dp.toPx()

                // Menggambar garis horizontal dengan pola putus-putus.
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),

                    // Mengatur pola garis putus-putus.
                    // Angka pertama menentukan panjang garis,
                    // angka kedua menentukan jarak antar garis.
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(3.dp.toPx(), 3.dp.toPx())
                    ),
                )
            }
        ) {

            // Menampilkan teks di dalam balon ucapan.
            Text(
                text = text,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 16.sp,
            )
        }
    }
}

/**
 * Membuat bentuk balon ucapan secara manual.
 *
 * Shape digunakan untuk menghasilkan bentuk khusus yang tidak tersedia
 * secara langsung dari RoundedCornerShape.
 *
 * Bentuknya berupa persegi membulat dengan ekor kecil di sisi kiri
 * yang mengarah ke maskot.
 */
private class BubbleShape(
    private val radius: Dp,
    private val tailWidth: Dp,
    private val tailHeight: Dp,
) : Shape {

    // Membuat garis luar atau outline berdasarkan ukuran komponen.
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {

        // Mengubah ukuran dp menjadi pixel agar sesuai dengan ukuran layar.
        val r = with(density) { radius.toPx() }
        val tw = with(density) { tailWidth.toPx() }
        val th = with(density) { tailHeight.toPx() }

        // Menentukan posisi awal badan balon setelah bagian ekor.
        val left = tw

        // Mengambil lebar dan tinggi keseluruhan balon.
        val w = size.width
        val h = size.height

        // Menentukan titik tengah vertikal balon.
        val midY = h / 2f

        // Path digunakan untuk menggambar bentuk balon secara manual.
        val path = Path().apply {

            // Memulai gambar pada bagian atas kiri badan balon.
            moveTo(left + r, 0f)

            // Membuat garis atas menuju sudut kanan.
            lineTo(w - r, 0f)

            // Membuat sudut kanan atas melengkung.
            arcTo(Rect(w - 2 * r, 0f, w, 2 * r), -90f, 90f, false)

            // Membuat garis sisi kanan menuju bagian bawah.
            lineTo(w, h - r)

            // Membuat sudut kanan bawah melengkung.
            arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 0f, 90f, false)

            // Membuat garis bawah menuju sisi kiri.
            lineTo(left + r, h)

            // Membuat sudut kiri bawah melengkung.
            arcTo(Rect(left, h - 2 * r, left + 2 * r, h), 90f, 90f, false)

            // Membuat garis menuju bagian bawah ekor.
            lineTo(left, midY + th / 2f)

            // Membuat ujung ekor yang mengarah ke kiri.
            lineTo(0f, midY)

            // Membuat garis kembali menuju bagian atas ekor.
            lineTo(left, midY - th / 2f)

            // Membuat garis menuju sudut kiri atas.
            lineTo(left, r)

            // Membuat sudut kiri atas melengkung.
            arcTo(Rect(left, 0f, left + 2 * r, 2 * r), 180f, 90f, false)

            // Menutup seluruh jalur gambar.
            close()
        }

        // Mengembalikan bentuk yang sudah dibuat menggunakan Path.
        return Outline.Generic(path)
    }
}

// ---------------------------------------------------------------------------
// KEPINGAN KATA
// ---------------------------------------------------------------------------

/**
 * Membuat komponen kepingan kata yang dapat dipilih pemain.
 *
 * @param text   Teks yang ditampilkan pada kepingan.
 * @param onClick Aksi ketika kepingan ditekan.
 * @param ghost  Jika true, kepingan menjadi slot kosong.
 *               Jika false, kepingan ditampilkan secara normal.
 */
@Composable
private fun WordChip(
    text: String,
    onClick: () -> Unit,
    ghost: Boolean = false,
) {

    // Menentukan bentuk kepingan dengan sudut membulat.
    val shape = RoundedCornerShape(12.dp)

    // Memeriksa apakah kepingan sedang digunakan atau sudah dipilih.
    if (ghost) {

        // Tampilan slot kosong untuk kepingan yang sudah dipindahkan.
        Box(
            modifier = Modifier
                // Memberikan ruang di bagian bawah.
                .padding(bottom = 3.dp)
                .height(42.dp)
                .clip(shape)
                // Menggunakan warna khusus untuk slot kosong.
                .background(GameGhost)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {

            // Teks dibuat transparan agar ukuran slot tetap sama
            // dengan kepingan aslinya.
            // Dengan begitu, susunan kepingan tidak berubah ketika dipilih.
            Text(
                text = text,
                color = Color.Transparent,
                fontFamily = RubikBold,
                fontSize = 14.sp,
                maxLines = 1,
            )
        }

        // Menghentikan fungsi agar tidak menjalankan tampilan kepingan normal.
        return
    }

    // Tampilan kepingan kata yang belum dipilih.
    Box(Modifier.padding(bottom = 3.dp)) {

        // Membuat bayangan di bawah kepingan untuk memberikan efek 3D.
        Box(
            Modifier
                .matchParentSize()
                // Menggeser bayangan sedikit ke bawah.
                .offset(y = 3.dp)
                .background(GameChipShadow, shape)
        )

        // Membuat kepingan kata utama.
        Box(
            modifier = Modifier
                .height(42.dp)
                .clip(shape)
                // Memberikan warna dasar kepingan.
                .background(GameChip)
                // Memberikan garis tepi kepingan.
                .border(1.5.dp, GameChipBorder, shape)
                // Membuat kepingan dapat ditekan.
                .clickable(onClick = onClick)
                // Memberikan ruang di sisi kiri dan kanan teks.
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {

            // Menampilkan teks pilihan jawaban.
            Text(
                text = text,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 14.sp,
                maxLines = 1,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// TOMBOL PERIKSA
// ---------------------------------------------------------------------------

/**
 * Membuat tombol Periksa untuk mengirim jawaban pemain.
 *
 * @param enabled Menentukan apakah tombol dapat ditekan.
 * @param onClick Fungsi yang dijalankan ketika tombol ditekan.
 * @param modifier Modifier tambahan untuk mengatur posisi tombol.
 */
@Composable
private fun CheckButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    // Box menjadi wadah utama tombol.
    Box(
        modifier = modifier
            .fillMaxWidth()
            // Mengatur transparansi tombol berdasarkan status aktif.
            // Jika aktif, alpha bernilai 1 atau terlihat penuh.
            // Jika tidak aktif, alpha bernilai 0.45 atau lebih transparan.
            .alpha(if (enabled) 1f else 0.45f)
            .padding(bottom = 3.dp)
    ) {

        // Membuat bayangan di bawah tombol untuk memberikan efek 3D.
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .background(GameYellowShadow, CircleShape)
        )

        // Bagian utama tombol Periksa.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(CircleShape)
                .background(GameYellow)
                // Tombol hanya bisa ditekan jika enabled bernilai true.
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {

            // Menampilkan tulisan Periksa pada bagian tengah tombol.
            Text(
                text = "Periksa",
                color = GameBrown,
                fontFamily = RubikBold,
                fontSize = 16.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// PREVIEW
// ---------------------------------------------------------------------------

/**
 * Menampilkan contoh halaman permainan di Android Studio.
 *
 * Digunakan untuk melihat tampilan GameScreen tanpa harus menjalankan aplikasi.
 */
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GameScreenPreview() {

    // Menampilkan GameScreen dengan kepingan indeks 2 sudah terpilih.
    // Indeks 2 adalah "Central Processing Unit".
    GameScreen(initialSelected = listOf(2))
}