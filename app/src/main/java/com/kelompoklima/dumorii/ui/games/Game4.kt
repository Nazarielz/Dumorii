package com.kelompoklima.dumorii.ui.games

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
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
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.dotPattern
import com.kelompoklima.dumorii.ui.theme.*

// ---------------------------------------------------------------------------
// Model
// ---------------------------------------------------------------------------

/**
 * Satu pilihan gambar.
 * @param id    pengenal unik (nanti bisa dari database)
 * @param image gambar komponen
 * @param label nama komponen (dipakai untuk aksesibilitas & pengecekan jawaban)
 */
data class PictureOption(
    val id: String,
    @DrawableRes val image: Int,
    val label: String,
)

// Data contoh = persis seperti desain. Nanti diganti dari database.
val samplePictureOptions = listOf(
    PictureOption("cpu", R.drawable.img_cpu, "CPU"),
    PictureOption("ram", R.drawable.img_ram, "RAM"),
    PictureOption("monitor", R.drawable.img_monitor, "Monitor"),
    PictureOption("mouse", R.drawable.img_mouse, "Mouse"),
)

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

/**
 * Soal "tebak gambar": ada kata di balon maskot, pilih gambar yang sesuai.
 *
 * @param prompt          kata yang diucapkan maskot
 * @param options         pilihan gambar (ditampilkan 2 kolom)
 * @param initialSelected indeks pilihan yang terpilih di awal (null = belum ada)
 * @param mascotRes       gambar maskot di sebelah balon
 * @param onCheck         dipanggil saat Periksa ditekan, berisi pilihan yang dipilih
 */
