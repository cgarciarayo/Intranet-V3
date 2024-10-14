package es.futurespace.intranet.controller;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.Token;
import es.futurespace.intranet.security.UsernamePasswordDTO;
import es.futurespace.intranet.service.AuthenticationService;
import es.futurespace.intranet.service.fichajes.FichajeOnlineService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.enums.TipoFichajesEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthenticationController {
    private final AuthenticationService authenticationService;
    private final FichajeOnlineService fichajeOnlineService;

    @Autowired
    public AuthenticationController(AuthenticationService authenticationService, FichajeOnlineService fichajeOnlineService) {
        this.authenticationService = authenticationService;
        this.fichajeOnlineService = fichajeOnlineService; // Inicializar el servicio
    }

    @PostMapping("/authentication")
    public Token login(@RequestBody UsernamePasswordDTO usernamePasswordDTO) throws IntranetException {
        Token token = authenticationService.authenticate(usernamePasswordDTO.getUsername(), usernamePasswordDTO.getPassword());
        fichajeOnlineService.setNewFichajeOnline(SecurityUtils.getCurrentUserUidCia(), TipoFichajesEnum.CONEXION.getNombreTipoFichajes());
        return token;
    }

    @PostMapping(value = "/logout")
    public ResponseEntity<String> logout(@RequestHeader("x-auth-token") String token) throws IntranetException {
        String userId = String.valueOf(SecurityUtils.getCurrentUserUidCia());

        try {
            fichajeOnlineService.setNewFichajeOnline(Integer.valueOf(userId), TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes());
            authenticationService.disconnect(token);
            return ResponseEntity.ok().build();
        } catch (IntranetException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al desconectar");
        }
    }

    @PostMapping("/token/renew")
    public ResponseEntity<Token> renewToken(@RequestHeader("x-auth-token") String token) throws IntranetException {
        Token newToken = authenticationService.renewToken(token);
        return ResponseEntity.ok(newToken);
    }
}
