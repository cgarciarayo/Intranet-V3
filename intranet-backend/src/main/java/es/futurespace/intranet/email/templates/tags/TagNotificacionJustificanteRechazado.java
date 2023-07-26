package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagNotificacionJustificanteRechazado extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.JUSTIFICANTE_RECHAZADO;
    public TagNotificacionJustificanteRechazado(String empleado,String periodo,String motivo){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.PERMISO_PERIODO.getValue(), periodo);
        tags.put(MailTags.MOTIVO_RECHAZO.getValue(), motivo);
    }
}
