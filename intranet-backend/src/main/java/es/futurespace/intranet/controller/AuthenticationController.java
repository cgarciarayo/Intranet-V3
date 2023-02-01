package es.futurespace.intranet.controller;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.Token;
import es.futurespace.intranet.security.UsernamePasswordDTO;
import es.futurespace.intranet.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthenticationController {
    /**
     * Instancia del servicio de autenticación
     */
    private final AuthenticationService authenticationService;

    /**
     * Crea una nueva instancia con las dependencias necesarias
     *
     * @param authenticationService la instancia del servicio de autenticación
     */
    @Autowired
    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Ejecuta el inicio de sesión del usuario
     *
     * @param user     username y password del usuario que va a iniciar sesión
     * @return el Token de la sesión del usuario
     */
    @PostMapping(value = "/authentication")
    public Token login(@RequestBody UsernamePasswordDTO user) throws IntranetException {
        return authenticationService.authenticate(user.getUsername(), user.getPassword(), user.getSeed());
    }

    /**
     * Ejecuta el cierre de sesión del usuario
     *
     * @param token el token de autentificación del usuario que sale de la aplicación
     * @return la respuesta
     */
    @GetMapping(value = "/logout", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> logout(@RequestHeader("x-auth-token") String token) {
        authenticationService.disconnect(token);
        return ResponseEntity.ok().build();
    }
}
