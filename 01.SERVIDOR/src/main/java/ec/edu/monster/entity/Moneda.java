package ec.edu.monster.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Moneda")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Moneda {
    
    @Id
    @Column(name = "chr_monecodigo", length = 2)
    private String codigo;
    
    @Column(name = "vch_monedescripcion", length = 20, nullable = false)
    private String descripcion;
}
