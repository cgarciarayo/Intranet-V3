package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesRechazadaByManagerPL extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_RECHAZADA_POR_MANAGER_PL;

    public TagSolicitudVacacionesRechazadaByManagerPL(String empleado, String proyecto, String periodos, String manager, String rechazo) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.PROYECTO_ID_NOMBRE.getValue(), proyecto);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
        tags.put(MailTags.MANAGER.getValue(), manager);
        tags.put(MailTags.RECHAZO_ARGUMENTO.getValue(), rechazo);
    }
}