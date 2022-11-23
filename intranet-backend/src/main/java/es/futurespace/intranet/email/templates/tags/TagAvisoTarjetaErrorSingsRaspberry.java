package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAvisoTarjetaErrorSingsRaspberry extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.AVISO_TARJETAS_ERROR_SIGNS_RASPBERRY;

    public TagAvisoTarjetaErrorSingsRaspberry(String error) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.ERROR_TARJETA.getValue(), error);
    }
}