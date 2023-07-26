package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAvisoCambioEstadoPermiso extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.AVISO_CAMBIO_ESTADO_PERMISO;
    public TagAvisoCambioEstadoPermiso(String empleado,String periodo,String tipoPermiso,String estado){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(),empleado );
        tags.put(MailTags.TIPO_PERMISO.getValue(),tipoPermiso);
        tags.put(MailTags.PERMISO_PERIODO.getValue(),periodo);
        tags.put(MailTags.ESTADO_PERMISO.getValue(),estado);
    }
}
