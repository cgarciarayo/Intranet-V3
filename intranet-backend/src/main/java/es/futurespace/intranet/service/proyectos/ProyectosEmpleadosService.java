package es.futurespace.intranet.service.proyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.ProyectosEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.Mail;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

/** Interfaz que contiene los metodos de la interfaz ProyectosEmpleadosService (metodos relacionados con los equipos de trabajo de un proyecto) */
public interface ProyectosEmpleadosService {

    /**
     * Obtener una lista de ProyectosEmpleados asignados al proyecto introducido por parametros
     * @param id - id del proyecto
     * @return*/
    Optional<ProyectosEmpleados> findById(Long id);

    /**
     * Obtener una lista de Empleado asignados al proyecto introducido por parametros
     * @param id - id del proyecto
     * @return*/
    List<EmEmpleados> getEmpleadoPorProyecto(Integer id);

    /**
     * Obtener una lista de ids de proyecto de proyectos con empleado asignado
     * */
    List<Long> empleadosProyectoIdOnly();

    /**
     * Obtener una lista de ids de empleados asignados al proyecto pasado por parametro
     * */
    List<Long> getIdByIdEmpleadosDelProyecto(Long id);

    /**
     * Obtener una lista de empleados asignados al proyecto por id de proyecto fecha de inicio y fin
     * */
    List<EmEmpleados> findByIdProyectoAndfInicioAndfFin(Long idProyecto, Date fInicio, Date fFin);

    /**
     * Metodo para asignar el equipo de trabajo a un proyecto
     * @param equipoTrabajo - equipo de trabajo
     * @param idProyecto - id de proyecto
     * @return correo a enviar
     */
    List<Mail> asignarEquipoTrabajo(List<String> equipoTrabajo, Integer idProyecto) throws IntranetException;

    /** Obtiene una lista de los empleados que no han imputado al proyecto
     * @param idProyecto  - ide de proyecto
     * @param  periodo - perido de imputacion
     * @return - Lista de empleados*/
    List<EmEmpleados> getEmpleadosNoHanImputadoAlProyecto (Long idProyecto , String periodo) throws IntranetException;

}
