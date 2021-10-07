package es.futurespace.intranet.dto.fichajes;

import java.util.Date;
import java.util.Objects;

public class AcFichajesHorasTotalesDiasDTO {

    private Integer idCiaEmpleado;

    private Date fechaJornada;

    private Integer tiempoTotal;

    private String estado;

    private Integer idImputacion;

    public AcFichajesHorasTotalesDiasDTO(Integer idCiaEmpleado, Date fechaJornada, Integer tiempoTotal, String estado) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaJornada = fechaJornada;
        this.tiempoTotal = tiempoTotal;
        this.estado = estado;
    }

    public Integer getIdCiaEmpleado() { return idCiaEmpleado; }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) { this.idCiaEmpleado = idCiaEmpleado;}

    public Date getFechaJornada() { return fechaJornada; }

    public void setFechaJornada(Date fechaJornada) { this.fechaJornada = fechaJornada; }

    public Integer getTiempoTotal() { return tiempoTotal; }

    public void setTiempoTotal(Integer tiempoTotal) { this.tiempoTotal = tiempoTotal; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    public Integer getIdImputacion() { return idImputacion; }

    public void setIdImputacion(Integer idImputacion) { this.idImputacion = idImputacion; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcFichajesHorasTotalesDiasDTO that = (AcFichajesHorasTotalesDiasDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(fechaJornada, that.fechaJornada) && Objects.equals(tiempoTotal, that.tiempoTotal) && Objects.equals(estado, that.estado) && Objects.equals(idImputacion, that.idImputacion);
    }

    @Override
    public int hashCode() { return Objects.hash(idCiaEmpleado, fechaJornada, tiempoTotal, estado, idImputacion); }

    @Override
    public String toString() {
        return "AcFichajesHorasTotalesDiasDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", fechaJornada=" + fechaJornada +
                ", tiempoTotal=" + tiempoTotal +
                ", estado='" + estado + '\'' +
                ", idImputacion=" + idImputacion +
                '}';
    }
}
