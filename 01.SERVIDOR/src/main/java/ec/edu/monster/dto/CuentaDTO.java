package ec.edu.monster.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuentaDTO {
    private String codigo;
    private String codigoMoneda;
    private String descripcionMoneda;
    private String codigoCliente;
    private String nombreCliente;
    private BigDecimal saldo;
    private LocalDate fechaCreacion;
    private String estado;
    private String clave;
    private boolean bloqueada;
    private String bloqueadaPor;
}
