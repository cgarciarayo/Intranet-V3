package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EmRolesPK implements Serializable {

    @Type(type = "integer")
    @Column(name = "idEmpleadoCia", nullable = false)
    private Integer idEmpleadoCia;

    @Type(type = "string")
    @Column(name="rol", length = 20, nullable = false)
    private String rol;

    public EmRolesPK() {
    }

    public EmRolesPK(Integer idEmpleadoCia, String rol) {
        this.idEmpleadoCia = idEmpleadoCia;
        this.rol = rol;
    }

    public Integer getIdEmpleadoCia() {
        return idEmpleadoCia;
    }

    public void setIdEmpleadoCia(Integer idEmpleadoCia) {
        this.idEmpleadoCia = idEmpleadoCia;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmRolesPK emRolesPK = (EmRolesPK) o;
        return Objects.equals(idEmpleadoCia, emRolesPK.idEmpleadoCia) &&
                Objects.equals(rol, emRolesPK.rol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEmpleadoCia, rol);
    }

    @Override
    public String toString() {
        return "EmRolesPK{" +
                "idEmpleadoCia=" + idEmpleadoCia +
                ", rol='" + rol + '\'' +
                '}';
    }
}
