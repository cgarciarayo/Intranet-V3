package es.futurespace.intranet.security.jwt;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.CurrentUser;
import es.futurespace.intranet.security.SecurityUtils;
import io.jsonwebtoken.Jwts;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWTAuthenticationFilter
 * @version 1.0
 * @since 1.0
 *
 */
public class JWTAuthorizationFilter extends GenericFilterBean {

    static final long EXPIRATIONTIME = 60;
    static final String SECRET = "secretBackTemplate";
    static final String TOKEN_PREFIX = "Bearer";
    static final String HEADER_STRING = "Authorization";


    private EmpleadosRepository empleadosRepository;

    public JWTAuthorizationFilter(EmpleadosRepository empleadosRepository) {
        this.empleadosRepository = empleadosRepository;
    }


    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain filterChain) throws IOException, ServletException {
        try {

            Authentication authentication = this.getJWTAuthentication((HttpServletRequest) request,
                    empleadosRepository);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            ((HttpServletResponse) response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            e.printStackTrace();
        }
    }

    protected Authentication getJWTAuthentication(HttpServletRequest request, EmpleadosRepository empleadosRepository) throws Exception {
        String token = request.getHeader(HEADER_STRING);
        if (token != null) {
            try {
                // Se comprueba que el token es valido o no
                if(!SecurityUtils.validateToken(request)){
                    logger.error("Error al iniciar la aplicacion");
                    throw new IllegalAccessException("Peticion no autorizada " + HttpStatus.UNAUTHORIZED);
                };

                // Obtain authentication from JWT.
                String userAndUidCia = Jwts.parser()
                        .setSigningKey(SECRET)
                        .parseClaimsJws(token.replace(TOKEN_PREFIX, ""))
                        .getBody()
                        .getSubject();
                String user = userAndUidCia.split("/")[0];
                String uidCia = userAndUidCia.split("/")[1];
                EmEmpleados e = empleadosRepository.findByIdCiaEmpleado(Integer.parseInt(uidCia));
                List<GrantedAuthority> grantedAuthorities = e.getRoles().stream()
                        .map(authority -> {
                            GrantedAuthority auth = new SimpleGrantedAuthority(authority.getNombre());
                            return auth;
                        })
                        .collect(Collectors.toList());
                CurrentUser currentUser = new CurrentUser(user,
                        "null",
                        grantedAuthorities,
                        Integer.parseInt(uidCia),
                        e,
                        "0");
                return user != null ?
                        new UsernamePasswordAuthenticationToken(currentUser, null, grantedAuthorities) :
                        null;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        } else {
            return null;
        }
    }
}
