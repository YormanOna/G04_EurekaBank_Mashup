package ec.edu.monster.service;

import ec.edu.monster.dto.*;
import ec.edu.monster.entity.*;
import ec.edu.monster.exception.*;
import ec.edu.monster.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para TransaccionService.
 * Valida la lógica de negocio de las transacciones bancarias.
 */
@ExtendWith(MockitoExtension.class)
class TransaccionServiceTest {
    
    @Mock
    private CuentaRepository cuentaRepository;
    
    @Mock
    private MovimientoRepository movimientoRepository;
    
    @Mock
    private EmpleadoRepository empleadoRepository;
    
    @Mock
    private TipoMovimientoRepository tipoMovimientoRepository;
    
    @Mock
    private AccountLockService lockService;
    
    @Mock
    private WebSocketNotificationService notificationService;
    
    @InjectMocks
    private TransaccionService transaccionService;
    
    private Cuenta cuentaPrueba;
    private Empleado empleadoPrueba;
    private TipoMovimiento tipoDeposito;
    private TipoMovimiento tipoRetiro;
    
    @BeforeEach
    void setUp() {
        // Setup cuenta de prueba
        cuentaPrueba = new Cuenta();
        cuentaPrueba.setCodigo("00000001");
        cuentaPrueba.setSaldo(new BigDecimal("1000.00"));
        cuentaPrueba.setEstado("ACTIVO");
        cuentaPrueba.setClave("123456");
        cuentaPrueba.setContadorMovimiento(0);
        cuentaPrueba.setFechaCreacion(LocalDate.now());
        
        Moneda moneda = new Moneda("01", "Soles");
        cuentaPrueba.setMoneda(moneda);
        
        Cliente cliente = new Cliente();
        cliente.setCodigo("00001");
        cliente.setNombre("Juan");
        cliente.setPaterno("Perez");
        cliente.setMaterno("Lopez");
        cuentaPrueba.setCliente(cliente);
        
        // Setup empleado
        empleadoPrueba = new Empleado();
        empleadoPrueba.setCodigo("0001");
        empleadoPrueba.setNombre("Maria");
        
        // Setup tipos de movimiento
        tipoDeposito = new TipoMovimiento();
        tipoDeposito.setCodigo("001");
        tipoDeposito.setDescripcion("Depósito");
        tipoDeposito.setAccion("INGRESO");
        tipoDeposito.setEstado("ACTIVO");
        
        tipoRetiro = new TipoMovimiento();
        tipoRetiro.setCodigo("002");
        tipoRetiro.setDescripcion("Retiro");
        tipoRetiro.setAccion("SALIDA");
        tipoRetiro.setEstado("ACTIVO");
    }
    
    @Test
    @DisplayName("Debe realizar depósito exitosamente")
    void debeRealizarDepositoExitosamente() {
        // Given
        DepositoRequest request = new DepositoRequest();
        request.setCodigoCuenta("00000001");
        request.setMonto(new BigDecimal("500.00"));
        request.setCodigoEmpleado("0001");
        
        when(lockService.acquireLock(anyString(), anyString())).thenReturn(true);
        when(cuentaRepository.findByCodigoAndEstado(anyString(), anyString()))
                .thenReturn(Optional.of(cuentaPrueba));
        when(empleadoRepository.findById(anyString()))
                .thenReturn(Optional.of(empleadoPrueba));
        when(tipoMovimientoRepository.findByCodigoAndEstado("001", "ACTIVO"))
                .thenReturn(Optional.of(tipoDeposito));
        when(cuentaRepository.save(any(Cuenta.class)))
                .thenReturn(cuentaPrueba);
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenReturn(new Movimiento());
        
        // When
        TransaccionResponse response = transaccionService.realizarDeposito(request);
        
        // Then
        assertTrue(response.isExito(), "La transacción debe ser exitosa");
        assertEquals(new BigDecimal("1500.00"), cuentaPrueba.getSaldo(), 
                     "El saldo debe incrementarse correctamente");
        verify(cuentaRepository, times(1)).save(any(Cuenta.class));
        verify(movimientoRepository, times(1)).save(any(Movimiento.class));
        verify(notificationService, times(1)).notificarActualizacionCuenta(anyString());
    }
    
