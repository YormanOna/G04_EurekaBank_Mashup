package ec.edu.monster.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "TipoMovimiento")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoMovimiento {
    
    @Id
    @Column(name = "chr_tipocodigo", length = 3)
    private String codigo;
    
    @Column(name = "vch_tipodescripcion", length = 40, nullable = false)
    private String descripcion;
    
    @Column(name = "vch_tipoaccion", length = 10, nullable = false)
    private String accion; // INGRESO o SALIDA
    
    @Column(name = "vch_tipoestado", length = 15, nullable = false)
    private String estado; // ACTIVO, ANULADO, CANCELADO
}
