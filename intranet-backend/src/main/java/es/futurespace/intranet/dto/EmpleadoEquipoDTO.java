package es.futurespace.intranet.dto;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import lombok.Data;

@Data
public class EmpleadoEquipoDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private CtOficinas oficina;

    private CtPuestos puesto;

    private String fechaInicio;

    private String fechaFin;

    private Integer dedicacion;
}
