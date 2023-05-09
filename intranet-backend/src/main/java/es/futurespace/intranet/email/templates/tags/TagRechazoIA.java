package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagRechazoIA extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.RECHAZO_IA;

    public TagRechazoIA(String idProyecto, String nombreProyecto, String fechaInicio, String fechaFin,
                        String motivoRechazo, String url, String empleado) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.ID_PROYECTO.getValue(), idProyecto);
        tags.put(MailTags.PROYECTO.getValue(), nombreProyecto);
        tags.put(MailTags.FECHA_INICIO.getValue(), fechaInicio);
        tags.put(MailTags.FECHA_FIN.getValue(), fechaFin);
        tags.put(MailTags.MOTIVO_RECHAZO.getValue(), motivoRechazo);
        tags.put(MailTags.URL_ENV.getValue(), url);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);

    }
}