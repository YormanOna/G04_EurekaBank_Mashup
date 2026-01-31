// Configuración
const API_URL = 'http://192.168.100.27:8085/api';
const WS_URL = 'http://192.168.100.27:8085/ws-eureka';

// Variables globales
let stompClient = null;
let cuentaSeleccionada = null;
let todasLasCuentas = [];

// Inicialización
document.addEventListener('DOMContentLoaded', function() {
    conectarWebSocket();
    cargarCuentas();
    
    // Event listener para búsqueda
    const searchInput = document.getElementById('searchInput');
    if (searchInput) {
        searchInput.addEventListener('input', filtrarCuentas);
    }
});

// ==================== WebSocket ====================
function conectarWebSocket() {
    const socket = new SockJS(WS_URL);
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, function(frame) {
        console.log('Conectado al WebSocket:', frame);
        actualizarEstadoWS(true);
        
        // Suscribirse al topic de cuentas
        stompClient.subscribe('/topic/cuentas', function(mensaje) {
            const notificacion = JSON.parse(mensaje.body);
            manejarNotificacionWebSocket(notificacion);
        });
    }, function(error) {
        console.error('Error WebSocket:', error);
        actualizarEstadoWS(false);
        
        // Reintentar conexión después de 5 segundos
        setTimeout(conectarWebSocket, 5000);
    });
}

function actualizarEstadoWS(conectado) {
    const statusEl = document.getElementById('wsStatus');
    const textEl = document.getElementById('wsText');
    const indicator = statusEl.querySelector('.ws-indicator');
    
    if (conectado) {
        statusEl.className = 'ws-status conectado';
        textEl.textContent = 'Conectado';
        if (indicator) {
            indicator.className = 'ws-indicator conectado';
        }
    } else {
        statusEl.className = 'ws-status desconectado';
        textEl.textContent = 'Desconectado';
        if (indicator) {
            indicator.className = 'ws-indicator desconectado';
        }
    }
}

function manejarNotificacionWebSocket(notificacion) {
    console.log('Notificación recibida:', notificacion);
    
    switch(notificacion.tipo) {
        case 'BLOQUEO':
            console.log('>>> BLOQUEO - Cuenta:', notificacion.codigoCuenta);
            mostrarNotificacion(`Cuenta ${notificacion.codigoCuenta} bloqueada por cajero ${notificacion.bloqueadaPor}`, 'warning');
            actualizarEstadoCuentaEnUI(notificacion.codigoCuenta, true);
            break;
        case 'DESBLOQUEO':
            console.log('>>> DESBLOQUEO - Cuenta:', notificacion.codigoCuenta);
            mostrarNotificacion(`Cuenta ${notificacion.codigoCuenta} desbloqueada`, 'info');
            actualizarEstadoCuentaEnUI(notificacion.codigoCuenta, false);
            break;
        case 'ACTUALIZACION':
            mostrarNotificacion(`Cuenta ${notificacion.codigoCuenta} actualizada`, 'info');
            cargarCuentas();
            if (cuentaSeleccionada && cuentaSeleccionada.codigo === notificacion.codigoCuenta) {
                cargarHistorial(notificacion.codigoCuenta);
            }
            break;
    }
}

function actualizarEstadoCuentaEnUI(codigoCuenta, bloqueada) {
    console.log('>>> Actualizando UI - Cuenta:', codigoCuenta, 'Bloqueada:', bloqueada);
    
    // Buscar el elemento por data-codigo
    const item = document.querySelector(`.cuenta-item[data-codigo="${codigoCuenta}"]`);
    
    if (!item) {
        console.error('❌ Elemento de cuenta no encontrado:', codigoCuenta);
        return;
    }
    
    console.log('✅ Elemento encontrado, actualizando clases');
    
    // Actualizar clases del item
    item.classList.remove('disponible', 'bloqueada');
    item.classList.add(bloqueada ? 'bloqueada' : 'disponible');
    
    // Actualizar badge
    const badge = item.querySelector('.cuenta-status-badge');
    if (badge) {
        badge.classList.remove('disponible', 'bloqueada');
        badge.classList.add(bloqueada ? 'bloqueada' : 'disponible');
        badge.innerHTML = bloqueada 
            ? '<i class="fas fa-lock"></i> Bloqueada'
            : '<i class="fas fa-check"></i> Disponible';
    }
    
    // Actualizar en el array de cuentas también
    const cuenta = todasLasCuentas.find(c => c.codigo === codigoCuenta);
    if (cuenta) {
        cuenta.bloqueada = bloqueada;
    }
    
    console.log('✅ UI actualizada - Clases:', item.className);
}

