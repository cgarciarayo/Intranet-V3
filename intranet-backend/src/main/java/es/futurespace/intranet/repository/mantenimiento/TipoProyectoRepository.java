package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface TipoProyectoRepository extends JpaRepository<CtTiposProyecto, Integer> {

    @Query("SELECT tp FROM CtTiposProyecto tp WHERE tp.fechaBaja IS NULL")
    List<CtTiposProyecto> findAllWhereFechaBajaIsNull();

    boolean existsByNombre(String nombre);
}
