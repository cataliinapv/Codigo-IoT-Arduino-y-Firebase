package com.example.codigoiot

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.example.codigoiot.ui.theme.CodigoIoTTheme
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.analytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificar conexión a Firebase
        try {
            val app = FirebaseApp.initializeApp(this)
            Firebase.analytics
            Log.d("FirebaseCheck", "Firebase conectado exitosamente: ${app?.name}")
        } catch (e: Exception) {
            Log.e("FirebaseCheck", "Error al conectar con Firebase", e)
        }

        enableEdgeToEdge()
        setContent {
            CodigoIoTTheme {
                AppSeguridadRoot()
            }
        }
    }
}

enum class TabApp(val titulo: String, val icon: ImageVector) {
    ALARMA("Alarma", Icons.Default.Notifications),
    INVENTARIO("Bodega", Icons.Default.Home),
    LOGS("Logs", Icons.Default.List),
    CONFIG("Config", Icons.Default.Settings),
    PERFIL("Cuenta", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(5000)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0066CC)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.size(100.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.2f),
                border = BorderStroke(2.dp, Color.White)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🛡️", fontSize = 48.sp)
                }
            }
            Text(
                text = "Segura +",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "Sistema de Seguridad Inteligente",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSeguridadRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user by AppRepository.currentUser.collectAsState()
    val syncError by AppRepository.syncError.collectAsState()

    var mostrarSplash by remember { mutableStateOf(true) }
    var inicializando by remember { mutableStateOf(true) }
    var mostrarLogin by remember { mutableStateOf(true) }
    var tabActual by remember { mutableStateOf(TabApp.ALARMA) }

    LaunchedEffect(Unit) {
        AppRepository.inicializarYSincronizar(context)
        mostrarLogin = !AppRepository.currentUser.value.autenticado
        inicializando = false
    }

    if (mostrarSplash) {
        SplashScreen(onTimeout = { mostrarSplash = false })
        return
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF0066CC),
            background = Color(0xFFF1F5F9),
            surface = Color.White
        )
    ) {
        if (inicializando) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Conectando con PostgreSQL...", fontWeight = FontWeight.Bold)
                }
            }
        } else if (mostrarLogin) {
            LoginScreen(
                onAuthSuccess = {
                    mostrarLogin = false
                    tabActual = TabApp.ALARMA
                },
                onContinuarInvitado = {
                    mostrarLogin = false
                    tabActual = TabApp.ALARMA
                }
            )
        } else {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("AppSeguridad", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                                Text(
                                    text = if (user.autenticado) "${user.email} • ${user.role}" else "Modo Invitado",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                scope.launch { AppRepository.sincronizarTodoDesdePostgres() }
                            }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
                            }
                            TextButton(onClick = {
                                if (user.autenticado) tabActual = TabApp.PERFIL else mostrarLogin = true
                            }) {
                                Text(if (user.autenticado) "Cuenta" else "Entrar", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        TabApp.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = tabActual == tab,
                                onClick = { tabActual = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.titulo) },
                                label = { Text(tab.titulo, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF1F5F9))
                        .padding(innerPadding)
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (syncError.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFEE2E2),
                            border = BorderStroke(1.dp, Color(0xFFEF4444))
                        ) {
                            Text(
                                text = syncError,
                                modifier = Modifier.padding(12.dp),
                                color = Color(0xFFB91C1C),
                                fontSize = 12.sp
                            )
                        }
                    }

                    when (tabActual) {
                        TabApp.ALARMA -> VistaAlarma()
                        TabApp.INVENTARIO -> VistaInventario()
                        TabApp.LOGS -> VistaSecurityLogs()
                        TabApp.CONFIG -> VistaAlarmConfig()
                        TabApp.PERFIL -> VistaPerfil(onIrALogin = {
                            FirebaseAuth.getInstance().signOut()
                            AppRepository.cerrarSesion(context)
                            mostrarLogin = true
                        })
                    }
                }
            }
        }
    }
}

fun obtenerWebClientId(context: Context): String {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    return if (resId != 0) context.getString(resId) else ""
}

