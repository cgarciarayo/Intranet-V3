package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronFichajesCutOffManager extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_FICHAJES_CUT_OFF_MANAGER;

    public TagCronFichajesCutOffManager(String empleado, String idCia, String tiempo, String fechaLimite, String manager) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.CIA_EMPLEADO.getValue(), idCia);
        tags.put(MailTags.TIEMPO_FICHAJE.getValue(), tiempo);
        tags.put(MailTags.FECHA.getValue(), fechaLimite);
        tags.put(MailTags.MANAGER.getValue(), manager);
    }
}