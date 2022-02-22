package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesRechazada extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_RECHAZADA;
    public TagSolicitudVacacionesRechazada(String body){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.SOLICITUD_VACACIONES_RECHAZADA.getValue(), body);
    }
}