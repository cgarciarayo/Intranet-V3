package es.futurespace.intranet.entity.fichajes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "EM_DATOS_SESION")
public class EmDatosSesion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idInicioSesion", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @Column(name = "ultimoInicioSesion", nullable = false)
    private Date ultimoInicioSesion;

    @Column(name = "anteriorInicioSesion", nullable = false)
    private Date anteriorInicioSesion;

    @Column(name = "fechaFinSesion")
    private Date fechaFinSesion;

    @Column(name = "habilitada")
    private Integer habilitada;

    @Column(name = "iniciosSesionFallidos")
    private Integer iniciosSesionFallidos;

    @Column(name = "fechaDesbloqueo")
    private Date fechaDesbloqueo;

    public EmDatosSesion() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public Date getUltimoInicioSesion() {
        return ultimoInicioSesion;
    }

    public void setUltimoInicioSesion(Date ultimoInicioSesion) {
        this.ultimoInicioSesion = ultimoInicioSesion;
    }

    public Date getAnteriorInicioSesion() {
        return anteriorInicioSesion;
    }

    public void setAnteriorInicioSesion(Date anteriorInicioSesion) {
        this.anteriorInicioSesion = anteriorInicioSesion;
    }

    public Date getFechaFinSesion() {
        return fechaFinSesion;
    }

    public void setFechaFinSesion(Date fechaFinSesion) {
        this.fechaFinSesion = fechaFinSesion;
    }

    public Integer getHabilitada() { return habilitada; }

    public void setHabilitada(Integer habilitada) { this.habilitada = habilitada; }

    public Integer getIniciosSesionFallidos() { return iniciosSesionFallidos; }

    public void setIniciosSesionFallidos(Integer iniciosSesionFallidos) { this.iniciosSesionFallidos = iniciosSesionFallidos;  }

    public Date getFechaDesbloqueo() { return fechaDesbloqueo; }

    public void setFechaDesbloqueo(Date fechaDesbloqueo) { this.fechaDesbloqueo = fechaDesbloqueo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmDatosSesion that = (EmDatosSesion) o;
        return Objects.equals(id, that.id) && Objects.equals(empleado, that.empleado) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(ultimoInicioSesion, that.ultimoInicioSesion) && Objects.equals(anteriorInicioSesion, that.anteriorInicioSesion) && Objects.equals(fechaFinSesion, that.fechaFinSesion) && Objects.equals(habilitada, that.habilitada) && Objects.equals(iniciosSesionFallidos, that.iniciosSesionFallidos) && Objects.equals(fechaDesbloqueo, that.fechaDesbloqueo);
    }


    @Override
    public int hashCode() {
        return Objects.hash(id, empleado, idCiaEmpleado, ultimoInicioSesion, anteriorInicioSesion, fechaFinSesion, habilitada, iniciosSesionFallidos, fechaDesbloqueo);
    }

    @Override
    public String toString() {
        return "EmDatosSesion{" +
                "id=" + id +
                ", empleado=" + empleado +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", ultimoInicioSesion=" + ultimoInicioSesion +
                ", anteriorInicioSesion=" + anteriorInicioSesion +
                ", fechaFinSesion=" + fechaFinSesion +
                ", habilitada=" + habilitada +
                ", iniciosSesionFallidos=" + iniciosSesionFallidos +
                ", fechaDesbloqueo=" + fechaDesbloqueo +
                '}';
    }
}