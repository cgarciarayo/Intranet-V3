package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.rentabilidad.CtTipoCalculoRentabilidadDTO;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface TipoCalculoRentabilidadService {

    /**
     * Método que devuelve una lista con todos los tipos de cálculo de rentabilidad almacenados en la base de datos
     *
     * @param idProyecto identificador del proyecto
     * @return Todos los tipos de cálculo de rentabilidad incluyendo su id y descripción
     */
    List<CtTipoCalculoRentabilidadDTO> getAllTipoCalculoRentabilidad(Integer idProyecto) throws IntranetException;


}
