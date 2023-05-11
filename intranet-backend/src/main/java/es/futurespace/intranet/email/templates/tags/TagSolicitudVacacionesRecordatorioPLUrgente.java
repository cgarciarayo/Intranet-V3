package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesRecordatorioPLUrgente extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_RECORDATORIO_PL_URGENTE;

    public TagSolicitudVacacionesRecordatorioPLUrgente(String empleado, String proyecto, String periodos, String url) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.PROYECTO_ID_NOMBRE.getValue(), proyecto);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
        tags.put(MailTags.URL_ENV.getValue(), url);
    }
}