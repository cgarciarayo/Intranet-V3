package es.futurespace.intranet.entity.proyectos;

import java.io.Serializable;
import java.util.Objects;

public class CtTransicionEstadosProyectoPK implements Serializable {

    private int idEstadoProyecto;

    private int idSiguienteEstadoProyecto;

    public CtTransicionEstadosProyectoPK(){}

    public CtTransicionEstadosProyectoPK(int idEstadoProyecto, int idSiguienteEstadoProyecto) {
        this.idEstadoProyecto = idEstadoProyecto;
        this.idSiguienteEstadoProyecto = idSiguienteEstadoProyecto;
    }

    public int getIdEstadoProyecto() {
        return idEstadoProyecto;
    }

    public void setIdEstadoProyecto(int idEstadoProyecto) {
        this.idEstadoProyecto = idEstadoProyecto;
    }

    public int getIdSiguienteEstadoProyecto() {
        return idSiguienteEstadoProyecto;
    }

    public void setIdSiguienteEstadoProyecto(int idSiguienteEstadoProyecto) {
        this.idSiguienteEstadoProyecto = idSiguienteEstadoProyecto;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CtTransicionEstadosProyectoPK)) return false;
        CtTransicionEstadosProyectoPK that = (CtTransicionEstadosProyectoPK) o;
        return getIdEstadoProyecto() == that.getIdEstadoProyecto() &&
                getIdSiguienteEstadoProyecto() == that.getIdSiguienteEstadoProyecto();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdEstadoProyecto(), getIdSiguienteEstadoProyecto());
    }


    @Override
    public String toString() {
        return "CtTransicionEstadosProyectoPK{" +
                "idEstadoProyecto=" + idEstadoProyecto +
                ", idSiguienteEstadoProyecto=" + idSiguienteEstadoProyecto +
                '}';
    }
}
