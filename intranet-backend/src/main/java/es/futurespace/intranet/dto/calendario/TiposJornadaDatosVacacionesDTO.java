package es.futurespace.intranet.dto.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import lombok.Data;

import java.util.List;

@Data
public class TiposJornadaDatosVacacionesDTO {

    private CaCalendariosVacaciones datosVacaciones;

    private List<CaTiposJornadas> tiposJornadasList;
}
