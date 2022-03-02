package es.futurespace.intranet.dto.ia;

import java.sql.Date;
import java.util.List;

public class ImputacionLargoPlazoDTO {
    private Integer idCiaEmpleado;

    private Date fechaInicio;

    private Date fechaFin;

    private List<ActividadLargoPlazoDTO> imputaciones;

    public ImputacionLargoPlazoDTO(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<ActividadLargoPlazoDTO> imputaciones) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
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

    public List<ActividadLargoPlazoDTO> getImputaciones() {
        return imputaciones;
    }

    public void setImputaciones(List<ActividadLargoPlazoDTO> imputaciones) {
        this.imputaciones = imputaciones;
    }

    @Override
    public String toString() {
        return "ImputacionLargoPlazoDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", imputaciones=" + imputaciones +
                '}';
    }
}
