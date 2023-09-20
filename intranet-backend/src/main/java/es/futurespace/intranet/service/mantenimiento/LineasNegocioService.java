package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Unidades de Ejecucion
 */
public interface LineasNegocioService {

    List<CtLineasNegocio> getAllLineasNegocio(Integer unidadEjecucion);

}