// ==================== API Calls ====================
async function cargarCuentas() {
    try {
        const response = await fetch(`${API_URL}/accounts`);
        const cuentas = await response.json();
        todasLasCuentas = cuentas;
        renderizarCuentas(cuentas);
        poblarSelectoresCuenta(cuentas);
    } catch (error) {
        console.error('Error al cargar cuentas:', error);
        mostrarNotificacion('Error al cargar las cuentas', 'error');
    }
}

function poblarSelectoresCuenta(cuentas) {
    const selectDeposito = document.getElementById('depositoCuenta');
    const selectRetiro = document.getElementById('retiroCuenta');
    const selectOrigen = document.getElementById('transferenciaOrigen');
    
    if (selectDeposito) {
        selectDeposito.innerHTML = '<option value="">Seleccione una cuenta</option>' +
            cuentas.map(c => `<option value="${c.codigo}" ${c.bloqueada ? 'disabled' : ''}>
                ${c.codigo} - ${c.nombreCliente} ${c.bloqueada ? '(Bloqueada)' : ''}
            </option>`).join('');
    }
    
    if (selectRetiro) {
        selectRetiro.innerHTML = '<option value="">Seleccione una cuenta</option>' +
            cuentas.map(c => `<option value="${c.codigo}" ${c.bloqueada ? 'disabled' : ''}>
                ${c.codigo} - ${c.nombreCliente} ${c.bloqueada ? '(Bloqueada)' : ''}
            </option>`).join('');
    }
    
    if (selectOrigen) {
        selectOrigen.innerHTML = '<option value="">Seleccione cuenta origen</option>' +
            cuentas.map(c => `<option value="${c.codigo}" ${c.bloqueada ? 'disabled' : ''}>
                ${c.codigo} - ${c.nombreCliente} ${c.bloqueada ? '(Bloqueada)' : ''}
            </option>`).join('');
    }
}

async function cargarHistorial(codigoCuenta) {
    try {
        const response = await fetch(`${API_URL}/accounts/${codigoCuenta}/transactions`);
        const movimientos = await response.json();
        renderizarHistorial(movimientos);
    } catch (error) {
        console.error('Error al cargar historial:', error);
        mostrarNotificacion('Error al cargar historial de transacciones', 'error');
    }
}

async function realizarDeposito() {
    const codigoCuenta = document.getElementById('depositoCuenta').value;
    
    if (!codigoCuenta) {
        mostrarNotificacion('Debe seleccionar una cuenta', 'warning');
        return;
    }
    
    const monto = parseFloat(document.getElementById('depositoMonto').value);
    const codigoEmpleado = document.getElementById('cajeroSelect').value;
    
    if (!monto || monto <= 0) {
        mostrarNotificacion('Ingrese un monto válido', 'warning');
        return;
    }
    
    const boton = event.target;
    const textoOriginal = boton.innerHTML;
    boton.disabled = true;
    boton.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Procesando...';
    
    try {
        const response = await fetch(`${API_URL}/transactions/deposit`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                codigoCuenta: codigoCuenta,
                monto: monto,
                codigoEmpleado: codigoEmpleado
            })
        });
        
        const result = await response.json();
        
        if (result.exito) {
            mostrarNotificacion('Depósito realizado exitosamente', 'success');
            document.getElementById('depositoMonto').value = '';
            document.getElementById('depositoCuenta').value = '';
            cargarCuentas();
            if (cuentaSeleccionada && cuentaSeleccionada.codigo === codigoCuenta) {
                cargarHistorial(codigoCuenta);
            }
        } else {
            mostrarNotificacion(result.mensaje, 'error');
        }
    } catch (error) {
        console.error('Error al realizar depósito:', error);
        mostrarNotificacion('Error al procesar la transacción', 'error');
    } finally {
        boton.disabled = false;
        boton.innerHTML = textoOriginal;
    }
}

async function realizarRetiro() {
    const codigoCuenta = document.getElementById('retiroCuenta').value;
    
    if (!codigoCuenta) {
        mostrarNotificacion('Debe seleccionar una cuenta', 'warning');
        return;
    }
    
    const monto = parseFloat(document.getElementById('retiroMonto').value);
    const codigoEmpleado = document.getElementById('cajeroSelect').value;
    
    if (!monto || monto <= 0) {
        mostrarNotificacion('Ingrese un monto válido', 'warning');
        return;
    }
    
    const boton = event.target;
    const textoOriginal = boton.innerHTML;
    boton.disabled = true;
    boton.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Procesando...';
    
    try {
        const response = await fetch(`${API_URL}/transactions/withdraw`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                codigoCuenta: codigoCuenta,
                monto: monto,
                codigoEmpleado: codigoEmpleado
            })
        });
        
        const result = await response.json();
        
        if (result.exito) {
            mostrarNotificacion('Retiro realizado exitosamente', 'success');
            document.getElementById('retiroMonto').value = '';
            document.getElementById('retiroCuenta').value = '';
            cargarCuentas();
            if (cuentaSeleccionada && cuentaSeleccionada.codigo === codigoCuenta) {
                cargarHistorial(codigoCuenta);
            }
        } else {
            mostrarNotificacion(result.mensaje, 'error');
        }
    } catch (error) {
        console.error('Error al realizar retiro:', error);
        mostrarNotificación('Error al procesar la transacción', 'error');    } finally {
        boton.disabled = false;
        boton.innerHTML = textoOriginal;    }
}

