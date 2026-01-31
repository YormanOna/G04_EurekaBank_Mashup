package ec.edu.monster.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoId implements Serializable {
    private String codigoCuenta;
    private Integer numero;
}
