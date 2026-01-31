package ec.edu.monster.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferenciaRequest {
    private String codigoCuentaOrigen;
    private String codigoCuentaDestino;
    private BigDecimal monto;
    private String codigoEmpleado;
}
