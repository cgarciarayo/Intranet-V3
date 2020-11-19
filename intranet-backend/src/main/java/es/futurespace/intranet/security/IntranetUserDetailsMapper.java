package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.repository.AuthorityRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.repository.UserRepository;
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

    private UserRepository userRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;


    @Autowired
    private AuthorityRepository authorityRepository;


    @Autowired
    public IntranetUserDetailsMapper(UserRepository userRepository) {
        log.info("Creating IntranetUserDetailsProvider");
        this.userRepository = userRepository;
    }

    public String getUidFromLdap(DirContextOperations ctx)
    {
        String res = ctx.getStringAttribute("uid");;
        return res;
    }

    @Override
    public UserDetails mapUserFromContext(DirContextOperations ctx, String username, Collection<? extends GrantedAuthority> authorities) {
        log.info("Authenticating {}", username);


        String lowercaseLogin = username.toLowerCase();
        String correo = lowercaseLogin + "@futurespace.es";

        Empleado e = null;
        Empleado empleadoAuxiliar = null;

        Integer uidEmpleadoCia = null;
        Authority authorityAux = new Authority("ROL");
        GrantedAuthority aux = new SimpleGrantedAuthority(authorityAux.getName());
        List<GrantedAuthority> grantedAuthoritiesAux = new ArrayList<>();
        grantedAuthoritiesAux.add(aux);

        try{
            String uid = ctx.getStringAttribute("uid");
            uidEmpleadoCia = Integer.parseInt(uid);

        }catch(NumberFormatException ex){

            CurrentUser userError = new CurrentUser("null", "null", grantedAuthoritiesAux, null, null, "1");
            return userError;

        }catch(Exception exception){
            log.info(("Error al intentar hacer login"));
        }


        e = empleadoRepository.findByIdEmpleadoCia(uidEmpleadoCia);
        empleadoAuxiliar = empleadoRepository.findByEmailAndActive(correo);

        if(e == null) {
            return new CurrentUser("null", "null", grantedAuthoritiesAux, null, null, "1");
        } else if (Long.valueOf(e.getIdEmpleadoCia()).compareTo(Long.valueOf(empleadoAuxiliar.getIdEmpleadoCia())) != 0)
        {
            return new CurrentUser("null", "null", grantedAuthoritiesAux, null, null, "1");
        } else{
            List<GrantedAuthority> grantedAuthorities = e.getAuthorities().stream()
                    .map(authority -> {
                        GrantedAuthority auth = new SimpleGrantedAuthority(authority.getName());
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