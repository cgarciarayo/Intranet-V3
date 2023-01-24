package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudSobreesfuerzoRechazada extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_SOBREESFUERZO_RECHAZADA;

    public TagSolicitudSobreesfuerzoRechazada(String manager, String empleado, String dias, String rechazo) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.MANAGER.getValue(), manager);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.DIAS_SOBREESFUERZO.getValue(), dias);
        tags.put(MailTags.RECHAZO_ARGUMENTO.getValue(), rechazo);

    }
}
