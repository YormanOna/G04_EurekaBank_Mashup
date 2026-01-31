package ec.edu.monster.repository;

import ec.edu.monster.entity.Movimiento;
import ec.edu.monster.entity.MovimientoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, MovimientoId> {
    List<Movimiento> findByCodigoCuentaOrderByNumeroDesc(String codigoCuenta);
    List<Movimiento> findTop10ByCodigoCuentaOrderByNumeroDesc(String codigoCuenta);
}
