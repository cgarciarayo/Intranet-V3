package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class EstadoValidacionRTDTO {

    private Integer idCiaEmpleado;
    private String nombre;
    private List<ProyectoPeriodoDTO> proyectos;

    /**Constructor por defecto **/
    public EstadoValidacionRTDTO() {
    }
    /**Constructor con parámetros **/
    public EstadoValidacionRTDTO(Integer idCiaEmpleado, String nombre, List<ProyectoPeriodoDTO> proyectos) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.proyectos = proyectos;
    }
    /**Getters and Setters **/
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

    public List<ProyectoPeriodoDTO> getProyectos() {
        return proyectos;
    }

    public void setProyectos(List<ProyectoPeriodoDTO> proyectos) {
        this.proyectos = proyectos;
    }
    /** Equals and HashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EstadoValidacionRTDTO that = (EstadoValidacionRTDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(proyectos, that.proyectos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, proyectos);
    }
    /** toString **/
    @Override
    public String toString() {
        return "EstadoValidacionRTDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", proyectos=" + proyectos +
                '}';
    }
}
