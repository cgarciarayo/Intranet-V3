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

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private CtOficinas oficina;

    private CtPuestos puesto;

    @NotNull
    private String fechaInicio;

    @NotNull
    private String fechaFin;

    @NotNull
    private Integer dedicacion;
}
