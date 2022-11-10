package es.futurespace.intranet.dto;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.oficinas.CtOficinas;

import java.util.List;
import java.util.Objects;

public class EmpleadosDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String email;

    private List<CtRoles> roles;

    private CtOficinas oficina;

    private CtPuestos puesto;

    private List<Integer> idRoles;
    private String nombreCompletoManager;

    public List<Integer> getIdRoles() {
        return idRoles;
    }

    public void setIdRoles(List<Integer> idRoles) {
        this.idRoles = idRoles;
    }

    public EmpleadosDTO() {
    }

    public EmpleadosDTO(Integer idCiaEmpleado, List<Integer> idRoles) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.idRoles = idRoles;
    }
    public EmpleadosDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, List<CtRoles> roles, CtOficinas oficina, CtPuestos puesto) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.roles = roles;
        this.oficina = oficina;
        this.puesto = puesto;
    }
    public EmpleadosDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, List<CtRoles> roles, CtOficinas oficina, CtPuestos puesto, String nombreCompletoManager) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.roles = roles;
        this.oficina = oficina;
        this.puesto = puesto;
        this.nombreCompletoManager = nombreCompletoManager;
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

    public List<CtRoles> getRoles() { return roles; }

    public void setRoles(List<CtRoles> roles) { this.roles = roles; }

    public CtOficinas getOficina() { return oficina; }

    public void setOficina(CtOficinas oficina) { this.oficina = oficina; }

    public CtPuestos getPuesto() { return puesto; }

    public void setPuesto(CtPuestos puesto) { this.puesto = puesto; }

    public String getNombreCompletoManager() {
        return nombreCompletoManager;
    }

    public void setNombreCompletoManager(String nombreCompletoManager) {
        this.nombreCompletoManager = nombreCompletoManager;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmpleadosDTO that = (EmpleadosDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(primerApellido, that.primerApellido) && Objects.equals(segundoApellido, that.segundoApellido) && Objects.equals(email, that.email) && Objects.equals(roles, that.roles) && Objects.equals(oficina, that.oficina) && Objects.equals(puesto, that.puesto) && Objects.equals(idRoles, that.idRoles) && Objects.equals(nombreCompletoManager, that.nombreCompletoManager);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, primerApellido, segundoApellido, email, roles, oficina, puesto, idRoles, nombreCompletoManager);
    }

    @Override
    public String toString() {
        return "EmpleadosDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                ", email='" + email + '\'' +
                ", roles=" + roles +
                ", oficina=" + oficina +
                ", puesto=" + puesto +
                ", idRoles=" + idRoles +
                ", nombreCompletoManager='" + nombreCompletoManager + '\'' +
                '}';
    }
}
