package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface EstadoOfertaRepository extends JpaRepository<CtEstadosOferta, Integer> {
    /* Devuelve una lista con los estados de oferta activos (fechaBaja != null)*/
    @Query(value = "SELECT td FROM CtEstadosOferta td ORDER BY td.nombre ASC")
    List<CtEstadosOferta> findAll();
    @Query(value = "SELECT td FROM CtEstadosOferta td WHERE td.fechaBaja is null and td.idCiaUsuarioBaja is null ORDER BY td.nombre ASC")
    List<CtEstadosOferta> findAllActive();

    Optional<CtEstadosOferta> findCtEstadosOfertaByNombre(String nombre);

    boolean existsByNombre(String nombre);
}
