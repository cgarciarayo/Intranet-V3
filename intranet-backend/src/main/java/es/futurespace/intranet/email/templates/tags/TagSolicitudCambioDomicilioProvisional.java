package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudCambioDomicilioProvisional extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_CAMBIO_DOMICILIO_PROVISIONAL;
    public TagSolicitudCambioDomicilioProvisional(String empleado, String direccion) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.DIRECCION.getValue(), direccion);
    }
}
