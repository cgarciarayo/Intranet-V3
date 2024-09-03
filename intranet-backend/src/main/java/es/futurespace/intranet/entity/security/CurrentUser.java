package es.futurespace.intranet.entity.security;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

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

}
