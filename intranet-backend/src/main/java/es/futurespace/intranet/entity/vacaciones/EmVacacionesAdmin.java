package es.futurespace.intranet.entity.vacaciones;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "EM_VACACIONES_ADMIN")
public class EmVacacionesAdmin {

    @Id
    @Column(name = "idVacacionesAdmin", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idVacacionesAdmin;

    @Type(type = "string")
    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Column(name = "numVacaciones")
    private Integer numVacaciones;

    @Column(name = "fechaCaducidad")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCaducidad;

    @Type(type = "string")
    @Column(name = "cargadas", length = 2)
    private String cargadas;

    public EmVacacionesAdmin(){}

    public Integer getIdVacacionesAdmin() {
        return idVacacionesAdmin;
    }

    public void setIdVacacionesAdmin(Integer idVacacionesAdmin) {
        this.idVacacionesAdmin = idVacacionesAdmin;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getNumVacaciones() {
        return numVacaciones;
    }

    public void setNumVacaciones(Integer numVacaciones) {
        this.numVacaciones = numVacaciones;
    }

    public Date getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(Date fechaCaducidad) {
        this.fechaCaducidad = fechaCaducidad;
    }

    public String getCargadas() {
        return cargadas;
    }

    public void setCargadas(String cargadas) {
        this.cargadas = cargadas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmVacacionesAdmin that = (EmVacacionesAdmin) o;
        return Objects.equals(idVacacionesAdmin, that.idVacacionesAdmin) && Objects.equals(descripcion, that.descripcion) && Objects.equals(numVacaciones, that.numVacaciones) && Objects.equals(fechaCaducidad, that.fechaCaducidad) && Objects.equals(cargadas, that.cargadas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idVacacionesAdmin, descripcion, numVacaciones, fechaCaducidad, cargadas);
    }

    @Override
    public String toString() {
        return "EmVacacionesAdmin{" +
                "idVacacionesAdmin=" + idVacacionesAdmin +
                ", descripcion='" + descripcion + '\'' +
                ", numVacaciones=" + numVacaciones +
                ", fechaCaducidad=" + fechaCaducidad +
                ", cargadas='" + cargadas + '\'' +
                '}';
    }
}
