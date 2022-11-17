package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import lombok.Data;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Data
@Table(name="CT_TRANSICION_ESTADOS_PROYECTO")

public class CtTransicionEstadosProyecto {

    @EmbeddedId
    private CtTransicionEstadosProyectoPK ctTransicionEstadosProyectoPK;

    @ManyToOne
    @JoinColumn(name = "idEstadoProyecto", nullable = false,
            referencedColumnName = "idEstadoProyecto",insertable = false, updatable = false)
    private CtEstadosProyecto estadosProyecto;

    @ManyToOne
    @JoinColumn(name = "idSiguienteEstadoProyecto", nullable = false,
            referencedColumnName = "idEstadoProyecto",insertable = false, updatable = false)
    private CtEstadosProyecto siguienteEstadoProyecto;


    public CtTransicionEstadosProyecto(){}

    public CtTransicionEstadosProyecto(CtTransicionEstadosProyectoPK ctTransicionEstadosProyectoPK, CtEstadosProyecto estadosProyecto, CtEstadosProyecto siguienteEstadoProyecto) {
        this.ctTransicionEstadosProyectoPK = ctTransicionEstadosProyectoPK;
        this.estadosProyecto = estadosProyecto;
        this.siguienteEstadoProyecto = siguienteEstadoProyecto;
    }
}
