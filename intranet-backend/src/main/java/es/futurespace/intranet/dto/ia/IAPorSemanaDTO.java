package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;

import java.sql.Date;
import java.util.List;
import java.util.Objects;

public class IAPorSemanaDTO {

    private Integer idPeriodoImputacion;

    private CtEstadosImputaciones estadoImputacion;

    private List<IaImputacionesProyectosDTO> imputacionesProyectos;

    public IAPorSemanaDTO() {
    }

    public IAPorSemanaDTO(Integer idPeriodoImputacion, CtEstadosImputaciones estadoImputacion, List<IaImputacionesProyectosDTO> imputacionesProyectos) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.estadoImputacion = estadoImputacion;
        this.imputacionesProyectos = imputacionesProyectos;
    }

    public Integer getIdPeriodoImputacion() {
        return idPeriodoImputacion;
    }

    public void setIdPeriodoImputacion(Integer idPeriodoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
    }

    public CtEstadosImputaciones getEstadoImputacion() {
        return estadoImputacion;
    }

    public void setEstadoImputacion(CtEstadosImputaciones estadoImputacion) {
        this.estadoImputacion = estadoImputacion;
    }

    public List<IaImputacionesProyectosDTO> getImputacionesProyectos() {
        return imputacionesProyectos;
    }

    public void setImputacionesProyectos(List<IaImputacionesProyectosDTO> imputacionesProyectos) {
        this.imputacionesProyectos = imputacionesProyectos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IAPorSemanaDTO that = (IAPorSemanaDTO) o;
        return Objects.equals(getIdPeriodoImputacion(), that.getIdPeriodoImputacion()) && Objects.equals(getEstadoImputacion(), that.getEstadoImputacion()) && Objects.equals(getImputacionesProyectos(), that.getImputacionesProyectos());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdPeriodoImputacion(), getEstadoImputacion(), getImputacionesProyectos());
    }

    @Override
    public String toString() {
        return "IAPorSemanaDTO{" +
                "idPeriodoImputacion=" + idPeriodoImputacion +
                ", estadoImputacion=" + estadoImputacion +
                ", imputacionesProyectos=" + imputacionesProyectos +
                '}';
    }
}
