package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAlarmaProyecto extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.ALARMA_PROYECTO;


    public TagAlarmaProyecto(String subject, String body) {
        super(HTML_FILE_ENUM);

        tags.put(MailTags.ASUNTO_ALARMA_PROYECTO.getValue(), subject);
        tags.put(MailTags.CUERPO_ALARMA_PROYECTO.getValue(), body);
    }
}
