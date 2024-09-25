package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagRechazoSolicitudPermiso extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.RECHAZO_SOLICITUD_PERMISO;
    public TagRechazoSolicitudPermiso(String empleado, String tipoPermiso, String periodo, String motivo ){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(),empleado );
        tags.put(MailTags.MOTIVO_RECHAZO.getValue(), motivo);
        tags.put(MailTags.TIPO_PERMISO.getValue(),tipoPermiso);
        tags.put(MailTags.PERMISO_PERIODO.getValue(),periodo);
    }
}
