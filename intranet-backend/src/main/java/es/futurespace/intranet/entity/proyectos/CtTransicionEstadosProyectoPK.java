package es.futurespace.intranet.entity.proyectos;

import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

@Data
public class CtTransicionEstadosProyectoPK implements Serializable {

    private int idEstadoProyecto;

    private int idSiguienteEstadoProyecto;

    public CtTransicionEstadosProyectoPK(){}

    public CtTransicionEstadosProyectoPK(int idEstadoProyecto, int idSiguienteEstadoProyecto) {
        this.idEstadoProyecto = idEstadoProyecto;
        this.idSiguienteEstadoProyecto = idSiguienteEstadoProyecto;
    }

}
