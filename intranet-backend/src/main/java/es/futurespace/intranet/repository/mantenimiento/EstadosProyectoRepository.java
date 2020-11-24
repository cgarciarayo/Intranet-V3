package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EstadosProyectoRepository extends JpaRepository<CtEstadosProyecto, Integer> {

    List<CtEstadosProyecto> findByOrderByNombreAsc();

    @Query(value = "SELECT ep FROM CtEstadosProyecto ep where ep.fechaBaja = null ")
    List<CtEstadosProyecto> getAllNotFbaja();

}
