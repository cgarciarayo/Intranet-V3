package es.futurespace.intranet.service.solicitudes;

import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import javax.mail.MessagingException;
import java.util.List;

public interface SolicitudesService {

    List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoPendienteValidar() throws IntranetException;

    Page<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByManager(Pageable pageable) throws IntranetException;

    Page<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByFechaAlta(Pageable pageable) throws IntranetException;

    void validarSolicitudSobreesfuerzo(EmDiasSobreesfuerzo solicitudSobreesfuerzo, String motivoRechazo) throws IntranetException;

    void saveSobreesfuerzo(EmDiasSobreesfuerzo emDiasSobreesfuerzo) throws IntranetException;
}
