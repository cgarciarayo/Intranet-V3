package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.util.List;

@Data
public class EstadoValidacionRTDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private List<ProyectoPeriodoDTO> proyectos;
}
