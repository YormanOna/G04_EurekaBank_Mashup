package ec.edu.monster.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Sucursal")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sucursal {
    
    @Id
    @Column(name = "chr_sucucodigo", length = 3)
    private String codigo;
    
    @Column(name = "vch_sucunombre", length = 50, nullable = false)
    private String nombre;
    
    @Column(name = "vch_sucuciudad", length = 30, nullable = false)
    private String ciudad;
    
    @Column(name = "vch_sucudireccion", length = 50)
    private String direccion;
    
    @Column(name = "int_sucucontcuenta", nullable = false)
    private Integer contadorCuenta;
}
