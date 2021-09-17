package es.futurespace.intranet.dto.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AcFichajesHorasTotalesDTO {

    private Integer idCiaEmpleado;

    private Integer tiempoTotal;

    private List<AcFichajesHorasTotalesMesesDTO> tiempoMes;

    private List<AcFichajesHorasTotales> tiempoDia;

    public AcFichajesHorasTotalesDTO() {
    }

    public AcFichajesHorasTotalesDTO(Integer idCiaEmpleado, Integer tiempoTotal, List<AcFichajesHorasTotalesMesesDTO> tiempoMes, List<AcFichajesHorasTotales> tiempoDia) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.tiempoTotal = tiempoTotal;
        this.tiempoMes = tiempoMes;
        this.tiempoDia = tiempoDia;
    }

    public Integer getIdCiaEmpleado() { return idCiaEmpleado; }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) { this.idCiaEmpleado = idCiaEmpleado; }

    public Integer getTiempoTotal() { return tiempoTotal; }

    public void setTiempoTotal(Integer tiempoTotal) { this.tiempoTotal = tiempoTotal; }

    public List<AcFichajesHorasTotalesMesesDTO> getTiempoMes() { return tiempoMes; }

    public void setTiempoMes(List<AcFichajesHorasTotalesMesesDTO> tiempoMes) { this.tiempoMes = tiempoMes; }

    public List<AcFichajesHorasTotales> getTiempoDia() { return tiempoDia; }

    public void setTiempoDia(List<AcFichajesHorasTotales> tiempoDia) { this.tiempoDia = tiempoDia; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcFichajesHorasTotalesDTO that = (AcFichajesHorasTotalesDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(tiempoTotal, that.tiempoTotal) && Objects.equals(tiempoMes, that.tiempoMes) && Objects.equals(tiempoDia, that.tiempoDia);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, tiempoTotal, tiempoMes, tiempoDia);
    }

    @Override
    public String toString() {
        return "AcFichajesHorasTotalesDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", tiempoTotal=" + tiempoTotal +
                ", tiempoMes=" + tiempoMes +
                ", tiempoDia=" + tiempoDia +
                '}';
    }
}
