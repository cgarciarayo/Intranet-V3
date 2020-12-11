package es.futurespace.intranet.entity.mantenimiento;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CL_CALENDARIO")
public class ClCalendario {

    //Fecha de inicio, fecha de fin, nombre y id de la oficina
    //Cuadruple ID
    @EmbeddedId
    private CalendarioPK calendarioPK;
    //numero de horas correspondientes a ese dia/s
    @Column(name = "numeroHoras", precision = 5, scale = 2)
    private BigDecimal numeroHoras;
    //fecha en la que se da de alta el/los dia/s
    @Column(name = "fechaAlta")
    private Date fechaAlta;
    //usuario que da de alta el/los dia/s
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private String idCiaUsuarioAlta;
    //Ultima fecha en que se modifico el dia/s
    @Column(name = "fechaModi")
    private Date fechaModi;
    //Ultimo usuario que modifico el dia/s
    @Column(name = "idCiaUsuarioModi")
    private String idCiaUsuarioModi;

    //CONSTRUCTORES
    public ClCalendario() {
    }

    public ClCalendario(CalendarioPK calendarioPK, BigDecimal numeroHoras, Date fechaAlta, String idCiaUsuarioAlta, Date fechaModi, String idCiaUsuarioModi) {
        this.calendarioPK = calendarioPK;
        this.numeroHoras = numeroHoras;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    //GETTERS Y SETTERS

    public CalendarioPK getCalendarioPK() {
        return calendarioPK;
    }
    public void setCalendarioPK(CalendarioPK calendarioPK) {
        this.calendarioPK = calendarioPK;
    }

    public BigDecimal getNumeroHoras() {
        return numeroHoras;
    }
    public void setNumeroHoras(BigDecimal numeroHoras) {
        this.numeroHoras = numeroHoras;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }
    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public String getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }
    public void setIdCiaUsuarioAlta(String idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }
    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public String getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }
    public void setIdCiaUsuarioModi(String idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    @Override
    public String toString() {
        return "ClCalendario{" +
                "calendarioPK=" + calendarioPK +
                ", numeroHoras=" + numeroHoras +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta='" + idCiaUsuarioAlta + '\'' +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi='" + idCiaUsuarioModi + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ClCalendario)) return false;
        ClCalendario that = (ClCalendario) o;
        return calendarioPK.equals(that.calendarioPK) &&
                getNumeroHoras().equals(that.getNumeroHoras()) &&
                Objects.equals(getFechaAlta(), that.getFechaAlta()) &&
                getIdCiaUsuarioAlta().equals(that.getIdCiaUsuarioAlta()) &&
                Objects.equals(getFechaModi(), that.getFechaModi()) &&
                Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi());
    }

    @Override
    public int hashCode() {
        return Objects.hash(calendarioPK, getNumeroHoras(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi());
    }
}
