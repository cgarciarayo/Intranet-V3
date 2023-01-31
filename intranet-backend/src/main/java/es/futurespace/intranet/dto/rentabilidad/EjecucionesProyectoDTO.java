package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
public class EjecucionesProyectoDTO {

    private Integer idProyecto;

    private Map<String, Boolean> esEditableColumna;

    private Map<String, Boolean> esEditableGradoAvance;

    private Map<String, Double> gradoAvance;

    private Map<String, Double> horasOtros;

    private Map<String, Double> horasPl;

    private Map<String, Double> horasDesigner;

    private Map<String, Double> horasDeveloper;

    private Map<String, Double> otrosCostes;

    private Map<String, Double> horasBecario;

    private Map<String, Double> horasAnalistaInteligencia;

    private Map<String, Double> horasAnalistaJuniorInteligencia;

    private Map<String, Double> horasAnalistaDatos;

    private Map<String, Double> horasAnalistaDatosJunior;

    private Map<String, Double> costeTotal;
}
