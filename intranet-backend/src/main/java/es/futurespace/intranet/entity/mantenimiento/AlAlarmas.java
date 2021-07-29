package es.futurespace.intranet.entity.mantenimiento;


import javax.persistence.*;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name = "AL_ALARMAS")
public class AlAlarmas {

    @Id
    @Column(name = "idAlarma", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idAlarma;

    @Column(name = "nombre", length = 45, nullable = false)
    private String nombre;

    @Column(name = "descripcion", length = 150, nullable = false)
    private String descripcion;

    @Column(name = "periodicidad", nullable = false)
    private Integer periodicidad;

    @Column(name = "tipoNotificacion", length = 30, nullable = false)
    private String tipoNotificacion;

    @Column(name = "consulta", length = 3000)
    private String consulta;

    @Column(name = "asunto", length = 100, nullable = false)
    private String asunto;

    @Column(name = "plantilla", length = 2000, nullable = false)
    private String plantilla;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja", length = 11)
    private Integer idCiaUsuarioBaja;

    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", length = 11, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 11)
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaInicio")
    private Date fechaInicio;

    @Column(name = "columnasEmail")
    private Integer columnasEmail;

    @Column(name = "tipoAlarma", nullable = false)
    private Boolean tipoAlarma;

    @Column(name = "estado", nullable = false)
    private Boolean estado;

    public Integer getIdAlarma() {
        return idAlarma;
    }

    public void setIdAlarma(Integer idAlarma) {
        this.idAlarma = idAlarma;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getPeriodicidad() {
        return periodicidad;
    }

    public void setPeriodicidad(Integer periodicidad) {
        this.periodicidad = periodicidad;
    }

    public String getTipoNotificacion() {
        return tipoNotificacion;
    }

    public void setTipoNotificacion(String tipoNotificacion) {
        this.tipoNotificacion = tipoNotificacion;
    }

    public String getConsulta() {
        return consulta;
    }

    public void setConsulta(String consulta) {
        this.consulta = consulta;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getPlantilla() {
        return plantilla;
    }

    public void setPlantilla(String plantilla) {
        this.plantilla = plantilla;
    }

    public Date getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Integer getIdCiaUsuarioBaja() {
        return idCiaUsuarioBaja;
    }

    public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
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

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Integer getColumnasEmail() {
        return columnasEmail;
    }

    public void setColumnasEmail(Integer columnasEmail) {
        this.columnasEmail = columnasEmail;
    }

    public Boolean getTipoAlarma() {
        return tipoAlarma;
    }

    public void setTipoAlarma(Boolean tipoAlarma) {
        this.tipoAlarma = tipoAlarma;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AlAlarmas alAlarmas = (AlAlarmas) o;
        return idAlarma.equals(alAlarmas.idAlarma) &&
                nombre.equals(alAlarmas.nombre) &&
                descripcion.equals(alAlarmas.descripcion) &&
                periodicidad.equals(alAlarmas.periodicidad) &&
                tipoNotificacion.equals(alAlarmas.tipoNotificacion) &&
                Objects.equals(consulta, alAlarmas.consulta) &&
                asunto.equals(alAlarmas.asunto) &&
                plantilla.equals(alAlarmas.plantilla) &&
                Objects.equals(fechaBaja, alAlarmas.fechaBaja) &&
                idCiaUsuarioBaja.equals(alAlarmas.idCiaUsuarioBaja) &&
                Objects.equals(fechaAlta, alAlarmas.fechaAlta) &&
                Objects.equals(idCiaUsuarioAlta, alAlarmas.idCiaUsuarioAlta) &&
                Objects.equals(fechaModi, alAlarmas.fechaModi) &&
                Objects.equals(idCiaUsuarioModi, alAlarmas.idCiaUsuarioModi) &&
                Objects.equals(fechaInicio, alAlarmas.fechaInicio) &&
                Objects.equals(columnasEmail, alAlarmas.columnasEmail) &&
                tipoAlarma.equals(alAlarmas.tipoAlarma) &&
                estado.equals(alAlarmas.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idAlarma, nombre, descripcion, periodicidad, tipoNotificacion, consulta, asunto, plantilla, fechaBaja, idCiaUsuarioBaja, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaInicio, columnasEmail, tipoAlarma, estado);
    }

    @Override
    public String toString() {
        return "AlAlarmas{" +
                "idAlarma=" + idAlarma +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", periodicidad=" + periodicidad +
                ", tipoNotificacion='" + tipoNotificacion + '\'' +
                ", consulta='" + consulta + '\'' +
                ", asunto='" + asunto + '\'' +
                ", plantilla='" + plantilla + '\'' +
                ", fechaBaja=" + fechaBaja +
                ", IdCiaUsuarioBaja=" + idCiaUsuarioBaja +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", fechaInicio=" + fechaInicio +
                ", columnasEmail='" + columnasEmail + '\'' +
                ", tipoAlarma=" + tipoAlarma +
                ", estado=" + estado +
                '}';
    }
}
