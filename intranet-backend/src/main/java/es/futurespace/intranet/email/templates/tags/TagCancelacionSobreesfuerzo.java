package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCancelacionSobreesfuerzo extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CANCELA_SOBREESFUERZO;

    public TagCancelacionSobreesfuerzo(String body) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.CANCELACION_SOBREESFUERZO.getValue(), body);
    }
}