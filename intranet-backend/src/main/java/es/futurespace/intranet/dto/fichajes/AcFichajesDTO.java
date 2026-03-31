package es.futurespace.intranet.dto.fichajes;

import lombok.Data;

import java.sql.Date;

/**
 * Un día de la semana en Mis Fichajes.
 * - horaEntrada y horaSalida en formato "HH:mm" (o null/vacío si no se informa).
 * - observaciones se usa solo cuando se modifica fichajes ya existentes.
 */
@Data
public class AcFichajesDTO {
    private Date fecha;           // solo la fecha, sin hora
    private String horaEntrada;   // "HH:mm" o null
    private String horaSalida;    // "HH:mm" o null
    private String observaciones; // justificación, solo obligatoria en modificaciones
    private Long descansoManual;
}
