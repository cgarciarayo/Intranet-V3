package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesCanceladaEmpleado extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_CANCELADA_EMPLEADO;

    public TagSolicitudVacacionesCanceladaEmpleado(String periodos, String empleado) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }
}
