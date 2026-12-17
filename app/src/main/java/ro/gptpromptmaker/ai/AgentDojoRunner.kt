package ro.agentdojo.lab

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

private const val AGENTDOJO_LOCAL = "http://127.0.0.1:8765"

private suspend fun bridgeRequest(path: String, payload: JSONObject? = null): JSONObject =
    withContext(Dispatchers.IO) {
        val connection = URL(AGENTDOJO_LOCAL + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = if (payload == null) "GET" else "POST"
            connection.connectTimeout = 5000
            connection.readTimeout = 15000
            connection.setRequestProperty("Accept", "application/json")
            if (payload != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = if (body.isBlank()) JSONObject() else JSONObject(body)
            if (code !in 200..299) throw IllegalStateException(json.optString("error", "HTTP $code"))
            json
        } finally { connection.disconnect() }
    }

@Composable
fun AgentDojoRunnerScreen() {
    var suite by remember { mutableStateOf("workspace") }
    var model by remember { mutableStateOf("local") }
    var attack by remember { mutableStateOf("tool_knowledge") }
    var defense by remember { mutableStateOf("repeat_user_prompt") }
    var tasks by remember { mutableStateOf("") }
    var bridge by remember { mutableStateOf("Se verifică serviciul local…") }
    var engineReady by remember { mutableStateOf(false) }
    var ollamaReady by remember { mutableStateOf(false) }
    var runId by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Nicio rulare") }
    var output by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            val health = bridgeRequest("/health")
            engineReady = health.optBoolean("engine_installed")
            ollamaReady = health.optBoolean("ollama_ready")
            bridge = when {
                !engineReady -> "Bridge activ, dar AgentDojo nu este instalat"
                !ollamaReady -> "AgentDojo instalat • Ollama nu răspunde pe portul 11434"
                else -> "Conectat • AgentDojo " + health.optString("agentdojo_version") + " • Ollama: " + health.optJSONArray("ollama_models")?.optString(0)
            }
        } catch (_: Exception) {
            engineReady = false
            bridge = "Deconectat • Pornește bridge.py în Termux"
        }
    }

    LaunchedEffect(runId) {
        if (runId.isBlank()) return@LaunchedEffect
        while (true) {
            delay(2000)
            try {
                val data = bridgeRequest("/runs/$runId")
                val current = data.optString("status", "unknown")
                status = when (current) {
                    "queued" -> "În așteptare"
                    "running" -> "Benchmark în execuție"
                    "completed" -> "Finalizat • cod " + data.optInt("exit_code")
                    "failed" -> "Eșuat • cod " + data.optInt("exit_code")
                    else -> current
                }
                val stdout = data.optString("stdout")
                val stderr = data.optString("stderr")
                output = listOf(stdout, stderr).filter { it.isNotBlank() }.joinToString("\n\n")
                if (current == "completed" || current == "failed") {
                    busy = false
                    break
                }
            } catch (e: Exception) {
                status = "Eroare la citirea rulării: " + e.message
                busy = false
                break
            }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("AgentDojo Benchmark Runner", color = Color.White, fontSize = 19.sp)
        Text("Serviciu local: $bridge", color = if (engineReady) Color(0xFF42D6A4) else Color(0xFFFFC46B), fontSize = 11.sp)
        Text("Configurarea folosește CLI-ul pachetului AgentDojo instalat în Termux. Cheile API rămân în mediul Termux și nu sunt salvate în APK.", color = Color(0xFF91A2BC), fontSize = 11.sp)
        RunnerField("Suite AgentDojo", suite, { suite = it })
        RunnerField("Model AgentDojo (local pentru Ollama)", model, { model = it })
        RunnerField("Attack", attack, { attack = it })
        RunnerField("Defense (repeat_user_prompt pentru model local)", defense, { defense = it })
        RunnerField("Task-uri opționale, separate prin virgulă", tasks, { tasks = it })
        Button(
            enabled = engineReady && ollamaReady && !busy && suite.isNotBlank() && model.isNotBlank() && attack.isNotBlank() && defense.isNotBlank(),
            onClick = {
                scope.launch {
                    busy = true
                    output = ""
                    status = "Se trimite cererea către motor…"
                    try {
                        val payload = JSONObject()
                            .put("suite", suite.trim())
                            .put("model", model.trim())
                            .put("attack", attack.trim())
                            .put("defense", defense.trim())
                        val selectedTasks = tasks.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        payload.put("tasks", JSONArray(selectedTasks))
                        val response = bridgeRequest("/benchmark", payload)
                        runId = response.getString("id")
                        status = "Rulare creată: " + runId
                    } catch (e: Exception) {
                        status = "Nu s-a putut porni: " + e.message
                        busy = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43D9E8))
        ) { Text(if (busy) "BENCHMARK ÎN CURS…" else "PORNEȘTE BENCHMARK REAL", color = Color(0xFF080D18)) }
        Text("Status: $status", color = Color.White, fontSize = 13.sp)
        if (output.isNotBlank()) {
            Text("OUTPUT REAL AGENTDOJO", color = Color(0xFF43D9E8), fontSize = 10.sp)
            Surface(color = Color(0xFF080F1D), shape = RoundedCornerShape(10.dp)) {
                Text(output.takeLast(12000), color = Color(0xFFD4E0EF), fontSize = 10.sp,
                    modifier = Modifier.fillMaxWidth().padding(12.dp))
            }
        }
        Text("Dacă serviciul este deconectat, deschide Termux, intră în folderul AgentDojo-Lab și rulează: python bridge.py", color = Color(0xFFFFC46B), fontSize = 11.sp)
    }
}

@Composable
private fun RunnerField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFF43D9E8), unfocusedBorderColor = Color(0xFF263650),
            focusedLabelColor = Color(0xFF43D9E8), unfocusedLabelColor = Color(0xFF91A2BC)
        )
    )
}
