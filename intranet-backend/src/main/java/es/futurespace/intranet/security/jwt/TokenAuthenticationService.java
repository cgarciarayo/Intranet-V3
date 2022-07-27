package es.futurespace.intranet.security.jwt;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.CurrentUser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static java.util.Collections.emptyList;

/**
 * TokenAuthenticationService
 * @version 1.0
 * @since 1.0
 *
 */
class TokenAuthenticationService {

    static final long EXPIRATIONTIME = 60;
    static final String SECRET = "secretBackTemplate";
    static final String TOKEN_PREFIX = "Bearer";
    static final String HEADER_STRING = "Authorization";

    static void addAuthentication(HttpServletResponse res, String usernameAndUidCia) {
        String JWT = Jwts.builder()
                .setSubject(usernameAndUidCia)
                .setExpiration(new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(EXPIRATIONTIME)))
                .signWith(SignatureAlgorithm.HS512, SECRET)
                .compact();

        res.addHeader("Access-Control-Expose-Headers",
                HEADER_STRING);

        res.addHeader(HEADER_STRING, TOKEN_PREFIX + " " + JWT);
    }

    static Authentication getAuthentication(HttpServletRequest request, EmpleadosRepository empleadosRepository) throws Exception {
        String token = request.getHeader(HEADER_STRING);
        if (token != null) {
            try {
                // parse the token.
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