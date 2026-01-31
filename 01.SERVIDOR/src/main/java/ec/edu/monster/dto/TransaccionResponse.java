package ec.edu.monster.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransaccionResponse {
    private boolean exito;
    private String mensaje;
    private MovimientoDTO movimiento;
    private String codigoTransaccion;
}
