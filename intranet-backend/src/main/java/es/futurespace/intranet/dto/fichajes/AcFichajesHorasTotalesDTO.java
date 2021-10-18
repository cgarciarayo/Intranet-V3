package es.futurespace.intranet.dto.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import javafx.util.Pair;

import java.util.Date;
import java.util.List;
import java.util.Objects;

public class AcFichajesHorasTotalesDTO {

    private Integer idCiaEmpleado;

    private Integer tiempoTotal;

    private List<Pair<String, Integer>> tiempoMes;

    private List<Pair<AcFichajesHorasTotales, Integer>> tiempoDia;

    private Date fechaInicio;

    private Date fechaFin;

    private String nombreCompleto;

    public AcFichajesHorasTotalesDTO() {
    }

    public AcFichajesHorasTotalesDTO(Integer idCiaEmpleado, Integer tiempoTotal, List<Pair<String, Integer>> tiempoMes, List<Pair<AcFichajesHorasTotales, Integer>> tiempoDia) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.tiempoTotal = tiempoTotal;
        this.tiempoMes = tiempoMes;
        this.tiempoDia = tiempoDia;
    }

    public AcFichajesHorasTotalesDTO(Integer idCiaEmpleado, Integer tiempoTotal, List<Pair<String, Integer>> tiempoMes,
                                     List<Pair<AcFichajesHorasTotales, Integer>> tiempoDia, Date fechaInicio, Date fechaFin, String nombreCompleto) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.tiempoTotal = tiempoTotal;
        this.tiempoMes = tiempoMes;
        this.tiempoDia = tiempoDia;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.nombreCompleto = nombreCompleto;
    }

    public Integer getIdCiaEmpleado() { return idCiaEmpleado; }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) { this.idCiaEmpleado = idCiaEmpleado; }

    public Integer getTiempoTotal() { return tiempoTotal; }

    public void setTiempoTotal(Integer tiempoTotal) { this.tiempoTotal = tiempoTotal; }

    public List<Pair<String, Integer>> getTiempoMes() { return tiempoMes; }

    public void setTiempoMes(List<Pair<String, Integer>> tiempoMes) { this.tiempoMes = tiempoMes; }

    public List<Pair<AcFichajesHorasTotales, Integer>> getTiempoDia() { return tiempoDia; }

    public void setTiempoDia(List<Pair<AcFichajesHorasTotales, Integer>> tiempoDia) { this.tiempoDia = tiempoDia; }

    public Date getFechaInicio() { return fechaInicio; }

    public void setFechaInicio(Date fechaInicio) { this.fechaInicio = fechaInicio; }

    public Date getFechaFin() { return fechaFin; }

    public void setFechaFin(Date fechaFin) { this.fechaFin = fechaFin; }

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcFichajesHorasTotalesDTO that = (AcFichajesHorasTotalesDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(tiempoTotal, that.tiempoTotal) &&
                Objects.equals(tiempoMes, that.tiempoMes) && Objects.equals(tiempoDia, that.tiempoDia) && Objects.equals(fechaInicio, that.fechaInicio)
                && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(nombreCompleto, that.nombreCompleto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, tiempoTotal, tiempoMes, tiempoDia, fechaInicio, fechaFin, nombreCompleto);
    }

    @Override
    public String toString() {
        return "AcFichajesHorasTotalesDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", tiempoTotal=" + tiempoTotal +
                ", tiempoMes=" + tiempoMes +
                ", tiempoDia=" + tiempoDia +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", nombreCompleto=" + nombreCompleto +
                '}';
    }
}
