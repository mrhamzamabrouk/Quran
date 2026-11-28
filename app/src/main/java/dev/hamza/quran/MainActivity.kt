package dev.hamza.quran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("reader", MODE_PRIVATE)
        setContent {
            val colors = if (isSystemInDarkTheme()) darkColorScheme(primary = Color(0xff85d5b4))
                else lightColorScheme(primary = Color(0xff17644c), surface = Color(0xfffbfaf5))
            MaterialTheme(colorScheme = colors) {
                val chapters by produceState<List<Chapter>?>(null) {
                    value = withContext(Dispatchers.IO) {
                        val json = java.util.zip.GZIPInputStream(assets.open("quran.data")).bufferedReader().use { JSONArray(it.readText()) }
                        List(json.length()) { index ->
                            val item = json.getJSONObject(index)
                            val verses = item.getJSONArray("verses")
                            Chapter(item.getInt("id"), item.getString("name"), item.getString("transliteration"),
                                List(verses.length()) { verses.getJSONObject(it).getString("text") })
                        }
                    }
                }
                var current by rememberSaveable { mutableIntStateOf(0) }
                var start by rememberSaveable { mutableIntStateOf(0) }
                var query by rememberSaveable { mutableStateOf("") }
                var saved by remember { mutableStateOf(prefs.getString("bookmark", "").orEmpty()) }
                var readingSize by remember { mutableIntStateOf(prefs.getInt("readingSize", 28).coerceIn(22, 38)) }
                val directoryState = rememberLazyListState()
                val data = chapters
                val chapter = data?.find { it.id == current }
                BackHandler(current != 0) { current = 0 }
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.safeDrawingPadding().fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        Column(Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(horizontal = 20.dp)) {
                            when {
                                data == null -> CircularProgressIndicator(Modifier.padding(24.dp))
                                chapter == null -> {
                                    Text("Quran Reader", Modifier.padding(top = 22.dp), style = MaterialTheme.typography.headlineLarge, fontFamily = FontFamily.Serif)
                                    Text("${data.size} surahs", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    val bookmark = saved.split(":")
                                    val marked = data.find { it.id == bookmark.firstOrNull()?.toIntOrNull() }
                                    val verse = bookmark.getOrNull(1)?.toIntOrNull()
                                    if (marked != null && verse != null && verse in 1..marked.verses.size) {
                                        FilledTonalButton(onClick = { start = verse - 1; current = marked.id }) {
                                            Text("Resume " + marked.latin + " · " + verse)
                                        }
                                    }
                                    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                        singleLine = true, label = { Text("Surah name or number") })
                                    val matches = remember(data, query) { data.filter { it.matches(query) } }
                                    if (matches.isEmpty()) Text("No surah found. Try a name or number.")
                                    LazyColumn(state = directoryState) {
                                        items(matches, key = { it.id }) { entry ->
                                            ListItem(headlineContent = { Text(entry.latin, fontWeight = FontWeight.Medium) },
                                                leadingContent = {
                                                    Surface(shape = RoundedCornerShape(9.dp),
                                                        color = MaterialTheme.colorScheme.surfaceContainer) {
                                                        Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                                                            Text(entry.id.toString(), style = MaterialTheme.typography.labelLarge)
                                                        }
                                                    }
                                                },
                                                supportingContent = { Text("${entry.verses.size} verses") },
                                                trailingContent = { Text(entry.arabic, fontSize = 20.sp) },
                                                modifier = Modifier.clickable { start = 0; current = entry.id })
                                            HorizontalDivider()
                                        }
                                    }
                                }
                                else -> key(chapter.id) {
                                    Reader(chapter, start, saved, readingSize, { size ->
                                        readingSize = size
                                        prefs.edit().putInt("readingSize", size).apply()
                                    }, { current = 0 }) { marker ->
                                        saved = if (saved == marker) "" else marker
                                        prefs.edit().putString("bookmark", saved).apply()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Reader(
    chapter: Chapter,
    start: Int,
    saved: String,
    readingSize: Int,
    onSizeChange: (Int) -> Unit,
    back: () -> Unit,
    bookmark: (String) -> Unit
) {
    var showSize by rememberSaveable { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = back) { Text("‹  All surahs") }
        Box {
            TextButton(onClick = { showSize = true }) { Text("Text size") }
            DropdownMenu(expanded = showSize, onDismissRequest = { showSize = false }) {
                for ((label, size) in listOf("Compact" to 22, "Standard" to 28, "Large" to 33, "Extra large" to 38)) {
                    DropdownMenuItem(text = { Text(label) },
                        trailingIcon = { if (size == readingSize) Text("✓") },
                        onClick = { onSizeChange(size); showSize = false })
                }
            }
        }
    }
    Text(chapter.latin, style = MaterialTheme.typography.headlineMedium, fontFamily = FontFamily.Serif)
    Text(chapter.arabic, Modifier.padding(bottom = 12.dp), fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
    HorizontalDivider()
    LazyColumn(state = rememberLazyListState(initialFirstVisibleItemIndex = start)) {
        itemsIndexed(chapter.verses, key = { i, _ -> i }) { i, verse ->
            val reference = "${chapter.id}:${i + 1}"
            Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Text(verse, Modifier.fillMaxWidth(), textAlign = TextAlign.Right,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = readingSize.sp, lineHeight = (readingSize * 1.85f).sp, fontFamily = FontFamily.Serif, textDirection = TextDirection.Rtl))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(reference, color = MaterialTheme.colorScheme.primary)
                    TextButton(onClick = { bookmark(reference) }) {
                        Text(if (saved == reference) "Remove bookmark" else "Bookmark")
                    }
                }
            }
            HorizontalDivider()
        }
    }
}
