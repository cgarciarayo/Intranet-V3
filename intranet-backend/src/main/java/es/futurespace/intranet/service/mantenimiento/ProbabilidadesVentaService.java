package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface ProbabilidadesVentaService {
    List<CtProbabilidadesVenta> getAllProbabilidadesVenta(String userLoggedIn, boolean soloActivos);

    CtProbabilidadesVenta getProbabilidadesVenta(String userLoggedIn, Integer idProbabilidadesVenta) throws IntranetException;

    CtProbabilidadesVenta createProbabilidadesVenta(String userLoggedIn, CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException;

    CtProbabilidadesVenta updateProbabilidadesVenta(String userLoggedIn, CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException;

    CtProbabilidadesVenta bajaProbabilidadesVenta(String userLoggedIn, Integer idProbabilidadesVenta) throws IntranetException;

    CtProbabilidadesVenta activarProbabilidadesVenta(CtProbabilidadesVenta ctProbabilidadesVenta, String userLoggedIn) throws IntranetException;

}
