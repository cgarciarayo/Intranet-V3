package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacaciones extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES;

    public TagSolicitudVacaciones(String empleado, String periodos, String url, String showActions) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.SHOW_ACTIONS.getValue(), showActions);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
        tags.put(MailTags.URL_ENV.getValue(), url);
    }
}
