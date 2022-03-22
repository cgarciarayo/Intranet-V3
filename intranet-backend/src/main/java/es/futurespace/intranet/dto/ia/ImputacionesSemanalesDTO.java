package es.futurespace.intranet.dto.ia;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ImputacionesSemanalesDTO {

    private String unidadEjecucion;

    private Integer idProyectoPadre;

    private Integer idProyecto;

    private String proyecto;

    private String cliente;

    private String actividad;

    private List<ImputacionesMesDTO> imputacionesMes;

    public ImputacionesSemanalesDTO() {
    }

    public ImputacionesSemanalesDTO(String unidadEjecucion, Integer idProyectoPadre, Integer idProyecto, String proyecto, String cliente, String actividad, List<ImputacionesMesDTO> imputacionesMes) {
        this.unidadEjecucion = unidadEjecucion;
        this.idProyectoPadre = idProyectoPadre;
        this.idProyecto = idProyecto;
        this.proyecto = proyecto;
        this.cliente = cliente;
        this.actividad = actividad;
        this.imputacionesMes = imputacionesMes;
    }

    public String getUnidadEjecucion() {
        return unidadEjecucion;
    }

    public void setUnidadEjecucion(String unidadEjecucion) {
        this.unidadEjecucion = unidadEjecucion;
    }

    public Integer getIdProyectoPadre() {
        return idProyectoPadre;
    }

    public void setIdProyectoPadre(Integer idProyectoPadre) {
        this.idProyectoPadre = idProyectoPadre;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public String getProyecto() {
        return proyecto;
    }

    public void setProyecto(String proyecto) {
        this.proyecto = proyecto;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public List<ImputacionesMesDTO> getimputacionesMes() {
        return imputacionesMes;
    }

    public void setimputacionesMes(List<ImputacionesMesDTO> imputacionesMes) {
        this.imputacionesMes = imputacionesMes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionesSemanalesDTO that = (ImputacionesSemanalesDTO) o;
        return Objects.equals(getUnidadEjecucion(), that.getUnidadEjecucion()) && Objects.equals(getIdProyectoPadre(), that.getIdProyectoPadre()) && Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getProyecto(), that.getProyecto()) && Objects.equals(getCliente(), that.getCliente()) && Objects.equals(getActividad(), that.getActividad()) && Objects.equals(getimputacionesMes(), that.getimputacionesMes());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getUnidadEjecucion(), getIdProyectoPadre(), getIdProyecto(), getProyecto(), getCliente(), getActividad(), getimputacionesMes());
    }

    @Override
    public String toString() {
        return "ImputacionesSemanalesDTO{" +
                "unidadEjecucion='" + unidadEjecucion + '\'' +
                ", idProyectoPadre=" + idProyectoPadre +
                ", idProyecto=" + idProyecto +
                ", proyecto='" + proyecto + '\'' +
                ", cliente='" + cliente + '\'' +
                ", actividad='" + actividad + '\'' +
                ", imputacionesMes=" + imputacionesMes +
                '}';
    }
    
}
