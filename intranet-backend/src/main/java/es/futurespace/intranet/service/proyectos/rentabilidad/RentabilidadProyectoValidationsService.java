package es.futurespace.intranet.service.proyectos.rentabilidad;
import es.futurespace.intranet.dto.proyectos.RentabilidadDTO;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.entity.proyectos.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface RentabilidadProyectoValidationsService {

    /** Metodo que valida los datos de la tabla de datos de ejecucion */
     void validarEjecuacioRentabilidad(List<RentabilidadDTO> tablaEjecucion, Proyecto proyecto, String trid) throws IntranetException;

    /** Validar  ofertas de rentabilidad */
     void validarOfertaRentabilidad (List<RentabilidadDTO> tablaOferta, RtEstadosRentabilidad estadosRentabilidad, Proyecto proyecto, String trid) throws IntranetException;

    /** Valida la tabla de estados de rentabilidad */
     void validarEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad, Proyecto proyecto, String trid) throws IntranetException;
}
