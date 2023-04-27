package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronVacacionesNextYearReminder extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_VACACIONES_NEXT_YEAR_REMINDER;

    public TagCronVacacionesNextYearReminder(String url) {

        super(HTML_FILE_ENUM);
        tags.put(MailTags.URL_ENV.getValue(), url);
    }
}