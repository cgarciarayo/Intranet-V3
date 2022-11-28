package es.futurespace.intranet.security.jwt;


import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.cache.onstartup.CompromisosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.apache.logging.log4j.Logger;
import org.aspectj.bridge.MessageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static es.futurespace.intranet.security.jwt.JWTAuthenticationFilter.*;
import static org.hibernate.envers.internal.EnversLogging.logger;

@Controller
@RequestMapping(ApiConstants.JWTTOKENCONTROLLER_PATH)
@CrossOrigin
public class JwtTokenController {


    private final EmpleadosService empleadosService;
    private final HashMap<String, String> tokenCredentials = new HashMap<>();
    private Boolean res = false;

    private static final Logger log = FsLogManager.getLogger(CompromisosOnStartupCache.class);

    @Autowired
    public JwtTokenController(EmpleadosService empleadosService) {
        this.empleadosService = empleadosService;
    }

    @GetMapping(ApiConstants.JWTTOKENCONTROLLER_OBTENERREFRESH_PATH)
    public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String authoritationHeader = request.getHeader(HEADER_STRING);

        if (authoritationHeader != null && authoritationHeader.startsWith("Bearer ")) {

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

                log.info("Obteniendo nuevo Access Token ...");

                response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                new ObjectMapper().writeValue(response.getOutputStream(), tokens);
            } catch (Exception e) {
                log.info("Error logging in: {}", e.getMessage());
                response.setHeader("error", e.getMessage());
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                Map<String, String> error = new HashMap<>();
                error.put("Error_message", e.getMessage());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                new ObjectMapper().writeValue(response.getOutputStream(), error);
            }
        } else {

            throw new RuntimeException("Refresh token is missing");

        }
    }
}


