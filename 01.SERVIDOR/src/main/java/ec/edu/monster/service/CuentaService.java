package ec.edu.monster.service;

import ec.edu.monster.dto.CuentaDTO;
import ec.edu.monster.dto.MovimientoDTO;
import ec.edu.monster.entity.Cuenta;
import ec.edu.monster.entity.Movimiento;
import ec.edu.monster.exception.CuentaNoEncontradaException;
import ec.edu.monster.repository.CuentaRepository;
import ec.edu.monster.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CuentaService {
    
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final AccountLockService lockService;
    
    /**
     * Obtiene todas las cuentas activas del sistema.
     */
    @Transactional(readOnly = true)
    public List<CuentaDTO> obtenerTodasLasCuentas() {
        return cuentaRepository.findByEstado("ACTIVO").stream()
                .map(this::convertirACuentaDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene una cuenta específica por su código.
     */
    @Transactional(readOnly = true)
    public CuentaDTO obtenerCuentaPorCodigo(String codigoCuenta) {
        Cuenta cuenta = cuentaRepository.findById(codigoCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException("Cuenta no encontrada: " + codigoCuenta));
        return convertirACuentaDTO(cuenta);
    }
    
    /**
     * Obtiene el historial de transacciones de una cuenta.
     */
    @Transactional(readOnly = true)
    public List<MovimientoDTO> obtenerHistorialTransacciones(String codigoCuenta) {
        if (!cuentaRepository.existsById(codigoCuenta)) {
            throw new CuentaNoEncontradaException("Cuenta no encontrada: " + codigoCuenta);
        }
        
        return movimientoRepository.findByCodigoCuentaOrderByNumeroDesc(codigoCuenta).stream()
                .map(this::convertirAMovimientoDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene las últimas 10 transacciones de una cuenta.
     */
    @Transactional(readOnly = true)
    public List<MovimientoDTO> obtenerUltimasTransacciones(String codigoCuenta) {
        if (!cuentaRepository.existsById(codigoCuenta)) {
            throw new CuentaNoEncontradaException("Cuenta no encontrada: " + codigoCuenta);
        }
        
        return movimientoRepository.findTop10ByCodigoCuentaOrderByNumeroDesc(codigoCuenta).stream()
                .map(this::convertirAMovimientoDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Convierte una entidad Cuenta a CuentaDTO incluyendo información de bloqueo.
     */
    private CuentaDTO convertirACuentaDTO(Cuenta cuenta) {
        CuentaDTO dto = new CuentaDTO();
        dto.setCodigo(cuenta.getCodigo());
        dto.setCodigoMoneda(cuenta.getMoneda().getCodigo());
        dto.setDescripcionMoneda(cuenta.getMoneda().getDescripcion());
        dto.setCodigoCliente(cuenta.getCliente().getCodigo());
        dto.setNombreCliente(cuenta.getCliente().getNombre() + " " + 
                             cuenta.getCliente().getPaterno() + " " + 
                             cuenta.getCliente().getMaterno());
        dto.setSaldo(cuenta.getSaldo());
        dto.setFechaCreacion(cuenta.getFechaCreacion());
        dto.setEstado(cuenta.getEstado());
        dto.setClave(cuenta.getClave());
        
        // Información de bloqueo
        boolean bloqueada = lockService.isLocked(cuenta.getCodigo());
        dto.setBloqueada(bloqueada);
        if (bloqueada) {
            AccountLockService.LockInfo lockInfo = lockService.getLockInfo(cuenta.getCodigo());
            dto.setBloqueadaPor(lockInfo.getCodigoEmpleado());
        }
        
        return dto;
    }
    
    /**
     * Convierte una entidad Movimiento a MovimientoDTO.
     */
    private MovimientoDTO convertirAMovimientoDTO(Movimiento movimiento) {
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
        return dto;
    }
}