async function realizarTransferencia() {
    const codigoCuentaOrigen = document.getElementById('transferenciaOrigen').value;
    
    if (!codigoCuentaOrigen) {
        mostrarNotificacion('Debe seleccionar una cuenta origen', 'warning');
        return;
    }
    
    const cuentaDestino = document.getElementById('cuentaDestino').value;
    const monto = parseFloat(document.getElementById('transferenciaMonto').value);
    const codigoEmpleado = document.getElementById('cajeroSelect').value;
    
    if (!cuentaDestino) {
        mostrarNotificacion('Ingrese la cuenta destino', 'warning');
        return;
    }
    
    if (!monto || monto <= 0) {
        mostrarNotificacion('Ingrese un monto válido', 'warning');
        return;
    }
    
    const boton = event.target;
    const textoOriginal = boton.innerHTML;
    boton.disabled = true;
    boton.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Procesando...';
    
    try {
        const response = await fetch(`${API_URL}/transactions/transfer`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                codigoCuentaOrigen: codigoCuentaOrigen,
                codigoCuentaDestino: cuentaDestino,
                monto: monto,
                codigoEmpleado: codigoEmpleado
            })
        });
        
        const result = await response.json();
        
        if (result.exito) {
            mostrarNotificacion('Transferencia realizada exitosamente', 'success');
            document.getElementById('cuentaDestino').value = '';
            document.getElementById('transferenciaMonto').value = '';
            document.getElementById('transferenciaOrigen').value = '';
            cargarCuentas();
            if (cuentaSeleccionada && cuentaSeleccionada.codigo === codigoCuentaOrigen) {
                cargarHistorial(codigoCuentaOrigen);
            }
        } else {
            mostrarNotificacion(result.mensaje, 'error');
        }
    } catch (error) {
        console.error('Error al realizar transferencia:', error);
        mostrarNotificacion('Error al procesar la transacción', 'error');
    } finally {
        boton.disabled = false;
        boton.innerHTML = textoOriginal;
    }
}

async function adquirirBloqueo(codigoCuenta, codigoEmpleado) {
    try {
        const response = await fetch(`${API_URL}/locks/acquire`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                codigoCuenta: codigoCuenta,
                codigoEmpleado: codigoEmpleado
            })
        });
        
        const result = await response.json();
        
        if (!result.exito) {
            mostrarNotificacion(result.mensaje, 'warning');
            return false;
        }
        
        return true;
    } catch (error) {
        console.error('Error al adquirir bloqueo:', error);
        mostrarNotificacion('Error al bloquear la cuenta', 'error');
        return false;
    }
}

async function liberarBloqueo(codigoCuenta, codigoEmpleado) {
    try {
        await fetch(`${API_URL}/locks/release`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                codigoCuenta: codigoCuenta,
                codigoEmpleado: codigoEmpleado
            })
        });
    } catch (error) {
        console.error('Error al liberar bloqueo:', error);
    }
}

// ==================== UI Rendering ====================
function renderizarCuentas(cuentas) {
    const container = document.getElementById('cuentasList');
    
    if (cuentas.length === 0) {
        container.innerHTML = '<div style="text-align: center; padding: 2rem; color: #9ca3af;"><i class="fas fa-inbox" style="font-size: 3rem; margin-bottom: 0.5rem; opacity: 0.3;"></i><p>No hay cuentas disponibles</p></div>';
        return;
    }
    
    container.innerHTML = cuentas.map(cuenta => `
        <div onclick="seleccionarCuenta('${cuenta.codigo}')" 
             data-codigo="${cuenta.codigo}"
             class="cuenta-item ${
                 cuenta.bloqueada ? 'bloqueada' : 'disponible'
             } ${
                 cuentaSeleccionada && cuentaSeleccionada.codigo === cuenta.codigo ? 'selected' : ''
             }">
            <div class="cuenta-header">
                <div class="cuenta-codigo">${cuenta.codigo}</div>
                <div class="cuenta-status-badge ${cuenta.bloqueada ? 'bloqueada' : 'disponible'}">
                    <i class="fas ${cuenta.bloqueada ? 'fa-lock' : 'fa-check'}"></i>
                    ${cuenta.bloqueada ? 'Bloqueada' : 'Disponible'}
                </div>
            </div>
            <div class="cuenta-titular">
                <i class="fas fa-user"></i>
                ${cuenta.nombreCliente}
            </div>
            <div class="cuenta-saldo">$ ${formatearMoneda(cuenta.saldo)}</div>
        </div>
    `).join('');
}

