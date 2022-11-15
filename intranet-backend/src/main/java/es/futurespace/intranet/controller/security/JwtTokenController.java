
package es.futurespace.intranet.controller.security;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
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
@RequestMapping("/api")
@CrossOrigin
public class JwtTokenController {


    private final EmpleadosService empleadosService;
    private MessageUtil log;
    private HashMap<String, String> tokenCredentials = new HashMap<>();
    private Boolean res = false;

    @Autowired
    public JwtTokenController (EmpleadosService empleadosService){
        this.empleadosService = empleadosService;
    }

    @GetMapping("/token/refresh")
    public ResponseEntity<Object> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String token = request.getHeader(HEADER_STRING);

        if (token != null && token.startsWith("Bearer ")) {
            // Si no contiene el token, se añade para comprobar si le llega el access_token o el refresh_token

                if (!tokenCredentials.containsKey("access_token")){
                    tokenCredentials.put("access_token", token);
                }else if(!tokenCredentials.containsKey("refresh_token") && !tokenCredentials.containsValue(token)){
                    tokenCredentials.put("refresh_token", token);
                }

                if (token.equals(tokenCredentials.get("access_token"))) {
                    if (!SecurityUtils.tokenExpired(token)) {
                        log.error("Token has expired " + HttpStatus.UNAUTHORIZED);
                        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
                    }
                }else if (token.equals(tokenCredentials.get("refresh_token"))){
                    try{
                        if (!SecurityUtils.tokenExpired(token)) {
                            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
                        }
                    }catch (ExpiredJwtException expiredJwtException) {
                        log.error("Refresh token has expired " + HttpStatus.FORBIDDEN);
                        request.setAttribute("expired", expiredJwtException.getMessage());
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
                    }
                }else if (tokenCredentials.size() == 2 && !res){
                        tokenCredentials.replace("access_token", tokenCredentials.get("access_token"), token);
                        res = true;
                }else if (tokenCredentials.size() == 2 && res){
                        tokenCredentials.replace("refresh_token", tokenCredentials.get("refresh_token"), token);
                        res = false;
                }

                // Check if token is valid
                if (!SecurityUtils.validateToken(request)) {
                    log.error("Invalid token structure " + HttpStatus.UNAUTHORIZED);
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
                try{
                if((e.getIdCiaEmpleado() == Integer.parseInt(uidCia))
                        && (e.getEmail().startsWith(user) )){
                    log.info("User access allowed" + SecurityUtils.getCurrentUserLogin());
                    return new ResponseEntity<>(HttpStatus.OK);
                }else{
                    log.error("Access not allowed " + HttpStatus.UNAUTHORIZED);
                    /*return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);*/
                   throw new IntranetException(ErroresEnum.FORBIDDEN);
                }

                }catch(IntranetException eA){
                    return ResponseEntity.badRequest()
                            .headers(HeaderUtil.createFailureAlert(
                                    eA.getEntityName(),
                                    eA.getErrorKey(),
                                    eA.getDefaultMessage()))
                            .body(null);
                }
        }else{
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
    }
}


