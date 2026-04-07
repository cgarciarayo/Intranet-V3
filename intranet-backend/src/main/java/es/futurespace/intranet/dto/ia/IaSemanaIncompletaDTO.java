package es.futurespace.intranet.dto.ia;

import lombok.Data;
import java.time.LocalDate;

@Data
public class IaSemanaIncompletaDTO {
    private LocalDate fechaInicioSemana;
    private LocalDate fechaFinSemana;
    private float horasEsperadas;
    private float horasImputadas;
    private float horasFaltantes;
}