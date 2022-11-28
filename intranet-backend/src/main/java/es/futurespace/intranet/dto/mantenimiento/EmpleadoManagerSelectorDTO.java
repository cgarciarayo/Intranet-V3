package es.futurespace.intranet.dto.mantenimiento;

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

}