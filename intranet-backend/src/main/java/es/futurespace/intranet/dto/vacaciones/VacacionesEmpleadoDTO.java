package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.dto.SelectorEmpleadosDTO;

import java.util.Objects;

public class VacacionesEmpleadoDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String email;

    private SelectorEmpleadosDTO manager;

    public VacacionesEmpleadoDTO() {
    }

    public VacacionesEmpleadoDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, SelectorEmpleadosDTO manager) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.manager = manager;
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

    public SelectorEmpleadosDTO getManager() {
        return manager;
    }

    public void setManager(SelectorEmpleadosDTO manager) {
        this.manager = manager;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VacacionesEmpleadoDTO that = (VacacionesEmpleadoDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(primerApellido, that.primerApellido) && Objects.equals(segundoApellido, that.segundoApellido) && Objects.equals(email, that.email) && Objects.equals(manager, that.manager);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, primerApellido, segundoApellido, email, manager);
    }

    @Override
    public String toString() {
        return "VacacionesEmpleadoDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                ", email='" + email + '\'' +
                ", manager=" + manager +
                '}';
    }
}
