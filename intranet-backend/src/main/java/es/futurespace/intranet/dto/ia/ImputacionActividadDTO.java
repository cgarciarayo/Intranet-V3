package es.futurespace.intranet.dto.ia;

import java.sql.Date;
import java.util.List;
import java.util.Objects;

public class ImputacionActividadDTO {

    private Integer idCiaEmpleado;

    private Date fechaInicio;

    private Date fechaFin;

    private Integer idEstado;

    private List<ImputacionDTO> imputaciones;

    public ImputacionActividadDTO() {
    }

    public ImputacionActividadDTO(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Integer idEstado, List<ImputacionDTO> imputaciones) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idEstado = idEstado;
        this.imputaciones = imputaciones;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Integer getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
    }

    public List<ImputacionDTO> getImputaciones() {
        return imputaciones;
    }

    public void setImputaciones(List<ImputacionDTO> imputaciones) {
        this.imputaciones = imputaciones;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionActividadDTO that = (ImputacionActividadDTO) o;
        return Objects.equals(getIdCiaEmpleado(), that.getIdCiaEmpleado()) && Objects.equals(getFechaInicio(), that.getFechaInicio()) && Objects.equals(getFechaFin(), that.getFechaFin()) && Objects.equals(getIdEstado(), that.getIdEstado()) && Objects.equals(getImputaciones(), that.getImputaciones());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdCiaEmpleado(), getFechaInicio(), getFechaFin(), getIdEstado(), getImputaciones());
    }

    @Override
    public String toString() {
        return "ImputacionActividadDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", fechaInicio='" + fechaInicio + '\'' +
                ", fechaFin='" + fechaFin + '\'' +
                ", idEstado=" + idEstado +
                ", imputaciones=" + imputaciones +
                '}';
    }
}
