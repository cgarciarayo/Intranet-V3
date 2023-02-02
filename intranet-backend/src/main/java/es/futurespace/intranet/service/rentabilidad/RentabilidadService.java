package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.exception.IntranetException;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;


public interface RentabilidadService {

    void saveEjecucionesAndUpdateRentabilidad(EjecucionesProyectoDTO ejecucionesProyectoDTO, Double valorOferta) throws IntranetException;

    void saveEstadosRentabilidadAndUpdateDistribucionesAndCostes(Integer idProyecto, Double valorOferta,
                                                                 Double rentabilidadInicial,
                                                                 Double rentabilidadMinimaObjetivo) throws IntranetException;

    BigDecimal ingresosMenosGastos(Integer idProyecto) throws IntranetException;

    void getProyectosHijosToUpdateProyectoPadre() throws IntranetException;

    void deleteEjecution(List<Date> meses, Integer idProyecto) throws IntranetException;

}