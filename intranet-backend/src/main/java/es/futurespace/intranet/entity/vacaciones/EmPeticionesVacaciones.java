package es.futurespace.intranet.entity.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Entity
@Table(name="EM_PETICIONES_VACACIONES")
public class EmPeticionesVacaciones implements Serializable {

    @Id
    @Column(name = "idPeticionesVacaciones", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idPeticionesVacaciones;

    @Column(name= "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @Column(name = "idEstadoVacaciones")
    private Integer idEstadoVacaciones;

    @ManyToOne
    @JoinColumn(name = "idEstadoVacaciones",
            referencedColumnName = "idEstadoVacaciones", insertable = false, updatable = false)
    private EmEstadosVacaciones estadoVacaciones;



    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado",
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "fechaInicio")
    private java.sql.Date fechaInicio;

    @Column(name = "fechaFin")
    private java.sql.Date fechaFin;

    @Type(type = "string")
    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Type(type = "string")
    @Column(name = "proyectosAsignados", length = 300)
    private String proyectosAsignados;

    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    public Integer getIdPeticionesVacaciones() {
        return idPeticionesVacaciones;
    }

    public void setIdPeticionesVacaciones(Integer idPeticionesVacaciones) {
        this.idPeticionesVacaciones = idPeticionesVacaciones;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public Integer getIdEstadoVacaciones() {
        return idEstadoVacaciones;
    }

    public void setIdEstadoVacaciones(Integer idEstadoVacaciones) {
        this.idEstadoVacaciones = idEstadoVacaciones;
    }

    public EmEstadosVacaciones getEstadoVacaciones() {
        return estadoVacaciones;
    }

    public void setEstadoVacaciones(EmEstadosVacaciones estadoVacaciones) {
        this.estadoVacaciones = estadoVacaciones;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public java.util.Date getFechaAlta() {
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

    public java.util.Date getFechaModi() {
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getProyectosAsignados() {
        return proyectosAsignados;
    }

    public void setProyectosAsignados(String proyectosAsignados) {
        this.proyectosAsignados = proyectosAsignados;
    }

    public EmEmpleados getEmpleado() { return empleado;  }

    public void setEmpleado(EmEmpleados empleado) { this.empleado = empleado; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmPeticionesVacaciones that = (EmPeticionesVacaciones) o;
        return Objects.equals(idPeticionesVacaciones, that.idPeticionesVacaciones) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(idEstadoVacaciones, that.idEstadoVacaciones) && Objects.equals(estadoVacaciones, that.estadoVacaciones) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) && Objects.equals(descripcion, that.descripcion) && Objects.equals(proyectosAsignados, that.proyectosAsignados);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPeticionesVacaciones, idCiaEmpleado, idEstadoVacaciones, estadoVacaciones, fechaInicio, fechaFin, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, descripcion, proyectosAsignados);
    }

    @Override
    public String toString() {
        return "EmPeticionesVacaciones{" +
                "idPeticionesVacaciones=" + idPeticionesVacaciones +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", idEstadoVacaciones=" + idEstadoVacaciones +
                ", estadoVacaciones=" + estadoVacaciones +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", descripcion='" + descripcion + '\'' +
                ", proyectosAsignados='" + proyectosAsignados + '\'' +
                '}';
    }
}
