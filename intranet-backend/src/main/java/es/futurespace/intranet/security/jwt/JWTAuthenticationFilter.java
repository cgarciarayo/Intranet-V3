package es.futurespace.intranet.security.jwt;

import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWTAuthenticationFilter
 * @version 1.0
 * @since 1.0
 *
 */
public class JWTAuthenticationFilter extends GenericFilterBean {
    private EmpleadosRepository empleadosRepository;

    public JWTAuthenticationFilter(EmpleadosRepository empleadosRepository) {
        this.empleadosRepository = empleadosRepository;
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain filterChain) throws IOException, ServletException {
        try {

            Authentication authentication = TokenAuthenticationService.getAuthentication((HttpServletRequest) request, empleadosRepository);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            ((HttpServletResponse) response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            e.printStackTrace();
        }
    }
}
