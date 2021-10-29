package es.futurespace.intranet.entity.fichajes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "AC_FICHAJES_EXTERNOS_HORAS_TOTALES")
public class AcFichajesExternosHorasTotales {

    @Id
    @Column(name = "idFichajeExternoHorasTotales", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int idFichajeExternoHorasTotales;

    @Column(name = "fecha", nullable = false)
    private Date fecha;

    @Column(name = "idUsuario", nullable = false)
    private Integer idUsuario;

    @Column(name = "tiempoTotal", nullable = false)
    private Integer tiempoTotal;

    @Column(name = "estado", nullable = false, length = 15)
    private String estado;

    public AcFichajesExternosHorasTotales() { }

    public AcFichajesExternosHorasTotales(int idFichajeExternoHorasTotales, Date fecha,
                                          Integer idUsuario, Integer tiempoTotal, String estado) {
        this.idFichajeExternoHorasTotales = idFichajeExternoHorasTotales;
        this.fecha = fecha;
        this.idUsuario = idUsuario;
        this.tiempoTotal = tiempoTotal;
        this.estado = estado;
    }

    public int getIdFichajeExternoHorasTotales() {
        return idFichajeExternoHorasTotales;
    }

    public void setIdFichajeExternoHorasTotales(int idFichajeExternoHorasTotales) {
        this.idFichajeExternoHorasTotales = idFichajeExternoHorasTotales;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Integer getTiempoTotal() {
        return tiempoTotal;
    }

    public void setTiempoTotal(Integer tiempoTotal) {
        this.tiempoTotal = tiempoTotal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcFichajesExternosHorasTotales that = (AcFichajesExternosHorasTotales) o;
        return idFichajeExternoHorasTotales == that.idFichajeExternoHorasTotales &&
                fecha.equals(that.fecha) &&
                idUsuario.equals(that.idUsuario) &&
                tiempoTotal.equals(that.tiempoTotal) &&
                estado.equals(that.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idFichajeExternoHorasTotales, fecha, idUsuario, tiempoTotal, estado);
    }

    @Override
    public String toString() {
        return "AcFichajesExternosHorasTotales{" +
                "idFichajeExternoHorasTotales=" + idFichajeExternoHorasTotales +
                ", fecha=" + fecha +
                ", idUsuario=" + idUsuario +
                ", tiempoTotal=" + tiempoTotal +
                ", estado='" + estado + '\'' +
                '}';
    }
}
