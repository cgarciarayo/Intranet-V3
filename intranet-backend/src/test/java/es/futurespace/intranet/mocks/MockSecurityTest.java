package es.futurespace.intranet.mocks;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.security.AuthenticatedUser;
import org.mockito.Mockito;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;

public class MockSecurityTest {

    /**
     * Servicio que mockea la seguridad
     */
    public static void mockSecurity(String... roles) {

        List<GrantedAuthority> authorities = new ArrayList<>();

        // Si no vienen roles -> usar ROLE_ADMIN por defecto
        if (roles == null || roles.length == 0) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        } else {
            for (String rol : roles) {
                authorities.add(new SimpleGrantedAuthority(rol));
            }
        }

        AuthenticatedUser user = new AuthenticatedUser(0, "user", "pass", authorities, "");

        Authentication authentication = Mockito.mock(Authentication.class);
        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        SecurityContextHolder.setContext(securityContext);

        Mockito.lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.lenient().when(authentication.getPrincipal()).thenReturn(user);
    }

    /**
     * Servicio encargado de generar un empleado
     * @return
     */
    private static EmEmpleados mockEmEmpleados() {
        CtOficinas ctOficinas = new CtOficinas();
        ctOficinas.setIdOficina(1);
        ctOficinas.setNombre("Oficina A");

        EmEmpleados emEmpleados = new EmEmpleados();
        emEmpleados.setOficina(ctOficinas);
        emEmpleados.setIdCiaEmpleado(0);
        return emEmpleados;
    }
}