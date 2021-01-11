package es.futurespace.intranet.entity.mantenimiento;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CL_CALENDARIOS")
public class ClCalendario {

    //id del calendario
    @Id
    @Column(name = "idCalendario", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCalendario;
    //@Temporal(TemporalType.DATE) Fecha de inicio de las jornadas/dias
    @Column(name = "fechaInicio", nullable = false)
    private java.sql.Date fechaInicio;
    //@Temporal(TemporalType.DATE) Fecha de fin de las jornadas/dias
    @Column(name = "fechaFin", nullable = false)
    private java.sql.Date fechaFin;
    //Nombre de los dias
    @Column(name = "nombre", nullable = false)
    private String nombre;
    //Id de la oficina de procedencia
    @Column(name="idOficina", nullable = false)
    private Integer idOficina;
    //numero de horas correspondientes a ese dia/s
    @Column(name = "numeroHoras", precision = 5, scale = 2)
    private BigDecimal numeroHoras;
    //fecha en la que se da de alta el/los dia/s
    @Column(name = "fechaAlta")
    private Date fechaAlta;
    //usuario que da de alta el/los dia/s
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;
    //Ultima fecha en que se modifico el dia/s
    @Column(name = "fechaModi")
    private Date fechaModi;
    //Ultimo usuario que modifico el dia/s
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    //GETTERS Y SETTERS

    public Integer getIdCalendario() {
        return idCalendario;
    }
    public void setIdCalendario(Integer idCalendario) {
        this.idCalendario = idCalendario;
    }

    public java.sql.Date getFechaInicio() {
        return fechaInicio;
    }
    public void setFechaInicio(java.sql.Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public java.sql.Date getFechaFin() {
        return fechaFin;
    }
    public void setFechaFin(java.sql.Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getIdOficina() {
        return idOficina;
    }
    public void setIdOficina(Integer idOficina) {
        this.idOficina = idOficina;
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

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }
    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }
    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }
    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ClCalendario)) return false;
        ClCalendario that = (ClCalendario) o;
        return Objects.equals(getIdCalendario(), that.getIdCalendario()) && Objects.equals(getFechaInicio(), that.getFechaInicio()) && Objects.equals(getFechaFin(), that.getFechaFin()) && Objects.equals(getNombre(), that.getNombre()) && Objects.equals(getIdOficina(), that.getIdOficina()) && Objects.equals(getNumeroHoras(), that.getNumeroHoras()) && Objects.equals(getFechaAlta(), that.getFechaAlta()) && Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta()) && Objects.equals(getFechaModi(), that.getFechaModi()) && Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdCalendario(), getFechaInicio(), getFechaFin(), getNombre(), getIdOficina(), getNumeroHoras(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi());
    }

    @Override
    public String toString() {
        return "ClCalendario{" +
                "idCalendario=" + idCalendario +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", nombre='" + nombre + '\'' +
                ", idOficina=" + idOficina +
                ", numeroHoras=" + numeroHoras +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta='" + idCiaUsuarioAlta + '\'' +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi='" + idCiaUsuarioModi + '\'' +
                '}';
    }

}
