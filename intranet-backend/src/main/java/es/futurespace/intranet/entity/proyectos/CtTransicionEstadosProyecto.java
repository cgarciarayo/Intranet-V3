package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name="CT_TRANSICION_ESTADOS_PROYECTO")

public class CtTransicionEstadosProyecto {

    @EmbeddedId
    private CtTransicionEstadosProyectoPK ctTransicionEstadosProyectoPK;

    @ManyToOne
    @JoinColumn(name = "idEstadoProyecto", nullable = false,
            referencedColumnName = "idEstadosProyecto",insertable = false, updatable = false)
    private CtEstadosProyecto estadosProyecto;

    @ManyToOne
    @JoinColumn(name = "idSiguienteEstadoProyecto", nullable = false,
            referencedColumnName = "idEstadosProyecto",insertable = false, updatable = false)
    private CtEstadosProyecto siguienteEstadoProyecto;


    public CtTransicionEstadosProyecto(){}

    public CtTransicionEstadosProyecto(CtTransicionEstadosProyectoPK ctTransicionEstadosProyectoPK, CtEstadosProyecto estadosProyecto, CtEstadosProyecto siguienteEstadoProyecto) {
        this.ctTransicionEstadosProyectoPK = ctTransicionEstadosProyectoPK;
        this.estadosProyecto = estadosProyecto;
        this.siguienteEstadoProyecto = siguienteEstadoProyecto;
    }


    public CtTransicionEstadosProyectoPK getCtTransicionEstadosProyectoPK() {
        return ctTransicionEstadosProyectoPK;
    }

    public CtEstadosProyecto getEstadosProyecto() {
        return estadosProyecto;
    }

    public CtEstadosProyecto getSiguienteEstadoProyecto() {
        return siguienteEstadoProyecto;
    }

    public void setCtTransicionEstadosProyectoPK(CtTransicionEstadosProyectoPK ctTransicionEstadosProyectoPK) {
        this.ctTransicionEstadosProyectoPK = ctTransicionEstadosProyectoPK;
    }

    public void setEstadosProyecto(CtEstadosProyecto estadosProyecto) {
        this.estadosProyecto = estadosProyecto;
    }

    public void setSiguienteEstadoProyecto(CtEstadosProyecto siguienteEstadoProyecto) {
        this.siguienteEstadoProyecto = siguienteEstadoProyecto;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CtTransicionEstadosProyecto)) return false;
        CtTransicionEstadosProyecto that = (CtTransicionEstadosProyecto) o;
        return getCtTransicionEstadosProyectoPK().equals(that.getCtTransicionEstadosProyectoPK()) &&
                getEstadosProyecto().equals(that.getEstadosProyecto()) &&
                getSiguienteEstadoProyecto().equals(that.getSiguienteEstadoProyecto());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getCtTransicionEstadosProyectoPK(), getEstadosProyecto(), getSiguienteEstadoProyecto());
    }

    @Override
    public String toString() {
        return "CtTransicionEstadosProyecto{" +
                "ctTransicionEstadosProyectoPK=" + ctTransicionEstadosProyectoPK +
                ", estadosProyecto=" + estadosProyecto +
                ", siguienteEstadoProyecto=" + siguienteEstadoProyecto +
                '}';
    }
}
