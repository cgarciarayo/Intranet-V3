package es.futurespace.intranet.controller.ia;


import es.futurespace.intranet.entity.ia.CtUnidadEjecucion;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.ia.CtUnidadEjecucionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CtUnidadEjecucionController {

    @Autowired
    private CtUnidadEjecucionService CtUnidadEjecucionService;


    /** método que devuelve la lista con todas las unidades de ejecucion **/
    @GetMapping(value = "/unidades-ejecucion",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<CtUnidadEjecucion>> getAll() throws  IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            List<CtUnidadEjecucion> unidades = CtUnidadEjecucionService.getAllUnit();
            return new ResponseEntity<>(unidades,httpStatus);

        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
    }
}
