package es.futurespace.intranet.service.solicitudes;

import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jakarta.mail.MessagingException;
import java.util.List;

public interface SolicitudesService {

    List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoValidadas() throws IntranetException;
    List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoPendienteValidar() throws IntranetException;

    Page<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByManager(Pageable pageable, String textFilter) throws IntranetException;

    Page<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByAdmin(Pageable pageable, String textFilter) throws IntranetException;

    void validarSolicitudSobreesfuerzo(EmDiasSobreesfuerzo solicitudSobreesfuerzo, String motivoRechazo) throws IntranetException, MessagingException;

    void saveSolicitudSobreesfuerzo(EmDiasSobreesfuerzo emDiasSobreesfuerzo) throws IntranetException, MessagingException;
}
