package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.util.Set;

@Data
public class ProyectoPeriodoDTO {

    private Integer codigo;

    private String nombre;

    Set<PeriodoDTO> periodos;
}
