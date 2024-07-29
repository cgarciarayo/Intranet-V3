package es.futurespace.intranet.entity.security;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;
import java.util.Objects;

@Getter @Setter
public class CurrentUser extends User {

    private Integer uidEmpleadoCIA;
    private EmEmpleados empleado;
    private String error;

    public CurrentUser(String username, String password, Collection<? extends GrantedAuthority> authorities, Integer uidEmpleadoCIA, EmEmpleados empleado, String error) {
        super(username, password, true, true, true, true, authorities);
        this.uidEmpleadoCIA = uidEmpleadoCIA;
        this.empleado = empleado;
        this.error = error;
    }

    public CurrentUser(String username, String password, Collection<? extends GrantedAuthority> authorities, Integer uidEmpleadoCIA) {
        super(username, password, true, true, true, true, authorities);
        this.uidEmpleadoCIA = uidEmpleadoCIA;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CurrentUser that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(uidEmpleadoCIA, that.uidEmpleadoCIA) &&
                Objects.equals(empleado, that.empleado) &&
                Objects.equals(error, that.error);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), uidEmpleadoCIA, empleado, error);
    }
}
