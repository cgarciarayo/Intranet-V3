package es.futurespace.intranet.security.jwt;


import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.CurrentUser;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.apache.catalina.User;
import org.apache.logging.log4j.Logger;
import org.aspectj.bridge.MessageUtil;
import org.omg.SendingContext.RunTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static es.futurespace.intranet.security.jwt.JWTAuthenticationFilter.*;
import static java.util.Arrays.stream;

@Controller
@RequestMapping("/api")
@CrossOrigin
public class JwtTokenController {


    private final EmpleadosService empleadosService;
    private MessageUtil log;
    private final HashMap<String, String> tokenCredentials = new HashMap<>();
    private Boolean res = false;
    Logger logger = FsLogManager.getLogger(getClass());

    @Autowired
    public JwtTokenController(EmpleadosService empleadosService) {
        this.empleadosService = empleadosService;
    }

    @GetMapping("/token/refresh")
    public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String authoritationHeader = request.getHeader(HEADER_STRING);

        if(authoritationHeader != null && authoritationHeader.startsWith("Bearer ")) {

            try {
                String refresh_token = authoritationHeader.substring("Bearer ".length());

                // Obtain authentication from JWT
                String userAndUidCia = Jwts.parser()
                        .setSigningKey(SECRET)
                        .parseClaimsJws(refresh_token)
                        .getBody()
                        .getSubject();

                //Obtain new token
                String access_token = Jwts.builder()
                        .setSubject(userAndUidCia)
                        .setIssuedAt(new Date(System.currentTimeMillis()))
                        .setExpiration(new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(EXPIRATION_TIME_ACCESS_TOKEN)))
                        .signWith(SignatureAlgorithm.HS512, SECRET)
                        .compact();

                //Map to return tokens
                Map<String, String> tokens = new HashMap<>();
                tokens.put(HEADER_STRING, TOKEN_PREFIX + " " + access_token);
                tokens.put(REFRESH_TOKEN, TOKEN_PREFIX + " " + refresh_token);

                logger.info("Obteniendo nuevo Access Token ...");

                response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                new ObjectMapper().writeValue(response.getOutputStream(), tokens);
            } catch (Exception e) {
                log.error("Error logging in: {}");
                response.setHeader("error", e.getMessage());
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                Map<String, String> error = new HashMap<>();
                error.put("Error_message", e.getMessage());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                new ObjectMapper().writeValue(response.getOutputStream(), error);
            }
        }else{

            throw new RuntimeException("Refresh token is missing");

        }
        /*
        String token = request.getHeader(HEADER_STRING);

        if (token != null && token.startsWith("Bearer ")) {
            // Si no contiene el token, se añade para comprobar si le llega el access_token o el refresh_token

            if (!tokenCredentials.containsKey("access_token")) {
                tokenCredentials.put("access_token", token);
            } else if (!tokenCredentials.containsKey("refresh_token") && !tokenCredentials.containsValue(token)) {
                tokenCredentials.put("refresh_token", token);
            }

            if (token.equals(tokenCredentials.get("access_token"))) {
                if (!SecurityUtils.tokenExpired(token)) {
                    MessageUtil.error("Token has expired " + HttpStatus.UNAUTHORIZED);
                    return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
                }
            } else if (token.equals(tokenCredentials.get("refresh_token"))) {
                try {
                    if (!SecurityUtils.tokenExpired(token)) {
                        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
                    }
                } catch (ExpiredJwtException expiredJwtException) {
                    MessageUtil.error("Refresh token has expired " + HttpStatus.FORBIDDEN);
                    request.setAttribute("expired", expiredJwtException.getMessage());
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    return new ResponseEntity<>(HttpStatus.FORBIDDEN);
                }
            } else if (tokenCredentials.size() == 2 && !res) {
                tokenCredentials.replace("access_token", tokenCredentials.get("access_token"), token);
                res = true;
            } else if (tokenCredentials.size() == 2 && res) {
                tokenCredentials.replace("refresh_token", tokenCredentials.get("refresh_token"), token);
                res = false;
            }

            // Check if token is valid
            if (!SecurityUtils.validateToken(request)) {
                MessageUtil.error("Invalid token structure " + HttpStatus.UNAUTHORIZED);
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            // Obtain authentication from JWT
            String userAndUidCia = Jwts.parser()
                    .setSigningKey(SECRET)
                    .parseClaimsJws(token.replace(TOKEN_PREFIX, ""))
                    .getBody()
                    .getSubject();
            String user = userAndUidCia.split("/")[0];
            String uidCia = userAndUidCia.split("/")[1];
            EmEmpleados e = empleadosService.findEmpleadoByIdCia(Integer.parseInt(uidCia));
            try {
                if ((e.getIdCiaEmpleado() == Integer.parseInt(uidCia))
                        && (e.getEmail().startsWith(user))) {
                    MessageUtil.info("User access allowed" + SecurityUtils.getCurrentUserLogin());
                    return new ResponseEntity<>(HttpStatus.OK);
                } else {
                    MessageUtil.error("Access not allowed " + HttpStatus.UNAUTHORIZED);
                    //return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
                    //throw new IntranetException(ErroresEnum.FORBIDDEN);
                }

            } catch (IntranetException eA) {
                return ResponseEntity.badRequest()
                        .headers(HeaderUtil.createFailureAlert(
                                eA.getEntityName(),
                                eA.getErrorKey(),
                                eA.getDefaultMessage()))
                        .body(null);
            }
        } else {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }*/
    }
}


