package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface ProbabilidadesVentaService {
    public List<CtProbabilidadesVenta> getAllProbabilidadesVenta(String userLoggedIn, boolean soloActivos);

    public CtProbabilidadesVenta getProbabilidadesVenta(String userLoggedIn, Integer idProbabilidadesVenta) throws IntranetException;

    public CtProbabilidadesVenta createProbabilidadesVenta(String userLoggedIn, CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException;

    public CtProbabilidadesVenta updateProbabilidadesVenta(String userLoggedIn, CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException;

    public CtProbabilidadesVenta bajaProbabilidadesVenta(String userLoggedIn, Integer idProbabilidadesVenta) throws IntranetException;
}
