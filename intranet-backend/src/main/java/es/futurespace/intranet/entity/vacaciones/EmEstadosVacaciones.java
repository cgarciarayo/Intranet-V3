package es.futurespace.intranet.entity.vacaciones;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "EM_ESTADOS_VACACIONES")
public class EmEstadosVacaciones {

    @Id
    @Column(name = "idEstadosVacaciones", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadosVacaciones;

    @Column(name="estado", length = 10)
    @Type(type = "string")
    private String estado;

    @Column(name="descripcion", length = 60)
    @Type(type = "string")
    private String descripcion;

    /**
     * Constructor por defecto
     */
    public EmEstadosVacaciones(){}

    /**
     * Constructor creado
     *
     * @param idEstadosVacaciones el id de EmEstadosVacaciones
     * @param estado el estado de las vacaciones solicitadas
     * @param descripcion descripción del registro de EmEstadosVacaciones
     */
    public EmEstadosVacaciones(Integer idEstadosVacaciones, String estado, String descripcion) {
        this.idEstadosVacaciones = idEstadosVacaciones;
        this.estado = estado;
        this.descripcion = descripcion;
    }

    /**
     * Constructor creado
     *
     * @param emEstadosVacaciones el objeto de EmEstadosVacaciones
     */
    public EmEstadosVacaciones(EmEstadosVacaciones emEstadosVacaciones) {
        this.idEstadosVacaciones = emEstadosVacaciones.idEstadosVacaciones;
        this.estado = emEstadosVacaciones.estado;
        this.descripcion = emEstadosVacaciones.descripcion;
    }

    /**
     * Devuelve idEstadosVacaciones
     * @return idEstadosVacaciones el id de EmEstadosVacaciones
     */
    public Integer getIdEstadosVacaciones() {
        return idEstadosVacaciones;
    }

    /**
     * Setea el idEstadosVacaciones
     * @param idEstadosVacaciones el id de EmEstadosVacaciones
     */
    public void setIdEstadosVacaciones(Integer idEstadosVacaciones) {
        this.idEstadosVacaciones = idEstadosVacaciones;
    }

    /**
     * Devuelve el estado
     * @return estado el estado de EmEstadosVacaciones
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Setea el estado
     * @param estado el estado de EmEstadosVacaciones
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Devuelve la descripción
     * @return descripción la descripcion de EmEstadosVacaciones
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Setea la descripción
     * @param descripcion la descripcion de EmEstadosVacaciones
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Metodo equals de la entidad
     * @param o objeto pasado por parametro para comparar
     * @return false/true el resultado de comparar
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmEstadosVacaciones that = (EmEstadosVacaciones) o;
        return Objects.equals(idEstadosVacaciones, that.idEstadosVacaciones) && Objects.equals(estado, that.estado) && Objects.equals(descripcion, that.descripcion);
    }

    /**
     * Metodo HashCode de la entidad
     * @return result
     */
    @Override
    public int hashCode() {
        return Objects.hash(idEstadosVacaciones, estado, descripcion);
    }

    /**
     * Metodo toString para devolver el contenido del objeto
     * @return EmEstadosVacaciones el objeto EmEstadosVacaciones
     */
    @Override
    public String toString() {
        return "EmEstadosVacaciones{" +
                "idEstadosVacaciones=" + idEstadosVacaciones +
                ", estado='" + estado + '\'' +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
