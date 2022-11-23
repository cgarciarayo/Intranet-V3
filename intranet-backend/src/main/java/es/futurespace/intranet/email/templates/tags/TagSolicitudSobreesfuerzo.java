package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudSobreesfuerzo extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_SOBREESFUERZO;

    public TagSolicitudSobreesfuerzo(String body) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.SOLICITUD_SOBREESFUERZO.getValue(), body);
    }
}
