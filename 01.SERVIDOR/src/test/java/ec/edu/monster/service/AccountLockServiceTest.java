package ec.edu.monster.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para AccountLockService.
 * Valida el comportamiento del sistema de bloqueo concurrente.
 */
class AccountLockServiceTest {
    
    private AccountLockService lockService;
    
    @BeforeEach
    void setUp() {
        lockService = new AccountLockService();
    }
    
    @Test
    @DisplayName("Debe adquirir bloqueo exitosamente cuando la cuenta está disponible")
    void debeAdquirirBloqueoExitosamente() {
        // Given
        String codigoCuenta = "00000001";
        String codigoEmpleado = "0001";
        
        // When
        boolean resultado = lockService.acquireLock(codigoCuenta, codigoEmpleado);
        
        // Then
        assertTrue(resultado, "Debe adquirir el bloqueo exitosamente");
        assertTrue(lockService.isLocked(codigoCuenta), "La cuenta debe estar bloqueada");
        
        AccountLockService.LockInfo lockInfo = lockService.getLockInfo(codigoCuenta);
        assertNotNull(lockInfo);
        assertEquals(codigoEmpleado, lockInfo.getCodigoEmpleado());
    }
    
    @Test
    @DisplayName("Debe rechazar bloqueo cuando la cuenta ya está bloqueada por otro empleado")
    void debeRechazarBloqueoSiYaEstaBloqueada() {
        // Given
        String codigoCuenta = "00000001";
        String empleado1 = "0001";
        String empleado2 = "0002";
        
        lockService.acquireLock(codigoCuenta, empleado1);
        
        // When
        boolean resultado = lockService.acquireLock(codigoCuenta, empleado2);
        
        // Then
        assertFalse(resultado, "No debe permitir bloqueo si ya está bloqueada");
        
        AccountLockService.LockInfo lockInfo = lockService.getLockInfo(codigoCuenta);
        assertEquals(empleado1, lockInfo.getCodigoEmpleado(), 
                     "El bloqueo debe permanecer con el primer empleado");
    }
    
    @Test
    @DisplayName("Debe liberar bloqueo correctamente")
    void debeLiberarBloqueoCorrectamente() {
        // Given
        String codigoCuenta = "00000001";
        String codigoEmpleado = "0001";
        
        lockService.acquireLock(codigoCuenta, codigoEmpleado);
        
        // When
        boolean resultado = lockService.releaseLock(codigoCuenta, codigoEmpleado);
        
        // Then
        assertTrue(resultado, "Debe liberar el bloqueo exitosamente");
        assertFalse(lockService.isLocked(codigoCuenta), "La cuenta no debe estar bloqueada");
        assertNull(lockService.getLockInfo(codigoCuenta));
    }
    
    @Test
    @DisplayName("No debe permitir liberar bloqueo de otro empleado")
    void noDebePermitirLiberarBloqueoDeOtroEmpleado() {
        // Given
        String codigoCuenta = "00000001";
        String empleado1 = "0001";
        String empleado2 = "0002";
        
        lockService.acquireLock(codigoCuenta, empleado1);
        
        // When
        boolean resultado = lockService.releaseLock(codigoCuenta, empleado2);
        
        // Then
        assertFalse(resultado, "No debe permitir liberar bloqueo de otro empleado");
        assertTrue(lockService.isLocked(codigoCuenta), "La cuenta debe seguir bloqueada");
    }
    
    @Test
    @DisplayName("Debe manejar múltiples bloqueos concurrentes correctamente")
    void debeManejarBloqueoConcurrenteCorrectamente() throws InterruptedException {
        // Given
        String codigoCuenta = "00000001";
        int numeroEmpleados = 10;
        CountDownLatch latch = new CountDownLatch(numeroEmpleados);
        ConcurrentHashMap<String, Boolean> resultados = new ConcurrentHashMap<>();
        
        // When - Múltiples empleados intentan bloquear la misma cuenta simultáneamente
        ExecutorService executor = Executors.newFixedThreadPool(numeroEmpleados);
        
        for (int i = 1; i <= numeroEmpleados; i++) {
            final String empleado = String.format("%04d", i);
            executor.submit(() -> {
                boolean resultado = lockService.acquireLock(codigoCuenta, empleado);
                resultados.put(empleado, resultado);
                latch.countDown();
            });
        }
        
        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();
        
        // Then - Solo uno debe haber adquirido el bloqueo
        long bloqueosExitosos = resultados.values().stream()
                .filter(Boolean::booleanValue)
                .count();
        
        assertEquals(1, bloqueosExitosos, 
                     "Solo un empleado debe haber adquirido el bloqueo");
        assertTrue(lockService.isLocked(codigoCuenta), 
                   "La cuenta debe estar bloqueada");
    }
    
    @Test
    @DisplayName("Debe permitir bloquear cuentas diferentes simultáneamente")
    void debePermitirBloquearCuentasDiferentesSimultaneamente() throws InterruptedException {
        // Given
        int numeroCuentas = 5;
        CountDownLatch latch = new CountDownLatch(numeroCuentas);
        ConcurrentHashMap<String, Boolean> resultados = new ConcurrentHashMap<>();
        
        // When - Diferentes empleados bloquean diferentes cuentas
        ExecutorService executor = Executors.newFixedThreadPool(numeroCuentas);
        
        for (int i = 1; i <= numeroCuentas; i++) {
            final String cuenta = String.format("%08d", i);
            final String empleado = String.format("%04d", i);
            
            executor.submit(() -> {
                boolean resultado = lockService.acquireLock(cuenta, empleado);
                resultados.put(cuenta, resultado);
                latch.countDown();
            });
        }
        
        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();
        
        // Then - Todos deben haber adquirido su bloqueo
        assertEquals(numeroCuentas, resultados.size());
        resultados.values().forEach(resultado -> 
            assertTrue(resultado, "Todas las cuentas deben haberse bloqueado exitosamente")
        );
    }
    
    @Test
    @DisplayName("Debe retornar false al intentar liberar bloqueo inexistente")
    void debeRetornarFalseAlLiberarBloqueoInexistente() {
        // Given
        String codigoCuenta = "00000001";
        String codigoEmpleado = "0001";
        
        // When
        boolean resultado = lockService.releaseLock(codigoCuenta, codigoEmpleado);
        
        // Then
        assertFalse(resultado, "Debe retornar false al intentar liberar bloqueo inexistente");
    }
}
