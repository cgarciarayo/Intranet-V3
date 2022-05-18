package es.futurespace.intranet.dto.proyectos;

import java.util.Objects;

public class ClienteLimitedDTO {

    Integer idCliente;
    String nombre;
    String cif;
    String pais;

    public ClienteLimitedDTO() {
    }

    public ClienteLimitedDTO(Integer idCliente, String nombre, String cif, String pais) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.cif = cif;
        this.pais = pais;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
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
        ClienteLimitedDTO that = (ClienteLimitedDTO) o;
        return Objects.equals(getIdCliente(), that.getIdCliente()) && Objects.equals(getNombre(), that.getNombre())
                && Objects.equals(getCif(), that.getCif()) && Objects.equals(getPais(), that.getPais());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdCliente(), getNombre(), getCif(), getPais());
    }

    @Override
    public String toString() {
        return "ClienteLimitedDTO{" +
                "idCliente=" + idCliente +
                ", nombre='" + nombre + '\'' +
                ", cif='" + cif + '\'' +
                ", pais='" + pais + '\'' +
                '}';
    }
}
