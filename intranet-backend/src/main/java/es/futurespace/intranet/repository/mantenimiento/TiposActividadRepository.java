package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    @Query(value = "SELECT distinct tipoActividad  FROM CtTiposActividad tipoActividad where tipoActividad.fechaBaja is null order by tipoActividad.nombre asc ")
    List<CtTiposActividad> findTiposActividadActivos();

    @Query(value = "SELECT distinct tipoActividad  FROM CtTiposActividad tipoActividad where tipoActividad.fechaBaja is null AND tipoActividad.idTipoActividad NOT IN (1,2,13) order by tipoActividad.nombre asc ")
    List<CtTiposActividad> findTiposActividadIA();

    /* Actividades que suman dias de gracia para las validaciones de PL y manager:
        1	Vacaciones
        3	Enfermedad
        4	Permisos Reglamentarios
        14	Dias compensacion por sobreesfuerzos extras
        15	Dias adicionales de vacaciones
        16	Permisos por IT o AT
        17	Permisos por maternidad / paternidad
        18	Permiso por matrimonio
    */
    /* No incluimos DIAS FESTIVOS ni DIAS FUTURE porque se cogen del calendario en vez de la IA (noseporque) */
    @Query(value = "SELECT tipoActividad from CtTiposActividad tipoActividad where tipoActividad.idTipoActividad in (1L, 3L, 4L, 14L, 15L, 16L, 17L, 18L)")
    List<CtTiposActividad> getActividadesGracia();

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtTiposActividad ct SET ct.nombre = :nombre, " +
            "ct.idCiaUsuarioModi=:idCiaUsuarioModi" +
            " WHERE ct.idTipoActividad = :idTipoActividad")
    void updateTipoActividad(@Param("idTipoActividad") Integer idTipoActividad,
                             @Param("nombre") String nombre,
                             @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    // Obtiene una lista de tipos de actividad activos para un rango de fechas
    @Query(value = "SELECT ta from CtTiposActividad ta WHERE ta.fechaAlta <= :fechaFin AND (ta.fechaBaja IS NULL" +
            " OR (ta.fechaBaja BETWEEN :fechaInicio AND :fechaFin))")
    List<CtTiposActividad> getAllActiveActivityTypesOnDateRange(@Param("fechaInicio") Date fechaInicio,
                                                                @Param("fechaFin") Date fechaFin);

    boolean existsByNombre(String nombre);
}