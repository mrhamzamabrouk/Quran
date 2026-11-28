package dev.hamza.quran

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.*
import kotlin.math.*

private val Forest = Color(0xff164d40)
private val Gold = Color(0xffe7cea0)
private val Arabic = FontFamily(Font(R.font.amiri_quran))
private val gutter = 20.dp

@Composable
internal fun readerColors() = if (isSystemInDarkTheme()) darkColorScheme(
    primary = Color(0xffa3d7bb), surface = Color(0xff121b18),
    surfaceContainer = Color(0xff21302a), onSurface = Color(0xffedf2e9),
    onSurfaceVariant = Color(0xffbbc9bf), outlineVariant = Color(0xff35443c)
) else lightColorScheme(
    primary = Forest, surface = Color(0xfffcfbf7), surfaceContainer = Color(0xffeef2ea),
    onSurface = Color(0xff1b2d25), onSurfaceVariant = Color(0xff52665b),
    outlineVariant = Color(0xffd7dfd5)
)

// Interlocking eight-point stars from two concentric rings of vertices.
@Composable
private fun Lattice(modifier: Modifier) {
    Canvas(modifier) {
        val step = 44.dp.toPx()
        for (row in -1..(size.height / step).toInt() + 1) {
            for (col in -1..(size.width / step).toInt() + 1) {
                val cx = col * step + if (row % 2 == 0) step / 2 else 0f
                val cy = row * step
                val shape = Path()
                for (k in 0 until 16) {
                    val a = k * PI / 8
                    val radius = if (k % 2 == 0) step * .56f else step * .32f
                    val x = cx + cos(a).toFloat() * radius
                    val y = cy + sin(a).toFloat() * radius
                    if (k == 0) shape.moveTo(x, y) else shape.lineTo(x, y)
                }
                shape.close()
                drawPath(shape, Gold.copy(alpha = .25f), style = Stroke(.8.dp.toPx()))
            }
        }
    }
}

@Composable
private fun BookmarkGlyph(selected: Boolean, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.primary
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(.22f*w,.12f*h); lineTo(.78f*w,.12f*h); lineTo(.78f*w,.88f*h)
            lineTo(.5f*w,.69f*h); lineTo(.22f*w,.88f*h); close()
        }
        if (selected) drawPath(p, ink) else drawPath(p, ink, style = Stroke(1.6.dp.toPx()))
    }
}

