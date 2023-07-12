package es.futurespace.intranet.dto;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class EmpleadoEquipoDTO {

    @NotNull
    private Integer idCiaEmpleado;
    @NotBlank
    private String nombre;
    @NotBlank
    private String primerApellido;
    @NotBlank
    private String segundoApellido;

    private CtOficinas oficina;

    private CtPuestos puesto;

    @NotBlank
    private String fechaInicio;

    @NotBlank
    private String fechaFin;

    @NotNull
    private Integer dedicacion;
}
