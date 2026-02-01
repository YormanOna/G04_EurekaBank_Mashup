package ec.edu.monster.service

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.*
import java.util.concurrent.TimeUnit

/**
 * Servicio WebSocket para notificaciones en tiempo real de EurekaBank
 */
class WebSocketService {
    
    private val TAG = "WebSocketService"
    
    // URL del WebSocket (ajusta la IP según tu servidor)
    private val WS_URL = "ws://192.168.100.27:8085/ws-eureka/websocket"
    
    private var webSocket: WebSocket? = null
    private val client = OkHttpClient.Builder()
        .pingInterval(30, TimeUnit.SECONDS)
        .build()
    
    private val gson = Gson()
    private val scope = CoroutineScope(Dispatchers.IO)
    
    // Estado de conexión
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected
    
    // Callbacks
    var onCuentaBloqueada: ((codigoCuenta: String, bloqueadaPor: String) -> Unit)? = null
    var onCuentaDesbloqueada: ((codigoCuenta: String) -> Unit)? = null
    var onCuentaActualizada: ((codigoCuenta: String) -> Unit)? = null
    var onConnectionChange: ((connected: Boolean) -> Unit)? = null
    
    private val messageQueue = mutableListOf<String>()
    private var isSubscribed = false
    
    fun connect() {
        Log.d(TAG, "=== INTENTANDO CONECTAR WEBSOCKET ===")
        Log.d(TAG, "URL: $WS_URL")
        
        val request = Request.Builder()
            .url(WS_URL)
            .build()
        
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "✅ WebSocket CONECTADO")
                _isConnected.value = true
                onConnectionChange?.invoke(true)
                
                // Enviar mensaje CONNECT de STOMP
                scope.launch {
                    delay(500)
                    val connectFrame = """
                        CONNECT
                        accept-version:1.1,1.0
                        heart-beat:10000,10000
                        
                        
                    """.trimIndent() + "\u0000"
                    
                    Log.d(TAG, "📤 Enviando CONNECT frame")
                    webSocket.send(connectFrame)
                }
            }
            
            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "📩 Mensaje recibido:\n$text")
                
                // Procesar mensaje STOMP
                when {
                    text.startsWith("CONNECTED") -> {
                        Log.d(TAG, "✅ STOMP CONNECTED - Suscribiendo a /topic/cuentas")
                        
                        val subscribeFrame = """
                            SUBSCRIBE
                            id:sub-0
                            destination:/topic/cuentas
                            
                            
                        """.trimIndent() + "\u0000"
                        
                        Log.d(TAG, "📤 Enviando SUBSCRIBE frame")
                        webSocket.send(subscribeFrame)
                        isSubscribed = true
                        
                        // Procesar mensajes en cola
                        messageQueue.forEach { msg ->
                            processNotification(msg)
                        }
                        messageQueue.clear()
                    }
                    
                    text.startsWith("MESSAGE") -> {
                        // Extraer el cuerpo del mensaje
                        val lines = text.split("\n")
                        val bodyIndex = lines.indexOfFirst { it.isEmpty() }
                        if (bodyIndex != -1 && bodyIndex + 1 < lines.size) {
                            val body = lines.subList(bodyIndex + 1, lines.size)
                                .joinToString("\n")
                                .replace("\u0000", "")
                                .trim()
                            
                            Log.d(TAG, "📦 Cuerpo del mensaje: $body")
                            
                            if (isSubscribed) {
                                processNotification(body)
                            } else {
                                messageQueue.add(body)
                            }
                        }
                    }
                }
            }
            
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "❌ Error WebSocket: ${t.message}")
                t.printStackTrace()
                _isConnected.value = false
                onConnectionChange?.invoke(false)
                
                // Reintentar conexión después de 5 segundos
                scope.launch {
                    delay(5000)
                    Log.d(TAG, "🔄 Reintentando conexión...")
                    connect()
                }
            }
            
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "🔌 WebSocket cerrado: $reason")
                _isConnected.value = false
                onConnectionChange?.invoke(false)
            }
        })
    }
    
    private fun processNotification(body: String) {
        try {
            Log.d(TAG, "=== PROCESANDO NOTIFICACION ===")
            Log.d(TAG, "Body: $body")
            
            val json = JsonParser.parseString(body).asJsonObject
            val tipo = json.get("tipo")?.asString ?: ""
            
            Log.d(TAG, "Tipo: $tipo")
            
            when (tipo) {
                "BLOQUEO" -> {
                    val codigoCuenta = json.get("codigoCuenta")?.asString ?: ""
                    val bloqueadaPor = json.get("bloqueadaPor")?.asString ?: ""
                    Log.d(TAG, ">>> BLOQUEO: Cuenta $codigoCuenta bloqueada por $bloqueadaPor")
                    onCuentaBloqueada?.invoke(codigoCuenta, bloqueadaPor)
                }
                
                "DESBLOQUEO" -> {
                    val codigoCuenta = json.get("codigoCuenta")?.asString ?: ""
                    Log.d(TAG, ">>> DESBLOQUEO: Cuenta $codigoCuenta desbloqueada")
                    onCuentaDesbloqueada?.invoke(codigoCuenta)
                }
                
                "ACTUALIZACION", "TRANSACCION" -> {
                    val codigoCuenta = json.get("codigoCuenta")?.asString ?: ""
                    Log.d(TAG, ">>> ACTUALIZACION: Cuenta $codigoCuenta actualizada")
                    onCuentaActualizada?.invoke(codigoCuenta)
                }
                
                else -> {
                    Log.d(TAG, "Tipo desconocido: $tipo")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error procesando notificación: ${e.message}")
            e.printStackTrace()
        }
    }
    
    fun disconnect() {
        Log.d(TAG, "🔌 Desconectando WebSocket")
        webSocket?.close(1000, "Cliente desconectado")
        webSocket = null
        _isConnected.value = false
        onConnectionChange?.invoke(false)
    }
    
    fun isConnected(): Boolean = _isConnected.value
}
