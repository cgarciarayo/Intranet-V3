package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class EstadoValidacionManagerDTO {

    private Integer idCiaEmpleado;
    private String nombre;
    private List<EmpleadoPeriodoDTO> empleados;

    /**contructor por defecto **/
    public EstadoValidacionManagerDTO() {
    }

    /**contructor con parámetros **/
    public EstadoValidacionManagerDTO(Integer idCiaEmpleado, List<EmpleadoPeriodoDTO> empleados) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.empleados = empleados;
    }
    /** getters and setters **/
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


    public List<EmpleadoPeriodoDTO> getEmpleados() {
        return empleados;
    }

    public void setEmpleados(List<EmpleadoPeriodoDTO> empleados) {
        this.empleados = empleados;
    }

    /** equeals and hashcode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EstadoValidacionManagerDTO that = (EstadoValidacionManagerDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(empleados, that.empleados);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, empleados);
    }

    /** toString**/

}
