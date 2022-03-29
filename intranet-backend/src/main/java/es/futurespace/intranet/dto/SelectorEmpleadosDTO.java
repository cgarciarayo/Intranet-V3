package es.futurespace.intranet.dto;

import java.util.Objects;

public class SelectorEmpleadosDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String email;

    public SelectorEmpleadosDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SelectorEmpleadosDTO that = (SelectorEmpleadosDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(primerApellido, that.primerApellido) && Objects.equals(segundoApellido, that.segundoApellido) && Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, primerApellido, segundoApellido, email);
    }

    @Override
    public String toString() {
        return "SelectorEmpleadosDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
