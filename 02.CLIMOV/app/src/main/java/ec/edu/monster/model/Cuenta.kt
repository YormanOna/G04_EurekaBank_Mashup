package ec.edu.monster.model

import com.google.gson.annotations.SerializedName

data class Cuenta(
    @SerializedName("codigo")
    val codigo: String = "",
    
    @SerializedName("nombreCliente")
    val nombreCliente: String = "",
    
    @SerializedName("saldo")
    val saldo: Double = 0.0,
    
    @SerializedName("descripcionMoneda")
    val descripcionMoneda: String = "",
    
    @SerializedName("estado")
    val estado: String = "",
    
    @SerializedName("bloqueada")
    var bloqueada: Boolean = false,
    
    @SerializedName("bloqueadaPor")
    var bloqueadaPor: String? = null
) {
    val isActiva: Boolean
        get() = estado.equals("ACTIVO", ignoreCase = true)
    
    val estadoDisplay: String
        get() = when {
            bloqueada -> "🔒 BLOQUEADA"
            isActiva -> "✓ Disponible"
            else -> "✗ No disponible"
        }
    
    val saldoFormateado: String
        get() = String.format("S/ %.2f", saldo)
}
