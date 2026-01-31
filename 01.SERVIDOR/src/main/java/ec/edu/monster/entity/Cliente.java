package ec.edu.monster.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Cliente")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {
    
    @Id
    @Column(name = "chr_cliecodigo", length = 5)
    private String codigo;
    
    @Column(name = "vch_cliepaterno", length = 25, nullable = false)
    private String paterno;
    
    @Column(name = "vch_cliematerno", length = 25, nullable = false)
    private String materno;
    
    @Column(name = "vch_clienombre", length = 30, nullable = false)
    private String nombre;
    
    @Column(name = "chr_cliedni", length = 8, nullable = false)
    private String dni;
    
    @Column(name = "vch_clieciudad", length = 30, nullable = false)
    private String ciudad;
    
    @Column(name = "vch_cliedireccion", length = 50, nullable = false)
    private String direccion;
    
    @Column(name = "vch_clietelefono", length = 20)
    private String telefono;
    
    @Column(name = "vch_clieemail", length = 50)
    private String email;
}
