package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.utils.constants.ProyectosConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface TiposActividadRepository extends JpaRepository<CtTiposActividad, Integer> {
    @Query(value = "SELECT tipoActividad.idTipoActividad FROM CtTiposActividad tipoActividad")
    List<Integer> findAllIds();

    @Query(value = "SELECT distinct tipoActividad  FROM CtTiposActividad tipoActividad order by tipoActividad.nombre asc ")
    List<CtTiposActividad> findAll();

    @Query(value = "SELECT distinct tipoActividad  FROM CtTiposActividad tipoActividad where tipoActividad.fechaBaja is null order by tipoActividad.nombre asc ")
    List<CtTiposActividad> findTiposActividadActivos();
    @Query(value = "SELECT distinct tipoActividad  FROM CtTiposActividad tipoActividad where tipoActividad.fechaBaja is null and tipoActividad.idTipoActividad not in ("+ ProyectosConstants.DESARROLLO_PRODUCTO +") order by tipoActividad.nombre asc ")
    List<CtTiposActividad> findTiposActividadActivosSinDesarrollo();
    @Query(value = "SELECT distinct tipoActividad  FROM CtTiposActividad tipoActividad where tipoActividad.fechaBaja is null and tipoActividad.idTipoActividad="+ ProyectosConstants.DESARROLLO_PRODUCTO+" order by tipoActividad.nombre asc ")
    List<CtTiposActividad> findTiposActividadActivosOtrosProyectos();

    @Query(value = "SELECT distinct tipoActividad  FROM CtTiposActividad tipoActividad where tipoActividad.fechaBaja is null and tipoActividad.idTipoActividad="+ ProyectosConstants.ACTIVIDAD_COMERCIAL+" or tipoActividad.idTipoActividad="+ ProyectosConstants.DESARROLLO_PRODUCTO+" order by tipoActividad.nombre asc ")
    List<CtTiposActividad> findTiposActividadActivosOtrosProyectosEstadoPropuesta();

    // Obtiene una lista de tipos de actividad activos para un rango de fechas
    @Query(value = "SELECT ta from CtTiposActividad ta WHERE ta.fechaAlta <= :fechaFin AND (ta.fechaBaja IS NULL" +
            " OR (ta.fechaBaja BETWEEN :fechaInicio AND :fechaFin))")
    List<CtTiposActividad> getAllActiveActivityTypesOnDateRange(@Param("fechaInicio") Date fechaInicio,
                                                                @Param("fechaFin") Date fechaFin);

    boolean existsByNombre(String nombre);

    @Query(value = "SELECT a FROM CtTiposActividad a WHERE  a.nombre LIKE '%Permiso%' ")
    List<CtTiposActividad> getAllTipoPermisoActivity();
}