package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudPermisoAprobada extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_PERMISO_APROBADA;

    public TagSolicitudPermisoAprobada(String empleado,String periodo){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(),empleado);
        tags.put(MailTags.PERMISO_PERIODO.getValue(),periodo);
    }
}
