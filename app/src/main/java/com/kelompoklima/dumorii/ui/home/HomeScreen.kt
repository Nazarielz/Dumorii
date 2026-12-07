package com.kelompoklima.dumorii.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompoklima.dumorii.R
import com.kelompoklima.dumorii.ui.theme.*
import com.kelompoklima.dumorii.ui.components.BottomNav
import com.kelompoklima.dumorii.ui.components.HomeTab
import com.kelompoklima.dumorii.ui.components.NavHeight
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.components.dotPattern

// ---------------------------------------------------------------------------
// Model
// ---------------------------------------------------------------------------

// Status untuk menentukan kondisi setiap level.
enum class LevelState { Completed, Current, Locked }

// Jenis level biasa atau level terakhir.
enum class LevelType { Normal, Final }

/**
 * Menyimpan informasi posisi dan status setiap level.
 *
 * @param xFraction posisi horizontal node pada peta
 * @param y posisi vertikal node
 */
data class LevelNode(
    val id: Int,
    val xFraction: Float,
    val y: Dp,
    val state: LevelState,
    val type: LevelType = LevelType.Normal,
)

/** Menyimpan informasi gambar dekorasi pada peta. */
data class MapDecoration(
    @DrawableRes val res: Int,
    val xFraction: Float,
    val y: Dp,
    val width: Dp,
)

// Data contoh level dan statusnya. Nantinya dapat diambil dari backend.
val sampleLevels = listOf(
    LevelNode(1, 0.634f, 82.dp, LevelState.Completed),
    LevelNode(2, 0.316f, 174.dp, LevelState.Completed),
    LevelNode(3, 0.286f, 364.dp, LevelState.Current),
    LevelNode(4, 0.614f, 504.dp, LevelState.Locked),
    LevelNode(5, 0.455f, 664.dp, LevelState.Locked, LevelType.Final),
)

// Data contoh maskot yang ditampilkan sebagai dekorasi peta.
val sampleDecorations = listOf(
    MapDecoration(R.drawable.img_octopus_dizzy, 0.54f, 224.dp, 160.dp),
    MapDecoration(R.drawable.img_monkey_happy, 0.07f, 467.dp, 137.dp),
)

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

