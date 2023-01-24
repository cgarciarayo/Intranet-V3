package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.security.CurrentUser;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Esta clase se encarga de mapear al usuario una vez que ha sido autenticado contra el LDAP
 */
@Component
public class IntranetUserDetailsMapper implements UserDetailsContextMapper {

    private static final Logger log = FsLogManager.getLogger(IntranetUserDetailsMapper.class);

    @Autowired
    private EmpleadosRepository empleadosRepository;

    public String getUidFromLdap(DirContextOperations ctx) {
        String res = ctx.getStringAttribute("uid");
        return res;
    }

    @Override
    public UserDetails mapUserFromContext(DirContextOperations ctx, String username, Collection<? extends GrantedAuthority> authorities) {
        log.info("Authenticating {}", username);


        String lowercaseLogin = username.toLowerCase();
        String correo = lowercaseLogin + "@futurespace.es";

        EmEmpleados e = null;
        EmEmpleados empleadoAuxiliar = null;

        Integer uidEmpleadoCia = null;
        CtRoles ctRolesAux = new CtRoles("ROL");
        GrantedAuthority aux = new SimpleGrantedAuthority(ctRolesAux.getNombre());
        List<GrantedAuthority> grantedAuthoritiesAux = new ArrayList<>();
        grantedAuthoritiesAux.add(aux);

        try {
            String uid = ctx.getStringAttribute("uid");
            uidEmpleadoCia = Integer.parseInt(uid);

        } catch (NumberFormatException ex) {

            return new CurrentUser("null", "null", grantedAuthoritiesAux, null, null, "1");

        } catch (Exception exception) {
            log.info(("Error al intentar hacer login"));
        }


        e = empleadosRepository.findByIdCiaEmpleado(uidEmpleadoCia);
        empleadoAuxiliar = empleadosRepository.findByEmailAndActive(correo);

        if (e == null) {
            return new CurrentUser("null", "null", grantedAuthoritiesAux, null, null, "1");
        } else if (Long.valueOf(e.getIdCiaEmpleado()).compareTo(Long.valueOf(empleadoAuxiliar.getIdCiaEmpleado())) != 0) {
            return new CurrentUser("null", "null", grantedAuthoritiesAux, null, null, "1");
        } else {
            List<GrantedAuthority> grantedAuthorities = e.getRoles().stream()
                    .map(authority -> {
                        GrantedAuthority auth = new SimpleGrantedAuthority(authority.getNombre());
                        log.info("Authorities {}", auth);
                        return auth;
                    })
                    .collect(Collectors.toList());
            return new CurrentUser(lowercaseLogin,
                    "null",
                    grantedAuthorities,
                    Integer.parseInt(ctx.getStringAttribute("uid")),
                    e,
                    "0");
        }

    }

    @Override
    public void mapUserToContext(UserDetails user, DirContextAdapter ctx) {

    }
}