    @Test
    @DisplayName("Debe rechazar depósito con monto negativo")
    void debeRechazarDepositoConMontoNegativo() {
        // Given
        DepositoRequest request = new DepositoRequest();
        request.setCodigoCuenta("00000001");
        request.setMonto(new BigDecimal("-100.00"));
        request.setCodigoEmpleado("0001");
        
        // When
        TransaccionResponse response = transaccionService.realizarDeposito(request);
        
        // Then
        assertFalse(response.isExito(), "Debe rechazar montos negativos");
        assertTrue(response.getMensaje().contains("mayor a cero"));
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }
    
    @Test
    @DisplayName("Debe realizar retiro exitosamente con saldo suficiente")
    void debeRealizarRetiroExitosamente() {
        // Given
        RetiroRequest request = new RetiroRequest();
        request.setCodigoCuenta("00000001");
        request.setMonto(new BigDecimal("500.00"));
        request.setCodigoEmpleado("0001");
        
        when(lockService.acquireLock(anyString(), anyString())).thenReturn(true);
        when(cuentaRepository.findByCodigoAndEstado(anyString(), anyString()))
                .thenReturn(Optional.of(cuentaPrueba));
        when(empleadoRepository.findById(anyString()))
                .thenReturn(Optional.of(empleadoPrueba));
        when(tipoMovimientoRepository.findByCodigoAndEstado("002", "ACTIVO"))
                .thenReturn(Optional.of(tipoRetiro));
        when(cuentaRepository.save(any(Cuenta.class)))
                .thenReturn(cuentaPrueba);
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenReturn(new Movimiento());
        
        // When
        TransaccionResponse response = transaccionService.realizarRetiro(request);
        
        // Then
        assertTrue(response.isExito(), "La transacción debe ser exitosa");
        assertEquals(new BigDecimal("500.00"), cuentaPrueba.getSaldo(), 
                     "El saldo debe decrementarse correctamente");
        verify(cuentaRepository, times(1)).save(any(Cuenta.class));
        verify(movimientoRepository, times(1)).save(any(Movimiento.class));
    }
    
    @Test
    @DisplayName("Debe rechazar retiro con saldo insuficiente")
    void debeRechazarRetiroConSaldoInsuficiente() {
        // Given
        RetiroRequest request = new RetiroRequest();
        request.setCodigoCuenta("00000001");
        request.setMonto(new BigDecimal("1500.00")); // Mayor al saldo
        request.setCodigoEmpleado("0001");
        
        when(lockService.acquireLock(anyString(), anyString())).thenReturn(true);
        when(cuentaRepository.findByCodigoAndEstado(anyString(), anyString()))
                .thenReturn(Optional.of(cuentaPrueba));
        when(empleadoRepository.findById(anyString()))
                .thenReturn(Optional.of(empleadoPrueba));
        
        // When & Then
        assertThrows(SaldoInsuficienteException.class, () -> {
            transaccionService.realizarRetiro(request);
        }, "Debe lanzar excepción de saldo insuficiente");
        
        verify(cuentaRepository, never()).save(any(Cuenta.class));
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }
    
    @Test
    @DisplayName("Debe rechazar operación si cuenta está bloqueada por otro cajero")
    void debeRechazarOperacionSiCuentaBloqueadaPorOtroCajero() {
        // Given
        DepositoRequest request = new DepositoRequest();
        request.setCodigoCuenta("00000001");
        request.setMonto(new BigDecimal("500.00"));
        request.setCodigoEmpleado("0001");
        
        AccountLockService.LockInfo lockInfo = new AccountLockService.LockInfo("0002", null);
        when(lockService.isLocked(anyString())).thenReturn(true);
        when(lockService.getLockInfo(anyString())).thenReturn(lockInfo);
        
        // When
        TransaccionResponse response = transaccionService.realizarDeposito(request);
        
        // Then
        assertFalse(response.isExito(), "Debe rechazar si cuenta bloqueada por otro");
        assertTrue(response.getMensaje().contains("bloqueada"));
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }
    
    @Test
    @DisplayName("Debe lanzar excepción cuando cuenta no existe")
    void debeLanzarExcepcionCuandoCuentaNoExiste() {
        // Given
        DepositoRequest request = new DepositoRequest();
        request.setCodigoCuenta("99999999");
        request.setMonto(new BigDecimal("500.00"));
        request.setCodigoEmpleado("0001");
        
        when(lockService.isLocked(anyString())).thenReturn(false);
        when(cuentaRepository.findByCodigoAndEstado(anyString(), anyString()))
                .thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(CuentaNoEncontradaException.class, () -> {
            transaccionService.realizarDeposito(request);
        }, "Debe lanzar excepción cuando cuenta no existe");
    }
}