@Composable
fun HomeScreen(
    levels: List<LevelNode> = sampleLevels,
    decorations: List<MapDecoration> = sampleDecorations,
    @DrawableRes avatarRes: Int = R.drawable.img_avatar_monkey,
    selectedTab: HomeTab = HomeTab.Beranda,
    onLevelClick: (LevelNode) -> Unit = {},
    onTabSelected: (HomeTab) -> Unit = {},
) {
    // Mengambil ukuran status bar dan navigation bar perangkat.
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Wadah utama halaman beranda.
    Box(
        Modifier
            .fillMaxSize()
            .background(MapBackground)
    ) {
        // Peta level yang dapat digulir secara vertikal.
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .dotPattern()
        ) {
            Spacer(Modifier.height(topInset + HeaderHeight))

            // Menampilkan peta, level, dekorasi, dan posisi pemain.
            LevelMap(
                levels = levels,
                decorations = decorations,
                avatarRes = avatarRes,
                onLevelClick = onLevelClick,
            )

            Spacer(Modifier.height(NavHeight + bottomInset))
        }

        // Header halaman Game.
        GameHeader(Modifier.align(Alignment.TopCenter))

        // Navigasi utama di bagian bawah layar.
        BottomNav(
            selected = selectedTab,
            onSelect = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

// ---------------------------------------------------------------------------
// Header
// ---------------------------------------------------------------------------

@Composable
private fun GameHeader(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        // Area status bar agar memiliki background yang sama dengan halaman.
        Spacer(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(MapBackground)
        )

        // Header dengan ikon dan judul Game.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(HeaderHeight)
                .background(HeaderBar)
                .padding(start = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(HeaderIconBg, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(18.dp),
                )
            }

            Text(
                text = "Game",
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 20.sp,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Peta level
// ---------------------------------------------------------------------------

@Composable
private fun LevelMap(
    levels: List<LevelNode>,
    decorations: List<MapDecoration>,
    @DrawableRes avatarRes: Int,
    onLevelClick: (LevelNode) -> Unit,
) {
    // Menentukan tinggi peta berdasarkan posisi level terakhir.
    val mapHeight = (levels.maxOfOrNull { it.y } ?: 0.dp) + NodeSize / 2 + NodeDepth + 56.dp

    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(mapHeight)
    ) {
        val w = maxWidth

        // Menggambar garis putus-putus yang menghubungkan setiap level.
        Canvas(Modifier.fillMaxSize()) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 6.dp.toPx()))
            levels.zipWithNext().forEach { (a, b) ->
                drawLine(
                    color = PathGold,
                    start = Offset(size.width * a.xFraction, a.y.toPx()),
                    end = Offset(size.width * b.xFraction, b.y.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = dash,
                )
            }
        }

        // Menampilkan gambar dekorasi atau maskot pada peta.
        decorations.forEach { d ->
            Image(
                painter = painterResource(d.res),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .offset(x = w * d.xFraction, y = d.y)
                    .width(d.width),
            )
        }

        // Menampilkan seluruh node level sesuai posisi masing-masing.
        levels.forEach { node ->
            Box(
                Modifier.offset(
                    x = w * node.xFraction - NodeSize / 2,
                    y = node.y - NodeSize / 2,
                )
            ) {
                LevelNodeView(node = node, onClick = { onLevelClick(node) })
            }
        }

        // Menampilkan avatar sebagai penanda posisi level yang sedang aktif.
        levels.filter { it.state == LevelState.Current }.forEach { node ->
            CurrentMarker(
                avatarRes = avatarRes,
                modifier = Modifier.offset(
                    x = w * node.xFraction - 26.dp,
                    y = node.y - 85.dp,
                ),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Tampilan node level
// ---------------------------------------------------------------------------

@Composable
private fun LevelNodeView(node: LevelNode, onClick: () -> Unit) {
    // Menentukan warna berdasarkan status level.
    val locked = node.state == LevelState.Locked
    val face = if (locked) NodeGray else NodeCrimson
    val depth = if (locked) NodeGrayShadow else NodeCrimsonShadow

    Box(Modifier.size(NodeSize, NodeSize + NodeDepth)) {
        // Lapisan bawah sebagai efek kedalaman 3D.
        Box(
            Modifier
                .size(NodeSize)
                .align(Alignment.BottomCenter)
                .background(depth, CircleShape)
        )

        // Lapisan utama node yang dapat menampilkan ikon sesuai statusnya.
        Box(
            modifier = Modifier
                .size(NodeSize)
                .align(Alignment.TopCenter)
                .clip(CircleShape)
                .background(face)
                .clickable(enabled = !locked, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            when {
                // Level yang sudah selesai menampilkan tanda centang.
                node.state == LevelState.Completed ->
                    CheckMark(Modifier.size(NodeSize * 0.7f))

                // Level aktif menampilkan lingkaran putih.
                node.state == LevelState.Current ->
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(Color.White, CircleShape)
                    )

                // Level final menampilkan ikon bintang.
                node.type == LevelType.Final -> FinalStar()

                // Level terkunci biasa menampilkan tanda tanya.
                else -> Text(
                    text = "?",
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 44.sp,
                )
            }
        }
    }
}

// Menampilkan ikon centang untuk level yang sudah selesai.
@Composable
private fun CheckMark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_checkmark),
        contentDescription = "Selesai",
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

// Menampilkan ikon bintang untuk level terakhir.
@Composable
private fun FinalStar() {
    Box(Modifier.size(58.dp, 62.dp)) {
        // Lapisan bawah sebagai bayangan.
        Box(
            Modifier
                .size(58.dp)
                .align(Alignment.BottomCenter)
                .background(InnerGrayShadow, CircleShape)
        )

        // Lapisan atas berisi ikon bintang.
        Box(
            Modifier
                .size(58.dp)
                .align(Alignment.TopCenter)
                .background(InnerGray, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Star,
                contentDescription = null,
                tint = StarLight,
                modifier = Modifier.size(34.dp),
            )
        }
    }
}

/** Penanda posisi pemain berupa avatar di atas segitiga. */
@Composable
private fun CurrentMarker(@DrawableRes avatarRes: Int, modifier: Modifier = Modifier) {
    Box(modifier.size(52.dp, 80.dp)) {
        // Menggambar bentuk segitiga sebagai penunjuk lokasi pemain.
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.10f, h * 0.34f)
                lineTo(w * 0.90f, h * 0.34f)
                lineTo(w * 0.50f, h * 0.96f)
                close()
            }

            // Memberikan warna gradasi pada segitiga.
            val brush = Brush.verticalGradient(listOf(MarkerTop, MarkerBottom))
            drawPath(path, brush)

            // Menambahkan garis tepi pada segitiga.
            drawPath(
                path,
                brush,
                style = Stroke(width = 8.dp.toPx(), join = StrokeJoin.Round),
            )
        }

        // Menampilkan avatar pemain berbentuk lingkaran.
        Image(
            painter = painterResource(avatarRes),
            contentDescription = "Posisi kamu",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(38.dp)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape),
        )
    }
}

// ---------------------------------------------------------------------------
// Preview
// ---------------------------------------------------------------------------

// Preview halaman utama untuk melihat tampilan peta level.
@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun HomeScreenPreview() {
    HomeScreen()
}