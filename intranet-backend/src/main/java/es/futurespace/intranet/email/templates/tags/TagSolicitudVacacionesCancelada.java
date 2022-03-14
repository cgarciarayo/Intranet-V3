package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesCancelada extends MailTagBuilder{

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_CANCELADA;
    public TagSolicitudVacacionesCancelada(String body){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.CANCELA_VACACIONES.getValue(), body);

    }
}
