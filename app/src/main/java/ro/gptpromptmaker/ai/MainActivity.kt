package ro.gptpromptmaker.ai

import android.os.Bundle
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vault = KeyVault(this)
        setContent {
            MaterialTheme {
                var apiKey by remember { mutableStateOf(vault.read()) }
                var request by remember { mutableStateOf("") }
                var output by remember { mutableStateOf("") }
                var status by remember { mutableStateOf("Introdu cheia Gemini din Google AI Studio.") }
                var busy by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("GPT Prompt Maker AI", style = MaterialTheme.typography.headlineMedium)
                    Text("Creează prompturi detaliate folosind Gemini și căutare web.")
                    OutlinedTextField(apiKey, { apiKey = it }, label = { Text("Cheie API Gemini") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), singleLine = true)
                    Button(onClick = {
                        runCatching { vault.save(apiKey) }
                            .onSuccess { status = "Cheia a fost salvată criptat pe dispozitiv." }
                            .onFailure { status = "Nu am putut salva cheia: ${it.message}" }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Salvează cheia") }
                    OutlinedTextField(request, { request = it }, label = { Text("Descrie promptul de care ai nevoie") }, modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp), minLines = 4)
                    Button(enabled = !busy && request.isNotBlank() && apiKey.isNotBlank(), onClick = {
                        runCatching { vault.save(apiKey) }
                        busy = true
                        output = ""
                        status = "Se cercetează și se generează promptul..."
                        scope.launch {
                            try {
                                output = Gemini.generate(apiKey.trim(), request.trim())
                                status = "Gata. Verifică sursele și informațiile înainte de utilizare."
                            } catch (e: Exception) {
                                status = "Eroare: ${e.message ?: "cererea nu a reușit"}"
                            } finally { busy = false }
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Se generează..." else "Cercetează și generează prompt") }
                    Text(status, style = MaterialTheme.typography.bodyMedium)
                    if (output.isNotBlank()) {
                        Text("Prompt generat", style = MaterialTheme.typography.titleLarge)
                        SelectionContainer { Text(output, modifier = Modifier.fillMaxWidth().padding(8.dp)) }
                    }
                    Text("Căutarea folosește Google Search prin Gemini. Aplicația nu descarcă și nu execută automat fișiere externe.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private object Gemini {
    suspend fun generate(key: String, request: String): String = withContext(Dispatchers.IO) {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + URLEncoder.encode(key, "UTF-8"))
        val instruction = """
            Ești specialist în proiectarea prompturilor. Răspunde în română.
            Creează un prompt complet, precis și utilizabil pentru solicitarea de mai jos.
            Folosește Google Search pentru informații actuale când este util.
            Include rol, obiectiv, context, pași, constrângeri, formatul rezultatului,
            criterii de verificare și surse cu URL-uri. Nu inventa surse și separă
            faptele confirmate de presupuneri.
            Solicitarea utilizatorului: $request
        """.trimIndent()
        val body = JSONObject()
            .put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", instruction)))))
            .put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
            .put("generationConfig", JSONObject().put("temperature", 0.4).put("maxOutputTokens", 5000))
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 90000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val response = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) {
                val message = runCatching { JSONObject(response).getJSONObject("error").optString("message") }.getOrNull()
                throw IllegalStateException(message ?: "Gemini HTTP $code")
            }
            val candidate = JSONObject(response).optJSONArray("candidates")?.optJSONObject(0)
                ?: throw IllegalStateException("Gemini nu a returnat un candidat.")
            val parts = candidate.optJSONObject("content")?.optJSONArray("parts")
                ?: throw IllegalStateException("Răspuns Gemini gol.")
            buildString {
                for (i in 0 until parts.length()) {
                    val t = parts.optJSONObject(i)?.optString("text").orEmpty()
                    if (t.isNotBlank()) append(t).append("\n")
                }
                val chunks = candidate.optJSONObject("groundingMetadata")?.optJSONArray("groundingChunks")
                if (chunks != null && chunks.length() > 0) {
                    append("\nSURSE WEB\n")
                    for (i in 0 until chunks.length()) {
                        val web = chunks.optJSONObject(i)?.optJSONObject("web") ?: continue
                        append("- ").append(web.optString("title")).append(": ").append(web.optString("uri")).append("\n")
                    }
                }
            }.trim().ifBlank { throw IllegalStateException("Gemini a returnat text gol.") }
        } finally { conn.disconnect() }
    }
}

private class KeyVault(context: Context) {
    private val prefs = context.getSharedPreferences("secure_settings", Context.MODE_PRIVATE)
    private val alias = "gpt_prompt_maker_gemini_key"
    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        return gen.generateKey()
    }
    fun save(value: String) {
        require(value.isNotBlank()) { "Cheia API este goală." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        prefs.edit().putString("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString("data", Base64.encodeToString(encrypted, Base64.NO_WRAP)).apply()
    }
    fun read(): String = try {
        val ivText = prefs.getString("iv", null) ?: return ""
        val dataText = prefs.getString("data", null) ?: return ""
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, Base64.decode(ivText, Base64.NO_WRAP)))
        String(cipher.doFinal(Base64.decode(dataText, Base64.NO_WRAP)), Charsets.UTF_8)
    } catch (_: Exception) { "" }
}
