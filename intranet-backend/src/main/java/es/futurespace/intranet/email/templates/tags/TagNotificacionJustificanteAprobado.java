package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagNotificacionJustificanteAprobado extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.JUSTIFICANTE_APROBADO;
    public TagNotificacionJustificanteAprobado(String empleado,String periodo){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.PERMISO_PERIODO.getValue(), periodo);
    }
}
