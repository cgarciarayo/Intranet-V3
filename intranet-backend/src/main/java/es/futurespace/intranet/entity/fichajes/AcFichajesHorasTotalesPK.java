package es.futurespace.intranet.entity.fichajes;

import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Embeddable
public class AcFichajesHorasTotalesPK implements Serializable {
    private int idCiaUsuario;
    private Date fechaJornada;

    public AcFichajesHorasTotalesPK(){

    }
    public AcFichajesHorasTotalesPK(int idCiaUsuario, Date fechaJornada) {
        this.idCiaUsuario = idCiaUsuario;
        this.fechaJornada = fechaJornada;
    }

    public int getIdCiaUsuario() {
        return idCiaUsuario;
    }

    public void setIdCiaUsuario(int idCiaUsuario) {
        this.idCiaUsuario = idCiaUsuario;
    }

    public Date getFechaJornada() {
        return fechaJornada;
    }

    public void setFechaJornada(Date fechaJornada) {
        this.fechaJornada = fechaJornada;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcFichajesHorasTotalesPK that = (AcFichajesHorasTotalesPK) o;
        return idCiaUsuario == that.idCiaUsuario &&
                fechaJornada.equals(that.fechaJornada);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaUsuario, fechaJornada);
    }

    @Override
    public String toString() {
        return "AcFichajesHorasTotalesPK{" +
                "idCiaUsuario=" + idCiaUsuario +
                ", fechaJornada=" + fechaJornada +
                '}';
    }
}
