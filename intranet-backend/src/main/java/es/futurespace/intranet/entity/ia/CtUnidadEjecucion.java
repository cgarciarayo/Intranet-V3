package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;

@Entity
@Table(name = "CT_UNIDADES_EJECUCION")
public class CtUnidadEjecucion {

    @Id
    @Column(name = "idUnidadEjecucion", nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idUnidadEjecucion;

    @Column(name= "nombre", nullable = false)
    private String nombre;

    @ManyToOne
    @JoinColumn(name="idCiaDirector", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados director;

    @Column(name = "idCiaDirector", nullable = false)
    private Integer idCiaDirector;

    @ManyToOne
    @JoinColumn(name="idCiaPM", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados manager;

    @Column(name = "idCiaPM", nullable = false)
    private Integer idCiaPM;

    @Column(name = "fechaAlta", nullable = false)
    private java.sql.Date fechaAlta;

    @ManyToOne
    @JoinColumn(name="idCiaUsuarioAlta", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados usuarioAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.sql.Date fechaModi;

    @ManyToOne
    @JoinColumn(name="idCiaUsuarioModi", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados usuarioModi;

    @Column(name= "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private java.sql.Date  fechaBaja;

    @ManyToOne
    @JoinColumn(name="idCiaUsuarioBaja", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados usuarioBaja;

    @Column(name="idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    /** Contructor por defecto **/
    public CtUnidadEjecucion(){

    }

    /** Getters y Setters **/
    public Integer getIdUnidadEjecucion() {
        return idUnidadEjecucion;
    }

    public void setIdUnidadEjecucion(Integer idUnidadEjecucion) {
        this.idUnidadEjecucion = idUnidadEjecucion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public EmEmpleados getDirector() {
        return director;
    }

    public void setDirector(EmEmpleados director) {
        this.director = director;
    }

    public Integer getIdCiaDirector() {
        return idCiaDirector;
    }

    public void setIdCiaDirector(Integer idCiaDirector) {
        this.idCiaDirector = idCiaDirector;
    }

    public EmEmpleados getManager() {
        return manager;
    }

    public void setManager(EmEmpleados manager) {
        this.manager = manager;
    }

    public Integer getIdCiaPM() {
        return idCiaPM;
    }

    public void setIdCiaPM(Integer idCiaPM) {
        this.idCiaPM = idCiaPM;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public EmEmpleados getUsuarioAlta() {
        return usuarioAlta;
    }

    public void setUsuarioAlta(EmEmpleados usuarioAlta) {
        this.usuarioAlta = usuarioAlta;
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

    public EmEmpleados getUsuarioModi() {
        return usuarioModi;
    }

    public void setUsuarioModi(EmEmpleados usuarioModi) {
        this.usuarioModi = usuarioModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public Date getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public EmEmpleados getUsuarioBaja() {
        return usuarioBaja;
    }

    public void setUsuarioBaja(EmEmpleados usuarioBaja) {
        this.usuarioBaja = usuarioBaja;
    }

    public Integer getIdCiaUsuarioBaja() {
        return idCiaUsuarioBaja;
    }

    public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }
    /** Equals and HashCode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CtUnidadEjecucion that = (CtUnidadEjecucion) o;
        return Objects.equals(idUnidadEjecucion, that.idUnidadEjecucion) && Objects.equals(nombre, that.nombre) && Objects.equals(director, that.director) && Objects.equals(idCiaDirector, that.idCiaDirector) && Objects.equals(manager, that.manager) && Objects.equals(idCiaPM, that.idCiaPM) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(usuarioAlta, that.usuarioAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(usuarioModi, that.usuarioModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) && Objects.equals(fechaBaja, that.fechaBaja) && Objects.equals(usuarioBaja, that.usuarioBaja) && Objects.equals(idCiaUsuarioBaja, that.idCiaUsuarioBaja);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUnidadEjecucion, nombre, director, idCiaDirector, manager, idCiaPM, fechaAlta, usuarioAlta, idCiaUsuarioAlta, fechaModi, usuarioModi, idCiaUsuarioModi, fechaBaja, usuarioBaja, idCiaUsuarioBaja);
    }
    /** toString **/
    @Override
    public String toString() {
        return "CtUnidadEjecucion{" +
                "idUnidadEjecucion=" + idUnidadEjecucion +
                ", nombre='" + nombre + '\'' +
                ", director=" + director +
                ", idCiaDirector=" + idCiaDirector +
                ", manager=" + manager +
                ", idCiaPM=" + idCiaPM +
                ", fechaAlta=" + fechaAlta +
                ", usuarioAlta=" + usuarioAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", usuarioModi=" + usuarioModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", fechaBaja=" + fechaBaja +
                ", usuarioBaja=" + usuarioBaja +
                ", idCiaUsuarioBaja=" + idCiaUsuarioBaja +
                '}';
    }
}
