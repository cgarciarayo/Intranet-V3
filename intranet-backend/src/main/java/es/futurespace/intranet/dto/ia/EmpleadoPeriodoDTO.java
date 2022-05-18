package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class EmpleadoPeriodoDTO {

    private Integer idCiaEmpleado;
    private String nombre;
    private List<PeriodoDTO> periodos;


    public EmpleadoPeriodoDTO() {
    }

    public EmpleadoPeriodoDTO(Integer idCiaEmpleado, String nombre) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
    }

    /** getters and setter **/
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

    public List<PeriodoDTO> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(List<PeriodoDTO> periodos) {
        this.periodos = periodos;
    }

    /**Equals and HashCode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmpleadoPeriodoDTO that = (EmpleadoPeriodoDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(periodos, that.periodos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, periodos);
    }

    /**toString **/
    @Override
    public String toString() {
        return "EmpleadoPeriodoDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", periodos=" + periodos +
                '}';
    }
}
