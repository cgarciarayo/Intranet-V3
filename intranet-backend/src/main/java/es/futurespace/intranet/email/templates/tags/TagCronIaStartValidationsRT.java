package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronIaStartValidationsRT extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_INICIO_VALIDACION_IAS_RT;

    public TagCronIaStartValidationsRT(String empleado, String fechaInicio, String fechaFin, String url) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.FECHA_INICIO.getValue(), fechaInicio);
        tags.put(MailTags.FECHA_FIN.getValue(), fechaFin);
        tags.put(MailTags.URL_ENV.getValue(), url);
    }
}