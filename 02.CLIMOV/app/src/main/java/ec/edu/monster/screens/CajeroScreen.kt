package ec.edu.monster.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import ec.edu.monster.components.DialogoError
import ec.edu.monster.components.DialogoExito
import ec.edu.monster.model.Cuenta
import ec.edu.monster.model.Movimiento
import ec.edu.monster.service.ModernRestApiService
import ec.edu.monster.service.TransactionResult
import ec.edu.monster.service.WebSocketService
import ec.edu.monster.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CajeroScreen(navController: NavController, usuario: String) {
    var cuentas by remember { mutableStateOf<List<Cuenta>>(emptyList()) }
    var cuentasFiltradas by remember { mutableStateOf<List<Cuenta>>(emptyList()) }
    var busqueda by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var mostrarError by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }
    var mostrarExito by remember { mutableStateOf(false) }
    var mensajeExito by remember { mutableStateOf("") }
    var movimientos by remember { mutableStateOf<List<Movimiento>>(emptyList()) }
    var cajeroActual by remember { mutableStateOf("0001") }
    
    // Estado para controlar la pestaña activa (0: Cuentas, 1: Operaciones, 2: Historial)
    var tabActiva by remember { mutableStateOf(0) }
    
    val scope = rememberCoroutineScope()
    val restApiService = remember { ModernRestApiService() }
    val webSocketService = remember { WebSocketService() }

    // Campos para operaciones
    var cuentaSeleccionada by remember { mutableStateOf("") }
    var monto by remember { mutableStateOf("") }
    var cuentaDestino by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        // Cargar cuentas
        isLoading = true
        when (val resultado = restApiService.obtenerCuentas()) {
            is TransactionResult.Success -> {
                @Suppress("UNCHECKED_CAST")
                cuentas = resultado.data as? List<Cuenta> ?: emptyList()
                cuentasFiltradas = cuentas
            }
            is TransactionResult.Error -> {
                mensajeError = resultado.message
                mostrarError = true
            }
        }
        isLoading = false

        // Conectar WebSocket y configurar callbacks
        webSocketService.onCuentaBloqueada = { codigo, empleado ->
            cuentas = cuentas.map {
                if (it.codigo == codigo) it.copy(bloqueada = true, bloqueadaPor = empleado)
                else it
            }
            cuentasFiltradas = filtrarCuentas(cuentas, busqueda)
        }
        
        webSocketService.onCuentaDesbloqueada = { codigo ->
            cuentas = cuentas.map {
                if (it.codigo == codigo) it.copy(bloqueada = false, bloqueadaPor = null)
                else it
            }
            cuentasFiltradas = filtrarCuentas(cuentas, busqueda)
        }
        
        webSocketService.onCuentaActualizada = { codigo ->
            // Recargar cuentas cuando hay una actualización
            scope.launch {
                when (val resultado = restApiService.obtenerCuentas()) {
                    is TransactionResult.Success -> {
                        @Suppress("UNCHECKED_CAST")
                        val nuevasCuentas = resultado.data as? List<Cuenta> ?: emptyList()
                        cuentas = nuevasCuentas
                        cuentasFiltradas = filtrarCuentas(cuentas, busqueda)
                    }
                    is TransactionResult.Error -> {}
                }
            }
        }
        
        webSocketService.connect()
    }

    DisposableEffect(Unit) {
        onDispose {
            webSocketService.disconnect()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                "EurekaBank", 
                                color = Color(0xFF667EEA),
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                            Text(
                                "Cajero Automático",
                                fontSize = 10.sp,
                                color = Color(0xFF555555)
                            )
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            // Indicador de conexión
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            // Selector de Cajero compacto
                            var expandedCajero by remember { mutableStateOf(false) }
                            val cajeros = listOf("0001", "0002", "0003")
                            
                            Box {
                                OutlinedButton(
                                    onClick = { expandedCajero = true },
                                    modifier = Modifier.height(28.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFF667EEA)
                                    ),
                                    border = BorderStroke(1.dp, Color(0xFF667EEA))
                                ) {
                                    Text(cajeroActual, fontSize = 11.sp)
                                    Icon(
                                        Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                
                                DropdownMenu(
                                    expanded = expandedCajero,
                                    onDismissRequest = { expandedCajero = false }
                                ) {
                                    cajeros.forEach { cajero ->
                                        DropdownMenuItem(
                                            text = { Text(cajero, fontSize = 12.sp) },
                                            onClick = {
                                                cajeroActual = cajero
                                                expandedCajero = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Blanco
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF667EEA),
                            Color(0xFF764BA2)
                        )
                    )
                )
        ) {
            // Pestañas para navegar entre secciones
            TabRow(
                selectedTabIndex = tabActiva,
                containerColor = Blanco,
                contentColor = Color(0xFF667EEA)
            ) {
                Tab(
                    selected = tabActiva == 0,
                    onClick = { tabActiva = 0 },
                    text = { Text("Cuentas", fontSize = 14.sp) },
                    icon = { Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
                Tab(
                    selected = tabActiva == 1,
                    onClick = { tabActiva = 1 },
                    text = { Text("Operaciones", fontSize = 14.sp) },
                    icon = { Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
                Tab(
                    selected = tabActiva == 2,
                    onClick = { tabActiva = 2 },
                    text = { Text("Historial", fontSize = 14.sp) },
                    icon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
            }
            
            // Contenido según la pestaña activa
            when (tabActiva) {
                0 -> {
                    // SECCIÓN DE CUENTAS ACTIVAS
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Buscador
                        OutlinedTextField(
                            value = busqueda,
                            onValueChange = { 
                                busqueda = it
                                cuentasFiltradas = filtrarCuentas(cuentas, it)
                            },
                            placeholder = { Text("Buscar por código o titular...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VerdePrimario,
                                unfocusedBorderColor = Color.LightGray
                            )
                        )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Lista de cuentas
                    if (isLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            items(cuentasFiltradas) { cuenta ->
                                CuentaItemCard(
                                    cuenta = cuenta,
                                    onClick = { 
                                        cuentaSeleccionada = cuenta.codigo
                                    },
                                    isSelected = cuentaSeleccionada == cuenta.codigo
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                    }
                }
                
                1 -> {
                    // SECCIÓN DE OPERACIONES BANCARIAS
                    Column(modifier = Modifier.fillMaxSize()) {
                    
                    // Pestañas
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Blanco,
                        contentColor = VerdePrimario
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Depósito") },
                            icon = { Icon(Icons.Default.ArrowDownward, contentDescription = null) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Retiro") },
                            icon = { Icon(Icons.Default.ArrowUpward, contentDescription = null) }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = { Text("Transferencia") },
                            icon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) }
                        )
                    }
                    
                    // Contenido de las pestañas
                    when (selectedTab) {
                        0 -> OperacionDeposito(
                            cuentaSeleccionada = cuentaSeleccionada,
                            monto = monto,
                            onMontoChange = { monto = it },
                            onRealizarOperacion = {
                                if (cuentaSeleccionada.isBlank()) {
                                    mensajeError = "Seleccione una cuenta"
                                    mostrarError = true
                                } else if (monto.isBlank() || monto.toDoubleOrNull() == null || monto.toDouble() <= 0) {
                                    mensajeError = "Ingrese un monto válido"
                                    mostrarError = true
                                } else {
                                    scope.launch {
                                        isLoading = true
                                        when (val resultado = restApiService.realizarDeposito(
                                            cuentaSeleccionada, monto.toDouble(), cajeroActual
                                        )) {
                                            is TransactionResult.Success -> {
                                                mensajeExito = "Depósito realizado exitosamente"
                                                mostrarExito = true
                                                monto = ""
                                                // Actualizar historial
                                                cargarMovimientos(cuentaSeleccionada, restApiService) { movs ->
                                                    movimientos = movs
                                                }
                                            }
                                            is TransactionResult.Error -> {
                                                mensajeError = resultado.message
                                                mostrarError = true
                                            }
                                        }
                                        isLoading = false
                                    }
                                }
                            },
                            isLoading = isLoading
                        )
                        1 -> OperacionRetiro(
                            cuentaSeleccionada = cuentaSeleccionada,
                            monto = monto,
                            onMontoChange = { monto = it },
                            onRealizarOperacion = {
                                if (cuentaSeleccionada.isBlank()) {
                                    mensajeError = "Seleccione una cuenta"
                                    mostrarError = true
                                } else if (monto.isBlank() || monto.toDoubleOrNull() == null || monto.toDouble() <= 0) {
                                    mensajeError = "Ingrese un monto válido"
                                    mostrarError = true
                                } else {
                                    scope.launch {
                                        isLoading = true
                                        when (val resultado = restApiService.realizarRetiro(
                                            cuentaSeleccionada, monto.toDouble(), cajeroActual
                                        )) {
                                            is TransactionResult.Success -> {
                                                mensajeExito = "Retiro realizado exitosamente"
                                                mostrarExito = true
                                                monto = ""
                                                cargarMovimientos(cuentaSeleccionada, restApiService) { movs ->
                                                    movimientos = movs
                                                }
                                            }
                                            is TransactionResult.Error -> {
                                                mensajeError = resultado.message
                                                mostrarError = true
                                            }
                                        }
                                        isLoading = false
                                    }
                                }
                            },
                            isLoading = isLoading
                        )
                        2 -> OperacionTransferencia(
                            cuentaOrigen = cuentaSeleccionada,
                            cuentaDestino = cuentaDestino,
                            monto = monto,
                            onCuentaDestinoChange = { cuentaDestino = it },
                            onMontoChange = { monto = it },
                            onRealizarOperacion = {
                                if (cuentaSeleccionada.isBlank()) {
                                    mensajeError = "Seleccione una cuenta de origen"
                                    mostrarError = true
                                } else if (cuentaDestino.isBlank()) {
                                    mensajeError = "Ingrese cuenta de destino"
                                    mostrarError = true
                                } else if (cuentaSeleccionada == cuentaDestino) {
                                    mensajeError = "Las cuentas no pueden ser iguales"
                                    mostrarError = true
                                } else if (monto.isBlank() || monto.toDoubleOrNull() == null || monto.toDouble() <= 0) {
                                    mensajeError = "Ingrese un monto válido"
                                    mostrarError = true
                                } else {
                                    scope.launch {
                                        isLoading = true
                                        when (val resultado = restApiService.realizarTransferencia(
                                            cuentaSeleccionada, cuentaDestino, monto.toDouble(), cajeroActual
                                        )) {
                                            is TransactionResult.Success -> {
                                                mensajeExito = "Transferencia realizada exitosamente"
                                                mostrarExito = true
                                                monto = ""
                                                cuentaDestino = ""
                                                cargarMovimientos(cuentaSeleccionada, restApiService) { movs ->
                                                    movimientos = movs
                                                }
                                            }
                                            is TransactionResult.Error -> {
                                                mensajeError = resultado.message
                                                mostrarError = true
                                            }
                                        }
                                        isLoading = false
                                    }
                                }
                            },
                            isLoading = isLoading
                        )
                    } // Cierra when (selectedTab)
                    } // Cierra Column de Operaciones
                }
                
                2 -> {
                    // SECCIÓN DE HISTORIAL DE TRANSACCIONES
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (movimientos.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.Receipt,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = Color.LightGray
                                    )
                                    Text(
                                        "Seleccione una cuenta para ver transacciones",
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                items(movimientos.take(5)) { movimiento ->
                                    MovimientoItemCompact(movimiento)
                                    Divider()
                                }
                            }
                        }
                    }
                }
            } // Cierra when (tabActiva)
        } // Cierra Column principal
        
        // Diálogos
        if (mostrarError) {
            DialogoError(
                mensaje = mensajeError,
                onDismiss = { mostrarError = false }
            )
        }

        if (mostrarExito) {
            DialogoExito(
                mensaje = mensajeExito,
                onDismiss = { mostrarExito = false }
            )
        }
        
        // Cargar movimientos cuando se selecciona una cuenta
        LaunchedEffect(cuentaSeleccionada) {
            if (cuentaSeleccionada.isNotBlank()) {
                cargarMovimientos(cuentaSeleccionada, restApiService) { movs ->
                    movimientos = movs
                }
            }
        }
    } // Cierra el bloque { padding -> } del Scaffold
} // Cierra CajeroScreen

@Composable
fun CuentaItemCard(cuenta: Cuenta, onClick: () -> Unit, isSelected: Boolean) {
    // Colores igual que el cliente web
    val backgroundColor = when {
        cuenta.bloqueada -> Color(0xFFFC7979) // Rojo gradiente para bloqueada
        cuenta.isActiva -> Color(0xFF96E6A1)  // Verde gradiente para disponible
        else -> Color(0xFFE5E7EB)              // Gris para inactiva
    }
    
    val borderColor = when {
        isSelected -> Color(0xFF667EEA)       // Borde azul cuando está seleccionada
        cuenta.bloqueada -> Color(0xFFEF4444) // Borde rojo para bloqueada
        cuenta.isActiva -> Color(0xFF10B981)  // Borde verde para disponible
        else -> Color(0xFFD1D5DB)
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 3.dp else 2.dp,
            color = borderColor
        ),
        elevation = CardDefaults.cardElevation(if (isSelected) 6.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    cuenta.codigo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF333333)
                )
                Surface(
                    color = when {
                        cuenta.bloqueada -> Color(0xFFEF4444)
                        cuenta.isActiva -> Color(0xFF10B981)
                        else -> Color(0xFF6B7280)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                cuenta.bloqueada -> Icons.Default.Lock
                                cuenta.isActiva -> Icons.Default.Check
                                else -> Icons.Default.Close
                            },
                            contentDescription = null,
                            tint = Blanco,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                cuenta.bloqueada -> "Bloqueada"
                                cuenta.isActiva -> "Disponible"
                                else -> "Inactiva"
                            },
                            color = Blanco,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = Color(0xFF555555)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    cuenta.nombreCliente,
                    fontSize = 13.sp,
                    color = Color(0xFF555555)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                cuenta.saldoFormateado,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF667EEA)
            )
            
            // Mostrar quién bloqueó la cuenta si está bloqueada
            if (cuenta.bloqueada && cuenta.bloqueadaPor != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Bloqueada por: ${cuenta.bloqueadaPor}",
                    fontSize = 11.sp,
                    color = Color(0xFFB91C1C),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun OperacionDeposito(
    cuentaSeleccionada: String,
    monto: String,
    onMontoChange: (String) -> Unit,
    onRealizarOperacion: () -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Cuenta
        OutlinedTextField(
            value = cuentaSeleccionada,
            onValueChange = {},
            label = { Text("Cuenta") },
            enabled = false,
            leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
            placeholder = { Text("Seleccione una cuenta") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = Color.LightGray,
                disabledTextColor = Color.Black
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Monto
        OutlinedTextField(
            value = monto,
            onValueChange = onMontoChange,
            label = { Text("Monto") },
            placeholder = { Text("0.00") },
            leadingIcon = { Text("$", fontWeight = FontWeight.Bold) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VerdePrimario
            )
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Botón
        Button(
            onClick = onRealizarOperacion,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdePrimario),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Blanco,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Realizar Depósito", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun OperacionRetiro(
    cuentaSeleccionada: String,
    monto: String,
    onMontoChange: (String) -> Unit,
    onRealizarOperacion: () -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = cuentaSeleccionada,
            onValueChange = {},
            label = { Text("Cuenta") },
            enabled = false,
            leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
            placeholder = { Text("Seleccione una cuenta") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = Color.LightGray,
                disabledTextColor = Color.Black
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = monto,
            onValueChange = onMontoChange,
            label = { Text("Monto") },
            placeholder = { Text("0.00") },
            leadingIcon = { Text("$", fontWeight = FontWeight.Bold) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VerdePrimario
            )
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onRealizarOperacion,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdePrimario),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Blanco, modifier = Modifier.size(24.dp))
            } else {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Realizar Retiro", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun OperacionTransferencia(
    cuentaOrigen: String,
    cuentaDestino: String,
    monto: String,
    onCuentaDestinoChange: (String) -> Unit,
    onMontoChange: (String) -> Unit,
    onRealizarOperacion: () -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = cuentaOrigen,
            onValueChange = {},
            label = { Text("Cuenta Origen") },
            enabled = false,
            leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
            placeholder = { Text("Seleccione cuenta origen") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = Color.LightGray,
                disabledTextColor = Color.Black
            )
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        OutlinedTextField(
            value = cuentaDestino,
            onValueChange = onCuentaDestinoChange,
            label = { Text("Cuenta Destino") },
            leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
            placeholder = { Text("Ingrese cuenta destino") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VerdePrimario
            )
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        OutlinedTextField(
            value = monto,
            onValueChange = onMontoChange,
            label = { Text("Monto") },
            placeholder = { Text("0.00") },
            leadingIcon = { Text("$", fontWeight = FontWeight.Bold) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VerdePrimario
            )
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Button(
            onClick = onRealizarOperacion,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdePrimario),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Blanco, modifier = Modifier.size(24.dp))
            } else {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Realizar Transferencia", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun MovimientoItemCompact(movimiento: Movimiento) {
    // Determinar color e icono basado en tipo y acción (case insensitive y flexible)
    val textoCompleto = "${movimiento.tipo} ${movimiento.accion} ${movimiento.tipoMovimiento}".uppercase()
    
    val (colorTransaccion, iconoTransaccion) = when {
        textoCompleto.contains("INGRESO") || textoCompleto.contains("DEP") || textoCompleto.contains("DEPOSITO") -> 
            Pair(Color(0xFF10B981), Icons.Default.ArrowDownward) // Verde para depósitos/ingresos
        textoCompleto.contains("SALIDA") || textoCompleto.contains("RET") || textoCompleto.contains("RETIRO") -> 
            Pair(Color(0xFFEF4444), Icons.Default.ArrowUpward) // Rojo para retiros/salidas
        textoCompleto.contains("TRANS") || textoCompleto.contains("TRANSFERENCIA") -> 
            Pair(Color(0xFF3B82F6), Icons.Default.SwapHoriz) // Azul para transferencias
        else -> 
            Pair(Color(0xFF6B7280), Icons.Default.Receipt) // Gris para otros
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                iconoTransaccion,
                contentDescription = null,
                tint = colorTransaccion,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    movimiento.tipoMovimiento,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = colorTransaccion
                )
                Text(
                    movimiento.fecha,
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
        
        Text(
            "$ ${String.format("%.2f", movimiento.monto)}",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colorTransaccion
        )
    }
}

fun filtrarCuentas(cuentas: List<Cuenta>, busqueda: String): List<Cuenta> {
    if (busqueda.isBlank()) return cuentas
    return cuentas.filter {
        it.codigo.contains(busqueda, ignoreCase = true) ||
        it.nombreCliente.contains(busqueda, ignoreCase = true)
    }
}

suspend fun cargarMovimientos(
    cuenta: String,
    service: ModernRestApiService,
    onResult: (List<Movimiento>) -> Unit
) {
    when (val resultado = service.obtenerMovimientos(cuenta)) {
        is TransactionResult.Success -> {
            @Suppress("UNCHECKED_CAST")
            onResult(resultado.data as? List<Movimiento> ?: emptyList())
        }
        is TransactionResult.Error -> {
            onResult(emptyList())
        }
    }
}