function renderizarHistorial(movimientos) {
    const container = document.getElementById('historialList');
    
    if (movimientos.length === 0) {
        container.innerHTML = '<div class="historial-vacio"><i class="fas fa-file-invoice"></i><p>No hay transacciones registradas</p></div>';
        return;
    }
    
    container.innerHTML = movimientos.map(mov => {
        const esIngreso = mov.accion === 'INGRESO';
        const tipoClase = esIngreso ? 'ingreso' : 'egreso';
        const icono = esIngreso ? 'fa-arrow-down' : 'fa-arrow-up';
        const signo = esIngreso ? '+' : '-';
        
        return `
        <div class="movimiento-item ${tipoClase}">
            <div class="movimiento-header">
                <div class="movimiento-tipo ${tipoClase}">
                    <i class="fas ${icono}"></i>
                    <span>${mov.descripcionTipo}</span>
                </div>
                <span class="movimiento-monto ${tipoClase}">
                    ${signo} $ ${formatearMoneda(mov.importe)}
                </span>
            </div>
            <div class="movimiento-fecha">
                <i class="fas fa-calendar"></i>${formatearFecha(mov.fecha)}
            </div>
            ${mov.cuentaReferencia ? `<div class="movimiento-ref"><i class="fas fa-link"></i>Ref: ${mov.cuentaReferencia}</div>` : ''}
        </div>
        `;
    }).join('');
}

function seleccionarCuenta(codigoCuenta) {
    const cuenta = todasLasCuentas.find(c => c.codigo === codigoCuenta);
    cuentaSeleccionada = cuenta;
    
    // Mostrar banner de cuenta seleccionada
    const banner = document.getElementById('bannerCuenta');
    banner.classList.add('visible');
    document.getElementById('bannerCodigo').textContent = cuenta.codigo;
    document.getElementById('bannerTitular').textContent = cuenta.nombreCliente;
    document.getElementById('bannerSaldo').textContent = `$ ${formatearMoneda(cuenta.saldo)}`;
    
    // Actualizar los selectores de los formularios
    const selectDeposito = document.getElementById('depositoCuenta');
    const selectRetiro = document.getElementById('retiroCuenta');
    const selectOrigen = document.getElementById('transferenciaOrigen');
    
    if (selectDeposito) selectDeposito.value = codigoCuenta;
    if (selectRetiro) selectRetiro.value = codigoCuenta;
    if (selectOrigen) selectOrigen.value = codigoCuenta;
    
    // Cargar historial
    cargarHistorial(codigoCuenta);
    
    // Actualizar lista de cuentas para resaltar la seleccionada
    renderizarCuentas(todasLasCuentas);
}

function filtrarCuentas() {
    const busqueda = document.getElementById('searchInput').value.toLowerCase();
    const cuentasFiltradas = todasLasCuentas.filter(cuenta => 
        cuenta.codigo.toLowerCase().includes(busqueda) ||
        cuenta.nombreCliente.toLowerCase().includes(busqueda)
    );
    renderizarCuentas(cuentasFiltradas);
}

function cambiarTab(tabName, button) {
    // Ocultar todos los tabs
    document.querySelectorAll('.op-content').forEach(tab => {
        tab.classList.remove('active');
    });
    
    // Desactivar todos los botones
    document.querySelectorAll('.op-tab').forEach(btn => {
        btn.classList.remove('active');
    });
    
    // Activar el tab seleccionado
    document.getElementById(tabName).classList.add('active');
    button.classList.add('active');
}

function mostrarNotificacion(mensaje, tipo = 'info') {
    const container = document.getElementById('toastArea');
    const notif = document.createElement('div');
    
    notif.className = `toast ${tipo}`;
    notif.innerHTML = `
        <i class="fas ${tipo === 'success' ? 'fa-check-circle' : tipo === 'error' ? 'fa-exclamation-circle' : tipo === 'warning' ? 'fa-exclamation-triangle' : 'fa-info-circle'}"></i>
        ${mensaje}
    `;
    
    container.appendChild(notif);
    
    // Eliminar después de 4 segundos
    setTimeout(() => {
        notif.style.opacity = '0';
        notif.style.transform = 'translateX(400px)';
        setTimeout(() => notif.remove(), 300);
    }, 4000);
}

// ==================== Utilidades ====================
function formatearMoneda(valor) {
    return new Intl.NumberFormat('es-PE', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }).format(valor);
}

function formatearFecha(fecha) {
    return new Date(fecha).toLocaleDateString('es-PE', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
    });
}