@Composable
fun GamePickScreen(
    title: String = "Tebak Gambar dari kata yang disebutkan",
    instruction: String = "Pilihlah gambar yang tepat dari kata yang disebutkan",
    prompt: String = "RAM",
    options: List<PictureOption> = samplePictureOptions,
    initialSelected: Int? = null,
    lives: Int = 3,
    progress: Float = 0.98f,
    @DrawableRes mascotRes: Int = R.drawable.img_octopus_ask,
    onClose: () -> Unit = {},
    onCheck: (selected: PictureOption) -> Unit = {},
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var selected by remember(options) { mutableStateOf(initialSelected) }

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
                .padding(top = topInset + 8.dp)
        ) {
            PickTopBar(progress = progress, lives = lives, onClose = onClose)

            Spacer(Modifier.height(20.dp))

            Text(
                text = title,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 22.sp,
                lineHeight = 30.sp,
                modifier = Modifier.padding(start = 27.dp, end = 27.dp),
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = instruction,
                color = Color.White,
                fontFamily = NunitoRegular,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 27.dp),
            )

            Spacer(Modifier.height(38.dp))

            // Maskot + balon kata
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 26.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(mascotRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(85.dp),
                )

                Spacer(Modifier.width(19.dp))

                PromptBubble(
                    text = prompt,
                    modifier = Modifier.offset(y = 5.dp),
                )
            }

            Spacer(Modifier.height(27.dp))

            // Tiga pil kuning (terpotong di tepi layar)
            Row(
                modifier = Modifier.wrapContentWidth(
                    align = Alignment.CenterHorizontally,
                    unbounded = true,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(3) {
                    Box(
                        Modifier
                            .size(137.dp, 17.dp)
                            .background(PickBar, CircleShape)
                    )
                }
            }

            Spacer(Modifier.height(52.dp))

            // Pilihan gambar (2 kolom)
            Column(
                modifier = Modifier
                    .padding(horizontal = 33.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(34.dp),
            ) {
                options.withIndex().chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        row.forEach { (index, option) ->
                            PictureCard(
                                option = option,
                                selected = selected == index,
                                onClick = { selected = index },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        // Jika jumlah pilihan ganjil, jaga lebar kolom tetap sama
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(bottomInset + 100.dp))
        }

        PickCheckButton(
            enabled = selected != null,
            onClick = { selected?.let { onCheck(options[it]) } },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 33.dp, end = 33.dp, bottom = bottomInset + 12.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// Top bar: tutup, progres, nyawa
// ---------------------------------------------------------------------------

@Composable
private fun PickTopBar(
    progress: Float,
    lives: Int,
    onClose: () -> Unit,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "progress",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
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

        Box(
            Modifier
                .weight(1f)
                .height(14.dp)
                .clip(CircleShape)
                .background(PickTrack)
                .border(1.5.dp, PickTrackBorder, CircleShape)
                .padding(2.dp)
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(PickPink, PickYellow)))
            )
        }

        Spacer(Modifier.width(10.dp))

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White)
                .padding(horizontal = 11.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.Favorite,
                contentDescription = "Nyawa",
                tint = PickHeart,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$lives",
                color = PickHeart,
                fontFamily = RubikBold,
                fontSize = 13.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Balon ucapan maskot
// ---------------------------------------------------------------------------

private val PromptTailWidth = 9.dp

@Composable
private fun PromptBubble(text: String, modifier: Modifier = Modifier) {
    val shape = PromptBubbleShape(radius = 14.dp, tailWidth = PromptTailWidth, tailHeight = 14.dp)

    Box(
        modifier = modifier
            .height(49.dp)
            .widthIn(min = 72.dp)
            .clip(shape)
            .background(PickBubble)
            .border(1.5.dp, PickBubbleBorder, shape)
            .padding(start = PromptTailWidth + 14.dp, end = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Garis putus-putus di bawah kata
        Box(
            Modifier.drawBehind {
                val y = size.height + 1.dp.toPx()
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(3.dp.toPx(), 3.dp.toPx())
                    ),
                )
            }
        ) {
            Text(
                text = text,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 16.sp,
            )
        }
    }
}

/** Persegi membulat dengan ekor kecil di sisi kiri (menunjuk ke maskot). */
private class PromptBubbleShape(
    private val radius: Dp,
    private val tailWidth: Dp,
    private val tailHeight: Dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val r = with(density) { radius.toPx() }
        val tw = with(density) { tailWidth.toPx() }
        val th = with(density) { tailHeight.toPx() }
        val left = tw
        val w = size.width
        val h = size.height
        val midY = h / 2f

        val path = Path().apply {
            moveTo(left + r, 0f)
            lineTo(w - r, 0f)
            arcTo(Rect(w - 2 * r, 0f, w, 2 * r), -90f, 90f, false)
            lineTo(w, h - r)
            arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 0f, 90f, false)
            lineTo(left + r, h)
            arcTo(Rect(left, h - 2 * r, left + 2 * r, h), 90f, 90f, false)
            lineTo(left, midY + th / 2f)
            lineTo(0f, midY)
            lineTo(left, midY - th / 2f)
            lineTo(left, r)
            arcTo(Rect(left, 0f, left + 2 * r, 2 * r), 180f, 90f, false)
            close()
        }
        return Outline.Generic(path)
    }
}

// ---------------------------------------------------------------------------
// Kartu pilihan gambar
// ---------------------------------------------------------------------------

@Composable
private fun PictureCard(
    option: PictureOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(if (selected) PickChipSelected else PickChip)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) PickYellow else PickChipBorder,
                shape = shape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(option.image),
            contentDescription = option.label,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// Tombol Periksa
// ---------------------------------------------------------------------------

@Composable
private fun PickCheckButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .padding(bottom = 3.dp)
    ) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .background(PickYellowShadow, CircleShape)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(CircleShape)
                .background(PickYellow)
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Periksa",
                color = PickBrown,
                fontFamily = RubikBold,
                fontSize = 16.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Preview
// ---------------------------------------------------------------------------

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GamePickScreenPreview() {
    GamePickScreen()
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GamePickScreenSelectedPreview() {
    // Indeks 1 = RAM sudah dipilih
    GamePickScreen(initialSelected = 1)
}