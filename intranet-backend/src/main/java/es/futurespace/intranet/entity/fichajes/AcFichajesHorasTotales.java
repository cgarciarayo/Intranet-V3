package es.futurespace.intranet.entity.fichajes;


import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "AC_FICHAJES_HORAS_TOTALES")
public class AcFichajesHorasTotales {

    @Id
    @Column(name = "idFichajeHorasTotales", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idFichajeHorasTotales;

    @Column(name = "fechaJornada", nullable = false)
    private Date fechaJornada;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @Column(name = "tiempoTotal", nullable = false)
    private Integer tiempoTotal;

    @Column(name = "estado", nullable = false, length = 15)
    private String estado;

    public AcFichajesHorasTotales() {
    }

    public AcFichajesHorasTotales(int idFichajeHorasTotales, Date fechaJornada, Integer idCiaEmpleado, Integer tiempoTotal, String estado) {
        this.idFichajeHorasTotales = idFichajeHorasTotales;
        this.fechaJornada = fechaJornada;
        this.idCiaEmpleado = idCiaEmpleado;
        this.tiempoTotal = tiempoTotal;
        this.estado = estado;
    }

    public int getIdFichajeHorasTotales() {return idFichajeHorasTotales;}

    public void setIdFichajeHorasTotales(int idFichajeHorasTotales) {this.idFichajeHorasTotales = idFichajeHorasTotales; }

    public Date getFechaJornada() {return fechaJornada;}

    public void setFechaJornada(Date fechaJornada) {this.fechaJornada = fechaJornada;}

    public Integer getIdCiaEmpleado() {return idCiaEmpleado;}

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {this.idCiaEmpleado = idCiaEmpleado;}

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
        AcFichajesHorasTotales that = (AcFichajesHorasTotales) o;
        return idFichajeHorasTotales == that.idFichajeHorasTotales &&
                fechaJornada.equals(that.fechaJornada) &&
                idCiaEmpleado.equals(that.idCiaEmpleado) &&
                tiempoTotal.equals(that.tiempoTotal) &&
                estado.equals(that.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idFichajeHorasTotales, fechaJornada, idCiaEmpleado, tiempoTotal, estado);
    }

    @Override
    public String toString() {
        return "AcFichajesHorasTotales{" +
                "idFichajeHorasTotales=" + idFichajeHorasTotales +
                ", fechaJornada=" + fechaJornada +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", tiempoTotal=" + tiempoTotal +
                ", estado='" + estado + '\'' +
                '}';
    }
}
