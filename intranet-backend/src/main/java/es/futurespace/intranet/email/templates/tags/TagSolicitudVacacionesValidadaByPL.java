package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudVacacionesValidadaByPL extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_VACACIONES_VALIDADA_POR_PL;

    public TagSolicitudVacacionesValidadaByPL(String pl, String periodos, String empleado) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.PL.getValue(), pl);
        tags.put(MailTags.VACACIONES_PERIODOS.getValue(), periodos);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }

}
