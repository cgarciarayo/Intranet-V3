package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudSobreesfuerzoValidada extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_SOBREESFUERZO_VALIDADA;

    public TagSolicitudSobreesfuerzoValidada(String manager, String empleado, String dias) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.MANAGER.getValue(), manager);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.DIAS_SOBREESFUERZO.getValue(), dias);
    }
}
