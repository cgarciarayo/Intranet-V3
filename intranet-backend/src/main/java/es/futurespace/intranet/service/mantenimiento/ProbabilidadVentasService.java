package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadVentas;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface ProbabilidadVentasService {
    public List<CtProbabilidadVentas> getAllProbabilidadVentas(String userLoggedIn, boolean soloActivos);

    public CtProbabilidadVentas getProbabilidadVentas(String userLoggedIn, Integer idProbabilidadVentas) throws IntranetException;

    public CtProbabilidadVentas createProbabilidadVentas(String userLoggedIn, CtProbabilidadVentas ctProbabilidadVentas) throws IntranetException;

    public CtProbabilidadVentas updateProbabilidadVentas(String userLoggedIn, CtProbabilidadVentas ctProbabilidadVentas) throws IntranetException;

    public CtProbabilidadVentas bajaProbabilidadVentas(String userLoggedIn, Integer idProbabilidadVentas) throws IntranetException;

    public void validateProbabilidad(String userLoggedIn, Integer probabilidad) throws IntranetException;

    public void validateId(String userLoggedIn, Integer idProbabilidadVentas) throws IntranetException;
}
