package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudCambioCuentaBancaria extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_CAMBIO_CUENTA_BANCARIA;

    public TagSolicitudCambioCuentaBancaria(String empleado, String cuentaBancaria) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.CUENTABANCARIA.getValue(), cuentaBancaria);
    }
}
