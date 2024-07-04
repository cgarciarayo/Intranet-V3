package es.futurespace.intranet.security;

import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.GenericFilterBean;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * Filtro para las solicitudes entrantes que valida el token de autenticidad
 */
public class XAuthTokenFilter extends GenericFilterBean {

    /**
     * Instancia del registrador
     */
    private static final Logger log = LogManager.getLogger(XAuthTokenFilter.class);

    /**
     * Nombre de la cabecera que contiene el token a evaluar (para el acceso web)
     */
    private static final String XAUTH_TOKEN_HEADER_NAME = "x-auth-token";
    /**
     * Nombre de la cabecera que contiene el token fijo
     */
    private static final String FIXED_TOKEN_HEADER_NAME = "f-token";
    /**
     * Clave para el token fijo
     */
    private static final String FIXED_PASS = "V5Pcl!5*W&HSUoR!XW%Ipc&k&2h5OUsTgNn2nKPFVmpDlZ8EKU";
    /**
     * Lista que contiene los comparadores de ruta que deben ser ignorados
     */
    private final List<RequestMatcher> matchers;

    private final UserDetailsMapper userDetailsMapper;

    /**
     * Crea una nueva instancia con las dependencias necesarias
     *
     * @param paths las rutas que deben ser ignoradas por el filtro
     */
    public XAuthTokenFilter(UserDetailsMapper userDetailsMapper, String[] paths) {
        this.userDetailsMapper = userDetailsMapper;
        // convert the paths to be ignored in matchers to can check each request properly
        this.matchers = Arrays.stream(paths).map(path -> new AntPathRequestMatcher(path, null)).collect(Collectors.toList());
        // create a specific matcher for websocket requests, those requests will be validated out of here
        this.matchers.add(new AntPathRequestMatcher("/websocket/**", null));
    }

    @Override
        public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
            long now = System.currentTimeMillis();
            // get the request/response, and the auth token headers
            HttpServletRequest request = (HttpServletRequest) servletRequest;
            HttpServletResponse response = (HttpServletResponse) servletResponse;
            String authToken = request.getHeader(XAUTH_TOKEN_HEADER_NAME);
        String fixedToken = request.getHeader(FIXED_TOKEN_HEADER_NAME);

        boolean isIgnored = matchers.stream().anyMatch(matcher -> matcher.matches(request));

        // If the route is in the ignored paths list, let's continue without auth
        if (isIgnored) {
            log.info("Request Path: " + request.getRequestURI() + ", Is Ignored: " + isIgnored);
            filterChain.doFilter(request, response);
            return;
        }

        // check if the auth token has text
        if (StringUtils.hasText(authToken)) {

            // if token is not expired
            if (!SecurityUtils.tokenExpired(authToken)) {
                // get the login from the token
                correctToken(authToken, response);
            } else {
                // if token is not valid, send an error
                response.sendError(HttpStatus.UNAUTHORIZED.value(), "TOKEN_EXPIRED");
                return;
            }
        } // else if the request is not an OPTIONS method and the origin is not from printer return an error
        else if (!"OPTIONS".equals(request.getMethod()) && !Objects.equals(fixedToken, FIXED_PASS)) {
            // if request is not a pre-flight request, and the origin is not from printer, send an error
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "TOKEN_NULL");
            return;
        }


        // if one of the tokens is valid, continue the request
        filterChain.doFilter(servletRequest, servletResponse);

        // log every request and response
        String loggedUsername = SecurityUtils.getUsernameFromToken(authToken);
        String method = ((HttpServletRequest) servletRequest).getMethod().toUpperCase();
        String path = ((HttpServletRequest) servletRequest).getRequestURL().toString();
        if (StringUtils.hasText(((HttpServletRequest) servletRequest).getQueryString())) {
            path += "?" + ((HttpServletRequest) servletRequest).getQueryString();
        }
        int responseCode = ((HttpServletResponse) servletResponse).getStatus();
        long duration = System.currentTimeMillis() - now;
        log.info(LogConstants.LOG_REQUEST, loggedUsername, method, path, responseCode, duration);
    }

    private void correctToken(String authToken, HttpServletResponse response) throws IOException {
        String username = SecurityUtils.getUsernameFromToken(authToken);
        try {
            // load the user details
            AuthenticatedUser details = userDetailsMapper.loadByUsername(username);
            // validate the token
            if (SecurityUtils.validateTokenWithoutExpiration(authToken, details)) {
                // add the token to the context
                UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(details, details.getPassword(), details.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(token);
                // extend the token's expire time
                String newToken = SecurityUtils.extendToken(authToken);

                // add it to the response
                response.setHeader(XAUTH_TOKEN_HEADER_NAME + "-renewed", newToken);
                // and update it on memory
                details.setToken(newToken);
            } else {
                // if token is not valid, send an error
                response.sendError(HttpStatus.UNAUTHORIZED.value(), "TOKEN_NOT_VALID");
            }
        } catch (UsernameNotFoundException ex) {
            log.error("Excepción", ex);
            // if token is not valid, send an error
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "USER_NOT_VALID");
        }
    }
}