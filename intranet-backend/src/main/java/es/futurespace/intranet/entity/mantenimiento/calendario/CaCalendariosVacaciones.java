package es.futurespace.intranet.entity.mantenimiento.calendario;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;

@Entity
@Table(name = "CA_CALENDARIOS_VACACIONES")
public class CaCalendariosVacaciones {

    @Id
    @Column(name = "idCalendarioVacaciones", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idCalendarioVacaciones;

    @Column(name = "periodoAplicacion", nullable = false)
    private Integer periodoAplicacion;

    @Column(name = "diasVacaciones")
    private Integer diasVacaciones;

    @Column(name = "fechaCaducidad")
    private java.sql.Date fechaCaducidad;

    public Integer getIdCalendarioVacaciones() {
        return idCalendarioVacaciones;
    }

    public void setIdCalendarioVacaciones(Integer idCalendarioVacaciones) {
        this.idCalendarioVacaciones = idCalendarioVacaciones;
    }

    public Integer getPeriodoAplicacion() {
        return periodoAplicacion;
    }

    public void setPeriodoAplicacion(Integer periodoAplicacion) {
        this.periodoAplicacion = periodoAplicacion;
    }

    public Integer getDiasVacaciones() {
        return diasVacaciones;
    }

    public void setDiasVacaciones(Integer diasVacaciones) {
        this.diasVacaciones = diasVacaciones;
    }

    public Date getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(Date fechaCaducidad) {
        this.fechaCaducidad = fechaCaducidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaCalendariosVacaciones that = (CaCalendariosVacaciones) o;
        return Objects.equals(idCalendarioVacaciones, that.idCalendarioVacaciones) && Objects.equals(periodoAplicacion, that.periodoAplicacion) && Objects.equals(diasVacaciones, that.diasVacaciones) && Objects.equals(fechaCaducidad, that.fechaCaducidad);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCalendarioVacaciones, periodoAplicacion, diasVacaciones, fechaCaducidad);
    }

    @Override
    public String toString() {
        return "CaCalendariosVacaciones{" +
                "idCalendarioVacaciones=" + idCalendarioVacaciones +
                ", periodoAplicacion=" + periodoAplicacion +
                ", diasVacaciones=" + diasVacaciones +
                ", fechaCaducidad=" + fechaCaducidad +
                '}';
    }
}
