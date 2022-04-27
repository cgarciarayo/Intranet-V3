package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import java.util.Objects;

public class VacacionesPasadasDTO {

    private Integer idCiaEmpleado;

    private String empleado;

    private String manager;

    private Integer diasVacacionesPasado;

    private Integer diasVacacionesPresente;

    public VacacionesPasadasDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, EmEmpleados manager, Integer diasVacacionesPasado, Integer diasVacacionesPresente) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.empleado = nombre + " " + primerApellido + " " + segundoApellido;
        this.manager = manager != null ? manager.getNombre() + " " + manager.getPrimerApellido() + " " + manager.getSegundoApellido() : null;
        this.diasVacacionesPasado = diasVacacionesPasado;
        this.diasVacacionesPresente = diasVacacionesPresente;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public String getEmpleado() {
        return empleado;
    }

    public void setEmpleado(String empleado) {
        this.empleado = empleado;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    public Integer getDiasVacacionesPasado() {
        return diasVacacionesPasado;
    }

    public void setDiasVacacionesPasado(Integer diasVacacionesPasado) {
        this.diasVacacionesPasado = diasVacacionesPasado;
    }

    public Integer getDiasVacacionesPresente() {
        return diasVacacionesPresente;
    }

    public void setDiasVacacionesPresente(Integer diasVacacionesPresente) {
        this.diasVacacionesPresente = diasVacacionesPresente;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VacacionesPasadasDTO that = (VacacionesPasadasDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(empleado, that.empleado) && Objects.equals(manager, that.manager) && Objects.equals(diasVacacionesPasado, that.diasVacacionesPasado) && Objects.equals(diasVacacionesPresente, that.diasVacacionesPresente);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, empleado, manager, diasVacacionesPasado, diasVacacionesPresente);
    }

    @Override
    public String toString() {
        return "VacacionesPasadasDTO{" +
                "idCiaEmpleado='" + idCiaEmpleado + '\'' +
                ", empleado='" + empleado + '\'' +
                ", manager='" + manager + '\'' +
                ", diasVacacionesPasado=" + diasVacacionesPasado +
                ", diasVacacionesPresente=" + diasVacacionesPresente +
                '}';
    }
}
