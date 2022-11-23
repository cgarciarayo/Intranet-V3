package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAvisoTarjetaErrorCardsMatch extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.AVISO_TARJETAS_ERROR_CARDS_MATCH;

    public TagAvisoTarjetaErrorCardsMatch(String error) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.ERROR_TARJETA.getValue(), error);
    }
}