@Composable
fun LoginScreen(onAuthSuccess: () -> Unit, onContinuarInvitado: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var cargando by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("AppSeguridad", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Inicia sesión con Google para guardar tu usuario en PostgreSQL y gestionar la bodega.",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )

                Button(
                    enabled = !cargando,
                    onClick = {
                        val webClientId = obtenerWebClientId(context)
                        if (webClientId.isBlank()) {
                            errorMsg = "Revisa que app/google-services.json tenga el cliente OAuth de Google."
                            return@Button
                        }
                        cargando = true
                        errorMsg = ""
                        scope.launch {
                            try {
                                val cm = CredentialManager.create(context)
                                val result = try {
                                    val opt = GetSignInWithGoogleOption.Builder(webClientId).build()
                                    cm.getCredential(
                                        context,
                                        GetCredentialRequest.Builder().addCredentialOption(opt).build()
                                    )
                                } catch (_: GetCredentialException) {
                                    val opt2 = GetGoogleIdOption.Builder()
                                        .setFilterByAuthorizedAccounts(false)
                                        .setServerClientId(webClientId)
                                        .build()
                                    cm.getCredential(
                                        context,
                                        GetCredentialRequest.Builder().addCredentialOption(opt2).build()
                                    )
                                }

                                val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
                                val fbCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)

                                FirebaseAuth.getInstance().signInWithCredential(fbCred)
                                    .addOnSuccessListener { authRes ->
                                        val fbUser = authRes.user
                                        scope.launch {
                                            AppRepository.sincronizarUsuarioPorEmail(
                                                context = context,
                                                email = fbUser?.email ?: googleCred.id,
                                                displayName = fbUser?.displayName ?: googleCred.displayName ?: "Usuario"
                                            )
                                            cargando = false
                                            onAuthSuccess()
                                        }
                                    }
                                    .addOnFailureListener { e ->
                                        cargando = false
                                        errorMsg = "Error Firebase Auth: ${e.message}"
                                    }
                            } catch (e: Throwable) {
                                cargando = false
                                errorMsg = "Error Google Sign-In: ${e.message}"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = CircleShape
                ) {
                    Text(if (cargando) "Conectando..." else "Continuar con Google", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onContinuarInvitado,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = CircleShape
                ) {
                    Text("Entrar sin sesión")
                }

                if (errorMsg.isNotEmpty()) {
                    Text(errorMsg, color = Color(0xFFDC2626), fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun VistaAlarma() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val alarm by AppRepository.alarm.collectAsState()
    val cfg by AppRepository.alarmConfig.collectAsState()
    val sensorOk by AppRepository.sensorConectado.collectAsState()

    var sensPct by remember(cfg.sensitivityLevel) { mutableIntStateOf(cfg.sensitivityLevel) }
    val umbralArduino = AppRepository.porcentajeAUmbralArduino(sensPct)

    // Consulta telemetría de sensores en tiempo real cada 800 ms (igual que el index.html)
    LaunchedEffect(Unit) {
        while (true) {
            AppRepository.leerTelemetriaRtdb(context)
            delay(800)
        }
    }

    if (!sensorOk) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFEF3C7),
            border = BorderStroke(1.dp, Color(0xFFF59E0B))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("⚠️", fontSize = 24.sp)
                Column {
                    Text("PLAN DE CONTINGENCIA ACTIVO", fontWeight = FontWeight.ExtraBold, color = Color(0xFF92400E), fontSize = 13.sp)
                    Text("Sin comunicación con los sensores Arduino. Operando en modo local autónomo.", color = Color(0xFFB45309), fontSize = 11.sp)
                }
            }
        }
    }

    // Configuración visual del Panel Principal según estado
    val colorEstado: Color
    val emojiEscudo: String
    val tagEstado: String
    val tituloEstado: String
    val subEstado: String

    when (alarm.status) {
        "CALIBRANDO" -> {
            colorEstado = Color(0xFF0077C2)
            emojiEscudo = "⏳"
            tagEstado = "CALIBRANDO (${alarm.calRestante}s)"
            tituloEstado = "Estabilizando Sensores"
            subEstado = "Ajustando ruido base y PIR. Pulsa Armar para iniciar de inmediato."
        }
        "DESARMADO" -> {
            colorEstado = Color(0xFF475569)
            emojiEscudo = "🔓"
            tagEstado = "DESARMADO"
            tituloEstado = "Modo Prueba (Sirena Apagada)"
            subEstado = "Los sensores miden en vivo sin disparar la sirena."
        }
        "ALARMA" -> {
            colorEstado = Color(0xFFDC2626)
            emojiEscudo = "🚨"
            tagEstado = "¡INTRUSIÓN DETECTADA!"
            tituloEstado = "ALARMA ACTIVADA"
            subEstado = "Motivo: ${alarm.causa.ifBlank { "Sensor disparado" }}"
        }
        else -> {
            colorEstado = Color(0xFF10B981)
            emojiEscudo = "🛡️"
            tagEstado = "ARMADO Y VIGILANDO"
            tituloEstado = "Perímetro Protegido"
            subEstado = "Vigilancia activa en tiempo real desde la nube."
        }
    }

    // ==========================================================
    // 1. TARJETA PRINCIPAL DE ESTADO (ESCUDO + CONTROLES)
    // ==========================================================
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (alarm.status == "ALARMA") 2.dp else 1.dp,
            color = if (alarm.status == "ARMADO" || alarm.status == "ALARMA") colorEstado else Color(0xFFDBE3EC)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(76.dp),
                shape = CircleShape,
                color = colorEstado.copy(alpha = 0.14f),
                border = BorderStroke(3.dp, colorEstado)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = emojiEscudo, fontSize = 32.sp)
                }
            }

            Surface(
                shape = CircleShape,
                color = colorEstado.copy(alpha = 0.15f)
            ) {
                Text(
                    text = tagEstado,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    color = colorEstado,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }

            Text(
                text = tituloEstado,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = subEstado,
                fontSize = 13.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            // Botonera Segmentada de Control: Armar / Desarmar / Silenciar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { scope.launch { AppRepository.enviarComandoAlarma(context, "armar") } },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔒", fontSize = 18.sp)
                        Text("Armar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Button(
                    onClick = { scope.launch { AppRepository.enviarComandoAlarma(context, "desarmar") } },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔓", fontSize = 18.sp)
                        Text("Desarmar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Button(
                    onClick = { scope.launch { AppRepository.enviarComandoAlarma(context, "silenciar") } },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔕", fontSize = 18.sp)
                        Text("Silenciar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }

    // ==========================================================
    // 2. TARJETA SENSOR MOVIMIENTO (PIN D6)
    // ==========================================================
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDBE3EC))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📡 Sensor Movimiento", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                val pirBadgeColor = if (alarm.pir.ok) Color(0xFF059669) else Color(0xFFD97706)
                Surface(shape = CircleShape, color = pirBadgeColor.copy(alpha = 0.16f)) {
                    Text(
                        text = if (alarm.pir.ok) "Operativo" else "Revisar",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = pirBadgeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            // Caja destacada de estado sensor
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFDBE3EC))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Estado PIR (Pin D6)", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(
                            text = if (alarm.pir.high) "MOVIMIENTO DETECTADO" else "En reposo",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = if (alarm.pir.high) Color(0xFFDC2626) else Color(0xFF059669)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Señal", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(
                            text = if (alarm.pir.high) "HIGH (3.3V)" else "LOW (0V)",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            DataRowAlarma("Duración estado actual:", "${alarm.pir.seg} s")
            HorizontalDivider(color = Color(0xFFE2E8F0))
            DataRowAlarma("Pulsos detectados:", "${alarm.pir.cnt}")
            HorizontalDivider(color = Color(0xFFE2E8F0))
            DataRowAlarma("Diagnóstico:", alarm.pir.diag, valueColor = Color(0xFF64748B))
        }
    }

    // ==========================================================
    // 3. TARJETA SENSOR DE SONIDO (PIN D1 / A0)
    // ==========================================================
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDBE3EC))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🎙️ Sensor de Sonido", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                val sonBadgeColor = if (alarm.son.ok) Color(0xFF059669) else Color(0xFFD97706)
                Surface(shape = CircleShape, color = sonBadgeColor.copy(alpha = 0.16f)) {
                    Text(
                        text = if (alarm.son.ok) "Operativo" else "Revisar",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = sonBadgeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFDBE3EC))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Pico de Ruido (Delta)", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(
                            text = "+${alarm.son.delta}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color(0xFF0077C2)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Lectura A0 / Base", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(
                            text = "${alarm.son.a0} / ${alarm.son.base}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Barra de progreso de delta acústico
            LinearProgressIndicator(
                progress = { (alarm.son.delta / 300f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = Color(0xFF10B981),
                trackColor = Color(0xFFF1F5F9)
            )

            DataRowAlarma("Disparo digital (D1):", if (alarm.son.high) "HIGH (Disparo)" else "LOW (Normal)")
            HorizontalDivider(color = Color(0xFFE2E8F0))
            DataRowAlarma("Eventos acústicos:", "${alarm.son.cnt}")
            HorizontalDivider(color = Color(0xFFE2E8F0))
            DataRowAlarma("Diagnóstico:", alarm.son.diag, valueColor = Color(0xFF64748B))
        }
    }

    // ==========================================================
    // 4. SUB-MÓDULO SENSIBILIDAD
    // ==========================================================
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDBE3EC))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🎚️ Sensibilidad", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Surface(shape = CircleShape, color = Color(0xFF059669).copy(alpha = 0.16f)) {
                    Text(
                        text = "$sensPct% (Umbral $umbralArduino)",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = Color(0xFF059669),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Text(
                text = "Control directo de sensibilidad acústica en la placa Arduino:",
                fontSize = 13.sp,
                color = Color(0xFF64748B)
            )

            Slider(
                value = sensPct.toFloat(),
                onValueChange = { sensPct = it.toInt() },
                onValueChangeFinished = {
                    scope.launch {
                        AppRepository.aplicarSensibilidadArduino(context, sensPct)
                        Toast.makeText(
                            context,
                            "Sensibilidad aplicada: $sensPct% (Umbral $umbralArduino)",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                valueRange = 10f..100f
            )

            DataRowAlarma(
                label = "Nivel configurado:",
                value = "$sensPct%",
                valueColor = Color(0xFF0077C2)
            )
        }
    }

    // ==========================================================
    // 5. SUB-MÓDULO TEST
    // ==========================================================
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDBE3EC))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🧪 Test", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Surface(shape = CircleShape, color = Color(0xFF059669).copy(alpha = 0.16f)) {
                    Text(
                        text = "Verificación",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = Color(0xFF059669),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Text(
                text = "Ejecuta una prueba física en el zumbador o escucha el tono elegido en Configuración:",
                fontSize = 13.sp,
                color = Color(0xFF64748B)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { scope.launch { AppRepository.enviarComandoAlarma(context, "test") } },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0077C2))
                ) {
                    Text("🔊 Sirena Arduino", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = {
                        if (cfg.soundMode != "SILENCIOSO") {
                            runCatching {
                                val tg = ToneGenerator(AudioManager.STREAM_ALARM, 90)
                                val tono = when (cfg.soundMode) {
                                    "CHIME" -> ToneGenerator.TONE_PROP_BEEP2
                                    else -> ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK
                                }
                                tg.startTone(tono, 460)
                            }
                        }
                        Toast.makeText(
                            context,
                            "🚨 Prueba manual de tono (${cfg.soundMode})",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🔔 Probar Tono App", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun DataRowAlarma(label: String, value: String, valueColor: Color = Color(0xFF0F172A)) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, color = Color(0xFF334155))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}


@Composable
fun VistaInventario() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val items by AppRepository.inventory.collectAsState()
    val user by AppRepository.currentUser.collectAsState()

    var nombre by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }
    var ubicacion by remember { mutableStateOf("Bodega Principal") }
    var descripcion by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Nuevo Ítem (InventoryItem)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            if (!user.autenticado) {
                Text(
                    "Inicia sesión con Google para asociar tu ownerId al crear ítems.",
                    color = Color(0xFFD97706),
                    fontSize = 12.sp
                )
            }
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("itemName *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cantidad,
                    onValueChange = { cantidad = it.filter { c -> c.isDigit() } },
                    label = { Text("quantity *") },
                    modifier = Modifier.width(110.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = ubicacion,
                    onValueChange = { ubicacion = it },
                    label = { Text("location") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("description") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = {
                    if (nombre.isNotBlank()) {
                        scope.launch {
                            AppRepository.agregarInventoryItem(
                                itemName = nombre.trim(),
                                quantity = cantidad.toIntOrNull() ?: 1,
                                description = descripcion.trim(),
                                location = ubicacion.trim()
                            )
                            nombre = ""
                            cantidad = "1"
                            descripcion = ""
                            Toast.makeText(context, "Guardado (Local y/o Nube)", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Registrar en PostgreSQL")
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Inventario en PostgreSQL (${items.size})", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            if (items.isEmpty()) {
                Text("No hay registros en InventoryItem.", color = Color(0xFF64748B), fontSize = 13.sp)
            } else {
                items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.itemName, fontWeight = FontWeight.Bold)
                            Text("Cant: ${item.quantity} • ${item.location}", fontSize = 12.sp, color = Color(0xFF64748B))
                            if (item.description.isNotBlank()) {
                                Text(item.description, fontSize = 12.sp, color = Color(0xFF94A3B8))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                scope.launch { AppRepository.actualizarCantidadItem(item.id, item.quantity - 1) }
                            }) { Text("-1") }
                            TextButton(onClick = {
                                scope.launch { AppRepository.actualizarCantidadItem(item.id, item.quantity + 1) }
                            }) { Text("+1") }
                            IconButton(onClick = {
                                scope.launch { AppRepository.eliminarInventoryItem(item.id) }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFDC2626))
                            }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun VistaSecurityLogs() {
    val logs by AppRepository.logs.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Historial (SecurityLog)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            if (logs.isEmpty()) {
                Text("Sin eventos en SecurityLog.", color = Color(0xFF64748B), fontSize = 13.sp)
            } else {
                logs.forEach { log ->
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(log.eventType, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            "${log.timestamp} • Alarm: ${log.alarmId.toString().take(8)}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun VistaAlarmConfig() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cfg by AppRepository.alarmConfig.collectAsState()

    var sens by remember(cfg) { mutableFloatStateOf(cfg.sensitivityLevel.toFloat()) }
    var soundMode by remember(cfg) { mutableStateOf(cfg.soundMode) }
    val modos = listOf("SIRENA", "CHIME", "SILENCIOSO")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Configuración (AlarmConfig)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)

            Text("sensitivityLevel: ${sens.toInt()}%", fontWeight = FontWeight.SemiBold)
            Slider(value = sens, onValueChange = { sens = it }, valueRange = 10f..100f)

            Text("soundMode:", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                modos.forEach { modo ->
                    val activo = soundMode == modo
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { soundMode = modo },
                        shape = CircleShape,
                        color = if (activo) Color(0xFF0066CC) else Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, if (activo) Color(0xFF0066CC) else Color(0xFFCBD5E1))
                    ) {
                        Text(
                            text = modo,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            color = if (activo) Color.White else Color(0xFF334155),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Button(
                onClick = {
                    scope.launch {
                        AppRepository.guardarAlarmConfig(sens.toInt(), soundMode)
                        Toast.makeText(context, "AlarmConfig guardado en PostgreSQL", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar en PostgreSQL")
            }
        }
    }
}

@Composable
fun VistaPerfil(onIrALogin: () -> Unit) {
    val user by AppRepository.currentUser.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Usuario (Tabla User)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            Text("displayName: ${user.displayName}")
            Text("email: ${user.email}")
            Text("role: ${user.role}")
            Text("authType: ${user.authType}")
            Text("id (UUID): ${user.id ?: "---"}", fontSize = 12.sp, color = Color(0xFF64748B))

            Button(
                onClick = onIrALogin,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
            ) {
                Text(if (user.autenticado) "Cerrar Sesión" else "Iniciar Sesión con Google")
            }
        }
    }
}
