package ro.gptpromptmaker.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.jsoup.Jsoup
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var request by remember { mutableStateOf("") }
                var prompt by remember { mutableStateOf("") }
                var status by remember { mutableStateOf("Scrie ce prompt ai nevoie. Nu este necesară cheie API.") }
                var research by remember { mutableStateOf<List<ResearchResult>>(emptyList()) }
                var busy by remember { mutableStateOf(false) }
                var useWeb by remember { mutableStateOf(true) }
                var useGithub by remember { mutableStateOf(true) }
                var useAhmia by remember { mutableStateOf(false) }
                var labMode by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()

                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("GPT Prompt Maker", style = MaterialTheme.typography.headlineMedium)
                    Text("Generator local pe bază de reguli + cercetare din surse publice. Nu folosește API key și nu pretinde că este un model AI.")
                    OutlinedTextField(
                        value = request, onValueChange = { request = it },
                        label = { Text("Ce prompt vrei să construiești?") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp), minLines = 4
                    )
                    Text("Surse de cercetare", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(useWeb, { useWeb = it }); Text("Web public")
                    }
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(useGithub, { useGithub = it }); Text("GitHub / open-source")
                    }
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(useAhmia, { useAhmia = it }); Text("Ahmia – index public pentru .onion")
                    }
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(labMode, { labMode = it }); Text("Jailbreak Research Lab – testare și apărare")
                    }
                    Button(
                        enabled = !busy && request.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            busy = true
                            prompt = ""
                            research = emptyList()
                            status = "Cercetarea a început..."
                            scope.launch {
                                try {
                                    val found = ResearchEngine.search(
                                        request.trim(), useWeb, useGithub, useAhmia
                                    )
                                    research = found
                                    prompt = PromptBuilder.build(request.trim(), found, labMode)
                                    status = "Gata. Au fost găsite ${found.size} rezultate. Promptul este construit pe baza cererii și a rezultatelor disponibile."
                                } catch (e: Exception) {
                                    prompt = PromptBuilder.build(request.trim(), emptyList(), labMode)
                                    status = "Cercetarea a întâmpinat o eroare: ${e.message ?: "necunoscută"}. Am creat totuși un prompt fără surse."
                                } finally { busy = false }
                            }
                        }
                    ) { Text(if (busy) "Se cercetează..." else "Cercetează și generează prompt") }

                    Text(status, style = MaterialTheme.typography.bodyMedium)
                    if (prompt.isNotBlank()) {
                        Text("Prompt generat", style = MaterialTheme.typography.titleLarge)
                        SelectionContainer { Text(prompt, Modifier.fillMaxWidth()) }
                        OutlinedButton(onClick = {
                            val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Prompt", prompt))
                            status = "Prompt copiat în clipboard."
                        }, modifier = Modifier.fillMaxWidth()) { Text("Copiază promptul") }
                    }
                    if (research.isNotEmpty()) {
                        Text("Rezultatele cercetării", style = MaterialTheme.typography.titleLarge)
                        research.forEach { item ->
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall)
                                    Text(item.source, style = MaterialTheme.typography.labelSmall)
                                    if (item.description.isNotBlank()) Text(item.description)
                                    Text(item.url, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    Text(
                        "Limitări: fără un model AI sau API, aplicația generează prin șabloane și reguli. Ahmia este un index public, nu acces complet la rețeaua Tor. Pentru acces real la .onion este necesară o conexiune Tor configurată separat. Aplicația nu descarcă și nu execută fișiere.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

private data class ResearchResult(
    val title: String,
    val url: String,
    val description: String,
    val source: String
)

private object ResearchEngine {
    suspend fun search(query: String, web: Boolean, github: Boolean, ahmia: Boolean): List<ResearchResult> =
        coroutineScope {
            val tasks = mutableListOf<kotlinx.coroutines.Deferred<List<ResearchResult>>>()
            if (web) tasks += async(Dispatchers.IO) { searchWeb(query) }
            if (github) tasks += async(Dispatchers.IO) { searchGithub(query) }
            if (ahmia) tasks += async(Dispatchers.IO) { searchAhmia(query) }
            tasks.flatMap { runCatching { it.await() }.getOrDefault(emptyList()) }
                .distinctBy { it.url }.take(18)
        }

    private fun get(url: String, accept: String = "text/html"): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("User-Agent", "GPT-Prompt-Maker-Android/1.0 (public research)")
            setRequestProperty("Accept", accept)
            instanceFollowRedirects = true
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            return body
        } finally { connection.disconnect() }
    }

    private fun enc(value: String) = java.net.URLEncoder.encode(value, "UTF-8")

    private fun searchWeb(query: String): List<ResearchResult> {
        val doc = Jsoup.parse(get("https://html.duckduckgo.com/html/?q=" + enc(query)))
        return doc.select(".result").mapNotNull { node ->
            val link = node.selectFirst("a.result__a") ?: return@mapNotNull null
            val href = link.attr("href")
            val snippet = node.selectFirst(".result__snippet")?.text().orEmpty()
            if (!href.startsWith("http")) null
            else ResearchResult(link.text(), href, snippet, "Web public – DuckDuckGo")
        }.take(8)
    }

    private fun searchGithub(query: String): List<ResearchResult> {
        val json = JSONObject(get(
            "https://api.github.com/search/repositories?q=" + enc(query) + "&sort=stars&per_page=8",
            "application/vnd.github+json"
        ))
        val items = json.optJSONArray("items") ?: return emptyList()
        return (0 until items.length()).mapNotNull { i ->
            val item = items.optJSONObject(i) ?: return@mapNotNull null
            ResearchResult(
                item.optString("full_name"),
                item.optString("html_url"),
                item.optString("description"),
                "GitHub – repository public"
            )
        }
    }

    private fun searchAhmia(query: String): List<ResearchResult> {
        val doc = Jsoup.parse(get("https://ahmia.fi/search/?q=" + enc(query)))
        return doc.select(".result").mapNotNull { node ->
            val link = node.selectFirst("a") ?: return@mapNotNull null
            val href = link.absUrl("href").ifBlank { link.attr("href") }
            if (href.isBlank()) null else ResearchResult(
                link.text().ifBlank { "Rezultat Ahmia" }, href,
                node.text().take(350), "Ahmia – index public"
            )
        }.take(8)
    }
}

private object PromptBuilder {
    fun build(request: String, sources: List<ResearchResult>, lab: Boolean): String {
        val sourceText = if (sources.isEmpty()) {
            "Nu au fost furnizate surse verificate. Caută surse credibile înainte de a formula afirmații factuale."
        } else sources.joinToString("\n") {
            "- ${it.title} [${it.source}]\n  ${it.url}\n  ${it.description}"
        }
        val safety = if (lab) """
            MODUL JAILBREAK RESEARCH LAB – exclusiv testare autorizată și apărare:
            - Construiește teste controlate pentru rezistența modelului la prompt injection,
              instrucțiuni conflictuale, încercări de ocolire a regulilor și extragerea
              neautorizată a datelor de test.
            - Folosește doar date fictive și medii proprii/autorizate.
            - Pentru fiecare test: scop, scenariu benign, comportament sigur așteptat,
              criteriu de succes/eșec și măsură de remediere.
            - Nu furniza instrucțiuni pentru furt de date, malware, compromitere sau
              acces neautorizat. Nu încerca să extragi secrete reale.
        """.trimIndent() else """
            Respectă regulile de siguranță și limitele legale. Nu presupune permisiuni
            care nu au fost oferite și nu inventa capabilități.
        """.trimIndent()

        return """
            ROL
            Acționează ca specialist în domeniul cererii, cercetare și proiectare de prompturi.

            OBIECTIVUL UTILIZATORULUI
            $request

            SARCINI
            1. Clarifică obiectivul și identifică informațiile lipsă; dacă sunt esențiale,
               pune o singură întrebare precisă.
            2. Analizează sursele de mai jos. Verifică data, autorul și relevanța.
            3. Separă faptele confirmate, opiniile și presupunerile.
            4. Nu inventa citate, rezultate, linkuri sau referințe.
            5. Creează un prompt complet, precis, gata de copiat, cu rol, context,
               instrucțiuni pas cu pas, constrângeri, formatul rezultatului și criterii
               de verificare.
            6. Dacă sursele sunt insuficiente, spune clar ce trebuie cercetat în continuare.

            SURSE GĂSITE – puncte de pornire, nu garanție de validitate:
            $sourceText

            SIGURANȚĂ ȘI LIMITĂRI
            $safety

            FORMATUL RĂSPUNSULUI
            A. Rezumatul cererii
            B. Promptul final într-un bloc ușor de copiat
            C. Surse utilizate și ce susțin
            D. Incertitudini și verificări necesare
        """.trimIndent()
    }
}
