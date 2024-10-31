package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesRechazadaByPL extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_RECHAZADA_POR_PL;

    public TagSolicitudVacacionesRechazadaByPL(String pl, String periodos, String rechazo, String empleado) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.PL.getValue(), pl);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
        tags.put(MailTags.RECHAZO_ARGUMENTO.getValue(), rechazo);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }
}