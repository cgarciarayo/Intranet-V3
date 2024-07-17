package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface TipoClienteRepository extends JpaRepository<CtTiposCliente, Integer> {

    @Override
    @NonNull
    @Query(value = "SELECT tipo FROM CtTiposCliente tipo ORDER BY tipo.nombre ASC ")
    List<CtTiposCliente> findAll();

    /**
     * Query que devuelve todos los tipo cliente activos
     *
     * @return TipoCliente que no tenga fecha de baja
     */
    //Returns all TipoCliente that do not have fechabaja or is null
    @Query(value = "SELECT tipo FROM CtTiposCliente tipo WHERE tipo.fechaBaja is null ORDER BY tipo.nombre ASC ")
    List<CtTiposCliente> findAllActive();

    Optional<CtTiposCliente> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}
