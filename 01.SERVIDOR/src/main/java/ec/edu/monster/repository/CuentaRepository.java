package ec.edu.monster.repository;

import ec.edu.monster.entity.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, String> {
    List<Cuenta> findByClienteCodigo(String codigoCliente);
    List<Cuenta> findByEstado(String estado);
    Optional<Cuenta> findByCodigoAndEstado(String codigo, String estado);
}
