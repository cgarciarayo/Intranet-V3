package es.futurespace.intranet.entity.vacaciones;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "VC_VACACIONES_DATOS_GENERALES")
public class VcVacacionesDatosGenerales {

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
    private java.sql.Date fechaCaducidad;

    @Column(name = "cargadas")
    private Boolean cargadas;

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

    public java.sql.Date getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(java.sql.Date fechaCaducidad) {
        this.fechaCaducidad = fechaCaducidad;
    }

    public Boolean getCargadas() {
        return cargadas;
    }

    public void setCargadas(Boolean cargadas) {
        this.cargadas = cargadas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VcVacacionesDatosGenerales that = (VcVacacionesDatosGenerales) o;
        return Objects.equals(idVacacionesAdmin, that.idVacacionesAdmin) && Objects.equals(descripcion, that.descripcion) && Objects.equals(numVacaciones, that.numVacaciones) && Objects.equals(fechaCaducidad, that.fechaCaducidad) && Objects.equals(cargadas, that.cargadas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idVacacionesAdmin, descripcion, numVacaciones, fechaCaducidad, cargadas);
    }

    @Override
    public String toString() {
        return "VcVacacionesDatosGenerales{" +
                "idVacacionesAdmin=" + idVacacionesAdmin +
                ", descripcion='" + descripcion + '\'' +
                ", numVacaciones=" + numVacaciones +
                ", fechaCaducidad=" + fechaCaducidad +
                ", cargadas='" + cargadas + '\'' +
                '}';
    }
}
