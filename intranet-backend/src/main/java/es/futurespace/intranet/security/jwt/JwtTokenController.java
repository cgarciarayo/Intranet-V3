package es.futurespace.intranet.controller.security;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import org.aspectj.bridge.MessageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;

import static es.futurespace.intranet.security.jwt.JWTAuthenticationFilter.*;

@Controller
@RequestMapping(ApiConstants.JWTTOKENCONTROLLER_PATH)
@CrossOrigin
public class JwtTokenController {


    private final EmpleadosService empleadosService;
    private final HashMap<String, String> tokenCredentials = new HashMap<>();
    private Boolean res = false;
    Logger logger = FsLogManager.getLogger(getClass());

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
        } else {

            throw new RuntimeException("Refresh token is missing");

        }
    }
}


