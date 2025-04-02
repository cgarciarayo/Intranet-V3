package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.dto.mantenimiento.DomicilioEmpleadoEmailDTO;
import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagSolicitudCambioDomicilioProvisional extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.SOLICITUD_CAMBIO_DOMICILIO_PROVISIONAL;
    public TagSolicitudCambioDomicilioProvisional(String empleado, DomicilioEmpleadoEmailDTO direccion) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.NOMBREVIA.getValue(), direccion.getNombreVia());
        tags.put(MailTags.TIPOVIA.getValue(), direccion.getTipoVia());
        tags.put(MailTags.BLOQUE.getValue(), direccion.getBloque());
        tags.put(MailTags.PISO.getValue(), direccion.getPiso());
        tags.put(MailTags.PUERTA.getValue(), direccion.getPuerta());
        tags.put(MailTags.ESCALERA.getValue(), direccion.getEscalera());
        tags.put(MailTags.CP.getValue(), direccion.getCodigoPostal());
        tags.put(MailTags.LOCALIDAD.getValue(), direccion.getLocalidad());
        tags.put(MailTags.FECHA_FIN.getValue(), direccion.getFechaFin());
        tags.put(MailTags.FECHA_INICIO.getValue(), direccion.getFechaInicio());
        tags.put(MailTags.PROVINCIA.getValue(), direccion.getProvincia());
        tags.put(MailTags.PAIS.getValue(), direccion.getPais());
    }
}
