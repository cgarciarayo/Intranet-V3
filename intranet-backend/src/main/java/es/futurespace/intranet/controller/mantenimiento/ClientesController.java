package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Cliente;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequestMapping("/api")
@CrossOrigin
public class ClientesController {

    private static final Logger log = FsLogManager.getLogger(ClientesController.class);

    @Autowired
    private ClienteRepository clienteRepository;

    /**
     * GET  /clientes : Devuelve una lista con todos los clientes
     */
    @RequestMapping(value = "/clientes",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<List<Cliente>> getAllClientes() throws IntranetException {
        // Comprobamos que el usuario en sesion es correcto
        Empleado empleadoLogeado = SecurityUtils.getCurrentUser();
        if(empleadoLogeado == null || empleadoLogeado.getIdEmpleadoCia()== null ){
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        // Procesamos la peticion
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getAllClientes", trid, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try{
            List<Cliente> clientes = clienteRepository.findAll();
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(clientes, httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", trid, httpStatus);
        }
    }




}
