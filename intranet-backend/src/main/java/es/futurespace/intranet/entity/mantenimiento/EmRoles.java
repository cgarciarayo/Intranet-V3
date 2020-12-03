package es.futurespace.intranet.entity.mantenimiento;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "EM_ROLES")
public class EmRoles implements Serializable {

    @EmbeddedId
    private EmRolesPK emRolesPK;

    public EmRoles() {
    }

    public EmRoles(EmRolesPK emRolesPK) {
        this.emRolesPK = emRolesPK;
    }

    public EmRolesPK getEmRolesPK() {
        return emRolesPK;
    }

    public void setEmRolesPK(EmRolesPK emRolesPK) {
        this.emRolesPK = emRolesPK;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmRoles emRoles = (EmRoles) o;
        return Objects.equals(emRolesPK, emRoles.emRolesPK);
    }

    @Override
    public int hashCode() {
        return Objects.hash(emRolesPK);
    }

    @Override
    public String toString() {
        return "EmRoles{" +
                "emRolesPK=" + emRolesPK +
                '}';
    }
}
