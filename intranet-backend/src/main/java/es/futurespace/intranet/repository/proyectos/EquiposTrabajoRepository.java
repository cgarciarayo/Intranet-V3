package es.futurespace.intranet.repository.proyectos;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    @Query(value = "SELECT new EmEmpleados(pe.empleado.idCiaEmpleado, pe.empleado.nombre, pe.empleado.primerApellido, " +
            "pe.empleado.segundoApellido, pe.empleado.email, pe.empleado.oficina, pe.empleado.puesto) " +
            "FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto = :idProyecto")
    List<EmEmpleados> getEmpleadosDelProyectoById(@Param("idProyecto") Integer idProyecto);

    @Query(value= "SELECT pr FROM PrEquiposTrabajo pr WHERE pr.idProyecto = :idProyecto")
    List <PrEquiposTrabajo> getEquiposTrabajoById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT DISTINCT pe.proyecto.idProyecto FROM PrEquiposTrabajo pe " +
            "GROUP BY pe.proyecto.idProyecto HAVING count(pe.empleado.idEmpleado)>1")
    List<Integer> getCountEmpleadosProyecto();

    @Query(value = "SELECT pe.empleado.idCiaEmpleado FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto = :idProyecto")
    List<Integer> getIdCiaEmpleadosById(@Param("idProyecto") Integer idProyecto);

    //Query para seleccionar todos los ids de los empleados asignados a una lista de proyectos, sin duplicados
    @Query(value = "SELECT DISTINCT pe.empleado.idCiaEmpleado FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto IN :projectsIds")
    List<Integer> getEmployeesIdsByProjectsIds(@Param("projectsIds")List<Integer>  projectsIds);

    //Query para seleccionar todos los los empleados asignados a una lista de proyectos, sin duplicados
    @Query(value = "SELECT DISTINCT pe.empleado FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto IN :projectsIds")
    List<EmEmpleados> getEmployeesByProjectsIds(@Param("projectsIds")List<Integer>  projectsIds);

    @Query(value = "SELECT pe FROM PrEquiposTrabajo pe WHERE pe.idCiaEmpleado = :idCiaEmpleado " +
            "and pe.idProyecto = :idProyecto")
    PrEquiposTrabajo findByIdCiaEmpleadoAndIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                      @Param("idProyecto") Integer idProyecto);

    @Query("SELECT pr FROM PrProyectos pr JOIN PrEquiposTrabajo et ON pr.idProyecto = et.idProyecto WHERE et.idCiaEmpleado = :idCiaEmpleado AND pr.fechaInicio <= :fechaInicio AND pr.fechaFin > current_date")
    List<PrProyectos> findProjectsByIdCiaEmpleadoAndDate(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("fechaInicio") Date fechaInicio);


    @Modifying
    @Query("DELETE FROM PrEquiposTrabajo pe WHERE pe.idCiaEmpleado = :idCiaEmpleado AND pe.idProyecto = :idProyecto")
    void deleteByIdCiaEmpleadoAndIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);
    //---------NO REVISADO-------//

    @Query(value = "SELECT COUNT(pe) FROM PrEquiposTrabajo pe WHERE pe.empleado.idPuesto IN :puestosAnalysts AND pe.proyecto.idProyecto = :idProyecto")
    boolean areAnalystsInProject(@Param("puestosAnalysts") List<Integer> puestosAnalysts, @Param("idProyecto") Integer idProyecto);

    @Modifying
    @Query(value = "UPDATE PrEquiposTrabajo pe SET pe.fechaInicio = :fechaInicio, pe.fechaFin = :fechaFin WHERE pe.idCiaEmpleado = :idCiaEmpleado AND pe.idProyecto = :idProyecto")
    void updateFechasEquipoTrabajo(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);
}
