package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;

import java.util.List;
import java.util.Objects;

public class ImputacionesProyectoDTO {

    private IaImputacionesProyectos imputacionesProyecto;

    private List<Integer> idUnidadEjecucion;

    private List<IaImputacionesHoras> imputacionesHoras;

    private List<Integer> horasJornada;

    public ImputacionesProyectoDTO(IaImputacionesProyectos imputacionesProyecto, List<Integer> idUnidadEjecucion, List<IaImputacionesHoras> imputacionesHoras, List<Integer> horasJornada) {
        this.imputacionesProyecto = imputacionesProyecto;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.imputacionesHoras = imputacionesHoras;
        this.horasJornada = horasJornada;
    }

    public IaImputacionesProyectos getImputacionesProyecto() {
        return imputacionesProyecto;
    }

    public void setImputacionesProyecto(IaImputacionesProyectos imputacionesProyecto) {
        this.imputacionesProyecto = imputacionesProyecto;
    }

    public List<Integer> getIdUnidadEjecucion() {
        return idUnidadEjecucion;
    }

    public void setIdUnidadEjecucion(List<Integer> idUnidadEjecucion) {
        this.idUnidadEjecucion = idUnidadEjecucion;
    }

    public List<IaImputacionesHoras> getImputacionesHoras() {
        return imputacionesHoras;
    }

    public void setImputacionesHoras(List<IaImputacionesHoras> imputacionesHoras) {
        this.imputacionesHoras = imputacionesHoras;
    }

    public List<Integer> getHorasJornada() {
        return horasJornada;
    }

    public void setHorasJornada(List<Integer> horasJornada) {
        this.horasJornada = horasJornada;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionesProyectoDTO that = (ImputacionesProyectoDTO) o;
        return Objects.equals(imputacionesProyecto, that.imputacionesProyecto) && Objects.equals(idUnidadEjecucion, that.idUnidadEjecucion) && Objects.equals(imputacionesHoras, that.imputacionesHoras) && Objects.equals(horasJornada, that.horasJornada);
    }

    @Override
    public int hashCode() {
        return Objects.hash(imputacionesProyecto, idUnidadEjecucion, imputacionesHoras, horasJornada);
    }

    @Override
    public String toString() {
        return "ImputacionesProyectoDTO{" +
                "imputacionesProyecto=" + imputacionesProyecto +
                ", idUnidadEjecucion=" + idUnidadEjecucion +
                ", imputacionesHoras=" + imputacionesHoras +
                ", horasJornada=" + horasJornada +
                '}';
    }
}


