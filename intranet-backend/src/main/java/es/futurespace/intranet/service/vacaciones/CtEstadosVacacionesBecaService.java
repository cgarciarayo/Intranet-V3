package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;

import java.util.List;

public interface CtEstadosVacacionesBecaService {

    List<CtEstadosVacaciones> todos();

    CtEstadosVacaciones porId(int id);

    CtEstadosVacaciones crearNuevo(CtEstadosVacaciones estadoNuevo);

    CtEstadosVacaciones modificarEstado(int id, CtEstadosVacaciones modificado);
}
