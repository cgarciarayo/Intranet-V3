package es.futurespace.intranet.dto.mantenimiento;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Clase DTO de empleado utilizado en el selector
 */
@Data
public class EmpleadoManagerSelectorDTO {

    /**
     * Número de identificación del empleado
     */
    private Integer idCiaEmpleado;

    /**
     * Nombre del empleado
     */
    private String nombre;

    /**
     * Primer apellido del empleado
     */
    private String primerApellido;

    /**
     * Segundo apellido del empleado
     */
    private String segundoApellido;

    /**
     * Número de identificación del manager
     */
    private Integer idCiaManager;

    /**
     * Nombre del manager
     */
    private String manNombre;

    /**
     * Primer apellido del manager
     */
    private String manPrimerApellido;

}