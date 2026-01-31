package ec.edu.monster.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "Cuenta")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cuenta {
    
    @Id
    @Column(name = "chr_cuencodigo", length = 8)
    private String codigo;
    
    @ManyToOne
    @JoinColumn(name = "chr_monecodigo", nullable = false)
    private Moneda moneda;
    
    @ManyToOne
    @JoinColumn(name = "chr_sucucodigo", nullable = false)
    private Sucursal sucursal;
    
    @ManyToOne
    @JoinColumn(name = "chr_emplcreacuenta", nullable = false)
    private Empleado empleadoCreador;
    
    @ManyToOne
    @JoinColumn(name = "chr_cliecodigo", nullable = false)
    private Cliente cliente;
    
    @Column(name = "dec_cuensaldo", precision = 12, scale = 2, nullable = false)
    private BigDecimal saldo;
    
    @Column(name = "dtt_cuenfechacreacion", nullable = false)
    private LocalDate fechaCreacion;
    
    @Column(name = "vch_cuenestado", length = 15, nullable = false)
    private String estado; // ACTIVO, ANULADO, CANCELADO
    
    @Column(name = "int_cuencontmov", nullable = false)
    private Integer contadorMovimiento;
    
    @Column(name = "chr_cuenclave", length = 6, nullable = false)
    private String clave;
}
