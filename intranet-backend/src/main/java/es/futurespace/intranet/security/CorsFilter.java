package es.futurespace.intranet.security;

import org.springframework.http.HttpMethod;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filtro de cors para todas las solicitudes
 */
public class CorsFilter extends OncePerRequestFilter {
    /**
     * El mismo contrato que para {@code doFilter}, pero con la garantía de que sólo se invoca una vez por solicitud dentro de un único
     * hilo de solicitud.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // set the allowed origins (open for all origins)
        response.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
        // set the allowed method
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, PUT, OPTIONS, DELETE, PATCH");
        // set the max age
        response.setHeader("Access-Control-Max-Age", "3600");
        // set the allowed headers
        response.setHeader("Access-Control-Allow-Headers", "Origin, X-Requested-With, Content-Type, Accept, x-auth-token, x-requested-with");
        // if the request is a pre-flight
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            // always, respond OK
            response.setStatus(HttpServletResponse.SC_OK);
        } else {
            // otherwise, continue the filter chain
            filterChain.doFilter(request, response);
        }
    }
}
