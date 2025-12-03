package es.futurespace.intranet.utils.empleados;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.utils.DateUtil;

/**
 * Clase de utilidad relativa a los servicios de empleados.
 */
public class EmpleadosUtil {

    private EmpleadosUtil() {}

    /**
     * Método de utilidad que genera un objeto del tipo EmpleadoManagerSelectorDTO a partir
     * de un objeto del tipo EmEmpleados
     *
     * @param emEmpleados Objeto de tipo EmEmpleados
     * @return Objeto de tipo EmpleadoManagerSelectorDTO
     */
    public static EmpleadoManagerSelectorDTO generarEmpleadoManagerSelectorDTO(EmEmpleados emEmpleados) {
        EmpleadoManagerSelectorDTO empleadoManagerSelectorDTO = new EmpleadoManagerSelectorDTO();
        empleadoManagerSelectorDTO.setIdCiaEmpleado(emEmpleados.getIdCiaEmpleado());
        empleadoManagerSelectorDTO.setNombre(emEmpleados.getNombre());
        empleadoManagerSelectorDTO.setPrimerApellido(emEmpleados.getPrimerApellido());
        empleadoManagerSelectorDTO.setSegundoApellido(emEmpleados.getSegundoApellido());

        if (emEmpleados.getManager() != null) {
            empleadoManagerSelectorDTO.setIdCiaManager(emEmpleados.getManager().getIdCiaEmpleado());
            empleadoManagerSelectorDTO.setManNombre(emEmpleados.getManager().getNombre());
            empleadoManagerSelectorDTO.setManPrimerApellido(emEmpleados.getManager().getPrimerApellido());
        }

        return empleadoManagerSelectorDTO;
    }

    public static EmpleadosDTO generarEmpleadosDTO (EmEmpleados emEmpleados){
        EmpleadosDTO empleadosDTO = new EmpleadosDTO();
        empleadosDTO.setIdCiaEmpleado(emEmpleados.getIdCiaEmpleado());
        empleadosDTO.setNombre(emEmpleados.getNombre());
        empleadosDTO.setPrimerApellido(emEmpleados.getPrimerApellido());
        empleadosDTO.setSegundoApellido(emEmpleados.getSegundoApellido());
        empleadosDTO.setEmail(emEmpleados.getEmail());
        empleadosDTO.setRoles(emEmpleados.getRoles());
        empleadosDTO.setOficina(emEmpleados.getOficina());
        empleadosDTO.setPuesto(emEmpleados.getPuesto());
        empleadosDTO.setFechaBajaCia(emEmpleados.getFechaBajaCia());

        return empleadosDTO;
    }

    public static EmpleadoEquipoDTO generarEmpleadoEquipoDTODesdePrEquiposTrabajo (PrEquiposTrabajo prEquiposTrabajo){
        EmpleadoEquipoDTO empleadoEquipoDTO = new EmpleadoEquipoDTO();
        empleadoEquipoDTO.setIdCiaEmpleado(prEquiposTrabajo.getIdCiaEmpleado());
        empleadoEquipoDTO.setNombre(prEquiposTrabajo.getEmpleado().getNombre());
        empleadoEquipoDTO.setPrimerApellido(prEquiposTrabajo.getEmpleado().getPrimerApellido());
        empleadoEquipoDTO.setSegundoApellido(prEquiposTrabajo.getEmpleado().getSegundoApellido());
        empleadoEquipoDTO.setOficina(prEquiposTrabajo.getEmpleado().getOficina());
        empleadoEquipoDTO.setPuesto(prEquiposTrabajo.getEmpleado().getPuesto());
        empleadoEquipoDTO.setFechaAlta(prEquiposTrabajo.getFechaAlta());
        empleadoEquipoDTO.setIdEquipoTrabajo(prEquiposTrabajo.getIdEquipoTrabajo());
        empleadoEquipoDTO.setFechaInicio(prEquiposTrabajo.getFechaInicio() != null ? DateUtil.formatDate(prEquiposTrabajo.getFechaInicio()) : "");
        //Modificación: si el empleado está dado de baja en la empresa se pondrá dicha fecha como "fecha fin", si no es así, se pondrá la de fin...
        //...y para cubrir la casuística errónea de que el RT no tenga "fecha fin", en el caso de que ésta sea Null, se pondrá la "fecha fin"...
        //...del Proyecto.
        if(prEquiposTrabajo.getFechaFin() == null)
        {
            prEquiposTrabajo.setFechaFin(prEquiposTrabajo.getProyecto().getFechaFin());
        }
        empleadoEquipoDTO.setFechaFin(prEquiposTrabajo.getEmpleado().getFechaBajaCia() != null ? DateUtil.formatDate(prEquiposTrabajo.getEmpleado().getFechaBajaCia()) : DateUtil.formatDate(prEquiposTrabajo.getFechaFin()));
        empleadoEquipoDTO.setDedicacion(prEquiposTrabajo.getDedicacion());
        empleadoEquipoDTO.setEstado(prEquiposTrabajo.getEstado());

        return empleadoEquipoDTO;
    }

    public static EmpleadoEquipoDTO generarEmpleadoEquipoDTODesdeEmEmpleados (EmEmpleados prEquiposTrabajo){
        EmpleadoEquipoDTO empleadoEquipoDTO = new EmpleadoEquipoDTO();
        empleadoEquipoDTO.setIdCiaEmpleado(prEquiposTrabajo.getIdCiaEmpleado());
        empleadoEquipoDTO.setNombre(prEquiposTrabajo.getNombre());
        empleadoEquipoDTO.setPrimerApellido(prEquiposTrabajo.getPrimerApellido());
        empleadoEquipoDTO.setSegundoApellido(prEquiposTrabajo.getSegundoApellido());
        empleadoEquipoDTO.setOficina(prEquiposTrabajo.getOficina());
        empleadoEquipoDTO.setPuesto(prEquiposTrabajo.getPuesto());

        return empleadoEquipoDTO;
    }
}