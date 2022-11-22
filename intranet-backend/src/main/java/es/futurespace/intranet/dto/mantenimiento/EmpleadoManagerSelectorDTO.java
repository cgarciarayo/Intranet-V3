package es.futurespace.intranet.dto.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

@Data
public class EmpleadoManagerSelectorDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private Integer idCiaManager;

    private String manNombre;

    private String manPrimerApellido;

    public EmpleadoManagerSelectorDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, EmEmpleados manager) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.idCiaManager = manager != null ? manager.getIdCiaEmpleado() : null;
        this.manNombre = manager != null ? manager.getNombre() : null;
        this.manPrimerApellido = manager != null ? manager.getPrimerApellido() : null;
    }
}
