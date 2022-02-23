package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronVacaciones extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_VACACIONES;
    public TagCronVacaciones(String body, String subject){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.CUERPO_CRON_VACACIONES.getValue(), body);
        tags.put(MailTags.ASUNTO_CRON_VACACIONES.getValue(), subject);
    }
}