package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagJustificanteAlta extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.JUSTIFICANTE_SOLICITUD_EMPLEADO;
    public TagJustificanteAlta(String empleado, String periodo){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.PERMISO_PERIODO.getValue(), periodo);
    }
}
