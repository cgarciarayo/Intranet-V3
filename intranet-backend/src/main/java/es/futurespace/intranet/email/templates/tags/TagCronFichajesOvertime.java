package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronFichajesOvertime extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_FICHAJES_OVERTIME;

    public TagCronFichajesOvertime(String tiempo, String fechaLimite, String empleado) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.TIEMPO_FICHAJE.getValue(), tiempo);
        tags.put(MailTags.FECHA.getValue(), fechaLimite);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }
}