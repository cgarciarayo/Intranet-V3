package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class ImputacionDTO {

    private Integer idProyecto;

    private Integer idTipoActividad;

    private Integer idEstado;

    private Integer idImputacionProyecto;

    private List<Float> horas;

    public ImputacionDTO() {
    }

    public ImputacionDTO(Integer idProyecto, Integer idTipoActividad, Integer idEstado, Integer idImputacionProyecto, List<Float> horas) {
        this.idProyecto = idProyecto;
        this.idTipoActividad = idTipoActividad;
        this.idEstado = idEstado;
        this.idImputacionProyecto = idImputacionProyecto;
        this.horas = horas;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Integer getIdTipoActividad() {
        return idTipoActividad;
    }

    public void setIdTipoActividad(Integer idTipoActividad) {
        this.idTipoActividad = idTipoActividad;
    }

    public Integer getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
    }

    public Integer getIdImputacionProyecto() {
        return idImputacionProyecto;
    }

    public void setIdImputacionProyecto(Integer idImputacionProyecto) {
        this.idImputacionProyecto = idImputacionProyecto;
    }

    public List<Float> getHoras() {
        return horas;
    }

    public void setHoras(List<Float> horas) {
        this.horas = horas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionDTO that = (ImputacionDTO) o;
        return Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getIdTipoActividad(), that.getIdTipoActividad()) && Objects.equals(getIdEstado(), that.getIdEstado()) && Objects.equals(getIdImputacionProyecto(), that.getIdImputacionProyecto()) && Objects.equals(getHoras(), that.getHoras());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdProyecto(), getIdTipoActividad(), getIdEstado(), getIdImputacionProyecto(), getHoras());
    }

    @Override
    public String toString() {
        return "ImputacionDTO{" +
                "idProyecto=" + idProyecto +
                ", idTipoActividad=" + idTipoActividad +
                ", idEstado=" + idEstado +
                ", idImputacionProyecto=" + idImputacionProyecto +
                ", horas=" + horas +
                '}';
    }
}
