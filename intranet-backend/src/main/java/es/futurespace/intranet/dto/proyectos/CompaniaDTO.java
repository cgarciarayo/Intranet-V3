package es.futurespace.intranet.dto.proyectos;

import java.util.Objects;

public class CompaniaDTO {

    Integer idCompania;
    String nombre;
    String cif;
    String pais;

    public CompaniaDTO() {
    }

    public CompaniaDTO(Integer idCompania, String nombre, String cif, String pais) {
        this.idCompania = idCompania;
        this.nombre = nombre;
        this.cif = cif;
        this.pais = pais;
    }

    public Integer getIdCompania() {
        return idCompania;
    }

    public void setIdCompania(Integer idCompania) {
        this.idCompania = idCompania;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCif() {
        return cif;
    }

    public void setCif(String cif) {
        this.cif = cif;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CompaniaDTO that = (CompaniaDTO) o;
        return Objects.equals(getIdCompania(), that.getIdCompania()) && Objects.equals(getNombre(), that.getNombre())
                && Objects.equals(getCif(), that.getCif()) && Objects.equals(getPais(), that.getPais());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdCompania(), getNombre(), getCif(), getPais());
    }

    @Override
    public String toString() {
        return "CompaniaDTO{" +
                "idCompania=" + idCompania +
                ", nombre='" + nombre + '\'' +
                ", cif='" + cif + '\'' +
                ", pais='" + pais + '\'' +
                '}';
    }
}
