package ec.edu.monster.repository;

import ec.edu.monster.entity.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TipoMovimientoRepository extends JpaRepository<TipoMovimiento, String> {
    Optional<TipoMovimiento> findByCodigoAndEstado(String codigo, String estado);
}
