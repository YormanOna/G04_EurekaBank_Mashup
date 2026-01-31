package ec.edu.monster.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoDTO {
    private String codigoCuenta;
    private Integer numero;
    private LocalDate fecha;
    private String tipoMovimiento;
    private String descripcionTipo;
    private String accion; // INGRESO o SALIDA
    private BigDecimal importe;
    private String cuentaReferencia;
    private String empleado;
    private BigDecimal saldoResultante;
}
