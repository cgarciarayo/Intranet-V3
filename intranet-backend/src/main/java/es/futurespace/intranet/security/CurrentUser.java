package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

public class CurrentUser extends User {
    //Setter and getters are required
    private Integer uidEmpleadoCIA;
    private EmEmpleados empleado;
    private String error;



    public CurrentUser(String username, String password, Collection<? extends GrantedAuthority> authorities, Integer uidEmpleadoCIA, EmEmpleados empleado, String error) {
        super(username, password, true, true, true, true, authorities);
        this.uidEmpleadoCIA=uidEmpleadoCIA;
        this.empleado=empleado;
        this.error = error;
    }


    public CurrentUser(String username, String password, Collection<? extends GrantedAuthority> authorities, Integer uidEmpleadoCIA) {
        super(username, password, true, true, true, true, authorities);
        this.uidEmpleadoCIA=uidEmpleadoCIA;
    }



    //This constructor is a must
    public CurrentUser(String username, String password, boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired, boolean accountNonLocked, Collection<? extends GrantedAuthority> authorities) {
        super(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
    }



    public void setUidEmpleadoCIA(Integer uidEmpleadoCIA) {
        this.uidEmpleadoCIA = uidEmpleadoCIA;
    }

    public Integer getUidEmpleadoCIA() {
        return uidEmpleadoCIA;
    }



    public void setEmpleado(EmEmpleados empleado)
    {
        this.empleado = empleado;
    }



    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
