package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.Authority;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "EM_ROLES_EMPLEADO")
public class EmRolesEmpleado {

    @Id
    @Column(name="idRolEmpleado")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idRolEmpleado;

    @Column(name="idCiaEmpleado")
    private Integer idCiaEmpleado;

    @Column(name="idRol")
    private Integer idRol;

    @Column(name="idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name="fechaAlta")
    private Date fechaAlta;

    @Column(name="idCiaUsuarioBorrado")
    private Integer idCiaUsuarioBorrado;

    @ManyToOne
    @JoinColumn(name= "idRol", nullable = false,
            referencedColumnName = "idRol", insertable = false, updatable = false)
    private Authority authority;

    public Integer getIdRolEmpleado() {
        return idRolEmpleado;
    }

    public void setIdRolEmpleado(Integer idRolEmpleado) {
        this.idRolEmpleado = idRolEmpleado;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public Integer getIdRol() {
        return idRol;
    }

    public void setIdRol(Integer idRol) {
        this.idRol = idRol;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Authority getAuthority() {
        return authority;
    }

    public void setAuthority(Authority authority) {
        this.authority = authority;
    }

    public Integer getIdCiaUsuarioBorrado() {
        return idCiaUsuarioBorrado;
    }

    public void setIdCiaUsuarioBorrado(Integer idCiaUsuarioBorrado) {
        this.idCiaUsuarioBorrado = idCiaUsuarioBorrado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmRolesEmpleado that = (EmRolesEmpleado) o;
        return Objects.equals(idRolEmpleado, that.idRolEmpleado) &&
                Objects.equals(idCiaEmpleado, that.idCiaEmpleado) &&
                Objects.equals(idRol, that.idRol) &&
                Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) &&
                Objects.equals(fechaAlta, that.fechaAlta) &&
                Objects.equals(idCiaUsuarioBorrado, that.idCiaUsuarioBorrado) &&
                Objects.equals(authority, that.authority);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRolEmpleado, idCiaEmpleado, idRol, idCiaUsuarioAlta, fechaAlta, idCiaUsuarioBorrado, authority);
    }

    @Override
    public String toString() {
        return "EmRolesEmpleado{" +
                "idRolEmpleado=" + idRolEmpleado +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", idRol=" + idRol +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioBorrado=" + idCiaUsuarioBorrado +
                ", authority=" + authority +
                '}';
    }
}
