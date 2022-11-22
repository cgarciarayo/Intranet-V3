package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.util.List;

@Data
public class EstadoValidacionManagerDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private List<EmpleadoPeriodoDTO> empleados;
}
