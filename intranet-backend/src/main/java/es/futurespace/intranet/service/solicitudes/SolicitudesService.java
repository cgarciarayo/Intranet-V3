package es.futurespace.intranet.service.solicitudes;

import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface SolicitudesService {

    List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoPendienteValidar() throws IntranetException;

    List<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByManager() throws IntranetException;

    List<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByFechaAlta() throws IntranetException;

    void validarSolicitudSobreesfuerzo(EmDiasSobreesfuerzo solicitudSobreesfuerzo) throws IntranetException;

    void save(EmDiasSobreesfuerzo emDiasSobreesfuerzo) throws IntranetException;
}
