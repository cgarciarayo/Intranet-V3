package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;

import java.util.List;
import java.util.Objects;

public class ImputacionesProyectoDTO {

    private IaImputacionesProyectos imputacionesProyecto;

    private Integer idProyecto;


    private List<IaImputacionesHoras> imputacionesHoras;

    private List<Float> horasJornada;

    public ImputacionesProyectoDTO(IaImputacionesProyectos imputacionesProyecto, List<IaImputacionesHoras> imputacionesHoras, List<Float> horasJornada) {
        this.imputacionesProyecto = imputacionesProyecto;
        this.imputacionesHoras = imputacionesHoras;
        this.horasJornada = horasJornada;
        this.idProyecto = imputacionesProyecto.getIdProyecto();
    }

    public IaImputacionesProyectos getImputacionesProyecto() {
        return imputacionesProyecto;
    }

    public void setImputacionesProyecto(IaImputacionesProyectos imputacionesProyecto) {
        this.imputacionesProyecto = imputacionesProyecto;
    }

    public List<IaImputacionesHoras> getImputacionesHoras() {
        return imputacionesHoras;
    }

    public void setImputacionesHoras(List<IaImputacionesHoras> imputacionesHoras) {
        this.imputacionesHoras = imputacionesHoras;
    }

    public List<Float> getHorasJornada() {
        return horasJornada;
    }

    public void setHorasJornada(List<Float> horasJornada) {
        this.horasJornada = horasJornada;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionesProyectoDTO that = (ImputacionesProyectoDTO) o;
        return Objects.equals(idProyecto, that.idProyecto) && Objects.equals(imputacionesProyecto, that.imputacionesProyecto) && Objects.equals(imputacionesHoras, that.imputacionesHoras) && Objects.equals(horasJornada, that.horasJornada);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProyecto, imputacionesProyecto, imputacionesHoras, horasJornada);
    }

    @Override
    public String toString() {
        return "ImputacionesProyectoDTO{" +
                "idProyecto=" + idProyecto +
                ", imputacionesProyecto=" + imputacionesProyecto +
                ", imputacionesHoras=" + imputacionesHoras +
                ", horasJornada=" + horasJornada +
                '}';
    }
}


