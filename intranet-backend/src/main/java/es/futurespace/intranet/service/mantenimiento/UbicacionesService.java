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


}
