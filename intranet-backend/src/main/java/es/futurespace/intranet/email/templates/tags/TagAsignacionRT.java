package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAsignacionRT extends MailTagBuilder{

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.PROYECTO_ASIGNACION_RT;
    public TagAsignacionRT(String asunto, String body){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.ASUNTO_PROYECTO_ASIGNACION_RT.getValue(), asunto);
        tags.put(MailTags.CUERPO_PROYECTO_ASIGNACION_RT.getValue(), body);
    }
}