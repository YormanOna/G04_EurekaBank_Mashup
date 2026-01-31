package ec.edu.monster.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BloqueoResponse {
    private boolean exito;
    private String mensaje;
    private String codigoCuenta;
    private boolean bloqueada;
    private String bloqueadaPor;
}
