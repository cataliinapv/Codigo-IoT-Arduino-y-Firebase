package com.example.codigoiot

import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.firebase.Timestamp
import com.google.firebase.dataconnect.generated.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

// ==========================================================
// MODELOS DE DOMINIO MAPEADOS A TUS TABLAS POSTGRESQL
// ==========================================================
data class UserModel(
    val id: UUID? = null,
    val role: String = "INVITADO",
    val authType: String = "GUEST",
    val email: String = "Sin sesión",
    val displayName: String = "Invitado",
    val autenticado: Boolean = false
)

data class PirSensorData(
    val high: Boolean = false,
    val seg: Int = 0,
    val cnt: Int = 0,
    val diag: String = "Estable",
    val ok: Boolean = true
)

data class SonidoSensorData(
    val high: Boolean = false,
    val a0: Int = 0,
    val base: Int = 0,
    val delta: Int = 0,
    val cnt: Int = 0,
    val diag: String = "Normal",
    val ok: Boolean = true
)

data class AlarmModel(
    val id: UUID? = null,
    val status: String = "ARMADO", // ARMADO, DESARMADO, CALIBRANDO, ALARMA
    val causa: String = "",
    val calRestante: Int = 0,
    val uptime: String = "00:00:00",
    val macAddress: String = "02:00:00:00:00:01",
    val name: String = "Alarma Bodega Principal",
    val lastSync: String = "---",
    val pir: PirSensorData = PirSensorData(),
    val son: SonidoSensorData = SonidoSensorData()
)

data class AlarmConfigModel(
    val id: UUID? = null,
    val alarmId: UUID? = null,
    val sensitivityLevel: Int = 80,
    val soundMode: String = "SIRENA"
)

data class InventoryItemModel(
    val id: UUID,
    val itemName: String,
    val ownerId: UUID,
    val quantity: Int,
    val description: String,
    val location: String
)

data class SecurityLogModel(
    val id: UUID,
    val eventType: String,
    val alarmId: UUID,
    val userId: UUID?,
    val timestamp: String
)

// ==========================================================
// REPOSITORIO OFFLINE-FIRST CON COLA DE PERSISTENCIA PENDIENTE
// ==========================================================
object AppRepository {
    private const val PREFS_NAME = "app_seguridad_sql_prefs"
    private const val PREFS_QUEUE_KEY = "offline_actions_queue"
    private val connector by lazy { ExampleConnector.instance }
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    private var appContext: Context? = null

    private val _currentUser = MutableStateFlow(UserModel())
    val currentUser = _currentUser.asStateFlow()

    private val _alarm = MutableStateFlow(AlarmModel())
    val alarm = _alarm.asStateFlow()

    private val _alarmConfig = MutableStateFlow(AlarmConfigModel())
    val alarmConfig = _alarmConfig.asStateFlow()

    private val _inventory = MutableStateFlow<List<InventoryItemModel>>(emptyList())
    val inventory = _inventory.asStateFlow()

    private val _logs = MutableStateFlow<List<SecurityLogModel>>(emptyList())
    val logs = _logs.asStateFlow()

    private val _syncError = MutableStateFlow("")
    val syncError = _syncError.asStateFlow()

    // Plan de contingencia: Estado de conexión con sensores IoT (Arduino)
    private val _sensorConectado = MutableStateFlow(true)
    val sensorConectado = _sensorConectado.asStateFlow()
    private var ultimaVezTelemetria = System.currentTimeMillis()

