package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronFichajesCutOff extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_FICHAJES_CUT_OFF;

    public TagCronFichajesCutOff(String tiempo, String fechaLimite, String empleado) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.TIEMPO_FICHAJE.getValue(), tiempo);
        tags.put(MailTags.FECHA.getValue(), fechaLimite);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }
}