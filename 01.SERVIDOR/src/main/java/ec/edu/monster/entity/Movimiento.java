package ec.edu.monster.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "Movimiento")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(MovimientoId.class)
public class Movimiento {
    
    @Id
    @Column(name = "chr_cuencodigo", length = 8)
    private String codigoCuenta;
    
    @Id
    @Column(name = "int_movinumero")
    private Integer numero;
    
    @Column(name = "dtt_movifecha", nullable = false)
    private LocalDate fecha;
    
    @ManyToOne
    @JoinColumn(name = "chr_emplcodigo", nullable = false)
    private Empleado empleado;
    
    @ManyToOne
    @JoinColumn(name = "chr_tipocodigo", nullable = false)
    private TipoMovimiento tipoMovimiento;
    
    @Column(name = "dec_moviimporte", precision = 12, scale = 2, nullable = false)
    private BigDecimal importe;
    
    @Column(name = "chr_cuenreferencia", length = 8)
    private String cuentaReferencia;
    
    @ManyToOne
    @JoinColumn(name = "chr_cuencodigo", insertable = false, updatable = false)
    private Cuenta cuenta;
}
