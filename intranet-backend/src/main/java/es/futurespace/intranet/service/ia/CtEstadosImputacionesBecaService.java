package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;

import java.util.List;

public interface CtEstadosImputacionesBecaService {

    List<CtEstadosImputaciones> todas();

    CtEstadosImputaciones obtenerEstadoId(int id);

    CtEstadosImputaciones crearNueva(CtEstadosImputaciones nuevoEstado);

    CtEstadosImputaciones modificarEstado(int id, CtEstadosImputaciones modificada);
}
