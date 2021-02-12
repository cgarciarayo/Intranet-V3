package es.futurespace.intranet.entity.fichajes;


import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "AC_FICHAJES_HORAS_TOTALES")
public class AcFichajesHorasTotales {

    @EmbeddedId
    private AcFichajesHorasTotalesPK acFichajesHorasTotalesPK;

    @Column(name = "tiempoTotal", nullable = false)
    private Integer tiempoTotal;

    @Column(name = "estado", nullable = false, length = 15)
    private String estado;

    public AcFichajesHorasTotales() {
    }

    public AcFichajesHorasTotales(AcFichajesHorasTotalesPK acFichajesHorasTotalesPK, Integer tiempoTotal, String estado) {
        this.acFichajesHorasTotalesPK = acFichajesHorasTotalesPK;
        this.tiempoTotal = tiempoTotal;
        this.estado = estado;
    }

    public AcFichajesHorasTotalesPK getAcFichajesHorasTotalesPK() {
        return acFichajesHorasTotalesPK;
    }

    public void setAcFichajesHorasTotalesPK(AcFichajesHorasTotalesPK acFichajesHorasTotalesPK) {
        this.acFichajesHorasTotalesPK = acFichajesHorasTotalesPK;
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
        AcFichajesHorasTotales that = (AcFichajesHorasTotales) o;
        return acFichajesHorasTotalesPK.equals(that.acFichajesHorasTotalesPK) &&
                tiempoTotal.equals(that.tiempoTotal) &&
                estado.equals(that.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(acFichajesHorasTotalesPK, tiempoTotal, estado);
    }

    @Override
    public String toString() {
        return "AcFichajesHorasTotales{" +
                "acFichajesHorasTotalesPK=" + acFichajesHorasTotalesPK +
                ", tiempoTotal=" + tiempoTotal +
                ", estado='" + estado + '\'' +
                '}';
    }
}
