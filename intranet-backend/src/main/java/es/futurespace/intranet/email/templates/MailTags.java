package es.futurespace.intranet.email.templates;

public enum MailTags {

    CANCELA_VACACIONES("%CANCELA_VACACIONES%"),
    SOLICITUD_VACAIONES("%SOLICITUD_VACACIONES%"),
    VALIDACION_VACACIONES("%RECORDATORIO_SOLICITUD_VACACIONES%"),
    SOLICITUD_VACACIONES_VALIDADA("%SOLICITUD_VACACIONES_VALIDADA%"),
    SOLICITUD_VACACIONES_RECHAZADA("%SOLICITUD_VACACIONES_RECHAZADA%");


    private final String value;

    MailTags(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
