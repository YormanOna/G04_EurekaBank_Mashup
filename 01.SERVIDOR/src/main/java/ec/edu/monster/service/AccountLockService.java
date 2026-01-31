package ec.edu.monster.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.time.LocalDateTime;

/**
 * Servicio para gestionar bloqueos de cuentas bancarias de manera thread-safe.
 * Implementa exclusión mutua para evitar operaciones concurrentes sobre la misma cuenta.
 */
@Service
@Slf4j
public class AccountLockService {
    
    // Almacena: codigoCuenta -> información del bloqueo
    private final ConcurrentHashMap<String, LockInfo> accountLocks = new ConcurrentHashMap<>();
    
    /**
     * Intenta adquirir un bloqueo sobre una cuenta bancaria.
     * @param codigoCuenta Código de la cuenta a bloquear
     * @param codigoEmpleado Código del empleado que solicita el bloqueo
     * @return true si se adquirió el bloqueo, false si la cuenta ya está bloqueada
     */
    public synchronized boolean acquireLock(String codigoCuenta, String codigoEmpleado) {
        LockInfo existingLock = accountLocks.get(codigoCuenta);
        
        if (existingLock != null) {
            log.warn("Cuenta {} ya está bloqueada por {}", codigoCuenta, existingLock.getCodigoEmpleado());
            return false;
        }
        
        LockInfo lockInfo = new LockInfo(codigoEmpleado, LocalDateTime.now());
        accountLocks.put(codigoCuenta, lockInfo);
        log.info("Bloqueo adquirido en cuenta {} por empleado {}", codigoCuenta, codigoEmpleado);
        return true;
    }
    
    /**
     * Libera el bloqueo de una cuenta bancaria.
     * @param codigoCuenta Código de la cuenta a desbloquear
     * @param codigoEmpleado Código del empleado que solicita liberar el bloqueo
     * @return true si se liberó el bloqueo, false si no existe bloqueo o el empleado no es el dueño
     */
    public synchronized boolean releaseLock(String codigoCuenta, String codigoEmpleado) {
        LockInfo lockInfo = accountLocks.get(codigoCuenta);
        
        if (lockInfo == null) {
            log.warn("No existe bloqueo para la cuenta {}", codigoCuenta);
            return false;
        }
        
        if (!lockInfo.getCodigoEmpleado().equals(codigoEmpleado)) {
            log.warn("Empleado {} intenta liberar bloqueo de cuenta {} bloqueada por {}", 
                     codigoEmpleado, codigoCuenta, lockInfo.getCodigoEmpleado());
            return false;
        }
        
        accountLocks.remove(codigoCuenta);
        log.info("Bloqueo liberado de cuenta {} por empleado {}", codigoCuenta, codigoEmpleado);
        return true;
    }
    
    /**
     * Verifica si una cuenta está bloqueada.
     * @param codigoCuenta Código de la cuenta a verificar
     * @return true si está bloqueada, false en caso contrario
     */
    public boolean isLocked(String codigoCuenta) {
        return accountLocks.containsKey(codigoCuenta);
    }
    
    /**
     * Obtiene información sobre el bloqueo de una cuenta.
     * @param codigoCuenta Código de la cuenta
     * @return Información del bloqueo o null si no está bloqueada
     */
    public LockInfo getLockInfo(String codigoCuenta) {
        return accountLocks.get(codigoCuenta);
    }
    
    /**
     * Obtiene todas las cuentas bloqueadas actualmente.
     * @return Mapa de cuentas bloqueadas con su información
     */
    public ConcurrentHashMap<String, LockInfo> getAllLocks() {
        return new ConcurrentHashMap<>(accountLocks);
    }
    
    /**
     * Clase interna para almacenar información del bloqueo.
     */
    public static class LockInfo {
        private final String codigoEmpleado;
        private final LocalDateTime timestamp;
        
        public LockInfo(String codigoEmpleado, LocalDateTime timestamp) {
            this.codigoEmpleado = codigoEmpleado;
            this.timestamp = timestamp;
        }
        
        public String getCodigoEmpleado() {
            return codigoEmpleado;
        }
        
        public LocalDateTime getTimestamp() {
            return timestamp;
        }
    }
}
