package es.futurespace.intranet.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.security.CurrentUser;
import es.futurespace.intranet.security.SecurityUtils;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * JWTLoginFilter
 * @version 1.0
 * @since 1.0
 *
 */
public class JWTAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    public static final long ACCESSTIME = 5;
    public static final long EXPIRATIONTIME = 60;
    public static final String SECRET = "secretBackTemplate";
    public static final String TOKEN_PREFIX = "Bearer";
    public static final String HEADER_STRING = "Authorization";
    public static final String REFRESH_TOKEN = "refreshtoken";

    private final AuthenticationManager authenticationManager;

    public JWTAuthenticationFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }



    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse res) {

       /*Bypass ldap, descomentar cuando funcione correctamente
         String username = request.getParameter("username");
         String password = request.getParameter("password");*/
        AccountCredentials creds = null;
        try {
            creds = new ObjectMapper().readValue(request.getInputStream(), AccountCredentials.class);
        } catch (IOException e) {
            e.printStackTrace();
        }
        /**
         *
         */
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(creds.getUsername(), creds.getPassword(), Collections.emptyList());

        return authenticationManager.authenticate(authenticationToken);
    }

    @Override
    protected void successfulAuthentication(
            HttpServletRequest req,
            HttpServletResponse res, FilterChain chain,
            Authentication auth) {
        SecurityUtils.addClientCredentials(req);       // Almacena las credenciales del cliente autenticado
        //TokenAuthenticationService.addAuthentication(res, String.format("%s/%s", auth.getName(), "0"));
        /*this.addJWTAuthentication(res, String.format("%s/%s", auth.getName(), ((CurrentUser)auth.getPrincipal()).getUidEmpleadoCIA().toString()));*/
        this.addJWTAuthentication(res, String.format("%s/%s", auth.getName(), "9196"));
    }

    /**
     * Método que añade a la cabecera de la respuesta HTTP el access_token y el refresh_token
     * @param res - HTTP response
     * @param usernameAndUidCia - Username/idCiaEmpleado
     */
    protected void addJWTAuthentication(HttpServletResponse res, String usernameAndUidCia) {

        String access_token = Jwts.builder()
                .setSubject(usernameAndUidCia)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(ACCESSTIME)))
                .signWith(SignatureAlgorithm.HS512, SECRET)
                .compact();

        String refresh_token = Jwts.builder()
                .setSubject(usernameAndUidCia)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(EXPIRATIONTIME)))
                .signWith(SignatureAlgorithm.HS512, SECRET)
                .compact();

        res.addHeader("Access-Control-Expose-Headers", HEADER_STRING);

        res.addHeader(HEADER_STRING, TOKEN_PREFIX + " " + access_token);
        res.addHeader(REFRESH_TOKEN, TOKEN_PREFIX + " " + refresh_token);
    }
}
