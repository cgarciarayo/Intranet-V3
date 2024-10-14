package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesRechazadaByRRHHManager extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_RECHAZADA_POR_RRHH_MANAGER;

    public TagSolicitudVacacionesRechazadaByRRHHManager(String empleado, String periodos, String rechazo) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
        tags.put(MailTags.RECHAZO_ARGUMENTO.getValue(), rechazo);
    }
}