package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesValidadaByManager extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_VALIDADA_POR_MANAGER;

    public TagSolicitudVacacionesValidadaByManager(String manager, String periodos, String empleado) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.MANAGER.getValue(), manager);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }
}