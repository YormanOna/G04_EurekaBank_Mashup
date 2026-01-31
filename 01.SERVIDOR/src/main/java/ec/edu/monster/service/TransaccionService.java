package ec.edu.monster.service;

import ec.edu.monster.dto.*;
import ec.edu.monster.entity.*;
import ec.edu.monster.exception.*;
import ec.edu.monster.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Servicio que maneja las transacciones bancarias: depósitos, retiros y transferencias.
 * Incluye validaciones y control de concurrencia mediante bloqueo de cuentas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransaccionService {
    
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final TipoMovimientoRepository tipoMovimientoRepository;
    private final AccountLockService lockService;
    private final WebSocketNotificationService notificationService;
    
    /**
     * Realiza un depósito en una cuenta bancaria.
     */
    @Transactional
    public TransaccionResponse realizarDeposito(DepositoRequest request) {
        log.info("Iniciando depósito en cuenta {} por monto {}", request.getCodigoCuenta(), request.getMonto());
        
        // 1. ADQUIRIR BLOQUEO AUTOMÁTICAMENTE
        boolean bloqueoAdquirido = lockService.acquireLock(request.getCodigoCuenta(), request.getCodigoEmpleado());
        if (!bloqueoAdquirido) {
            AccountLockService.LockInfo lockInfo = lockService.getLockInfo(request.getCodigoCuenta());
            return new TransaccionResponse(false, 
                "Cuenta bloqueada por otro cajero: " + lockInfo.getCodigoEmpleado(), null, null);
        }
        
        // Notificar bloqueo a todos los cajeros
        notificationService.notificarBloqueoCuenta(request.getCodigoCuenta(), request.getCodigoEmpleado());
        log.info("Bloqueo adquirido automáticamente para cuenta {}", request.getCodigoCuenta());
        
        try {
            // SIMULAR PROCESAMIENTO (10 segundos de delay para visualizar el bloqueo)
            log.info("Procesando transacción... (simulando delay de 10 segundos)");
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Transacción interrumpida durante el procesamiento");
            }
            
            // Validaciones básicas
            if (request.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
                return new TransaccionResponse(false, "El monto debe ser mayor a cero", null, null);
            }
            
            // Buscar cuenta
            Cuenta cuenta = cuentaRepository.findByCodigoAndEstado(request.getCodigoCuenta(), "ACTIVO")
                    .orElseThrow(() -> new CuentaNoEncontradaException("Cuenta no encontrada o inactiva"));
            
            // Buscar empleado
            Empleado empleado = empleadoRepository.findById(request.getCodigoEmpleado())
                    .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
            
            // Buscar tipo de movimiento para depósito (003 = Deposito)
            TipoMovimiento tipoMovimiento = tipoMovimientoRepository.findByCodigoAndEstado("003", "ACTIVO")
                    .orElseThrow(() -> new RuntimeException("Tipo de movimiento no encontrado"));
            
            // Actualizar saldo
            cuenta.setSaldo(cuenta.getSaldo().add(request.getMonto()));
            cuenta.setContadorMovimiento(cuenta.getContadorMovimiento() + 1);
            
            // Crear movimiento
            Movimiento movimiento = new Movimiento();
            movimiento.setCodigoCuenta(cuenta.getCodigo());
            movimiento.setNumero(cuenta.getContadorMovimiento());
            movimiento.setFecha(LocalDate.now());
            movimiento.setEmpleado(empleado);
            movimiento.setTipoMovimiento(tipoMovimiento);
            movimiento.setImporte(request.getMonto());
            movimiento.setCuenta(cuenta);
            
            cuentaRepository.save(cuenta);
            movimientoRepository.save(movimiento);
            
            log.info("Depósito exitoso en cuenta {}. Nuevo saldo: {}", cuenta.getCodigo(), cuenta.getSaldo());
            
            // Notificar vía WebSocket
            notificationService.notificarActualizacionCuenta(cuenta.getCodigo());
            
            MovimientoDTO movimientoDTO = convertirAMovimientoDTO(movimiento, cuenta.getSaldo());
            return new TransaccionResponse(true, "Depósito realizado exitosamente", 
                                          movimientoDTO, cuenta.getCodigo() + "-" + movimiento.getNumero());
        } finally {
            // 2. LIBERAR BLOQUEO AUTOMÁTICAMENTE (siempre se ejecuta)
            lockService.releaseLock(request.getCodigoCuenta(), request.getCodigoEmpleado());
            notificationService.notificarDesbloqueCuenta(request.getCodigoCuenta(), request.getCodigoEmpleado());
            log.info("Bloqueo liberado automáticamente para cuenta {}", request.getCodigoCuenta());
        }
    }
    
    /**
     * Realiza un retiro de una cuenta bancaria.
     */
    @Transactional
    public TransaccionResponse realizarRetiro(RetiroRequest request) {
        log.info("Iniciando retiro en cuenta {} por monto {}", request.getCodigoCuenta(), request.getMonto());
        
        // 1. ADQUIRIR BLOQUEO AUTOMÁTICAMENTE
        boolean bloqueoAdquirido = lockService.acquireLock(request.getCodigoCuenta(), request.getCodigoEmpleado());
        if (!bloqueoAdquirido) {
            AccountLockService.LockInfo lockInfo = lockService.getLockInfo(request.getCodigoCuenta());
            return new TransaccionResponse(false, 
                "Cuenta bloqueada por otro cajero: " + lockInfo.getCodigoEmpleado(), null, null);
        }
        
        // Notificar bloqueo a todos los cajeros
        notificationService.notificarBloqueoCuenta(request.getCodigoCuenta(), request.getCodigoEmpleado());
        
        try {
            // SIMULAR PROCESAMIENTO (10 segundos de delay para visualizar el bloqueo)
            log.info("Procesando transacción... (simulando delay de 10 segundos)");
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Transacción interrumpida durante el procesamiento");
            }
            
            // Validaciones básicas
            if (request.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
                return new TransaccionResponse(false, "El monto debe ser mayor a cero", null, null);
            }
            
            // Buscar cuenta
            Cuenta cuenta = cuentaRepository.findByCodigoAndEstado(request.getCodigoCuenta(), "ACTIVO")
                    .orElseThrow(() -> new CuentaNoEncontradaException("Cuenta no encontrada o inactiva"));
            
            // Verificar saldo suficiente
            if (cuenta.getSaldo().compareTo(request.getMonto()) < 0) {
                throw new SaldoInsuficienteException("Saldo insuficiente. Saldo actual: " + cuenta.getSaldo());
            }
            
            // Buscar empleado
            Empleado empleado = empleadoRepository.findById(request.getCodigoEmpleado())
                    .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
            
            // Buscar tipo de movimiento para retiro (004 = Retiro)
            TipoMovimiento tipoMovimiento = tipoMovimientoRepository.findByCodigoAndEstado("004", "ACTIVO")
                    .orElseThrow(() -> new RuntimeException("Tipo de movimiento no encontrado"));
            
            // Actualizar saldo
            cuenta.setSaldo(cuenta.getSaldo().subtract(request.getMonto()));
            cuenta.setContadorMovimiento(cuenta.getContadorMovimiento() + 1);
            
            // Crear movimiento
            Movimiento movimiento = new Movimiento();
            movimiento.setCodigoCuenta(cuenta.getCodigo());
            movimiento.setNumero(cuenta.getContadorMovimiento());
            movimiento.setFecha(LocalDate.now());
            movimiento.setEmpleado(empleado);
            movimiento.setTipoMovimiento(tipoMovimiento);
            movimiento.setImporte(request.getMonto());
            movimiento.setCuenta(cuenta);
            
            cuentaRepository.save(cuenta);
            movimientoRepository.save(movimiento);
            
            log.info("Retiro exitoso en cuenta {}. Nuevo saldo: {}", cuenta.getCodigo(), cuenta.getSaldo());
            
            // Notificar actualización
            notificationService.notificarActualizacionCuenta(cuenta.getCodigo());
            
            MovimientoDTO movimientoDTO = convertirAMovimientoDTO(movimiento, cuenta.getSaldo());
            return new TransaccionResponse(true, "Retiro realizado exitosamente", 
                                          movimientoDTO, cuenta.getCodigo() + "-" + movimiento.getNumero());
        } finally {
            // 2. LIBERAR BLOQUEO AUTOMÁTICAMENTE (siempre se ejecuta)
            lockService.releaseLock(request.getCodigoCuenta(), request.getCodigoEmpleado());
            notificationService.notificarDesbloqueCuenta(request.getCodigoCuenta(), request.getCodigoEmpleado());
            log.info("Bloqueo liberado automáticamente para cuenta {}", request.getCodigoCuenta());
        }
    }
    
    /**
     * Realiza una transferencia entre dos cuentas bancarias.
     */
    @Transactional
    public TransaccionResponse realizarTransferencia(TransferenciaRequest request) {
        log.info("Iniciando transferencia de cuenta {} a cuenta {} por monto {}", 
                 request.getCodigoCuentaOrigen(), request.getCodigoCuentaDestino(), request.getMonto());
        
        // 1. ADQUIRIR BLOQUEO AUTOMÁTICAMENTE
        boolean bloqueoAdquirido = lockService.acquireLock(request.getCodigoCuentaOrigen(), request.getCodigoEmpleado());
        if (!bloqueoAdquirido) {
            AccountLockService.LockInfo lockInfo = lockService.getLockInfo(request.getCodigoCuentaOrigen());
            return new TransaccionResponse(false, 
                "Cuenta origen bloqueada por otro cajero: " + lockInfo.getCodigoEmpleado(), null, null);
        }
        
        // Notificar bloqueo a todos los cajeros
        notificationService.notificarBloqueoCuenta(request.getCodigoCuentaOrigen(), request.getCodigoEmpleado());
        
        try {
            // SIMULAR PROCESAMIENTO (10 segundos de delay para visualizar el bloqueo)
            log.info("Procesando transacción... (simulando delay de 10 segundos)");
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Transacción interrumpida durante el procesamiento");
            }
            
            // Validaciones básicas
            if (request.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
                return new TransaccionResponse(false, "El monto debe ser mayor a cero", null, null);
            }
            
            if (request.getCodigoCuentaOrigen().equals(request.getCodigoCuentaDestino())) {
                return new TransaccionResponse(false, "No se puede transferir a la misma cuenta", null, null);
            }
            
            // Buscar cuentas
            Cuenta cuentaOrigen = cuentaRepository.findByCodigoAndEstado(request.getCodigoCuentaOrigen(), "ACTIVO")
                    .orElseThrow(() -> new CuentaNoEncontradaException("Cuenta origen no encontrada"));
            
            Cuenta cuentaDestino = cuentaRepository.findByCodigoAndEstado(request.getCodigoCuentaDestino(), "ACTIVO")
                    .orElseThrow(() -> new CuentaNoEncontradaException("Cuenta destino no encontrada"));
            
            // Verificar saldo suficiente
            if (cuentaOrigen.getSaldo().compareTo(request.getMonto()) < 0) {
                throw new SaldoInsuficienteException("Saldo insuficiente en cuenta origen");
            }
            
            // Buscar empleado
            Empleado empleado = empleadoRepository.findById(request.getCodigoEmpleado())
                    .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
            
            // Buscar tipos de movimiento
            TipoMovimiento tipoSalida = tipoMovimientoRepository.findByCodigoAndEstado("009", "ACTIVO")
                    .orElseThrow(() -> new RuntimeException("Tipo de movimiento salida no encontrado"));
            
            TipoMovimiento tipoEntrada = tipoMovimientoRepository.findByCodigoAndEstado("008", "ACTIVO")
                    .orElseThrow(() -> new RuntimeException("Tipo de movimiento entrada no encontrado"));
            
            // Actualizar saldos
            cuentaOrigen.setSaldo(cuentaOrigen.getSaldo().subtract(request.getMonto()));
            cuentaOrigen.setContadorMovimiento(cuentaOrigen.getContadorMovimiento() + 1);
            
            cuentaDestino.setSaldo(cuentaDestino.getSaldo().add(request.getMonto()));
            cuentaDestino.setContadorMovimiento(cuentaDestino.getContadorMovimiento() + 1);
            
            // Crear movimiento de salida
            Movimiento movimientoSalida = new Movimiento();
            movimientoSalida.setCodigoCuenta(cuentaOrigen.getCodigo());
            movimientoSalida.setNumero(cuentaOrigen.getContadorMovimiento());
            movimientoSalida.setFecha(LocalDate.now());
            movimientoSalida.setEmpleado(empleado);
            movimientoSalida.setTipoMovimiento(tipoSalida);
            movimientoSalida.setImporte(request.getMonto());
            movimientoSalida.setCuentaReferencia(cuentaDestino.getCodigo());
            movimientoSalida.setCuenta(cuentaOrigen);
            
            // Crear movimiento de entrada
            Movimiento movimientoEntrada = new Movimiento();
            movimientoEntrada.setCodigoCuenta(cuentaDestino.getCodigo());
            movimientoEntrada.setNumero(cuentaDestino.getContadorMovimiento());
            movimientoEntrada.setFecha(LocalDate.now());
            movimientoEntrada.setEmpleado(empleado);
            movimientoEntrada.setTipoMovimiento(tipoEntrada);
            movimientoEntrada.setImporte(request.getMonto());
            movimientoEntrada.setCuentaReferencia(cuentaOrigen.getCodigo());
            movimientoEntrada.setCuenta(cuentaDestino);
            
            cuentaRepository.save(cuentaOrigen);
            cuentaRepository.save(cuentaDestino);
            movimientoRepository.save(movimientoSalida);
            movimientoRepository.save(movimientoEntrada);
            
            log.info("Transferencia exitosa. Cuenta origen {} nuevo saldo: {}, Cuenta destino {} nuevo saldo: {}", 
                     cuentaOrigen.getCodigo(), cuentaOrigen.getSaldo(), 
                     cuentaDestino.getCodigo(), cuentaDestino.getSaldo());
            
            // Notificar vía WebSocket para ambas cuentas
            notificationService.notificarActualizacionCuenta(cuentaOrigen.getCodigo());
            notificationService.notificarActualizacionCuenta(cuentaDestino.getCodigo());
            
            MovimientoDTO movimientoDTO = convertirAMovimientoDTO(movimientoSalida, cuentaOrigen.getSaldo());
            return new TransaccionResponse(true, "Transferencia realizada exitosamente", 
                                          movimientoDTO, 
                                          cuentaOrigen.getCodigo() + "-" + movimientoSalida.getNumero());
        } finally {
            // 2. LIBERAR BLOQUEO AUTOMÁTICAMENTE (siempre se ejecuta)
            lockService.releaseLock(request.getCodigoCuentaOrigen(), request.getCodigoEmpleado());
            notificationService.notificarDesbloqueCuenta(request.getCodigoCuentaOrigen(), request.getCodigoEmpleado());
            log.info("Bloqueo liberado automáticamente para cuenta {}", request.getCodigoCuentaOrigen());
        }
    }
    
    private MovimientoDTO convertirAMovimientoDTO(Movimiento movimiento, BigDecimal saldoResultante) {
        MovimientoDTO dto = new MovimientoDTO();
        dto.setCodigoCuenta(movimiento.getCodigoCuenta());
        dto.setNumero(movimiento.getNumero());
        dto.setFecha(movimiento.getFecha());
        dto.setTipoMovimiento(movimiento.getTipoMovimiento().getCodigo());
        dto.setDescripcionTipo(movimiento.getTipoMovimiento().getDescripcion());
        dto.setAccion(movimiento.getTipoMovimiento().getAccion());
        dto.setImporte(movimiento.getImporte());
        dto.setCuentaReferencia(movimiento.getCuentaReferencia());
        dto.setEmpleado(movimiento.getEmpleado().getCodigo());
        dto.setSaldoResultante(saldoResultante);
        return dto;
    }
}
