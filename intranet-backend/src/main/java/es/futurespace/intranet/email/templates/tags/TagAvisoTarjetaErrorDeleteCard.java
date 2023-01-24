package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAvisoTarjetaErrorDeleteCard extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.AVISO_TARJETAS_ERROR_DELETE_CARD;

    public TagAvisoTarjetaErrorDeleteCard(String idCia, String moduloFichaje) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.CIA_EMPLEADO.getValue(), idCia);
        tags.put(MailTags.MODULO_FICHAJE.getValue(), moduloFichaje);
    }
}