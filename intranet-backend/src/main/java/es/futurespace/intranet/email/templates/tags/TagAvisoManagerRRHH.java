package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAvisoManagerRRHH extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_PERMISO;
    public TagAvisoManagerRRHH(String empleado, String periodo, String tipoPermiso){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(),empleado );
        tags.put(MailTags.TIPO_PERMISO.getValue(),tipoPermiso);
        tags.put(MailTags.PERMISO_PERIODO.getValue(),periodo);
    }
}
