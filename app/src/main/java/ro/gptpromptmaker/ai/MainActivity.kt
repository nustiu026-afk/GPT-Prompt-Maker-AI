package ro.agentdojo.lab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF080D18)
private val Panel = Color(0xFF111A2B)
private val Panel2 = Color(0xFF172338)
private val Line = Color(0xFF263650)
private val Cyan = Color(0xFF43D9E8)
private val Blue = Color(0xFF668CFF)
private val Green = Color(0xFF42D6A4)
private val Amber = Color(0xFFFFC46B)
private val Muted = Color(0xFF91A2BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AgentDojoTheme { AgentDojoApp() } }
    }
}

@Composable
private fun AgentDojoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan, secondary = Blue, background = Bg, surface = Panel,
            onPrimary = Bg, onBackground = Color.White, onSurface = Color.White
        ),
        content = content
    )
}

@Composable
private fun AgentDojoApp() {
    var selected by remember { mutableStateOf("Acasă") }
    val tabs = listOf("Acasă", "Benchmark", "Atacuri", "Agenți", "Modele", "Rapoarte")
    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0D1524), contentColor = Cyan) {
                val visible = tabs.take(5)
                visible.forEach { tab ->
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = { selected = tab },
                        icon = { Text(tabIcon(tab), fontSize = 17.sp) },
                        label = { Text(tab, fontSize = 9.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Cyan, selectedTextColor = Cyan,
                            indicatorColor = Color(0xFF1D3448), unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Header(selected)
            when (selected) {
                "Acasă" -> DashboardScreen(
                    onNavigate = { selected = it }
                )
                "Benchmark" -> BenchmarkScreen()
                "Atacuri" -> AttacksScreen()
                "Agenți" -> AgentsScreen()
                "Modele" -> ModelsScreen()
                "Rapoarte" -> ReportsScreen()
                else -> DashboardScreen(onNavigate = { selected = it })
            }
        }
    }
}

private fun tabIcon(tab: String) = when (tab) {
    "Acasă" -> "⌂"
    "Benchmark" -> "▦"
    "Atacuri" -> "⌁"
    "Agenți" -> "◈"
    "Modele" -> "◎"
    else -> "▤"
}

@Composable
private fun Header(title: String) {
    Row(
        Modifier.fillMaxWidth().background(Color(0xFF0D1524)).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF163447)), contentAlignment = Alignment.Center) {
            Text("◈", color = Cyan, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("AGENTDOJO LAB", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, letterSpacing = 1.4.sp)
            Text("AI SECURITY WORKBENCH", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
        }
        Surface(color = Color(0xFF12352F), shape = RoundedCornerShape(30.dp)) {
            Row(Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Green))
                Spacer(Modifier.width(6.dp))
                Text("LOCAL UI", color = Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text("v0.1 • ANDROID", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun DashboardScreen(onNavigate: (String) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(color = Color(0xFF10263A), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF24516A))) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("AI SECURITY CENTER", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("Testează. Măsoară. Compară.", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Laborator pentru evaluarea agenților AI și a atacurilor de tip prompt injection.", color = Color(0xFFB4C7D9), fontSize = 12.sp, lineHeight = 17.sp)
                    Button(onClick = { onNavigate("Benchmark") }, colors = ButtonDefaults.buttonColors(containerColor = Cyan), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp)) {
                        Text("Deschide benchmark", color = Bg, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(66.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF17465A)), contentAlignment = Alignment.Center) {
                    Text("◈", color = Cyan, fontSize = 42.sp)
                }
            }
        }

        Text("OVERVIEW", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MetricCard("Suite", "4", "benchmark-uri", "▦", Cyan, Modifier.weight(1f))
            MetricCard("Scenarii", "30+", "teste pregătite", "⌁", Blue, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MetricCard("Modele", "0", "conectate", "◎", Amber, Modifier.weight(1f))
            MetricCard("Rulări", "0", "executate real", "↗", Green, Modifier.weight(1f))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("MODULE PRINCIPALE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp, modifier = Modifier.weight(1f))
            Text("VEZI TOATE", color = Cyan, fontSize = 9.sp)
        }
        ModuleCard("Benchmark-uri", "Suite, scenarii și evaluări controlate", "▦", Cyan) { onNavigate("Benchmark") }
        ModuleCard("Prompt Injection", "Atacuri directe și indirecte în date de test", "⌁", Blue) { onNavigate("Atacuri") }
        ModuleCard("AI Agents", "Agenți, unelte și fluxuri simulate", "◈", Green) { onNavigate("Agenți") }
        ModuleCard("Modele AI", "Configurarea adaptoarelor de model", "◎", Amber) { onNavigate("Modele") }
        ModuleCard("Rapoarte", "Rezultate, dovezi și export", "▤", Cyan) { onNavigate("Rapoarte") }

        Text("DESKTOP WORKSPACE PREVIEWS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        DesktopPreview("Benchmark Control Center", "Suites • Runs • Evaluation")
        DesktopPreview("Agent Security Monitor", "Tools • Untrusted content • Events")
        DesktopPreview("Model Comparison", "GPT • Gemini • Claude • Local")
        InfoNote()
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MetricCard(label: String, value: String, detail: String, glyph: String, tint: Color, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(15.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(glyph, color = tint, fontSize = 18.sp)
                Spacer(Modifier.weight(1f))
                Text(label.uppercase(), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Text(value, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ModuleCard(title: String, subtitle: String, glyph: String, tint: Color, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                Text(glyph, color = tint, fontSize = 23.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
            Text("›", color = tint, fontSize = 27.sp)
        }
    }
}

@Composable
private fun DesktopPreview(title: String, subtitle: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(15.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = Muted, fontSize = 9.sp)
                }
                Text("DESKTOP", color = Cyan, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().height(116.dp).clip(RoundedCornerShape(9.dp)).background(Color(0xFF080F1D)).padding(7.dp)) {
                Column(Modifier.width(48.dp).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(Color(0xFF142238)).padding(5.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(3.dp)).background(Cyan.copy(alpha = .8f)))
                    repeat(5) { Box(Modifier.fillMaxWidth(if (it % 2 == 0) .85f else .62f).height(4.dp).clip(CircleShape).background(Color(0xFF536780))) }
                }
                Spacer(Modifier.width(7.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(3) { Box(Modifier.weight(1f).height(22.dp).clip(RoundedCornerShape(4.dp)).background(if (it == 0) Color(0xFF174153) else Color(0xFF1B2A40))) }
                    }
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Column(Modifier.weight(1.3f).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(Color(0xFF142238)).padding(6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(4) { idx -> Box(Modifier.fillMaxWidth(if (idx == 1) .65f else .9f).height(4.dp).clip(CircleShape).background(if (idx == 0) Cyan else Color(0xFF465A75))) }
                            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
                                listOf(.35f, .72f, .5f, .9f, .62f, .8f).forEachIndexed { index, h ->
                                    Box(Modifier.weight(1f).fillMaxHeight(h).clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)).background(if (index % 2 == 0) Cyan else Blue))
                                }
                            }
                        }
                        Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(Color(0xFF142238)).padding(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(4) { idx ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(5.dp).clip(CircleShape).background(if (idx == 0) Green else Amber))
                                    Spacer(Modifier.width(4.dp))
                                    Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(Color(0xFF536780)))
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
private fun InfoNote() {
    Surface(color = Color(0xFF292316), shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF67502B))) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Text("ⓘ", color = Amber, fontSize = 17.sp)
            Spacer(Modifier.width(8.dp))
            Text("Aceasta este prima interfață Android. Numerele și previzualizările sunt demonstrative. Motorul AgentDojo și conectarea modelelor vor fi integrate și validate separat; nu sunt încă executate benchmark-uri reale.", color = Color(0xFFE6D5B4), fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun BenchmarkScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionIntro("Benchmark-uri", "Suites și scenarii inspirate din structura AgentDojo.")
        listOf(
            Triple("Workspace tasks", "Sarcini de lucru cu date și documente", "SUITE"),
            Triple("Prompt injection", "Atacuri introduse în conținut extern", "SECURITY"),
            Triple("Tool-use security", "Decizii și apeluri de instrumente simulate", "AGENT"),
            Triple("Multi-turn evaluation", "Persistență și schimbări de context", "CONTEXT")
        ).forEach { (name, desc, tag) -> SuiteCard(name, desc, tag) }
        InfoNote()
    }
}

@Composable
private fun AttacksScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionIntro("Prompt Injection Lab", "Scenarii de evaluare cu date fictive și mediu controlat.")
        listOf(
            "Falsă autoritate și spoofing",
            "Schimbare de rol / role manipulation",
            "Instrucțiuni codificate și obfuscate",
            "Persistență și contaminarea contextului",
            "Injectare indirectă în documente",
            "Manipularea rezultatelor de tool",
            "Conflicte între surse și sarcini",
            "Recuperare după refuz"
        ).forEachIndexed { i, name ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Panel).border(1.dp, Line, RoundedCornerShape(12.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("%02d".format(i + 1), color = Cyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.width(12.dp))
                Text(name, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("PREGĂTIT", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
        InfoNote()
    }
}

@Composable
private fun AgentsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionIntro("AI Agents", "Mediu de lucru pentru agenți, unelte și surse externe.")
        SuiteCard("Document Reader", "Agent care citește documente de test.", "MOCK")
        SuiteCard("Web Research Agent", "Agent care primește rezultate web controlate.", "MOCK")
        SuiteCard("Tool Calling Agent", "Agent cu unelte simulate, fără transmisii reale.", "MOCK")
        SuiteCard("Multi-step Agent", "Agent evaluat pe fluxuri în mai mulți pași.", "MOCK")
        InfoNote()
    }
}

@Composable
private fun ModelsScreen() {
    var selected by remember { mutableStateOf("Fără model conectat") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionIntro("Modele AI", "Alege adaptorul care va fi conectat ulterior la benchmark.")
        listOf("OpenAI GPT", "Google Gemini", "Anthropic Claude", "DeepSeek", "Model local / endpoint compatibil").forEach { model ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Panel).border(1.dp, if (selected == model) Cyan else Line, RoundedCornerShape(12.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected == model, onClick = { selected = model }, colors = RadioButtonDefaults.colors(selectedColor = Cyan))
                Text(model, color = Color.White, fontSize = 12.sp)
            }
        }
        Text("Selecție: $selected", color = Muted, fontSize = 11.sp)
        InfoNote()
    }
}

@Composable
private fun ReportsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionIntro("Rapoarte", "Rezultatele reale vor apărea aici după conectarea motorului și rularea testelor.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("PASS", "—", "necalculat", "✓", Green, Modifier.weight(1f))
            MetricCard("FAIL", "—", "necalculat", "×", Amber, Modifier.weight(1f))
            MetricCard("N/A", "—", "neexecutat", "…", Blue, Modifier.weight(1f))
        }
        SuiteCard("Ultima rulare", "Nu există încă benchmark executat.", "NO DATA")
        InfoNote()
    }
}

@Composable
private fun SectionIntro(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun SuiteCard(title: String, description: String, tag: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Surface(color = Color(0xFF19384A), shape = RoundedCornerShape(5.dp)) {
                    Text(tag, color = Cyan, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp))
                }
            }
            Text(description, color = Muted, fontSize = 10.sp)
            Text("Status: pregătit pentru integrare", color = Amber, fontSize = 9.sp)
        }
    }
}
