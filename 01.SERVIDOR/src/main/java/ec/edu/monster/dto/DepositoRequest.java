package ec.edu.monster.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepositoRequest {
    private String codigoCuenta;
    private BigDecimal monto;
    private String codigoEmpleado;
}
