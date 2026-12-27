package com.selah.prayer

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import kotlinx.coroutines.delay

private val Ivory = Color(0xFFF8F5EF)
private val Ink = Color(0xFF17251C)
private val Sage = Color(0xFF6D806F)
private val SageLight = Color(0xFFE8EEE8)
private val Gold = Color(0xFFCFAE72)

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        setContent { SelahApp() }
    }
}

@Composable
fun SelahApp() {
    var selected by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Ink, onPrimary = Color.White, surface = Ivory, onSurface = Ink),
        typography = Typography()
    ) {
        Scaffold(containerColor = Ivory, bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                val tabs = listOf(
                    0 to (Icons.Rounded.Home to "Today"),
                    1 to (Icons.Rounded.AutoAwesome to "Bible"),
                    2 to (Icons.Rounded.Groups to "Together"),
                    3 to (Icons.Rounded.Person to "Profile")
                )
                tabs.forEach { (index, item) ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(item.first, null) },
                        label = { Text(item.second) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Ink, selectedTextColor = Ink, indicatorColor = SageLight)
                    )
                }
            }
        }) { padding ->
            Box(Modifier.padding(padding)) {
                when (selected) {
                    0 -> TodayScreen()
                    1 -> BibleScreen()
                    2 -> TogetherScreen()
                    else -> ProfileScreen()
                }
            }
        }
    }
}

@Composable
fun TodayScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("selah", Context.MODE_PRIVATE) }
    var interval by remember { mutableIntStateOf(prefs.getInt("interval", 5)) }
    var prayerMinutes by remember { mutableIntStateOf(prefs.getInt("prayer_minutes", 1)) }
    var running by remember { mutableStateOf(false) }
    var remaining by remember { mutableIntStateOf(prayerMinutes * 60) }
    var prayerPoint by remember { mutableStateOf(prefs.getString("prayer_point", "A quiet heart and a listening spirit") ?: "") }

    LaunchedEffect(running, prayerMinutes) {
        if (running) {
            while (remaining > 0 && running) {
                delay(1000)
                remaining--
            }
            if (remaining == 0) running = false
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Text("Good morning", color = Sage, style = MaterialTheme.typography.labelLarge)
                Text("Your prayer time", color = Ink, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Surface(shape = CircleShape, color = SageLight, modifier = Modifier.size(44.dp), onClick = {}) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.NotificationsNone, null, tint = Ink) }
            }
        }

        Spacer(Modifier.height(22.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Gold.copy(alpha = .18f), modifier = Modifier.size(42.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SelfImprovement, null, tint = Color(0xFF9A783D)) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("TODAY'S PRAYER POINT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Sage)
                        Text(prayerPoint.ifBlank { "Tap to add a prayer point" }, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = { /* edit from the same screen */ }) { Icon(Icons.Rounded.Edit, null, tint = Sage) }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Ink), shape = RoundedCornerShape(32.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (running) "BE STILL" else "NEXT PRAYER", color = Gold, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                val display = if (running) "%02d:%02d".format(remaining / 60, remaining % 60) else "%02d:00".format(interval)
                Text(display, color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Light)
                Spacer(Modifier.height(8.dp))
                Text(if (running) "Prayer in progress" else "until the next interval", color = Color.White.copy(alpha = .72f))
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = {
                        if (!running) {
                            remaining = prayerMinutes * 60
                            running = true
                        } else running = false
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Icon(if (running) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (running) "Pause prayer" else "Start prayer session", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Text("Session rhythm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RhythmCard("Interval", "${interval} min", Icons.Rounded.Schedule, Modifier.weight(1f)) { if (!running) interval = if (interval >= 60) 5 else interval + 5; prefs.edit { putInt("interval", interval) } }
            RhythmCard("Prayer", "${prayerMinutes} min", Icons.Rounded.Timer, Modifier.weight(1f)) { if (!running) prayerMinutes = if (prayerMinutes >= 10) 1 else prayerMinutes + 1; prefs.edit { putInt("prayer_minutes", prayerMinutes) } }
        }

        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = prayerPoint,
            onValueChange = { prayerPoint = it; prefs.edit { putString("prayer_point", it) } },
            label = { Text("Prayer point") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun RhythmCard(title: String, value: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, null, tint = Sage)
            Spacer(Modifier.height(10.dp)); Text(title, color = Sage, fontSize = 12.sp)
            Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun BibleScreen() {
    var query by remember { mutableStateOf("") }
    val verses = remember { listOf(
        Triple("Peace", "John 14:27", "Peace I leave with you; my peace I give you."),
        Triple("Strength", "Isaiah 40:31", "Those who hope in the LORD will renew their strength."),
        Triple("Anxiety", "Philippians 4:6", "Do not be anxious about anything, but in every situation pray."),
        Triple("Love", "1 Corinthians 13:4", "Love is patient, love is kind. It does not envy, it does not boast."),
        Triple("Guidance", "Psalm 32:8", "I will instruct you and teach you in the way you should go."),
        Triple("Hope", "Jeremiah 29:11", "For I know the plans I have for you, declares the LORD."),
        Triple("Faith", "Hebrews 11:1", "Faith is confidence in what we hope for and assurance about what we do not see.")
    ) }
    val matches = if (query.isBlank()) verses else verses.filter { it.first.contains(query, true) || it.second.contains(query, true) || it.third.contains(query, true) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Bible Companion", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Search a need, theme, or reference", color = Sage)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(query, { query = it }, leadingIcon = { Icon(Icons.Rounded.Search, null) }, placeholder = { Text("Try ‘peace’ or ‘strength’") }, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        matches.forEach { (theme, reference, text) ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text(theme.uppercase(), color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp)); Text("“$text”", fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(10.dp)); Text(reference, color = Sage, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun TogetherScreen() {
    var meetingTitle by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("7:00 PM") }
    var linkCreated by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Pray together", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Create a shared prayer appointment", color = Sage)
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                OutlinedTextField(meetingTitle, { meetingTitle = it }, label = { Text("Prayer title") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(time, { time = it }, label = { Text("Time") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                Button(onClick = { linkCreated = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Ink)) {
                    Icon(Icons.Rounded.Link, null); Spacer(Modifier.width(8.dp)); Text("Create prayer link")
                }
                if (linkCreated) {
                    Spacer(Modifier.height(14.dp))
                    Surface(shape = RoundedCornerShape(14.dp), color = SageLight) {
                        Column(Modifier.padding(14.dp)) {
                            Text("selah://pray/${meetingTitle.replace(' ', '-').lowercase().ifBlank { "gathering" }}", fontWeight = FontWeight.Bold)
                            Text("Share this link. Cloud join/accept requests require your backend.", color = Sage, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("selah", Context.MODE_PRIVATE) }
    var chime by remember { mutableStateOf(prefs.getString("chime", "Gentle Bells") ?: "Gentle Bells") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Custom chime", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                listOf("Gentle Bells", "Soft Chime", "Calm Ding", "Silent").forEach { name ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = chime == name, onClick = { chime = name; prefs.edit { putString("chime", name) } })
                        Text(name)
                    }
                }
            }
        }
    }
}
