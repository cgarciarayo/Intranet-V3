package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagRecordatorioIAViernes extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.RECORDATORIO_RELLENAR_IA_VIERNES;

    public TagRecordatorioIAViernes(String url) {

        super(HTML_FILE_ENUM);
        tags.put(MailTags.URL_ENV.getValue(), url);
    }
}
