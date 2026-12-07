package com.kelompoklima.dumorii.ui.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.ui.theme.*
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.dotPattern

// ---------------------------------------------------------------------------
// SCREEN
// ---------------------------------------------------------------------------

/**
 * Menampilkan halaman permainan untuk melengkapi kalimat.
 *
 * Pemain harus memilih satu kata dari beberapa pilihan yang tersedia,
 * kemudian kata tersebut akan dimasukkan ke bagian kalimat yang kosong.
 *
 * @param title             Judul pertanyaan permainan.
 * @param instruction       Petunjuk cara menjawab pertanyaan.
 * @param sentenceBefore    Teks yang muncul sebelum bagian kosong.
 * @param sentenceAfter     Teks yang muncul setelah bagian kosong.
 * @param options           Daftar pilihan jawaban yang ditampilkan dalam 2 kolom.
 * @param initialSelected   Indeks pilihan yang sudah terisi sejak awal.
 *                         Jika null, berarti belum ada jawaban yang dipilih.
 * @param lives             Jumlah nyawa pemain.
 * @param progress          Progres permainan dengan nilai antara 0 sampai 1.
 * @param illustration      Ilustrasi yang ditampilkan pada halaman permainan.
 * @param onClose           Fungsi yang dijalankan ketika tombol keluar ditekan.
 * @param onCheck           Fungsi yang dijalankan ketika tombol Periksa ditekan.
 *                         Mengirimkan kata yang sudah dipilih pemain.
 */
