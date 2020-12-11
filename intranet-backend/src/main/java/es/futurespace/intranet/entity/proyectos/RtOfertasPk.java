package es.futurespace.intranet.entity.proyectos;

import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Embeddable
public class RtOfertasPk implements Serializable {

    private int idProyecto;

    private int idTipoCal;

    private Date mes;

    public RtOfertasPk(){}

    public RtOfertasPk(int idProyecto, int idTipoCal, Date mes){


        this.idProyecto = idProyecto;
        this.idTipoCal = idTipoCal;
        this.mes = mes;

    }

    public int getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(int idProyecto) {
        this.idProyecto = idProyecto;
    }

    public int getIdTipoCal() {
        return idTipoCal;
    }

    public void setIdTipoCal(int idTipoCal) {
        this.idTipoCal = idTipoCal;
    }

    public Date getMes() {
        return mes;
    }

    public void setMes(Date mes) {
        this.mes = mes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RtOfertasPk)) return false;
        RtOfertasPk that = (RtOfertasPk) o;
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
        return "RtOfertasPk{" +
                "idProyecto=" + idProyecto +
                ", idTipoCal=" + idTipoCal +
                ", mes=" + mes +
                '}';
    }
}
