package ec.edu.monster.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import ec.edu.monster.model.Cuenta
import ec.edu.monster.model.Movimiento
import ec.edu.monster.service.ModernRestApiService
import ec.edu.monster.service.TransactionResult
import ec.edu.monster.service.WebSocketService
import ec.edu.monster.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuentasScreen(navController: NavController, usuario: String) {
    val scope = rememberCoroutineScope()
    val apiService = remember { ModernRestApiService() }
    val webSocketService = remember { WebSocketService() }
    
    var cuentas by remember { mutableStateOf<List<Cuenta>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isConnected by remember { mutableStateOf(false) }
    var selectedCuenta by remember { mutableStateOf<Cuenta?>(null) }
    var showMovimientos by remember { mutableStateOf(false) }
    var movimientos by remember { mutableStateOf<List<Movimiento>>(emptyList()) }
    var selectedEmpleado by remember { mutableStateOf("0001") }
    var mensajeError by remember { mutableStateOf("") }
    var mostrarDialogoError by remember { mutableStateOf(false) }
    
    // Configurar WebSocket
    LaunchedEffect(Unit) {
        // Callbacks WebSocket
        webSocketService.onConnectionChange = { connected ->
            isConnected = connected
        }
        
        webSocketService.onCuentaBloqueada = { codigoCuenta, bloqueadaPor ->
            cuentas = cuentas.map { cuenta ->
                if (cuenta.codigo == codigoCuenta) {
                    cuenta.copy(bloqueada = true, bloqueadaPor = bloqueadaPor)
                } else {
                    cuenta
                }
            }
        }
        
        webSocketService.onCuentaDesbloqueada = { codigoCuenta ->
            cuentas = cuentas.map { cuenta ->
                if (cuenta.codigo == codigoCuenta) {
                    cuenta.copy(bloqueada = false, bloqueadaPor = null)
                } else {
                    cuenta
                }
            }
        }
        
        webSocketService.onCuentaActualizada = { codigoCuenta ->
            // Recargar todas las cuentas para obtener saldos actualizados
            scope.launch {
                when (val resultado = apiService.obtenerCuentas()) {
                    is TransactionResult.Success -> {
                        @Suppress("UNCHECKED_CAST")
                        cuentas = resultado.data as? List<Cuenta> ?: emptyList()
                    }
                    is TransactionResult.Error -> {}
                }
            }
        }
        
        // Conectar WebSocket
        webSocketService.connect()
        
        // Cargar cuentas iniciales
        when (val resultado = apiService.obtenerCuentas()) {
            is TransactionResult.Success -> {
                @Suppress("UNCHECKED_CAST")
                cuentas = resultado.data as? List<Cuenta> ?: emptyList()
            }
            is TransactionResult.Error -> {
                mensajeError = resultado.message
                mostrarDialogoError = true
            }
        }
        isLoading = false
    }
    
    DisposableEffect(Unit) {
        onDispose {
            webSocketService.disconnect()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EurekaBank - Cuentas", color = Blanco) },
                actions = {
                    // Indicador de conexión
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) Color(0xFF10B981) else Color(0xFFEF4444))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isConnected) "Conectado" else "Desconectado",
                            color = Blanco,
                            fontSize = 12.sp
                        )
                    }
                    
                    // Selector de cajero
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        var expanded by remember { mutableStateOf(false) }
                        
                        TextButton(onClick = { expanded = true }) {
                            Text("Cajero ${selectedEmpleado.takeLast(1)}", color = Blanco)
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = Blanco
                            )
                        }
                        
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            listOf("0001", "0002", "0003", "0004").forEach { empleado ->
                                DropdownMenuItem(
                                    text = { Text("Cajero ${empleado.takeLast(1)}") },
                                    onClick = {
                                        selectedEmpleado = empleado
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    
                    IconButton(onClick = {
                        navController.navigate("menu/$usuario") {
                            popUpTo("menu/$usuario") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú", tint = Blanco)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RojoPrimario
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F1729),
                            Color(0xFF1A237E),
                            Color(0xFF0D47A1)
                        )
                    )
                )
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Banner de cuenta seleccionada
                    selectedCuenta?.let { cuenta ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF667EEA)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    "Cuenta Seleccionada",
                                    color = Blanco,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    cuenta.codigo,
                                    color = Blanco,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                                Text(
                                    cuenta.nombreCliente,
                                    color = Blanco,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text("Saldo Disponible", color = Blanco, fontSize = 13.sp)
                                        Text(
                                            cuenta.saldoFormateado,
                                            color = Blanco,
                                            fontSize = 40.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                when (val resultado = apiService.obtenerMovimientos(cuenta.codigo)) {
                                                    is TransactionResult.Success -> {
                                                        @Suppress("UNCHECKED_CAST")
                                                        movimientos = resultado.data as? List<Movimiento> ?: emptyList()
                                                        showMovimientos = true
                                                    }
                                                    is TransactionResult.Error -> {
                                                        mensajeError = resultado.message
                                                        mostrarDialogoError = true
                                                    }
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White.copy(alpha = 0.2f)
                                        )
                                    ) {
                                        Icon(Icons.Default.Receipt, contentDescription = null, tint = Blanco)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Ver Historial", color = Blanco)
                                    }
                                }
                            }
                        }
                    }
                    
                    // Lista de cuentas
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(cuentas) { cuenta ->
                            CuentaCard(
                                cuenta = cuenta,
                                isSelected = selectedCuenta?.codigo == cuenta.codigo,
                                onClick = { selectedCuenta = cuenta },
                                onOperacion = { tipo ->
                                    // Navegar a la pantalla de operación correspondiente
                                    when (tipo) {
                                        "deposito" -> navController.navigate("deposito_moderna/$usuario/${cuenta.codigo}/$selectedEmpleado")
                                        "retiro" -> navController.navigate("retiro_moderna/$usuario/${cuenta.codigo}/$selectedEmpleado")
                                        "transferencia" -> navController.navigate("transferencia_moderna/$usuario/${cuenta.codigo}/$selectedEmpleado")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
        
        // Dialog de movimientos
        if (showMovimientos && selectedCuenta != null) {
            AlertDialog(
                onDismissRequest = { showMovimientos = false },
                title = {
                    Text("Historial - ${selectedCuenta!!.codigo}")
                },
                text = {
                    LazyColumn {
                        items(movimientos) { mov ->
                            MovimientoItem(mov)
                            Divider()
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showMovimientos = false }) {
                        Text("Cerrar")
                    }
                }
            )
        }
    }
}

@Composable
fun CuentaCard(
    cuenta: Cuenta,
    isSelected: Boolean,
    onClick: () -> Unit,
    onOperacion: (String) -> Unit
) {
    val backgroundColor = when {
        cuenta.bloqueada -> Color(0xFFFCA5A5) // Rojo claro
        cuenta.isActiva -> Color(0xFFDCFCE7) // Verde claro
        else -> Color(0xFFFEE2E2) // Rojo muy claro
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(
                if (isSelected) {
                    Modifier.border(3.dp, Color(0xFF667EEA), RoundedCornerShape(16.dp))
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cuenta.codigo,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                    Text(
                        text = cuenta.nombreCliente,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    
                    if (cuenta.bloqueada) {
                        Text(
                            text = "Bloqueada por: ${cuenta.bloqueadaPor}",
                            fontSize = 12.sp,
                            color = Color(0xFFDC2626),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = cuenta.estadoDisplay,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            cuenta.bloqueada -> Color(0xFFDC2626)
                            cuenta.isActiva -> Color(0xFF10B981)
                            else -> Color(0xFFEF4444)
                        }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = cuenta.saldoFormateado,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )
                }
            }
            
            // Botones de operación
            if (!cuenta.bloqueada && cuenta.isActiva) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOperacion("deposito") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981)
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Depósito", fontSize = 12.sp)
                    }
                    
                    Button(
                        onClick = { onOperacion("retiro") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFEF4444)
                        )
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Retiro", fontSize = 12.sp)
                    }
                    
                    Button(
                        onClick = { onOperacion("transferencia") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3B82F6)
                        )
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Transfer", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun MovimientoItem(movimiento: Movimiento) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = movimiento.tipo ?: "Movimiento",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = movimiento.fecha ?: "",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
        
        Text(
            text = String.format("$%.2f", movimiento.importe),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (movimiento.accion == "INGRESO") Color(0xFF10B981) else Color(0xFFEF4444)
        )
    }
}