@Composable
fun GameFillScreen(
    title: String = "Lengkapi kalimat ini",
    instruction: String = "Pilih kata yang tepat untuk mengisi bagian yang kosong",
    sentenceBefore: String = "Ini adalah",
    sentenceAfter: String = ".",
    options: List<String> = listOf("Mouse", "RAM", "ROM", "CPU"),
    initialSelected: Int? = null,
    lives: Int = 3,
    progress: Float = 0.56f,
    illustration: @Composable () -> Unit = { CpuChipIllustration() },
    onClose: () -> Unit = {},
    onCheck: (answer: String) -> Unit = {},
) {

    // Mengambil ukuran status bar Android bagian atas.
    // Digunakan agar konten tidak bertabrakan dengan jam dan ikon status bar.
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // Mengambil ukuran Navigation Bar Android bagian bawah.
    // Digunakan untuk memberikan jarak pada bagian bawah layar.
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Menyimpan indeks pilihan jawaban yang sedang dipilih pemain.
    // remember(options) membuat state tetap tersimpan selama daftar options sama.
    // mutableStateOf digunakan agar tampilan otomatis diperbarui
    // ketika nilai selected berubah.
    var selected by remember(options) { mutableStateOf(initialSelected) }

    // Box menjadi wadah utama seluruh komponen halaman permainan.
    Box(
        Modifier
            .fillMaxSize()
            // Memberikan warna latar belakang utama aplikasi.
            .background(MapBackground)
            // Menambahkan pola titik-titik pada latar belakang.
            .dotPattern()
    ) {

        // Column menyusun seluruh komponen permainan secara vertikal.
        Column(
            Modifier
                .fillMaxSize()
                // Mengaktifkan scroll agar konten dapat digulir
                // jika ukuran layar tidak cukup untuk menampilkan semuanya.
                .verticalScroll(rememberScrollState())
                // Memberikan jarak dari status bar Android.
                .padding(top = topInset + 8.dp)
        ) {

            // Menampilkan bagian atas permainan:
            // tombol keluar, progress bar, dan jumlah nyawa.
            FillTopBar(progress = progress, lives = lives, onClose = onClose)

            Spacer(Modifier.height(20.dp))

            // Menampilkan judul pertanyaan.
            Text(
                text = title,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 22.sp,
                modifier = Modifier.padding(start = 27.dp),
            )

            Spacer(Modifier.height(3.dp))

            // Menampilkan petunjuk mengenai cara menjawab pertanyaan.
            Text(
                text = instruction,
                color = Color.White,
                fontFamily = NunitoRegular,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 27.dp),
            )

            Spacer(Modifier.height(71.dp))

            // Menampilkan ilustrasi yang diberikan melalui parameter illustration.
            // Secara default, ilustrasi yang digunakan adalah CpuChipIllustration().
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) { illustration() }

            Spacer(Modifier.height(79.dp))

            // ---------------------------------------------------------------
            // KALIMAT DENGAN BAGIAN KOSONG
            // ---------------------------------------------------------------

            // Row menyusun kalimat secara horizontal.
            // Di dalamnya terdapat teks awal, slot kosong, dan teks akhir.
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(71.dp)
                    // Membuat sudut kartu menjadi membulat.
                    .clip(RoundedCornerShape(20.dp))
                    // Memberikan warna latar belakang kartu.
                    .background(FillCard)
                    // Memberikan garis tepi kartu.
                    .border(1.dp, FillCardBorder, RoundedCornerShape(20.dp))
                    // Mengatur jarak bagian dalam kartu.
                    .padding(start = 37.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {

                // Menampilkan teks sebelum bagian yang kosong.
                Text(
                    text = sentenceBefore,
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 16.sp,
                )

                Spacer(Modifier.width(10.dp))

                // Menampilkan tempat kosong yang dapat diisi pilihan pemain.
                // Jika selected memiliki nilai, kata akan diambil dari options.
                // Jika selected bernilai null, slot akan terlihat kosong.
                BlankSlot(
                    word = selected?.let { options[it] },

                    // Ketika slot yang sudah terisi ditekan,
                    // pilihan akan dihapus sehingga slot kembali kosong.
                    onClick = { selected = null },
                )

                Spacer(Modifier.width(10.dp))

                // Menampilkan teks setelah bagian yang kosong.
                Text(
                    text = sentenceAfter,
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 16.sp,
                )
            }

            Spacer(Modifier.height(71.dp))

            // ---------------------------------------------------------------
            // PILIHAN JAWABAN (2 KOLOM)
            // ---------------------------------------------------------------

            // Column digunakan untuk menyusun baris pilihan jawaban.
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(13.dp),
            ) {

                // Mengambil daftar pilihan beserta indeksnya.
                // withIndex() memberikan indeks dan teks setiap pilihan.
                // chunked(2) membagi pilihan menjadi beberapa kelompok berisi 2 item.
                // Hasilnya adalah susunan pilihan jawaban dalam 2 kolom.
                options.withIndex().chunked(2).forEach { row ->

                    // Row menyusun dua pilihan jawaban secara horizontal.
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                        // Mengambil indeks dan teks dari setiap pilihan dalam baris.
                        row.forEach { (index, word) ->

                            // Menampilkan satu pilihan jawaban.
                            OptionChip(
                                text = word,

                                // Memeriksa apakah pilihan ini sedang digunakan.
                                // Jika indeksnya sama dengan selected, berarti dipilih.
                                used = selected == index,

                                // Ketika pilihan ditekan, indeksnya disimpan ke selected.
                                onClick = { selected = index },

                                // Membagi lebar secara merata dengan pilihan lainnya.
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Jika jumlah pilihan ganjil, tambahkan ruang kosong
                        // agar lebar kolom tetap sama dan susunan tetap rapi.
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Memberikan ruang tambahan di bagian bawah konten.
            // Tujuannya agar konten terakhir tidak tertutup tombol Periksa.
            Spacer(Modifier.height(bottomInset + 100.dp))
        }

        // ---------------------------------------------------------------
        // TOMBOL PERIKSA
        // ---------------------------------------------------------------

        // Menampilkan tombol untuk mengirim pilihan jawaban pemain.
        FillCheckButton(
            // Tombol hanya aktif jika pemain sudah memilih jawaban.
            enabled = selected != null,

            // Jika selected tidak null, ambil kata dari options
            // kemudian kirimkan melalui fungsi onCheck.
            onClick = { selected?.let { onCheck(options[it]) } },

            modifier = Modifier
                // Menempatkan tombol pada bagian bawah layar.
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
// TOP BAR: TUTUP, PROGRES, NYAWA
// ---------------------------------------------------------------------------

/**
 * Membuat bagian atas halaman permainan.
 *
 * Terdiri dari tombol keluar, progress bar, dan informasi jumlah nyawa.
 */
@Composable
private fun FillTopBar(
    progress: Float,
    lives: Int,
    onClose: () -> Unit,
) {

    // Membuat animasi perubahan progress bar.
    // Nilai progres akan berubah secara halus selama 400 milidetik.
    // coerceIn membatasi nilai agar tidak kurang dari 0 atau lebih dari 1.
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
                .clip(CircleShape)
                // Menjalankan fungsi onClose ketika tombol ditekan.
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {

            // Menampilkan ikon silang sebagai tombol keluar.
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Keluar",
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }

        Spacer(Modifier.width(8.dp))

        // ---------------------------------------------------------------
        // PROGRESS BAR
        // ---------------------------------------------------------------

        // Wadah utama progress bar.
        Box(
            Modifier
                // Menggunakan sisa ruang horizontal yang tersedia.
                .weight(1f)
                .height(14.dp)
                .clip(CircleShape)
                // Warna dasar progress bar.
                .background(FillTrack)
                // Garis tepi progress bar.
                .border(1.5.dp, FillTrackBorder, CircleShape)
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
                    .background(Brush.horizontalGradient(listOf(FillPink, FillYellow)))
            )
        }

        Spacer(Modifier.width(10.dp))

        // ---------------------------------------------------------------
        // JUMLAH NYAWA
        // ---------------------------------------------------------------

        // Row digunakan untuk menampilkan ikon hati dan angka nyawa.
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
                tint = FillHeart,
                modifier = Modifier.size(16.dp),
            )

            Spacer(Modifier.width(4.dp))

            // Menampilkan jumlah nyawa pemain.
            Text(
                text = "$lives",
                color = FillHeart,
                fontFamily = RubikBold,
                fontSize = 13.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// BAGIAN KOSONG PADA KALIMAT
// ---------------------------------------------------------------------------

/**
 * Membuat slot kosong yang menjadi tempat jawaban pemain.
 *
 * @param word   Kata yang ditampilkan jika sudah dipilih.
 *               Jika null, slot akan tetap kosong.
 * @param onClick Fungsi yang dijalankan ketika slot ditekan.
 */
@Composable
private fun BlankSlot(word: String?, onClick: () -> Unit) {

    // Box menjadi wadah untuk menampilkan slot jawaban.
    Box(
        modifier = Modifier
            .size(147.dp, 36.dp)
            .clip(RoundedCornerShape(10.dp))
            // Slot hanya dapat ditekan jika sudah berisi kata.
            .clickable(enabled = word != null, onClick = onClick)
            .drawBehind {

                // -------------------------------------------------------
                // MEMBUAT GARIS PUTUS-PUTUS DI BAGIAN BAWAH SLOT
                // -------------------------------------------------------

                // Radius untuk membuat ujung garis sedikit melengkung.
                val r = 9.dp.toPx()

                // Ketebalan garis.
                val sw = 2.dp.toPx()

                // Menentukan posisi garis di bagian bawah slot.
                val y = size.height - sw / 2

                // Path digunakan untuk menggambar garis secara manual.
                val path = Path().apply {

                    // Menentukan titik awal garis di sisi kiri.
                    moveTo(0f, y - r)

                    // Membuat lengkungan pada ujung kiri garis.
                    arcTo(Rect(0f, y - 2 * r, 2 * r, y), 180f, -90f, false)

                    // Membuat garis horizontal menuju sisi kanan.
                    lineTo(size.width - r, y)

                    // Membuat lengkungan pada ujung kanan garis.
                    arcTo(Rect(size.width - 2 * r, y - 2 * r, size.width, y), 90f, -90f, false)
                }

                // Menggambar garis menggunakan Path yang sudah dibuat.
                drawPath(
                    path = path,
                    color = FillSlotLine,
                    style = Stroke(
                        width = sw,
                        // Membuat ujung garis menjadi bulat.
                        cap = StrokeCap.Round,

                        // Mengatur pola garis putus-putus.
                        // 6 dp = panjang garis.
                        // 4 dp = jarak antar garis.
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(6.dp.toPx(), 4.dp.toPx())
                        ),
                    ),
                )
            },
        contentAlignment = Alignment.Center,
    ) {

        // Memeriksa apakah slot sudah berisi jawaban.
        if (word != null) {

            // Menampilkan kata yang sudah dipilih pemain.
            Text(
                text = word,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                // Memberikan sedikit jarak di bagian bawah teks.
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// PILIHAN JAWABAN
// ---------------------------------------------------------------------------

/**
 * Membuat satu pilihan jawaban yang dapat ditekan pemain.
 *
 * @param text   Teks pilihan jawaban.
 * @param used   Menentukan apakah pilihan sudah digunakan.
 * @param onClick Fungsi yang dijalankan ketika pilihan ditekan.
 * @param modifier Modifier tambahan untuk mengatur tampilan.
 */
@Composable
private fun OptionChip(
    text: String,
    used: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    // Menentukan bentuk pilihan dengan sudut membulat.
    val shape = RoundedCornerShape(16.dp)

    // Memeriksa apakah pilihan sudah dipindahkan ke dalam kalimat.
    if (used) {

        // Jika sudah dipilih, tampilkan slot kosong sebagai penanda.
        Box(
            modifier = modifier
                .height(53.dp)
                .clip(shape)
                .background(FillGhost),
        )

        // Menghentikan fungsi agar tampilan pilihan normal tidak dibuat.
        return
    }

    // Tampilan pilihan jawaban yang belum digunakan.
    Box(
        modifier = modifier
            .height(53.dp)
            .clip(shape)
            // Memberikan warna dasar pilihan jawaban.
            .background(FillChip)
            // Memberikan garis tepi.
            .border(1.dp, FillChipBorder, shape)
            // Membuat pilihan dapat ditekan.
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {

        // Menampilkan teks pilihan jawaban.
        Text(
            text = text,
            color = Color.White,
            fontFamily = RubikBold,
            fontSize = 16.sp,
            maxLines = 1,
        )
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
private fun FillCheckButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    // Box menjadi wadah utama tombol.
    Box(
        modifier = modifier
            .fillMaxWidth()
            // Mengatur transparansi berdasarkan status tombol.
            // 1f = terlihat penuh, 0.45f = terlihat lebih transparan.
            .alpha(if (enabled) 1f else 0.45f)
            .padding(bottom = 3.dp)
    ) {

        // Membuat bayangan di bawah tombol untuk memberikan efek 3D.
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .background(FillYellowShadow, CircleShape)
        )

        // Bagian utama tombol Periksa.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(CircleShape)
                .background(FillYellow)
                // Tombol hanya dapat ditekan jika enabled bernilai true.
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {

            // Menampilkan tulisan Periksa di tengah tombol.
            Text(
                text = "Periksa",
                color = FillBrown,
                fontFamily = RubikBold,
                fontSize = 16.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// ILUSTRASI CHIP CPU (DIGAMBAR DENGAN COMPOSE, TANPA FILE GAMBAR)
// ---------------------------------------------------------------------------

/**
 * Membuat ilustrasi chip CPU secara langsung menggunakan Jetpack Compose.
 *
 * Ilustrasi ini tidak membutuhkan file gambar dari folder drawable.
 * Bentuk chip, lapisan, teks, titik, dan garis dibuat menggunakan komponen Compose.
 *
 * @param modifier Modifier tambahan untuk mengatur tampilan ilustrasi.
 */
@Composable
fun CpuChipIllustration(modifier: Modifier = Modifier) {

    // Menentukan bentuk sudut membulat pada badan chip.
    val bodyShape = RoundedCornerShape(36.dp)

    // Box menjadi wadah utama ilustrasi chip.
    Box(modifier.size(184.dp, 192.dp)) {

        // ---------------------------------------------------------------
        // LAPISAN BAWAH CHIP
        // ---------------------------------------------------------------

        // Membuat lapisan bawah berwarna hijau.
        // Lapisan ini memberikan kesan tebal atau efek 3D.
        Box(
            Modifier
                .size(184.dp, 182.dp)
                .align(Alignment.BottomCenter)
                .background(ChipGreen, bodyShape)
        )

        // ---------------------------------------------------------------
        // BADAN UTAMA CHIP
        // ---------------------------------------------------------------

        // Membuat badan utama chip dengan warna hijau kebiruan.
        Box(
            Modifier
                .size(184.dp, 182.dp)
                .align(Alignment.TopCenter)
                .background(ChipTeal, bodyShape)
        )

        // ---------------------------------------------------------------
        // BAGIAN INTI CHIP
        // ---------------------------------------------------------------

        // Membuat bagian tengah chip dengan warna lebih gelap.
        Box(
            modifier = Modifier
                // Menggeser posisi inti chip dari posisi awal.
                .offset(x = 20.dp, y = 26.dp)
                .size(144.dp, 140.dp)
                .background(ChipDark, RoundedCornerShape(38.dp)),
        ) {

            // Column menyusun teks IN dan Core secara vertikal.
            Column(Modifier.padding(start = 28.dp, top = 18.dp)) {

                // Menampilkan teks IN.
                Text(
                    text = "IN",
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 24.sp,
                )

                // Menampilkan teks Core di bawah IN.
                Text(
                    text = "Core",
                    color = Color.White,
                    fontFamily = NunitoRegular,
                    fontSize = 20.sp,
                )
            }
        }

        // ---------------------------------------------------------------
        // TITIK DAN GARIS KUNING KECIL
        // ---------------------------------------------------------------

        // Canvas digunakan untuk menggambar bentuk tambahan secara manual.
        Canvas(Modifier.fillMaxSize()) {

            // Fungsi lokal untuk menggambar satu lingkaran kecil.
            // Parameter x dan y menentukan posisi titik.
            // Parameter r menentukan ukuran jari-jari titik.
            fun dot(x: Float, y: Float, r: Float) =
                drawCircle(
                    ChipDot,
                    radius = r.dp.toPx(),
                    center = Offset(x.dp.toPx(), y.dp.toPx())
                )

            // Menggambar titik-titik pada beberapa bagian chip.

            dot(131f, 6f, 5f)        // Titik bagian atas.
            dot(7f, 85f, 2.5f)       // Titik bagian kiri.
            dot(7f, 91f, 2.5f)
            dot(174f, 56f, 2.5f)     // Titik bagian kanan.
            dot(174f, 63f, 2.5f)
            dot(166f, 169f, 6f)      // Titik bagian kanan bawah.
            dot(131f, 177f, 2.5f)    // Titik bagian bawah.
            dot(138f, 177f, 2.5f)

            // Menggambar garis pendek pada sisi kiri chip.
            drawLine(
                color = ChipDot,
                start = Offset(0f, 57.dp.toPx()),
                end = Offset(20.dp.toPx(), 57.dp.toPx()),
                strokeWidth = 5.dp.toPx(),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// PREVIEW
// ---------------------------------------------------------------------------

/**
 * Preview untuk melihat tampilan halaman permainan sebelum dijalankan.
 * Pada preview pertama, bagian jawaban masih kosong.
 */
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GameFillScreenPreview() {
    GameFillScreen()
}

/**
 * Preview untuk melihat tampilan ketika jawaban sudah dipilih.
 */
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GameFillScreenFilledPreview() {

    // Indeks 3 pada daftar options adalah "CPU".
    // Dengan demikian, slot jawaban akan menampilkan kata CPU.
    GameFillScreen(initialSelected = 3)
}