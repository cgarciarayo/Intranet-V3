package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_ESTADOS_PROYECTO")
public class CtEstadosProyecto {

    @Id
    @Type(type = "integer")
    @Column(name = "idEstadosProyecto", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadosProyecto;

    @Type(type = "string")
    @Column(name = "nombre", length = 50)
    private String nombre;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaAlta", nullable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    public CtEstadosProyecto() { }

    public CtEstadosProyecto(Integer idEstadosProyecto, String nombre, Date fechaAlta, Integer idCiaUsuarioAlta,
                      Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
        super();
        this.idEstadosProyecto = idEstadosProyecto;
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public CtEstadosProyecto(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta,
                      Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
        super();
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public CtEstadosProyecto(CtEstadosProyecto ctEstadosProyecto) {
        this.idEstadosProyecto = ctEstadosProyecto.idEstadosProyecto;
        this.nombre = ctEstadosProyecto.nombre;
        this.fechaAlta = ctEstadosProyecto.fechaAlta;
        this.idCiaUsuarioAlta = ctEstadosProyecto.idCiaUsuarioAlta;
        this.fechaModi = ctEstadosProyecto.fechaModi;
        this.idCiaUsuarioModi = ctEstadosProyecto.idCiaUsuarioModi;
        this.fechaBaja = ctEstadosProyecto.fechaBaja;
        this.idCiaUsuarioBaja = ctEstadosProyecto.idCiaUsuarioBaja;
    }

    public CtEstadosProyecto(Integer idEstadosProyecto, String nombre){
        this.idEstadosProyecto = idEstadosProyecto;
        this.nombre = nombre;
    }


    public Integer getIdEstadosProyecto() {
        return idEstadosProyecto;
    }
    public void setIdEstadosProyecto(Integer idEstadosProyecto) {
        this.idEstadosProyecto = idEstadosProyecto;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    @PrePersist
    public void prePersist() {
        this.fechaAlta = new Date(System.currentTimeMillis());
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaModi = new Date(System.currentTimeMillis());
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((nombre == null) ? 0 : nombre.hashCode());
        result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
        result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
        result = prime * result + ((fechaModi == null) ? 0 : fechaModi.hashCode());
        result = prime * result + ((idEstadosProyecto == null) ? 0 : idEstadosProyecto.hashCode());
        result = prime * result + ((idCiaUsuarioAlta == null) ? 0 : idCiaUsuarioAlta.hashCode());
        result = prime * result + ((idCiaUsuarioModi == null) ? 0 : idCiaUsuarioModi.hashCode());
        result = prime * result + ((idCiaUsuarioBaja == null) ? 0 : idCiaUsuarioBaja.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        CtEstadosProyecto other = (CtEstadosProyecto) obj;

        if (nombre == null) {
            if (other.nombre != null)
                return false;
        } else if (!nombre.equals(other.nombre))
            return false;
        if (fechaAlta == null) {
            if (other.fechaAlta != null)
                return false;
        } else if (!fechaAlta.equals(other.fechaAlta))
            return false;
        if (fechaBaja == null) {
            if (other.fechaBaja != null)
                return false;
        } else if (!fechaBaja.equals(other.fechaBaja))
            return false;
        if (fechaModi == null) {
            if (other.fechaModi != null)
                return false;
        } else if (!fechaModi.equals(other.fechaAlta))
            return false;
        if (idEstadosProyecto == null) {
            if (other.idEstadosProyecto != null)
                return false;
        } else if (!idEstadosProyecto.equals(other.idEstadosProyecto))
            return false;
        if (idCiaUsuarioAlta == null) {
            if (other.idCiaUsuarioModi != null)
                return false;
        } else if (!idCiaUsuarioAlta.equals(other.idCiaUsuarioAlta))
            return false;
        if (idCiaUsuarioModi == null) {
            if (other.idCiaUsuarioModi != null)
                return false;
        } else if (!idCiaUsuarioModi.equals(other.idCiaUsuarioModi))
            return false;
        if (idCiaUsuarioBaja == null) {
            if (other.idCiaUsuarioBaja != null)
                return false;
        } else if (!idCiaUsuarioBaja.equals(other.idCiaUsuarioBaja))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "CtEstadosProyecto [idEstadosProyecto=" + idEstadosProyecto + ", nombre=" + nombre
                + ", fechaAlta=" + fechaAlta + ", idCiaUsuarioAlta=" + idCiaUsuarioAlta
                + ", fechaModificacion=" + fechaModi + ", usuarioModificacion=" + idCiaUsuarioModi
                + ", fechaBaja=" + fechaBaja + ",usuarioBaja" + idCiaUsuarioBaja + "]";
    }
}
