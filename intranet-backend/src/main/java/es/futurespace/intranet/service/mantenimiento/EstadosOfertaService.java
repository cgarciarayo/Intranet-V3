package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import java.util.List;

public interface EstadosOfertaService {

    /* Devuelve una lista con todos los estados de oferta */
    List<CtEstadosOferta> getAllEstadosOferta();

    /* Devuelve una lista con los estados de oferta activos */
    List<CtEstadosOferta> getAllEstadosOfertaActivas() throws IntranetException;

    List<CtEstadosOferta> getAllEstadosOfertaAlta() throws IntranetException;

    /* Devuelve estado de oferta con el idEstadoOferta asociado */
    CtEstadosOferta getEstadoOfertaById(Integer idEstadoOferta) throws IntranetException;

    /* Devuelve el estado de oferta con el nombre asociado */
    CtEstadosOferta getEstadoOfertaByName(String nombre) throws IntranetException;

    /* Crea un estado de oferta con los datos del objeto tipoDesarrolo */
    CtEstadosOferta createEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException;

    /* Actualiza el estado de oferta asociado al objeto estadoOferta  */
    CtEstadosOferta updateEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException;

    /* Da de baja el estado de oferta asociado al objeto estadoOferta  */
    CtEstadosOferta bajaEstadosOferta(Integer idEstadoOferta) throws IntranetException;

    /* Da de alta el estado de oferta asociado al objeto estadoOferta  */
    CtEstadosOferta activarEstadosOferta(CtEstadosOferta estadoOferta) throws IntranetException;
}