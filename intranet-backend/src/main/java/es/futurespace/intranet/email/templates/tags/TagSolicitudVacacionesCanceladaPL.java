package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesCanceladaPL extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_CANCELADA_PL;

    public TagSolicitudVacacionesCanceladaPL(String empleado, String proyectos, String periodos) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.PROYECTO_ID_NOMBRE.getValue(), proyectos);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
    }
}
