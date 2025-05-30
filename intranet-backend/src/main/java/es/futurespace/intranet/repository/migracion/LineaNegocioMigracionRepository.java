package es.futurespace.intranet.repository.migracion;

import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("SELECT rt FROM CtLineasNegocio rt WHERE rt.fechaAlta >=:fechaAlta AND rt.idCiaUsuarioAlta = :idCiaUsuarioAlta")
    List<CtLineasNegocio> findByFechaAltaAndIdCiaUsuarioAlta(Date fechaAlta, Integer idCiaUsuarioAlta);

    //---ESCRITURA
    @Modifying
    @Query("UPDATE CtLineasNegocio pr " +
            "SET pr.lineaNegocio = :#{#ejecucion.lineaNegocio}, pr.activo = :#{#ejecucion.activo}, pr.idCiaUsuarioModi = :idModi, pr.fechaModi = :fechaModi " +
            "WHERE pr.idCiaUsuarioAlta = :id AND pr.fechaAlta >= :fecha")
    int updateByIdAndFecha(@Param("idModi") Integer idModi, @Param("id") Integer id, @Param("fecha") Date fecha, @Param("fechaModi") Date fechaModi, @Param("ejecucion") CtLineasNegocio ejecucion);
}
