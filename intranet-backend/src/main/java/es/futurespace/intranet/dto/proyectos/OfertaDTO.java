package es.futurespace.intranet.dto.proyectos;

import java.util.Objects;

public class OfertaDTO {

    private Integer idOferta;

    private Integer numeroOferta;

    private Integer numeroVersion;

    private Integer numeroRevision;

    private Integer idEstadoOferta;

    private Integer idResponsableComercial;

    private Integer idProyecto;

    private String autor;

    public OfertaDTO() {
    }

    public OfertaDTO(Integer idOferta, Integer numeroOferta, Integer numeroVersion, Integer numeroRevision, Integer idEstadoOferta, Integer idResponsableComercial, Integer idProyecto, String autor) {
        this.idOferta = idOferta;
        this.numeroOferta = numeroOferta;
        this.numeroVersion = numeroVersion;
        this.numeroRevision = numeroRevision;
        this.idEstadoOferta = idEstadoOferta;
        this.idResponsableComercial = idResponsableComercial;
        this.idProyecto = idProyecto;
        this.autor = autor;
    }

    public Integer getIdOferta() {
        return idOferta;
    }

    public void setIdOferta(Integer idOferta) {
        this.idOferta = idOferta;
    }

    public Integer getNumeroOferta() {
        return numeroOferta;
    }

    public void setNumeroOferta(Integer numeroOferta) {
        this.numeroOferta = numeroOferta;
    }

    public Integer getNumeroVersion() {
        return numeroVersion;
    }

    public void setNumeroVersion(Integer numeroVersion) {
        this.numeroVersion = numeroVersion;
    }

    public Integer getNumeroRevision() {
        return numeroRevision;
    }

    public void setNumeroRevision(Integer numeroRevision) {
        this.numeroRevision = numeroRevision;
    }

    public Integer getIdEstadoOferta() {
        return idEstadoOferta;
    }

    public void setIdEstadoOferta(Integer idEstadoOferta) {
        this.idEstadoOferta = idEstadoOferta;
    }

    public Integer getIdResponsableComercial() {
        return idResponsableComercial;
    }

    public void setIdResponsableComercial(Integer idResponsableComercial) {
        this.idResponsableComercial = idResponsableComercial;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OfertaDTO ofertaDTO = (OfertaDTO) o;
        return Objects.equals(getIdOferta(), ofertaDTO.getIdOferta()) && Objects.equals(getNumeroOferta(), ofertaDTO.getNumeroOferta()) && Objects.equals(getNumeroVersion(), ofertaDTO.getNumeroVersion()) && Objects.equals(getNumeroRevision(), ofertaDTO.getNumeroRevision()) && Objects.equals(getIdEstadoOferta(), ofertaDTO.getIdEstadoOferta()) && Objects.equals(getIdResponsableComercial(), ofertaDTO.getIdResponsableComercial()) && Objects.equals(getIdProyecto(), ofertaDTO.getIdProyecto()) && Objects.equals(getAutor(), ofertaDTO.getAutor());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdOferta(), getNumeroOferta(), getNumeroVersion(), getNumeroRevision(), getIdEstadoOferta(), getIdResponsableComercial(), getIdProyecto(), getAutor());
    }

    @Override
    public String toString() {
        return "OfertaDTO{" +
                "idOferta=" + idOferta +
                ", numeroOferta=" + numeroOferta +
                ", numeroVersion=" + numeroVersion +
                ", numeroRevision=" + numeroRevision +
                ", idEstadoOferta=" + idEstadoOferta +
                ", idResponsableComercial=" + idResponsableComercial +
                ", idProyecto=" + idProyecto +
                ", autor='" + autor + '\'' +
                '}';
    }
}
