package ec.edu.monster.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Empleado")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Empleado {
    
    @Id
    @Column(name = "chr_emplcodigo", length = 4)
    private String codigo;
    
    @Column(name = "vch_emplpaterno", length = 25, nullable = false)
    private String paterno;
    
    @Column(name = "vch_emplmaterno", length = 25, nullable = false)
    private String materno;
    
    @Column(name = "vch_emplnombre", length = 30, nullable = false)
    private String nombre;
    
    @Column(name = "vch_emplciudad", length = 30, nullable = false)
    private String ciudad;
    
    @Column(name = "vch_empldireccion", length = 50)
    private String direccion;
}
