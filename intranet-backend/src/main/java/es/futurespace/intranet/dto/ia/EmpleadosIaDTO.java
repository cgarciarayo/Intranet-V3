package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import org.springframework.data.util.Pair;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class EmpleadosIaDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String puesto;

    private String oficina;

    private List<Pair<Float, Integer>> horasImputadas;

    private String actividad;

    private List<String> fechaImputacion;

    private Float horasTotales;
}
