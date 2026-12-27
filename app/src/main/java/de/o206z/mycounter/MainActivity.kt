package de.o206z.mycounter

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------------------
// Daten
// ---------------------------------------------------------------------------

class Player(val color: Color, initialName: String) {
    var name by mutableStateOf(initialName)
    var input by mutableStateOf("")
    var lastAdd by mutableStateOf<Int?>(null)
    val log = mutableStateListOf<Int>()
    val score: Int get() = log.sum()

    fun add(base: Int, mult: Int) {
        val v = base * mult
        log.add(v)
        lastAdd = v
        input = ""
    }

    fun reset() {
        log.clear()
        input = ""
        lastAdd = null
    }
}

data class Winner(val name: String, val score: Int, val date: String)

object WinnerStore {
    private const val PREFS = "mycounter"
    private const val KEY = "winners"

    fun load(context: Context): MutableList<Winner> {
        val out = mutableListOf<Winner>()
        try {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val arr = JSONArray(prefs.getString(KEY, "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(Winner(o.getString("name"), o.getInt("score"), o.getString("date")))
            }
        } catch (_: Exception) {
        }
        return out
    }

    fun save(context: Context, winners: List<Winner>) {
        val arr = JSONArray()
        for (w in winners) {
            val o = JSONObject()
            o.put("name", w.name)
            o.put("score", w.score)
            o.put("date", w.date)
            arr.put(o)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).apply()
    }
}

val PLAYER_COLORS = listOf(
    Color(0xFFC0392B), Color(0xFF2980B9), Color(0xFF27AE60), Color(0xFFF39C12)
)

val CREAM = Color(0xFFF3EAD8)
val BROWN = Color(0xFF54391F)
val BROWN_LIGHT = Color(0xFF6B4A2B)
val CARD_BG = Color(0x99FFFCF5)
val GREEN = Color(0xFF7A9B4E)
val ORANGE = Color(0xFFC07A2E)
val BLUE = Color(0xFF3E6F8E)
val RED = Color(0xFFB04A3A)

// ---------------------------------------------------------------------------
// Activity
// ---------------------------------------------------------------------------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = BROWN, background = CREAM)) {
                CounterScreen()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Hauptscreen
// ---------------------------------------------------------------------------

@Composable
fun CounterScreen() {
    val context = LocalContext.current
    val players = remember {
        mutableStateListOf(Player(PLAYER_COLORS[0], "Bärbel"), Player(PLAYER_COLORS[1], "Thorsten"))
    }
    val winners = remember { WinnerStore.load(context) }
    var focusPlayerIdx by remember { mutableStateOf<Int?>(null) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val panelFocusRequester = remember { FocusRequester() }
    LaunchedEffect(focusPlayerIdx) {
        if (focusPlayerIdx != null) panelFocusRequester.requestFocus()
    }

    var nameEditIdx by remember { mutableStateOf<Int?>(null) }
    var entryEdit by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var newGameDialog by remember { mutableStateOf(false) }

    fun startNewGame(winnerIdx: Int?) {
        if (winnerIdx != null) {
            val p = players[winnerIdx]
            winners.add(0, Winner(p.name, p.score, SimpleDateFormat("dd.MM.yy", Locale.GERMANY).format(Date())))
            WinnerStore.save(context, winners)
        }
        for (p in players) p.reset()
    }

    Box(Modifier.fillMaxSize()) {
        // Wappen im Hintergrund, dezent (Base64-Ressource, zur Laufzeit dekodiert)
        val wappenBitmap = remember {
            val text = context.resources.openRawResource(R.raw.wappen_base64)
                .bufferedReader().use { it.readText() }.trim()
            val bytes = android.util.Base64.decode(text, android.util.Base64.DEFAULT)
            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }
        Image(
            bitmap = wappenBitmap.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(0.6f).alpha(0.45f).align(Alignment.Center),
            contentScale = ContentScale.Fit
        )
        Column(Modifier.fillMaxSize().statusBarsPadding()) {

            // Kopfzeile
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_meeple),
                        contentDescription = null,
                        tint = BROWN,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("My Counter", color = Color(0xFF1D1B18), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Carcassonne · Spielstand", color = Color(0xFFB03A2E), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { newGameDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1D1B18))
                ) { Text("Neu") }
            }

            // Spielerkarten
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(players) { idx, p ->
                    PlayerCard(
                        idx = idx,
                        player = p,
                        onNameClick = { nameEditIdx = idx },
                        onEntryClick = { eIdx -> entryEdit = Pair(idx, eIdx) },
                        onOpenInput = { focusPlayerIdx = idx }
                    )
                }
            }

            // Eingabe-Panel: direkt ueber der Fusszeile/Tastatur, kein toter Raum
            players.getOrNull(focusPlayerIdx ?: -1)?.let { fp ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xE6FFFCF5)),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF444444)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Surface(color = fp.color, shape = RoundedCornerShape(4.dp), modifier = Modifier.size(12.dp)) {}
                            Spacer(Modifier.width(8.dp))
                            Text(fp.name + " · Punkte eingeben", fontWeight = FontWeight.Bold, fontSize = 25.sp, color = BROWN, modifier = Modifier.weight(1f))
                            // Grosses X zum Schliessen oben rechts
                            Text("✕", fontSize = 32.sp, color = BROWN,
                                modifier = Modifier.clickable {
                                    keyboard?.hide()
                                    focusManager.clearFocus()
                                    fp.input = ""
                                    focusPlayerIdx = null
                                }.padding(8.dp)
                            )
                        }
                        OutlinedTextField(
                            value = fp.input,
                            onValueChange = { s -> fp.input = s.filter { c -> c.isDigit() }.take(4) },
                            placeholder = { Text("Punkte eingeben…", fontSize = 14.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).focusRequester(panelFocusRequester)
                        )
                        Row(
                            Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val mults = listOf(1 to GREEN, 2 to ORANGE, 3 to BLUE)
                            for ((mult, col) in mults) {
                                Button(
                                    onClick = {
                                        val v = fp.input.toIntOrNull()
                                        if (v != null && v > 0) {
                                            fp.add(v, mult)
                                            keyboard?.hide()
                                            focusManager.clearFocus()
                                            focusPlayerIdx = null
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = col),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("×" + mult + " zählen", fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Fusszeile: Status, Spieler hinzufuegen, Siegerliste
            // Unteren Abstand selbst berechnen: Maximum aus Tastatur- und Gestenleisten-Hoehe
            val density = LocalDensity.current
            val bottomInsetDp = with(density) {
                val imeBottom = WindowInsets.ime.getBottom(this)
                val navBottom = WindowInsets.navigationBars.getBottom(this)
                max(imeBottom, navBottom).toDp()
            }
            Column(Modifier.fillMaxWidth().padding(bottom = bottomInsetDp).padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Zwischenstand · " + players.size + " Spieler",
                        color = BROWN, fontSize = 12.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (players.size > 2) {
                            TextButton(onClick = { players.removeAt(players.size - 1) }) {
                                Text("− Spieler", color = BROWN_LIGHT, fontSize = 12.sp)
                            }
                        }
                        if (players.size < 4) {
                            TextButton(onClick = {
                                players.add(Player(PLAYER_COLORS[players.size], "Spieler " + (players.size + 1)))
                            }) { Text("+ Spieler (max. 4)", color = BROWN_LIGHT, fontSize = 12.sp) }
                        }
                    }
                }
                if (winners.isNotEmpty()) {
                    Text(
                        "Sieger: " + winners.take(3).joinToString(" · ") { w -> w.name + " (" + w.score + ")" },
                        color = BROWN_LIGHT, fontSize = 12.sp
                    )
                }
            }
        }

        // --- Dialoge ---

        nameEditIdx?.let { idx ->
            var txt by remember { mutableStateOf(players[idx].name) }
            AlertDialog(
                onDismissRequest = { nameEditIdx = null },
                title = { Text("Spielername") },
                text = {
                    OutlinedTextField(
                        value = txt,
                        onValueChange = { txt = it.take(12) },
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        if (txt.isNotBlank()) players[idx].name = txt.trim()
                        nameEditIdx = null
                    }) { Text("OK") }
                },
                dismissButton = { TextButton(onClick = { nameEditIdx = null }) { Text("Abbrechen") } }
            )
        }

        entryEdit?.let { (pIdx, eIdx) ->
            var txt by remember { mutableStateOf(players[pIdx].log[eIdx].toString()) }
            AlertDialog(
                onDismissRequest = { entryEdit = null },
                title = { Text("Eintrag korrigieren") },
                text = {
                    OutlinedTextField(
                        value = txt,
                        onValueChange = { txt = it.filter { c -> c.isDigit() }.take(4) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        val v = txt.toIntOrNull()
                        if (v != null) players[pIdx].log[eIdx] = v
                        entryEdit = null
                    }) { Text("OK") }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            players[pIdx].log.removeAt(eIdx)
                            entryEdit = null
                        }) { Text("Löschen", color = RED) }
                        TextButton(onClick = { entryEdit = null }) { Text("Abbrechen") }
                    }
                }
            )
        }

        if (newGameDialog) {
            AlertDialog(
                onDismissRequest = { newGameDialog = false },
                title = { Text("Wer hat gewonnen?") },
                text = {
                    Column {
                        for (i in players.indices) {
                            Surface(
                                onClick = {
                                    startNewGame(i)
                                    newGameDialog = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Text(
                                    players[i].name + "  (" + players[i].score + ")",
                                    modifier = Modifier.padding(10.dp),
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            startNewGame(null)
                            newGameDialog = false
                        }) { Text("Ohne Sieger neu") }
                        TextButton(onClick = { newGameDialog = false }) { Text("Abbrechen") }
                    }
                }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Spielerkarte
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerCard(idx: Int, player: Player, onNameClick: () -> Unit, onEntryClick: (Int) -> Unit, onOpenInput: () -> Unit) {
    LaunchedEffect(player.lastAdd) {
        if (player.lastAdd != null) {
            delay(2000)
            player.lastAdd = null
        }
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = CARD_BG),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF444444)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            // Name
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(onClick = onNameClick, color = Color.Transparent) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = player.color, shape = RoundedCornerShape(4.dp), modifier = Modifier.size(16.dp)) {}
                        Spacer(Modifier.width(8.dp))
                        Text(player.name + " ✎", fontWeight = FontWeight.Bold, fontSize = 30.sp, color = BROWN)
                    }
                }
                Text(player.log.size.toString() + " Eingaben", fontSize = 11.sp, color = Color(0x993A2C18))
            }

            // Grosse Zwischenstandsanzeige
            Row(
                Modifier.fillMaxWidth().padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    player.score.toString(),
                    fontSize = 88.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF3A2C18)
                )
                player.lastAdd?.let { v ->
                    Spacer(Modifier.width(8.dp))
                    Surface(color = GREEN, shape = RoundedCornerShape(999.dp)) {
                        Text("+" + v, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }

            // Letzte 5 Eingaben als Chips
            FlowRow(
                Modifier.fillMaxWidth().height(28.dp),
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.Center
            ) {
                if (player.log.isEmpty()) {
                    Text("Noch keine Eingaben", fontSize = 11.sp, color = Color(0x803A2C18))
                } else {
                    val shown = player.log.takeLast(5)
                    val start = player.log.size - shown.size
                    for ((k, v) in shown.withIndex()) {
                        val realIdx = start + k
                        Surface(
                            onClick = { onEntryClick(realIdx) },
                            color = Color(0xFFEFE3C8),
                            shape = RoundedCornerShape(999.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8B48C)),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text("+" + v + " ✎", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                }
            }

            // Punkte eintragen: oeffnet das Eingabe-Panel ueber der Tastatur
            OutlinedButton(
                onClick = onOpenInput,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BROWN),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) { Text("Punkte eintragen", fontSize = 14.sp) }
        }
    }
}
