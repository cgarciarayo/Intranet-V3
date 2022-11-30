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

    public EmpleadoManagerSelectorDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String nombreCompletoMan) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.manNombre = nombreCompletoMan;
    }

    public EmpleadoManagerSelectorDTO(){

    }
}