package es.futurespace.intranet.repository.proyectos;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.sql.Date;
import java.util.List;


@Repository
@Transactional
public interface EquiposTrabajoRepository extends JpaRepository<PrEquiposTrabajo, Long> {

    @Query(value = "SELECT pe FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto in :idProyecto")
    List<PrEquiposTrabajo> findById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT pe FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto in :idProyecto")
    List<PrEquiposTrabajo> findById(@Param("idProyecto") List<Integer> idProyecto);

    @Query(value = "SELECT pe.empleado FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto = :idProyecto")
    List<EmEmpleados> getEmpleadosDelProyectoById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT DISTINCT pe.proyecto.idProyecto FROM PrEquiposTrabajo pe " +
            "GROUP BY pe.proyecto.idProyecto HAVING count(pe.empleado.idEmpleado)>1")
    List<Integer> getCountEmpleadosProyecto();

    @Query(value = "SELECT pe.empleado.idEmpleado FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto = :idProyecto")
    List<Integer> getIdCiaEmpleadosById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT pe FROM PrEquiposTrabajo pe WHERE pe.empleado.idCiaEmpleado = :idCiaEmpleado " +
            "and pe.proyecto.idProyecto = :idProyecto ")
    PrEquiposTrabajo findByIdEmpleadoAndIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                   @Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT pe.proyecto.idProyecto FROM PrEquiposTrabajo pe WHERE pe.empleado.idCiaEmpleado = :idCiaEmpleado AND pe.fechaInicio > :fechaInicio ORDER BY pe.proyecto.idProyecto DESC")
    List<Integer> findIdProjectByIdEmpleadoAndDate(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("fechaInicio") Date fechaInicio);

    @Query("SELECT pe.proyecto FROM PrEquiposTrabajo pe WHERE pe.empleado.idCiaEmpleado = :idCiaEmpleado AND pe.fechaInicio <= :fechaInicio AND pe.fechaFin > current_date")
    List<PrProyectos> findProjectsByIdEmpleadoAndDate(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("fechaInicio") Date fechaInicio);

    @Query(value="SELECT et.empleado.idCiaEmpleado FROM PrEquiposTrabajo  et WHERE et.proyecto.idProyecto in:idProyecto " +
            "AND et.fechaInicio in :fechaInicio AND et.fechaFin in:fechaFin ")
    List<Integer> findIdCiaempleadoInProyectoWithFInicioAndFFin(@Param("idProyecto") Integer idProyecto,
                                                                @Param("fechaInicio") Date fechaInicio,
                                                                @Param("fechaFin") Date fechaFin);

    @Query(value = "SELECT new PrEquiposTrabajo (et.idEquipoTrabajo, et.empleado, et.fechaInicio, et.fechaFin, et.dedicacion) " +
            "FROM PrEquiposTrabajo et WHERE et.idProyecto = :idProyecto AND et.fechaFin > current_date ")
    List<PrEquiposTrabajo> findActiveEquipoTrabajoByIdProyecto(@Param("idProyecto") Integer idProyecto);

    //---------NO REVISADO-------//

    @Query(value = "SELECT COUNT(pe) FROM PrEquiposTrabajo pe WHERE pe.empleado.idPuesto IN :puestosAnalysts AND pe.proyecto.idProyecto = :idProyecto")
   boolean areAnalystsInProject(@Param("puestosAnalysts") List<Integer> puestosAnalysts, @Param("idProyecto") Integer idProyecto);
}
