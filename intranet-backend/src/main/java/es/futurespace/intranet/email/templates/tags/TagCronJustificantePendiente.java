package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronJustificantePendiente extends MailTagBuilder{

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_JUSTIFICANTE_PENDIENTE;
    public TagCronJustificantePendiente(String tipoPermiso,String periodo, String fechaSolicitud){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.TIPO_PERMISO.getValue(),tipoPermiso);
        tags.put(MailTags.PERMISO_PERIODO.getValue(), periodo);
        tags.put(MailTags.FECHA_SOLICITUD.getValue(),fechaSolicitud);
    }
}
