package es.futurespace.intranet.entity.proyectos;


import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Embeddable
public class RtEjecucionesPk  implements Serializable {

    private Integer idProyecto;

    private int idTipoCal;

    private Date mes;

    public RtEjecucionesPk(){}

    public RtEjecucionesPk(Integer idProyecto, int idTipoCal, Date mes){


        this.idProyecto = idProyecto;
        this.idTipoCal = idTipoCal;
        this.mes = mes;

    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyectos) {
        this.idProyecto = idProyectos;
    }

    public int getIdTipoCal() {
        return idTipoCal;
    }

    public void setIdTipoCal(int idTipocal) {
        this.idTipoCal = idTipocal;
    }

    public Date getMes() {
        return mes;
    }

    public void setMes(Date fMes) {
        this.mes = fMes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RtEjecucionesPk)) return false;
        RtEjecucionesPk that = (RtEjecucionesPk) o;
        return getIdProyecto() == that.getIdProyecto() &&
                getIdTipoCal() == that.getIdTipoCal() &&
                Objects.equals(getMes(), that.getMes());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdProyecto(), getIdTipoCal(), getMes());
    }

    @Override
    public String toString() {
        return "RtEjecucionesPk{" +
                "id_proyecto=" + idProyecto +
                ", id_tipocal=" + idTipoCal +
                ", f_mes=" + mes +
                '}';
    }
}
