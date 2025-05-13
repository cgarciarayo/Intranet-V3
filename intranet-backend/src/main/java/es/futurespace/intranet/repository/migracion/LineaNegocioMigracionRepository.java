package es.futurespace.intranet.repository.migracion;

import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repositorio utilizado para las operaciones de base de datos sobre la tabla CT_LINEAS_NEGOCIO
 * durante la migración al dataverso
 */
@Repository
public interface LineaNegocioMigracionRepository extends JpaRepository<CtLineasNegocio, Integer> {
    List<CtLineasNegocio> findByFechaModiAfter(Date fechaModi);

    List<CtLineasNegocio> findByFechaModiAfterAndFechaAltaAfter(Date fechaModi, Date fechaAlta);

    List<CtLineasNegocio> findByFechaAltaAfter(Date fechaAlta);

    List<CtLineasNegocio> findByIdUnidadEjecucion(Integer unidadEjecucionId);
}
