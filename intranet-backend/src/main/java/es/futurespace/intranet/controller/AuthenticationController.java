package es.futurespace.intranet.controller;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.Token;
import es.futurespace.intranet.security.UsernamePasswordDTO;
import es.futurespace.intranet.service.AuthenticationService;
import es.futurespace.intranet.security.AESCryptography;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Log4j2
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @Autowired
    public AuthenticationController(final AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/authentication")
    public ResponseEntity<Token> login(@Valid @RequestBody final UsernamePasswordDTO usernamePasswordDTO) throws IntranetException {
        String decryptedUsername = null;
        String decryptedPassword = null;

        try {
            log.info("Descriptar ****************************************");
            if (usernamePasswordDTO.getUsername() == null || usernamePasswordDTO.getPassword() == null ||
                    usernamePasswordDTO.getSalt() == null || usernamePasswordDTO.getIv() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }

            decryptedUsername = AESCryptography.decrypt(
                    usernamePasswordDTO.getUsername(),
                    usernamePasswordDTO.getSalt(),
                    usernamePasswordDTO.getIv()
            );

            decryptedPassword = AESCryptography.decrypt(
                    usernamePasswordDTO.getPassword(),
                    usernamePasswordDTO.getSalt(),
                    usernamePasswordDTO.getIv()
            );

            log.info("Username: {} , Contraseña: {}", decryptedUsername,  decryptedPassword);

            final Token token = authenticationService.authenticate(decryptedUsername, decryptedPassword);
            return ResponseEntity.ok(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header("Error", "Authentication failed: " + e.getMessage()
                            + " decryptedUsername: " + decryptedUsername
                            + " decryptedPassword: " + decryptedPassword)
                    .body(null);
        }
    }

    @PostMapping(value = "/logout", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> logout(@RequestHeader("x-auth-token") final String token) {
        authenticationService.disconnect(token);
        return ResponseEntity.ok().build();
    }
}