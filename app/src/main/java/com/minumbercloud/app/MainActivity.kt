package com.minumbercloud.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MiNumberCloudScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiNumberCloudScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("numbers", 0) }
    var country by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val saved = remember {
        mutableStateListOf<Pair<String, String>>().apply {
            val data = JSONArray(prefs.getString("items", "[]"))
            for (i in 0 until data.length()) {
                val item = data.getJSONObject(i)
                add(item.optString("country") to item.optString("number"))
            }
        }
    }
    fun persist() {
        val data = JSONArray()
        saved.forEach { (c, n) ->
            data.put(org.json.JSONObject().put("country", c).put("number", n))
        }
        prefs.edit().putString("items", data.toString()).apply()
    }
    fun openWeb(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            message = "No se pudo abrir la página. Comprueba tu conexión."
        }
    }
    MaterialTheme {
        Scaffold(topBar = { TopAppBar(title = { Text("MiNumberCloud") }) }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Organiza tus números de WhatsApp", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(country, { country = it }, label = { Text("País (ej. Cuba)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(number, { number = it }, label = { Text("Número con código de país") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (country.isBlank() || number.isBlank()) message = "Escribe el país y el número."
                    else if (saved.any { it.second == number.trim() }) message = "Ese número ya está guardado."
                    else {
                        saved.add(country.trim() to number.trim())
                        persist()
                        country = ""; number = ""; message = "Número guardado en este teléfono."
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Guardar número") }
                if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.primary)
                Text("Mis números (${saved.size})", style = MaterialTheme.typography.titleMedium)
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(saved.toList()) { item ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.first, style = MaterialTheme.typography.titleSmall)
                                    Text(item.second)
                                }
                                TextButton(onClick = { saved.remove(item); persist() }) { Text("Eliminar") }
                            }
                        }
                    }
                }
                Divider()
                Text("Fuentes públicas gratuitas", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Estas páginas muestran bandejas SMS compartidas. Cualquier persona puede leer los mensajes y códigos. No son números privados ni garantizan que WhatsApp los acepte. Úsalas solo para pruebas autorizadas y cuentas que no te importe perder.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedButton(onClick = { openWeb("https://receive-sms.app/") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Consultar números — Receive-SMS")
                }
                OutlinedButton(onClick = { openWeb("https://instantnum.com/") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Consultar números — InstantNum")
                }
                OutlinedButton(onClick = { openWeb("https://tempsmss.com/") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Consultar números — TempSMSS")
                }
                OutlinedButton(onClick = {
                    val launch = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
                    if (launch != null) context.startActivity(launch) else message = "WhatsApp no está instalado."
                }, modifier = Modifier.fillMaxWidth()) { Text("Abrir WhatsApp") }
                Text(
                    "MiNumberCloud no recibe los SMS dentro de la aplicación, no crea cuentas ni evita la verificación oficial de WhatsApp.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
