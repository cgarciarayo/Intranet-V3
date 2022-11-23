package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface UbicacionesService {

    /**
     * Metodo que devuelve un DTO que contiene listas de paises y provincias
     *
     * @return UbicacionesDTO DTO con listas las listas
     * @throws IntranetException IntranetException
     */
    UbicacionesDTO getUbicaciones() throws IntranetException;

    /**
     * Metodo que devuelve una lista con paises
     *
     * @return List<CtPaises> lista con todos los paises
     * @throws IntranetException IntranetException
     */
    List<CtPaises> getPaises() throws IntranetException;

    /**
     * Metodo que devuelve una lista con las provincias de España
     *
     * @return List<CtProvincias> Lista con todas las provincias de España
     * @throws IntranetException IntranetException
     */
    List<CtProvincias> getProvincias() throws IntranetException;


}
