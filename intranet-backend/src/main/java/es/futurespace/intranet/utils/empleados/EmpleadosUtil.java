package es.futurespace.intranet.utils.empleados;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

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

        return empleadosDTO;
    }
}
