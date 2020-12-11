package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtClientes;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.EstadosOfertaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api")
@CrossOrigin
public class ClientesController {

    private static final Logger log = LogManager.getLogger(ClientesController.class);
    private static final String ENTITY_NAME = "CtClientes";
    private static final String URI_BASE = "/api/clientes/";


    @Autowired
    private ClienteRepository clienteRepository;


    @GetMapping(value = "/clientes",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtClientes>> getAllClientes() {
        HttpStatus httpStatus= HttpStatus.OK;
        try{
            log.info("[{}] {} - getAll estadosOferta", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<CtClientes> clientesList = clienteRepository.findAll();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            ENTITY_NAME))
                    .body(clientesList);

        }
        /*
        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
         */
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            e.printStackTrace();
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    httpStatus);
        }
    }


}
