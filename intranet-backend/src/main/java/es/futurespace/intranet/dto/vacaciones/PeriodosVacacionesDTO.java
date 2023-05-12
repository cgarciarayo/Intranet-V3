package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PeriodosVacacionesDTO {
    private String nombre;
    private String primerApellido;
    private String segundoApellido;
    private Integer idCiaEmpleado;
    private Integer idSolicitudVacaciones;
    private CtEstadosVacaciones estadosVacaciones;
    private Integer periodos;
    private List<String> rtsPorValidar;
    private Date fechaInicioPeriodo;
    private Date fechaFinPeriodo;
}
