package es.futurespace.intranet.entity.fichajes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

/**
 * Entidad de la tabla AC_MANTENIMIENTO_FICHAJES con sus campos correspondientes fechaRegistro y descripción
 * Contiene los registros de volcado de fichajes o de cálculo de horas totales
 */

@Entity
@Table(name = "AC_MANTENIMIENTO_FICHAJES")
public class AcMantenimientoFichajes {

    @Id
    @Column(name = "idMantenimientoFichajes", nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idMantenimientoFichajes;

    @Column(name = "fechaRegistro", nullable = false)
    private Date fechaRegistro;

    @Column(name = "descripción", nullable = false)
    private String descripción;

    public AcMantenimientoFichajes() {
    }

    public AcMantenimientoFichajes(Integer idMantenimientoFichajes, Date fechaRegistro, String descripción) {
        this.idMantenimientoFichajes = idMantenimientoFichajes;
        this.fechaRegistro = fechaRegistro;
        this.descripción = descripción;
    }

    public Integer getIdMantenimientoFichajes() { return idMantenimientoFichajes; }

    public void setIdMantenimientoFichajes(Integer idMantenimientoFichajes) { this.idMantenimientoFichajes = idMantenimientoFichajes; }

    public Date getFechaRegistro() { return fechaRegistro; }

    public void setFechaRegistro(Date fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getDescripción() { return descripción; }

    public void setDescripción(String descripción) { this.descripción = descripción; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcMantenimientoFichajes that = (AcMantenimientoFichajes) o;
        return Objects.equals(idMantenimientoFichajes, that.idMantenimientoFichajes) && Objects.equals(fechaRegistro, that.fechaRegistro) && Objects.equals(descripción, that.descripción);
    }

    @Override
    public int hashCode() { return Objects.hash(idMantenimientoFichajes, fechaRegistro, descripción); }

    @Override
    public String toString() {
        return "AcMantenimientoFichajes{" +
                "idMantenimientoFichajes=" + idMantenimientoFichajes +
                ", fechaRegistro=" + fechaRegistro +
                ", descripción='" + descripción + '\'' +
                '}';
    }
}
