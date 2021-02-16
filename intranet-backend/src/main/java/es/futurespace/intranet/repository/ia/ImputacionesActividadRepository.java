package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesActividad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface ImputacionesActividadRepository extends JpaRepository<IaImputacionesActividad, Integer> {

    @Query(value = "SELECT DISTINCT ia.idProyecto FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado" +
            " AND ia.fechaActividad BETWEEN :fechaInicio AND :fechaFin")
    List<Integer> getImputedProjectsIdsOndateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                  @Param("fechaInicio") Date fechaInicio,
                                                                  @Param("fechaFin")Date fechaFin);

    @Query(value = "SELECT count(ia) FROM IaImputacionesActividad ia WHERE ia.idProyecto = :idProyecto " +
            "AND ia.empleado.idPuesto IN :puestosAnalysts")
    boolean areAnalystsInProject(@Param("puestosAnalysts") List<Integer> puestosAnalysts, @Param("idProyecto") Integer idProyecto);

}
