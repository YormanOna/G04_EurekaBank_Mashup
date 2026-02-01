package ec.edu.monster.service

import android.util.Log
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import ec.edu.monster.model.Cuenta
import ec.edu.monster.model.Movimiento
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Servicio REST actualizado para la nueva API (puerto 8085)
 */
class ModernRestApiService {
    
    private val TAG = "ModernRestApiService"
    
    // URL del servidor moderno (ajusta la IP según tu servidor)
    private val baseUrl = "http://192.168.100.27:8085/api"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val gson: Gson = GsonBuilder()
        .setLenient()
        .create()
    
    private val JSON = "application/json; charset=utf-8".toMediaType()
    
    /**
     * Validar login (mantener compatibilidad con pantalla de login actual)
     */
    suspend fun validarIngreso(usuario: String, password: String): Boolean = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🔐 Intentando login: Usuario=$usuario")
            
            // Por ahora, validación simple para mantener compatibilidad
            // El nuevo servidor no tiene endpoint de login, así que hacemos validación básica
            val isValid = usuario == "MONSTER" && password == "MONSTER9"
            
            Log.d(TAG, if (isValid) "✅ Login exitoso" else "❌ Login fallido")
            isValid
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error en login: ${e.message}")
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Obtener todas las cuentas activas
     */
    /**
     * Obtener todas las cuentas
     */
    suspend fun obtenerCuentas(): TransactionResult = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "📋 Obteniendo cuentas de $baseUrl/accounts")
            
            val request = Request.Builder()
                .url("$baseUrl/accounts")
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: "[]"
            
            Log.d(TAG, "Response: $body")
            
            if (response.isSuccessful) {
                val cuentas = gson.fromJson(body, Array<Cuenta>::class.java).toList()
                Log.d(TAG, "✅ Total cuentas: ${cuentas.size}")
                TransactionResult.Success("Cuentas cargadas", cuentas)
            } else {
                Log.e(TAG, "❌ Error HTTP: ${response.code}")
                TransactionResult.Error("Error al cargar cuentas: ${response.code}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo cuentas: ${e.message}")
            e.printStackTrace()
            TransactionResult.Error("Error de conexión: ${e.message}")
        }
    }
    
    /**
     * Obtener movimientos de una cuenta
     */
    suspend fun obtenerMovimientos(codigoCuenta: String): TransactionResult = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "📊 Obteniendo movimientos de cuenta: $codigoCuenta")
            
            val request = Request.Builder()
                .url("$baseUrl/accounts/$codigoCuenta/transactions")
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: "[]"
            
            if (response.isSuccessful) {
                val movimientos = gson.fromJson(body, Array<Movimiento>::class.java).toList()
                Log.d(TAG, "✅ Total movimientos: ${movimientos.size}")
                TransactionResult.Success("Movimientos cargados", movimientos)
            } else {
                Log.e(TAG, "❌ Error HTTP: ${response.code}")
                TransactionResult.Error("Error al cargar movimientos: ${response.code}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo movimientos: ${e.message}")
            e.printStackTrace()
            TransactionResult.Error("Error de conexión: ${e.message}")
        }
    }
    
    /**
     * Realizar depósito
     */
    suspend fun realizarDeposito(
        codigoCuenta: String,
        monto: Double,
        codigoEmpleado: String
    ): TransactionResult = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "💰 Realizando depósito: Cuenta=$codigoCuenta, Monto=$monto, Empleado=$codigoEmpleado")
            
            val jsonBody = JSONObject().apply {
                put("codigoCuenta", codigoCuenta)
                put("monto", monto)
                put("codigoEmpleado", codigoEmpleado)
            }.toString()
            
            val request = Request.Builder()
                .url("$baseUrl/transactions/deposit")
                .post(jsonBody.toRequestBody(JSON))
                .build()
            
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: "{}"
            
            Log.d(TAG, "Response: $body")
            
            if (response.isSuccessful) {
                val json = JSONObject(body)
                val exito = json.optBoolean("exito", false)
                val mensaje = json.optString("mensaje", "Operación completada")
                
                if (exito) {
                    Log.d(TAG, "✅ Depósito exitoso")
                    TransactionResult.Success(mensaje)
                } else {
                    Log.e(TAG, "❌ Depósito fallido: $mensaje")
                    TransactionResult.Error(mensaje)
                }
            } else {
                TransactionResult.Error("Error HTTP: ${response.code}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error en depósito: ${e.message}")
            e.printStackTrace()
            TransactionResult.Error(e.message ?: "Error desconocido")
        }
    }
    
    /**
     * Realizar retiro
     */
    suspend fun realizarRetiro(
        codigoCuenta: String,
        monto: Double,
        codigoEmpleado: String
    ): TransactionResult = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "💸 Realizando retiro: Cuenta=$codigoCuenta, Monto=$monto, Empleado=$codigoEmpleado")
            
            val jsonBody = JSONObject().apply {
                put("codigoCuenta", codigoCuenta)
                put("monto", monto)
                put("codigoEmpleado", codigoEmpleado)
            }.toString()
            
            val request = Request.Builder()
                .url("$baseUrl/transactions/withdraw")
                .post(jsonBody.toRequestBody(JSON))
                .build()
            
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: "{}"
            
            Log.d(TAG, "Response: $body")
            
            if (response.isSuccessful) {
                val json = JSONObject(body)
                val exito = json.optBoolean("exito", false)
                val mensaje = json.optString("mensaje", "Operación completada")
                
                if (exito) {
                    Log.d(TAG, "✅ Retiro exitoso")
                    TransactionResult.Success(mensaje)
                } else {
                    Log.e(TAG, "❌ Retiro fallido: $mensaje")
                    TransactionResult.Error(mensaje)
                }
            } else {
                TransactionResult.Error("Error HTTP: ${response.code}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error en retiro: ${e.message}")
            e.printStackTrace()
            TransactionResult.Error(e.message ?: "Error desconocido")
        }
    }
    
    /**
     * Realizar transferencia
     */
    suspend fun realizarTransferencia(
        codigoCuentaOrigen: String,
        codigoCuentaDestino: String,
        monto: Double,
        codigoEmpleado: String
    ): TransactionResult = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "💱 Realizando transferencia: Origen=$codigoCuentaOrigen, Destino=$codigoCuentaDestino, Monto=$monto")
            
            val jsonBody = JSONObject().apply {
                put("codigoCuentaOrigen", codigoCuentaOrigen)
                put("codigoCuentaDestino", codigoCuentaDestino)
                put("monto", monto)
                put("codigoEmpleado", codigoEmpleado)
            }.toString()
            
            val request = Request.Builder()
                .url("$baseUrl/transactions/transfer")
                .post(jsonBody.toRequestBody(JSON))
                .build()
            
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: "{}"
            
            Log.d(TAG, "Response: $body")
            
            if (response.isSuccessful) {
                val json = JSONObject(body)
                val exito = json.optBoolean("exito", false)
                val mensaje = json.optString("mensaje", "Operación completada")
                
                if (exito) {
                    Log.d(TAG, "✅ Transferencia exitosa")
                    TransactionResult.Success(mensaje)
                } else {
                    Log.e(TAG, "❌ Transferencia fallida: $mensaje")
                    TransactionResult.Error(mensaje)
                }
            } else {
                TransactionResult.Error("Error HTTP: ${response.code}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error en transferencia: ${e.message}")
            e.printStackTrace()
            TransactionResult.Error(e.message ?: "Error desconocido")
        }
    }
}

sealed class TransactionResult {
    data class Success(val message: String, val data: Any? = null) : TransactionResult()
    data class Error(val message: String) : TransactionResult()
}
