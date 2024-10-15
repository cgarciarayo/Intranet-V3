package es.futurespace.intranet.controller;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.Token;
import es.futurespace.intranet.security.UsernamePasswordDTO;
import es.futurespace.intranet.service.AuthenticationService;
import es.futurespace.intranet.service.fichajes.FichajeOnlineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @Autowired
    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/authentication")
    public Token login(@RequestBody UsernamePasswordDTO usernamePasswordDTO) throws IntranetException {
        return authenticationService.authenticate(usernamePasswordDTO.getUsername(), usernamePasswordDTO.getPassword());
    }

    @PostMapping(value = "/logout")
    public ResponseEntity<String> logout(@RequestHeader("x-auth-token") String token) throws IntranetException {
        authenticationService.disconnect(token);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/token/renew")
    public ResponseEntity<Token> renewToken(@RequestHeader("x-auth-token") String token) throws IntranetException {
        Token newToken = authenticationService.renewToken(token);
        return ResponseEntity.ok(newToken);
    }
}
