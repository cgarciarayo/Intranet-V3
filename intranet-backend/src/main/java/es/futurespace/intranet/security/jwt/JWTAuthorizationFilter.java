package es.futurespace.intranet.security.jwt;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.CurrentUser;
import es.futurespace.intranet.security.SecurityUtils;
import io.jsonwebtoken.ExpiredJwtException;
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
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static es.futurespace.intranet.security.jwt.JWTAuthenticationFilter.*;

/**
 * JWTAuthenticationFilter
 * @version 1.0
 * @since 1.0
 *
 */
public class JWTAuthorizationFilter extends GenericFilterBean {

    private EmpleadosRepository empleadosRepository;

    public JWTAuthorizationFilter(EmpleadosRepository empleadosRepository) {
        this.empleadosRepository = empleadosRepository;
    }

    @Override
    public void doFilter(ServletRequest  request,
                         ServletResponse response,
                         FilterChain filterChain) throws IOException, ServletException {

        Authentication authentication = null;
        try {
            authentication = this.getJWTAuthentication((HttpServletRequest) request,
                    (HttpServletResponse) response, empleadosRepository);
        } catch (Exception e) {
            e.printStackTrace();
        }
        /* Una vez autenticado correctamente, se guardan las credenciales del usuario en el contexto de seguridad de
        *  Spring Security -> SecurityContextHolder -> SecurityContext = Principal: Username; Credentials: null; Authorities: Roles;
        * */
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }

    protected Authentication getJWTAuthentication(HttpServletRequest request, HttpServletResponse response,
                                                  EmpleadosRepository empleadosRepository) throws Exception {
        if(!request.getServletPath().equals("/api/authentication")
                && !request.getServletPath().equals("/api/token/refresh")){

            String token = request.getHeader(HEADER_STRING);
            if (token != null) {
                try {
                    // Check if token is expired
                    if (!SecurityUtils.tokenExpired(token)) {
                        logger.error("Token has expired " + HttpStatus.UNAUTHORIZED);
                        throw new IllegalAccessException("Token has expired " + HttpStatus.UNAUTHORIZED);
                    }
                    // Check if token is valid
                    if (!SecurityUtils.validateToken(request)) {
                        logger.error("Invalid token structure " + HttpStatus.UNAUTHORIZED);
                        throw new IllegalAccessException("Unauthorised request " + HttpStatus.UNAUTHORIZED);
                    }

                    // Obtain authentication from JWT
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
                }catch (ExpiredJwtException expiredJwtException) {
                    logger.error("Token has expired " + HttpStatus.UNAUTHORIZED);
                    request.setAttribute("expired", expiredJwtException.getMessage());
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.sendError(HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase());
                    return null;
                } catch (Exception e) {
                    e.printStackTrace();
                    logger.error("Unexpected error " + HttpStatus.UNAUTHORIZED);
                    return null;
                }
            } else {
                return null;
            }
            }
        return null;
    }
}
