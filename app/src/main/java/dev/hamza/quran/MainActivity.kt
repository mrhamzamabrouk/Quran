package dev.hamza.quran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("reader", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = readerColors()) {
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
                var searching by rememberSaveable { mutableStateOf(false) }
                var query by rememberSaveable { mutableStateOf("") }
                var saved by remember { mutableStateOf(prefs.getString("bookmark", "").orEmpty()) }
                var readingSize by remember { mutableIntStateOf(prefs.getInt("readingSize", 28).coerceIn(22, 38)) }
                val directoryState = rememberLazyListState()
                val data = chapters
                val chapter = data?.find { it.id == current }
                BackHandler(current != 0) { current = 0 }
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.safeDrawingPadding().fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        Column(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                            when {
                                data == null -> CircularProgressIndicator(Modifier.padding(24.dp))
                                chapter == null -> Directory(data, query, { query = it }, searching, { searching = it }, saved, directoryState) { id, verse ->
                                    current = id
                                    start = verse - 1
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
