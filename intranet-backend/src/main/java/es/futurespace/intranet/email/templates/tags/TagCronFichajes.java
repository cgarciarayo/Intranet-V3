package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronFichajes extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_FICHAJES;
    public TagCronFichajes(String body, String subject){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.CUERPO_CRON_FICHAJES.getValue(), body);
        tags.put(MailTags.ASUNTO_CRON_FICHAJES.getValue(), subject);
    }
}