@Composable
internal fun Directory(chapters: List<Chapter>, query: String, changeQuery: (String) -> Unit,
                       searching: Boolean, setSearching: (Boolean) -> Unit,
                       bookmark: String, list: LazyListState, open: (Int, Int) -> Unit) {
    val marked = chapters.find { it.id == bookmark.substringBefore(':').toIntOrNull() }
    val verse = bookmark.substringAfter(':').toIntOrNull()?.takeIf { marked != null && it in 1..marked.verses.size }
    val cover = marked?.takeIf { verse != null } ?: chapters.first()
    val matches = remember(chapters, query) { chapters.filter { it.matches(query) } }
    Column {
        Row(Modifier.fillMaxWidth().padding(start = gutter, end = 8.dp).heightIn(min = 62.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("Quran Reader", Modifier.weight(1f), fontSize = 26.sp, fontFamily = FontFamily.Serif)
            IconButton(onClick = { setSearching(!searching); if (searching) changeQuery("") }) {
                if (searching) Icon(Icons.Default.Close, "Close search") else Icon(Icons.Default.Search, "Search surahs")
            }
        }
        if (searching) {
            OutlinedTextField(query, changeQuery, Modifier.fillMaxWidth().padding(horizontal = gutter, vertical = 4.dp),
                singleLine = true, label = { Text("Surah name or number") }, shape = RoundedCornerShape(16.dp))
        }
        LazyColumn(state = list, contentPadding = PaddingValues(bottom = 24.dp)) {
            if (!searching) {
                item(key = "cover") {
                    Box(Modifier.padding(horizontal = gutter, vertical = 6.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(Forest).clickable { open(cover.id, verse ?: 1) }) {
                        Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) { Lattice(Modifier.width(85.dp).fillMaxHeight()) }
                        Column(Modifier.padding(start = 20.dp, end = 84.dp, top = 16.dp, bottom = 16.dp)) {
                            Text(if (verse == null) "Start reading" else "Your bookmark", color = Gold, style = MaterialTheme.typography.labelLarge)
                            Text(cover.latin, color = Color.White, fontFamily = FontFamily.Serif, fontSize = 30.sp, lineHeight = 38.sp)
                            Text(if (verse == null) "Open surah  →" else "Resume verse ${verse}  →", color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
                item(key = "links") {
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = gutter, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for ((title, id, start) in listOf(Triple("Al-Mulk",67,1), Triple("Al-Kahf",18,1), Triple("Ayatul Kursi",2,255))) {
                            Surface(onClick = { open(id,start) }, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainer) {
                                Text(title, Modifier.padding(horizontal = 15.dp, vertical = 10.dp), color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
            item(key = "heading") {
                Row(Modifier.fillMaxWidth().padding(horizontal = gutter, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (query.isBlank()) "Surah index" else "Search results", Modifier.weight(1f), fontFamily = FontFamily.Serif, fontSize = 23.sp)
                    Text("${matches.size} surahs", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                }
            }
            if (matches.isEmpty()) item { Text("No surah found. Try a different name or number.", Modifier.padding(gutter)) }
            items(matches, key = { it.id }) { chapter ->
                Row(Modifier.fillMaxWidth().clickable { open(chapter.id,1) }.padding(horizontal = gutter, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(38.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape), contentAlignment = Alignment.Center) {
                        Text(chapter.id.toString(), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(chapter.latin, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text("${chapter.verses.size} verses", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(chapter.arabic, fontFamily = Arabic, fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
                }
                HorizontalDivider(Modifier.padding(start = gutter + 50.dp, end = gutter), color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
internal fun Reader(chapter: Chapter, start: Int, saved: String, readingSize: Int, onSizeChange: (Int) -> Unit,
                    back: () -> Unit, bookmark: (String) -> Unit) {
    var showSize by rememberSaveable { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp).heightIn(min = 54.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "All surahs") }
        Text(chapter.latin, Modifier.weight(1f), fontWeight = FontWeight.Medium)
        TextButton(onClick = { showSize = true }) { Text("Text size") }
    }
    if (showSize) AlertDialog(
        onDismissRequest = { showSize = false }, title = { Text("Reading size", fontFamily = FontFamily.Serif) },
        text = {
            Column {
                for ((label, value) in listOf("Compact" to 22,"Standard" to 28,"Large" to 33,"Extra large" to 38)) {
                    Row(Modifier.fillMaxWidth().clickable { onSizeChange(value); showSize = false }.heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = value == readingSize, onClick = null)
                        Text(label, Modifier.padding(start = 12.dp))
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { showSize = false }) { Text("Close") } })
    val state = rememberLazyListState(initialFirstVisibleItemIndex = if (start == 0) 0 else start + 1)
    LazyColumn(state = state, contentPadding = PaddingValues(bottom = 28.dp)) {
        item(key = "chapter") {
            Box(Modifier.padding(horizontal = gutter, vertical = 4.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Forest)) {
                Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) { Lattice(Modifier.width(70.dp).fillMaxHeight()) }
                Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Text(chapter.arabic, fontFamily = Arabic, fontSize = 34.sp, color = Color.White)
                    Text("Surah ${chapter.id}   ·   ${chapter.verses.size} verses", color = Gold, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        itemsIndexed(chapter.verses, key = { i, _ -> i }) { i, verse ->
            val reference = "${chapter.id}:${i+1}"
            val selected = saved == reference
            Column(Modifier.padding(horizontal = gutter)) {
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainer) {
                        Text(reference, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { bookmark(reference) }, modifier = Modifier.semantics {
                        contentDescription = if (selected) "Remove bookmark" else "Bookmark"
                    }) { BookmarkGlyph(selected) }
                }
                Text(verse, Modifier.fillMaxWidth().padding(bottom = 16.dp), textAlign = TextAlign.Right,
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = Arabic, fontSize = readingSize.sp,
                        letterSpacing = 0.sp, lineHeight = (readingSize * 2.0f).sp, textDirection = TextDirection.Rtl))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}
