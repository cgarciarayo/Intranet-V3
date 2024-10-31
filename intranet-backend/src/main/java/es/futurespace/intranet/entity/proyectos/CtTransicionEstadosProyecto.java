package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import lombok.Data;

import jakarta.persistence.*;

@Entity
@Table(name = "CT_TRANSICION_ESTADOS_PROYECTO")
@Data
public class CtTransicionEstadosProyecto {

    @EmbeddedId
    private CtTransicionEstadosProyectoPK ctTransicionEstadosProyectoPK;

    @ManyToOne
    @JoinColumn(name = "idEstadoProyecto", nullable = false,
            referencedColumnName = "idEstadoProyecto", insertable = false, updatable = false)
    private CtEstadosProyecto estadosProyecto;

    @ManyToOne
    @JoinColumn(name = "idSiguienteEstadoProyecto", nullable = false,
            referencedColumnName = "idEstadoProyecto", insertable = false, updatable = false)
    private CtEstadosProyecto siguienteEstadoProyecto;
}
