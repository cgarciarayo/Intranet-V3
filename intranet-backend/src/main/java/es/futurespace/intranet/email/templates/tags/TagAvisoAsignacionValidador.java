package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAvisoAsignacionValidador extends MailTagBuilder{

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.AVISO_ASIGNACION_VALIDADOR;
    public TagAvisoAsignacionValidador(String subject, String body){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.ASUNTO_AVISO_ASIGNACION_VALIDADOR.getValue(), subject);
        tags.put(MailTags.CUERPO_AVISO_ASIGNACION_VALIDADOR.getValue(), body);
    }
}