    private fun prefs(context: Context?): SharedPreferences {
        val ctx = context?.applicationContext ?: appContext ?: throw IllegalStateException("Context no inicializado")
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun formatearTimestamp(ts: Timestamp?): String {
        if (ts == null) return "---"
        return dateFmt.format(ts.toDate())
    }

    fun hayConexionInternet(context: Context?): Boolean {
        val ctx = context ?: appContext ?: return true
        return try {
            val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            true
        }
    }

    fun porcentajeAUmbralArduino(pct: Int): Int {
        val clamped = pct.coerceIn(10, 100)
        return Math.round(250 - (clamped / 100.0) * 235).toInt()
    }

    // Cola de mutaciones offline guardadas en SharedPreferences
    private fun encolarAccionOffline(context: Context?, accionJson: String) {
        val p = prefs(context)
        val queue = p.getStringSet(PREFS_QUEUE_KEY, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        queue.add(accionJson)
        p.edit().putStringSet(PREFS_QUEUE_KEY, queue).apply()
    }

    private suspend fun procesarColaOffline(context: Context?) {
        if (!hayConexionInternet(context)) return
        val p = prefs(context)
        val rawQueue = p.getStringSet(PREFS_QUEUE_KEY, mutableSetOf()) ?: return
        if (rawQueue.isEmpty()) return
        val queue = rawQueue.toMutableSet()

        val processed = mutableSetOf<String>()
        for (item in queue) {
            try {
                val obj = JSONObject(item)
                val tipo = obj.getString("type")
                when (tipo) {
                    "CREATE_INVENTORY" -> {
                        val ownerIdStr = obj.getString("ownerId")
                        val ownerId = UUID.fromString(ownerIdStr)
                        connector.createInventoryItem.execute(
                            itemName = obj.getString("itemName"),
                            ownerId = ownerId,
                            quantity = obj.getInt("quantity"),
                            description = obj.getString("description"),
                            location = obj.getString("location")
                        )
                    }
                    "UPDATE_ALARM" -> {
                        val status = obj.getString("status")
                        val alarmsRes = connector.listAlarms.execute()
                        val alarmId = alarmsRes.data.alarms.firstOrNull()?.id
                        if (alarmId != null) {
                            connector.updateAlarmStatus.execute(
                                id = alarmId,
                                status = status,
                                lastSync = Timestamp.now()
                            )
                        }
                    }
                }
                processed.add(item)
            } catch (_: Exception) {
                // Se mantiene en cola para reintentar posteriormente
            }
        }

        if (processed.isNotEmpty()) {
            queue.removeAll(processed)
            p.edit().putStringSet(PREFS_QUEUE_KEY, queue).apply()
        }
    }

    private fun enviarComandoRtdb(context: Context, accion: String, valor: Int = 0) {
        if (!hayConexionInternet(context)) return

        val resId = context.resources.getIdentifier("firebase_database_url", "string", context.packageName)
        if (resId == 0) return
        val dbUrl = context.getString(resId).trimEnd('/')
        if (dbUrl.isBlank()) return

        Thread {
            runCatching {
                val url = java.net.URL("$dbUrl/alarma/cmd.json")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 3000
                conn.readTimeout = 3000
                conn.requestMethod = "PUT"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                val json = """{"a":"$accion","v":$valor,"ts":${System.currentTimeMillis()}}"""
                conn.outputStream.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                conn.responseCode
                conn.disconnect()
            }
        }.start()
    }

    fun leerTelemetriaRtdb(context: Context) {
        if (!hayConexionInternet(context)) {
            if (System.currentTimeMillis() - ultimaVezTelemetria > 12000) {
                _sensorConectado.value = false
            }
            return
        }

        val resId = context.resources.getIdentifier("firebase_database_url", "string", context.packageName)
        if (resId == 0) return
        val dbUrl = context.getString(resId).trimEnd('/')
        if (dbUrl.isBlank()) return

        Thread {
            runCatching {
                val url = java.net.URL("$dbUrl/alarma/status.json?_=${System.currentTimeMillis()}")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 3000
                conn.readTimeout = 3000
                conn.requestMethod = "GET"
                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    if (body.isNotBlank() && body != "null") {
                        ultimaVezTelemetria = System.currentTimeMillis()
                        _sensorConectado.value = true
                        val root = JSONObject(body)
                        val pirObj = root.optJSONObject("pir")
                        val sonObj = root.optJSONObject("son")

                        _alarm.value = _alarm.value.copy(
                            status = root.optString("estado", _alarm.value.status),
                            causa = root.optString("causa", ""),
                            calRestante = root.optInt("calRestante", 0),
                            uptime = root.optString("uptime", _alarm.value.uptime),
                            pir = if (pirObj != null) PirSensorData(
                                high = pirObj.optBoolean("high", false),
                                seg = pirObj.optInt("seg", 0),
                                cnt = pirObj.optInt("cnt", 0),
                                diag = pirObj.optString("diag", "Estable"),
                                ok = pirObj.optBoolean("ok", true)
                            ) else _alarm.value.pir,
                            son = if (sonObj != null) SonidoSensorData(
                                high = sonObj.optBoolean("high", false),
                                a0 = sonObj.optInt("a0", 0),
                                base = sonObj.optInt("base", 0),
                                delta = sonObj.optInt("delta", 0),
                                cnt = sonObj.optInt("cnt", 0),
                                diag = sonObj.optString("diag", "Normal"),
                                ok = sonObj.optBoolean("ok", true)
                            ) else _alarm.value.son
                        )
                    }
                } else {
                    if (System.currentTimeMillis() - ultimaVezTelemetria > 12000) {
                        _sensorConectado.value = false
                    }
                }
                conn.disconnect()
            }.onFailure {
                if (System.currentTimeMillis() - ultimaVezTelemetria > 12000) {
                    _sensorConectado.value = false
                }
            }
        }.start()
    }

    suspend fun enviarComandoAlarma(context: Context, accion: String, valor: Int = 0) {
        appContext = context.applicationContext
        enviarComandoRtdb(context, accion, valor)

        val nuevoEstado = when (accion) {
            "armar" -> "ARMADO"
            "desarmar" -> "DESARMADO"
            "silenciar" -> if (_alarm.value.status == "ALARMA") "ARMADO" else _alarm.value.status
            "test" -> "ALARMA"
            else -> _alarm.value.status
        }

        val ahora = Timestamp.now()
        _alarm.value = _alarm.value.copy(
            status = nuevoEstado,
            causa = if (accion == "test") "Prueba manual desde App" else "",
            lastSync = formatearTimestamp(ahora)
        )

        val idAlarma = _alarm.value.id
        if (idAlarma == null || !hayConexionInternet(context)) {
            val json = JSONObject().apply {
                put("type", "UPDATE_ALARM")
                put("status", nuevoEstado)
            }.toString()
            encolarAccionOffline(context, json)
            _syncError.value = "📱 Sin conexión: Estado guardado en cola local (se enviará al reconectar)."
            return
        }

        try {
            connector.updateAlarmStatus.execute(
                id = idAlarma,
                status = nuevoEstado,
                lastSync = ahora
            )
            registrarSecurityLog("CMD_${accion.uppercase()}")
            _syncError.value = ""
        } catch (_: Exception) {
            val json = JSONObject().apply {
                put("type", "UPDATE_ALARM")
                put("status", nuevoEstado)
            }.toString()
            encolarAccionOffline(context, json)
            _syncError.value = "⚠️ Error red: Estado guardado en cola offline."
        }
    }

    suspend fun aplicarSensibilidadArduino(context: Context, pctVal: Int) {
        appContext = context.applicationContext
        val pct = pctVal.coerceIn(10, 100)
        val umbral = porcentajeAUmbralArduino(pct)

        enviarComandoRtdb(context, "umbral", umbral)
        guardarAlarmConfig(context, sensitivityLevel = pct, soundMode = _alarmConfig.value.soundMode)
    }

    suspend fun inicializarYSincronizar(context: Context) {
        appContext = context.applicationContext
        val p = prefs(context)
        val savedEmail = p.getString("user_email", null)
        if (!savedEmail.isNullOrBlank()) {
            sincronizarUsuarioPorEmail(
                context = context,
                email = savedEmail,
                displayName = p.getString("user_name", "Usuario") ?: "Usuario",
                registrarLogLogin = false
            )
        }
        
        cargarCacheLocal(context)

        if (hayConexionInternet(context)) {
            procesarColaOffline(context)
            sincronizarTodoDesdePostgres()
        } else {
            _syncError.value = "📴 Sin conexión. Operando con caché local."
        }
    }

    private fun cargarCacheLocal(context: Context) {
        val p = prefs(context)
        val cachedAlarmStatus = p.getString("cache_alarm_status", "ARMADO") ?: "ARMADO"
        val cachedSens = p.getInt("cache_sens", 80)
        val cachedSound = p.getString("cache_sound", "SIRENA") ?: "SIRENA"

        _alarm.value = _alarm.value.copy(status = cachedAlarmStatus)
        _alarmConfig.value = _alarmConfig.value.copy(sensitivityLevel = cachedSens, soundMode = cachedSound)
    }

    private fun guardarCacheLocal(context: Context) {
        prefs(context).edit()
            .putString("cache_alarm_status", _alarm.value.status)
            .putInt("cache_sens", _alarmConfig.value.sensitivityLevel)
            .putString("cache_sound", _alarmConfig.value.soundMode)
            .apply()
    }

    suspend fun sincronizarTodoDesdePostgres() {
        try {
            procesarColaOffline(appContext)
            _syncError.value = ""

            val alarmsRes = connector.listAlarms.execute()
            val primeraAlarma = alarmsRes.data.alarms.firstOrNull()
            val alarmIdActual: UUID = if (primeraAlarma != null) {
                _alarm.value = _alarm.value.copy(
                    id = primeraAlarma.id,
                    status = primeraAlarma.status,
                    macAddress = primeraAlarma.macAddress,
                    name = primeraAlarma.name ?: "Alarma Bodega Principal",
                    lastSync = formatearTimestamp(primeraAlarma.lastSync)
                )
                primeraAlarma.id
            } else {
                val creada = connector.createAlarm.execute(
                    status = "ARMADO",
                    macAddress = "02:00:00:00:00:01",
                    name = "Alarma Bodega Principal",
                    lastSync = Timestamp.now()
                )
                val nuevoId = creada.data.alarm_insert.id
                _alarm.value = _alarm.value.copy(
                    id = nuevoId,
                    status = "ARMADO",
                    macAddress = "02:00:00:00:00:01",
                    name = "Alarma Bodega Principal",
                    lastSync = formatearTimestamp(Timestamp.now())
                )
                nuevoId
            }

            val cfgRes = connector.getAlarmConfigs.execute(alarmId = alarmIdActual)
            val cfg = cfgRes.data.alarmConfigs.firstOrNull()
            if (cfg != null) {
                _alarmConfig.value = AlarmConfigModel(
                    id = cfg.id,
                    alarmId = cfg.alarmId,
                    sensitivityLevel = cfg.sensitivityLevel,
                    soundMode = cfg.soundMode
                )
            } else {
                val cfgCreada = connector.createAlarmConfig.execute(
                    alarmId = alarmIdActual,
                    sensitivityLevel = 80,
                    soundMode = "SIRENA"
                )
                _alarmConfig.value = AlarmConfigModel(
                    id = cfgCreada.data.alarmConfig_insert.id,
                    alarmId = alarmIdActual,
                    sensitivityLevel = 80,
                    soundMode = "SIRENA"
                )
            }

            val invRes = connector.listInventoryItems.execute()
            _inventory.value = invRes.data.inventoryItems.map {
                InventoryItemModel(
                    id = it.id,
                    itemName = it.itemName,
                    ownerId = it.owner.id,
                    quantity = it.quantity,
                    description = it.description ?: "",
                    location = it.location ?: "Bodega Principal"
                )
            }

            val logsRes = connector.listSecurityLogs.execute()
            _logs.value = logsRes.data.securityLogs.map {
                SecurityLogModel(
                    id = it.id,
                    eventType = it.eventType,
                    alarmId = it.alarm.id,
                    userId = it.user?.id,
                    timestamp = formatearTimestamp(it.timestamp)
                )
            }
        } catch (_: Exception) {
            _syncError.value = "⚠️ Error de red (Manteniendo datos locales)"
        }
    }

    suspend fun sincronizarUsuarioPorEmail(
        context: Context,
        email: String,
        displayName: String,
        registrarLogLogin: Boolean = true
    ) {
        appContext = context.applicationContext
        val userModel = UserModel(
            role = "ADMIN",
            authType = "GOOGLE",
            email = email,
            displayName = displayName,
            autenticado = true
        )
        _currentUser.value = userModel
        prefs(context).edit()
            .putString("user_email", userModel.email)
            .putString("user_name", userModel.displayName)
            .apply()

        if (!hayConexionInternet(context)) {
            _syncError.value = "📱 Sesión restaurada offline."
            return
        }

        try {
            val res = connector.getUserByEmail.execute(email = email)
            val existente = res.data.users.firstOrNull()

            if (existente != null) {
                _currentUser.value = UserModel(
                    id = existente.id,
                    role = existente.role,
                    authType = existente.authType,
                    email = existente.email ?: email,
                    displayName = existente.displayName ?: displayName,
                    autenticado = true
                )
            } else {
                val insertRes = connector.createUser.execute(
                    role = "ADMIN",
                    authType = "GOOGLE",
                    email = email,
                    displayName = displayName
                )
                _currentUser.value = UserModel(
                    id = insertRes.data.user_insert.id,
                    role = "ADMIN",
                    authType = "GOOGLE",
                    email = email,
                    displayName = displayName,
                    autenticado = true
                )
            }

            if (registrarLogLogin) {
                registrarSecurityLog("LOGIN_GOOGLE")
            }
            sincronizarTodoDesdePostgres()
        } catch (_: Exception) {
            _syncError.value = "⚠️ Error sincronizando usuario (Modo offline)"
        }
    }

    fun cerrarSesion(context: Context) {
        appContext = context.applicationContext
        _currentUser.value = UserModel()
        prefs(context).edit().clear().apply()
    }

    suspend fun cambiarEstadoAlarma(context: Context, nuevoEstado: String) {
        enviarComandoAlarma(context, when(nuevoEstado) {
            "ARMADO" -> "armar"
            "DESARMADO" -> "desarmar"
            else -> "test"
        })
    }

    suspend fun guardarAlarmConfig(context: Context, sensitivityLevel: Int, soundMode: String) {
        appContext = context.applicationContext
        _alarmConfig.value = _alarmConfig.value.copy(
            sensitivityLevel = sensitivityLevel,
            soundMode = soundMode
        )
        guardarCacheLocal(context)

        val idAlarma = _alarm.value.id
        val idConfig = _alarmConfig.value.id
        if (idAlarma == null || !hayConexionInternet(context)) {
            _syncError.value = "📱 Configuración guardada localmente (Contingencia)"
            return
        }

        try {
            if (idConfig != null) {
                connector.updateAlarmConfig.execute(
                    id = idConfig,
                    sensitivityLevel = sensitivityLevel,
                    soundMode = soundMode
                )
            } else {
                val nueva = connector.createAlarmConfig.execute(
                    alarmId = idAlarma,
                    sensitivityLevel = sensitivityLevel,
                    soundMode = soundMode
                )
                _alarmConfig.value = _alarmConfig.value.copy(id = nueva.data.alarmConfig_insert.id)
            }
            registrarSecurityLog("CONFIG_ACTUALIZADA ($sensitivityLevel% / $soundMode)")
            sincronizarTodoDesdePostgres()
        } catch (_: Exception) {
            _syncError.value = "⚠️ Error red (Guardado local de contingencia)"
        }
    }

    suspend fun guardarAlarmConfig(sensitivityLevel: Int, soundMode: String) {
        val ctx = appContext ?: return
        guardarAlarmConfig(ctx, sensitivityLevel, soundMode)
    }

    suspend fun agregarInventoryItem(
        context: Context,
        itemName: String,
        quantity: Int,
        description: String,
        location: String
    ) {
        appContext = context.applicationContext
        val ownerId = _currentUser.value.id
        
        val nuevoItem = InventoryItemModel(
            id = UUID.randomUUID(),
            itemName = itemName,
            ownerId = ownerId ?: UUID.randomUUID(),
            quantity = quantity,
            description = description.ifBlank { "Sin descripción" },
            location = location.ifBlank { "Bodega Principal" }
        )
        _inventory.value = _inventory.value + nuevoItem

        val actualOwnerId = ownerId
        if (actualOwnerId == null || !hayConexionInternet(context)) {
            val json = JSONObject().apply {
                put("type", "CREATE_INVENTORY")
                put("itemName", itemName)
                put("quantity", quantity)
                put("description", description)
                put("location", location)
                put("ownerId", actualOwnerId?.toString() ?: UUID.randomUUID().toString())
            }.toString()
            encolarAccionOffline(context, json)
            _syncError.value = "📱 Sin conexión: Ítem guardado en cola local (se enviará al reconectar)."
            return
        }

        try {
            connector.createInventoryItem.execute(
                itemName = itemName,
                ownerId = actualOwnerId,
                quantity = quantity,
                description = description.ifBlank { "Sin descripción" },
                location = location.ifBlank { "Bodega Principal" }
            )
            registrarSecurityLog("INVENTARIO_ALTA: $itemName ($quantity)")
            sincronizarTodoDesdePostgres()
        } catch (_: Exception) {
            val json = JSONObject().apply {
                put("type", "CREATE_INVENTORY")
                put("itemName", itemName)
                put("quantity", quantity)
                put("description", description)
                put("location", location)
                put("ownerId", actualOwnerId.toString())
            }.toString()
            encolarAccionOffline(context, json)
            _syncError.value = "⚠️ Error red: Ítem guardado en cola offline."
        }
    }

    suspend fun agregarInventoryItem(
        itemName: String,
        quantity: Int,
        description: String,
        location: String
    ) {
        agregarInventoryItem(appContext ?: return, itemName, quantity, description, location)
    }

    suspend fun actualizarCantidadItem(id: UUID, nuevaCantidad: Int) {
        if (nuevaCantidad <= 0) {
            eliminarInventoryItem(id)
            return
        }
        _inventory.value = _inventory.value.map {
            if (it.id == id) it.copy(quantity = nuevaCantidad) else it
        }

        try {
            connector.updateInventoryQuantity.execute(id = id, quantity = nuevaCantidad)
            sincronizarTodoDesdePostgres()
        } catch (_: Exception) {
            _syncError.value = "⚠️ Cantidad actualizada localmente."
        }
    }

    suspend fun eliminarInventoryItem(id: UUID) {
        _inventory.value = _inventory.value.filter { it.id != id }

        try {
            connector.deleteInventoryItem.execute(id = id)
            registrarSecurityLog("INVENTARIO_ELIMINADO")
            sincronizarTodoDesdePostgres()
        } catch (_: Exception) {
            _syncError.value = "⚠️ Eliminado localmente."
        }
    }

    private suspend fun registrarSecurityLog(eventType: String) {
        val alarmId = _alarm.value.id ?: return
        val userId = _currentUser.value.id
        try {
            if (userId != null) {
                connector.createSecurityLogUser.execute(
                    eventType = eventType,
                    alarmId = alarmId,
                    userId = userId,
                    timestamp = Timestamp.now()
                )
            } else {
                connector.createSecurityLogSystem.execute(
                    eventType = eventType,
                    alarmId = alarmId,
                    timestamp = Timestamp.now()
                )
            }
        } catch (_: Exception) { }
    }
}
