package es.futurespace.intranet.service.proyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.Mail;

import java.sql.Date;
import java.util.List;

/** Interfaz que contiene los metodos de la interfaz ProyectosEmpleadosService (metodos relacionados con los equipos de trabajo de un proyecto) */
public interface EquiposTrabajoService {

    List<PrEquiposTrabajo> findByIds(List<Integer> idProyecto,String userLoggedIn) throws IntranetException;

    List<EmEmpleados> getEmpleadoPorProyecto(Integer idProyecto,String userLoggedIn) throws IntranetException;

    List<Integer> empleadosProyectoIdOnly();

    List<Integer> getIdByIdEmpleadosDelProyecto(Integer idProyecto,String userLoggedIn) throws IntranetException;

    void saveEquipoTrabajo(List<EmEmpleados> empleadosList, Integer idProyecto) throws IntranetException;

    List<Mail> updateEquipoTrabajo(List<EmEmpleados> empleadosList, Integer idProyecto) throws IntranetException;

    List<EmEmpleados> getEmpleadosNoHanImputadoAlProyecto (Integer idProyecto , Date fechaInicio,Date fechaFin, String userLoggedIn) throws IntranetException;

    List<Integer> findByIdEmpleado(Integer userLoggedIn, Date valueOf);

    /* Obtiene la lista de proyectos en los que se encuentra el empleado a partir de la fecha dada */
    List<PrProyectos> getAllProjectsAssignedEmployeeSinceDate(Integer idCiaEmpleado, Date fechaInicio) throws IntranetException;

}
