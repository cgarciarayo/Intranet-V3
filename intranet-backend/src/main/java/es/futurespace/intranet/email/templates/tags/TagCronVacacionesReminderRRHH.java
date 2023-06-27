package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronVacacionesReminderRRHH extends MailTagBuilder{

    private static final HtmlFileEnum HTML_FILE_ENUM=HtmlFileEnum.CRON_VACACIONES_PENDIENTES_VALIDAR_RRHH;
    public TagCronVacacionesReminderRRHH(String url){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.URL_ENV.getValue(), url);

    }
}
