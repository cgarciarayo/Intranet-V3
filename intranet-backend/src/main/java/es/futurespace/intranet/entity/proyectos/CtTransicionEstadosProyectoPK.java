package es.futurespace.intranet.entity.proyectos;

import lombok.Data;

import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
@Data
public class CtTransicionEstadosProyectoPK implements Serializable {

    private int idEstadoProyecto;

    private int idSiguienteEstadoProyecto;
}
