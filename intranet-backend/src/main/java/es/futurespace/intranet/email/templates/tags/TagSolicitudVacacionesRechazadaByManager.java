package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesRechazadaByManager extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_RECHAZADA_POR_MANAGER;

    public TagSolicitudVacacionesRechazadaByManager(String manager, String periodos, String rechazo, String empleado) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.MANAGER.getValue(), manager);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
        tags.put(MailTags.RECHAZO_ARGUMENTO.getValue(), rechazo);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }
}