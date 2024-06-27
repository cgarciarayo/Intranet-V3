package es.futurespace.intranet.controller;

import es.futurespace.intranet.config.SecurityConfig;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.Token;
import es.futurespace.intranet.security.UsernamePasswordDTO;
import es.futurespace.intranet.service.AuthenticationService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthenticationController {
    private static final Logger log = LogManager.getLogger(SecurityConfig.class);
    private final AuthenticationService authenticationService;

    @Autowired
    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/authentication")
    public Token login(@RequestBody UsernamePasswordDTO usernamePasswordDTO) throws IntranetException {
        log.info("Datos de login: {}", usernamePasswordDTO);
        return authenticationService.authenticate(usernamePasswordDTO.getUsername(), usernamePasswordDTO.getPassword());
    }

    @GetMapping(value = "/logout", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> logout(@RequestHeader("x-auth-token") String token) {
        authenticationService.disconnect(token);
        return ResponseEntity.ok().build();
    }
}
