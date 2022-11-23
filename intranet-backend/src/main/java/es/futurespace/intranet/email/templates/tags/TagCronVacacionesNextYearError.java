package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronVacacionesNextYearError extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_VACACIONES_NEXT_YEAR_ERROR;

    public TagCronVacacionesNextYearError() {
        super(HTML_FILE_ENUM);
    }
}