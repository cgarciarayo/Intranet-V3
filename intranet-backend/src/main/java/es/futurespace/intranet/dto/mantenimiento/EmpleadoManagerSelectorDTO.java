package es.futurespace.intranet.dto.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import java.util.Objects;

public class EmpleadoManagerSelectorDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private Integer idCiaManager;

    private String manNombre;

    private String manPrimerApellido;


    public EmpleadoManagerSelectorDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, EmEmpleados manager) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.idCiaManager = manager != null ? manager.getIdCiaEmpleado() : null;
        this.manNombre = manager != null ? manager.getNombre() : null;
        this.manPrimerApellido = manager != null ? manager.getPrimerApellido() : null;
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

    public Integer getIdCiaManager() {
        return idCiaManager;
    }

    public void setIdCiaManager(Integer idCiaManager) {
        this.idCiaManager = idCiaManager;
    }

    public String getManNombre() {
        return manNombre;
    }

    public void setManNombre(String manNombre) {
        this.manNombre = manNombre;
    }

    public String getManPrimerApellido() {
        return manPrimerApellido;
    }

    public void setManPrimerApellido(String manPrimerApellido) {
        this.manPrimerApellido = manPrimerApellido;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmpleadoManagerSelectorDTO that = (EmpleadoManagerSelectorDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(primerApellido, that.primerApellido) && Objects.equals(segundoApellido, that.segundoApellido) && Objects.equals(idCiaManager, that.idCiaManager) && Objects.equals(manNombre, that.manNombre) && Objects.equals(manPrimerApellido, that.manPrimerApellido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, primerApellido, segundoApellido, idCiaManager, manNombre, manPrimerApellido);
    }

    @Override
    public String toString() {
        return "EmpleadoManagerSelectorDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                ", idCiaManager=" + idCiaManager +
                ", manNombre='" + manNombre + '\'' +
                ", manPrimerApellido='" + manPrimerApellido + '\'' +
                '}';
    }
}
