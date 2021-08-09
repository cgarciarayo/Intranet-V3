package es.futurespace.intranet.entity.mantenimiento;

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

    @Column(name="fechaAlta")
    private Date fechaAlta;

    @Column(name="idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @ManyToOne
    @JoinColumn(name= "idRol", nullable = false,
            referencedColumnName = "idRol", insertable = false, updatable = false)
    private CtRoles ctRoles;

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

    public CtRoles getRole() {
        return ctRoles;
    }

    public void setRole(CtRoles ctRoles) {
        this.ctRoles = ctRoles;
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
                Objects.equals(ctRoles, that.ctRoles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRolEmpleado, idCiaEmpleado, idRol, idCiaUsuarioAlta, fechaAlta, ctRoles);
    }

    @Override
    public String toString() {
        return "EmRolesEmpleado{" +
                "idRolEmpleado=" + idRolEmpleado +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", idRol=" + idRol +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaAlta=" + fechaAlta +
                ", authority=" + ctRoles +
                '}';
    }
}
