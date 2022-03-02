package es.futurespace.intranet.dto.ia;

public class ActividadLargoPlazoDTO {

    private Integer idProyecto;

    private Integer idTipoActividad;

    private Float horas;

    public ActividadLargoPlazoDTO(Integer idProyecto, Integer idTipoActividad, Float horas) {
        this.idProyecto = idProyecto;
        this.idTipoActividad = idTipoActividad;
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

    public Float getHoras() {
        return horas;
    }

    public void setHoras(Float horas) {
        this.horas = horas;
    }

    @Override
    public String toString() {
        return "ActividadLargoPlazoDTO{" +
                "idProyecto=" + idProyecto +
                ", idTipoActividad=" + idTipoActividad +
                ", horas=" + horas +
                '}';
    }
}
