package es.futurespace.intranet.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * JWTLoginFilter
 * @version 1.0
 * @since 1.0
 *
 */
public class JWTAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    static final long EXPIRATIONTIME = 60;
    static final String SECRET = "secretBackTemplate";
    static final String TOKEN_PREFIX = "Bearer";
    static final String HEADER_STRING = "Authorization";
    static final String REFRESH_TOKEN = "Refresh Token";

    private final AuthenticationManager authenticationManager;

    public JWTAuthenticationFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse res) {

        /*
         Bypass ldap, descomentar cuando funcione correctamenteString username = request.getParameter("username");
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
        //TokenAuthenticationService.addAuthentication(res, String.format("%s/%s", auth.getName(), "0"));
        this.addJWTAuthentication(res, String.format("%s/%s", auth.getName(), "9196"));
    }

    protected void addJWTAuthentication(HttpServletResponse res, String usernameAndUidCia) {

        String access_token = Jwts.builder()
                .setSubject(usernameAndUidCia)
                .setExpiration(new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(EXPIRATIONTIME)))
                .signWith(SignatureAlgorithm.HS512, SECRET)
                .compact();

        /*String refresh_token = Jwts.builder()
                .setSubject(usernameAndUidCia)
                .setExpiration(new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(EXPIRATIONTIME)))
                .signWith(SignatureAlgorithm.HS512, SECRET)
                .compact();*/

        res.addHeader("Access-Control-Expose-Headers", HEADER_STRING);

        res.addHeader(HEADER_STRING, TOKEN_PREFIX + " " + access_token);
/*
        res.addHeader(REFRESH_TOKEN, TOKEN_PREFIX + " " + refresh_token);*/
    }
}
