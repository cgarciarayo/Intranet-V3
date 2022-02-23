package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAvisoTarjetas extends MailTagBuilder{

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.AVISO_TARJETAS;
    public TagAvisoTarjetas(String subject, String body){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.ASUNTO_AVISO_TARJETAS.getValue(), subject);
        tags.put(MailTags.CUERPO_AVISO_TARJETAS.getValue(), body);
    }
}