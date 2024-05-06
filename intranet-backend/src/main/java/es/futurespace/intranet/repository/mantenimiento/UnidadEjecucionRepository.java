package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface UnidadEjecucionRepository extends JpaRepository<CtUnidadesEjecucion, Integer> {

    @Query(value = "SELECT p FROM CtUnidadesEjecucion p ORDER BY p.nombre ASC")
    List<CtUnidadesEjecucion> findAll();


    //Busca una Unidad de Ejecución por nombre y que no esté dada de baja
    @Query(value = """
            SELECT ue FROM CtUnidadesEjecucion ue  WHERE (ue.fechaBaja is null OR ue.fechaBaja > CURRENT_TIMESTAMP ) AND \
            ue.nombre like %:userTextFilter% ORDER BY ue.nombre ASC\
            """)
    Page<CtUnidadesEjecucion> getUnidadesEjecucionActivas(Pageable pageable,
                                                          @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT ue FROM CtUnidadesEjecucion ue WHERE ue.nombre like %:userTextFilter% ORDER BY ue.nombre ASC")
    Page<CtUnidadesEjecucion> getTodasLasUnidadesEjecucion(Pageable pageable,
                                                           @Param("userTextFilter") String userTextFilter);

    //Devuelve una lista con las unidades de ejecución activas
    @Query(value = """
            SELECT p FROM CtUnidadesEjecucion p\
             WHERE (p.fechaBaja is null OR p.fechaBaja > CURRENT_TIMESTAMP ) ORDER BY p.nombre ASC\
            """)
    List<CtUnidadesEjecucion> searchActives();

    @Query(value = """
            SELECT p.idUnidadEjecucion FROM CtUnidadesEjecucion p\
             ORDER BY p.nombre ASC\
            """)
    List<Integer> searchIdUnidadesEjecucion();

    // Obtiene una lista de unidades de ejecución activas para un rango de fechas
    @Query(value = """
            SELECT ue from CtUnidadesEjecucion ue WHERE ue.fechaAlta <= :fechaFin AND (ue.fechaBaja IS NULL\
             OR (ue.fechaBaja BETWEEN :fechaInicio AND :fechaFin))\
            """)
    List<CtUnidadesEjecucion> getAllActiveExecutionUnitsOnDateRange(@Param("fechaInicio") Date fechaInicio,
                                                                    @Param("fechaFin") Date fechaFin);

    //Devuelve una lista con los id de las unidades de ejecución asignadas al director que le pasemos
    @Query(value = """
            SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue \
            WHERE ue.idCiaDirector = :idCiaDirector\
            """)
    List<Integer> findIdUnidadEjecucionByIdCiaDirector(@Param("idCiaDirector") Integer idCiaDirector);

    boolean existsByNombre(String nombre);
}