package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.ClClientes_beca;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.Clientes_BecaService;
import es.futurespace.intranet.service.mantenimiento.Clientes_BecaServiceImpl;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Date;

@RestController
@RequestMapping(ApiConstants.CLIENTEAPI_PATH)
@CrossOrigin
@Log4j2
public class Clientes_BecaController {

    private final Clientes_BecaService clientesBecaService;

    public Clientes_BecaController(Clientes_BecaServiceImpl clientesBecaService){
        this.clientesBecaService = clientesBecaService;
    }

    //GETS

    //Todas
    @GetMapping(ApiConstants.CLIENTEAPI_ALL)
    public List<ClClientes_beca> getAllClients(@RequestParam Integer userLogged) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getAllClients();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.CLIENTEAPI_ALLPAGE)
    public ResponseEntity<Page<ClClientes_beca>> getClientsPageable(Pageable pageable, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        Page<ClClientes_beca> clientes= this.clientesBecaService.getAllClientePageable(pageable);
        return ResponseEntity.ok().body(clientes);
    }

    //Por nombre
    @GetMapping(ApiConstants.CLIENTEAPI_NOMBRE)
    public List<ClClientes_beca> getClientesNombre(@RequestParam String nombre, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getClientesByNombre(nombre);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por su id
    @GetMapping(ApiConstants.CLIENTEAPI_ID)
    public ClClientes_beca getClienteId(@RequestParam Integer id, @RequestParam Integer userLogged) throws IntranetException{

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getClienteById(id);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por su telefono 1
    @GetMapping(ApiConstants.CLIENTEAPI_TELEFONO)
    public List<ClClientes_beca> getClienteTelefono(@RequestParam String telefono, @RequestParam Integer userLogged) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getClienteByTelefono(telefono);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por su fecha de alta
    @GetMapping(ApiConstants.CLIENTEAPI_FECHA)
    public List<ClClientes_beca> getClientesFecha(@RequestParam int anio, @RequestParam int mes, @RequestParam int dia, @RequestParam Integer userLogged) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getClientesByFecha(anio,mes,dia);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fechaAltaOModi
    @GetMapping(path = "/migracion/byFechaAltaOrModi/{fecha}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<ClClientes_beca>> getByFechaAltaOrModi(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "1000") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("idCliente").ascending());
        LocalDateTime fromStart = fecha.atStartOfDay();
        Page<ClClientes_beca> clientes =
                clientesBecaService.findByFechaAltaDesdeOrFechaModiDesde(fromStart, pageable);
        return ResponseEntity.ok(clientes);
    }


    //Registrados hoy
    @GetMapping(ApiConstants.CLIENTEAPI_HOY)
    public List<ClClientes_beca> getClientesHoy(@RequestParam Integer userLogged) throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getClientesHoy();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por el pais del cliente
    @GetMapping(ApiConstants.CLIENTEAPI_PAIS)
    public List<ClClientes_beca> getClientePais(@RequestParam Integer pais, @RequestParam Integer userLogged) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getClienteByPais(pais);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por el cp del cliente
    @GetMapping(ApiConstants.CLIENTEAPI_CODIGOPOSTAL)
    public List<ClClientes_beca> getClientePais(@RequestParam String cp, @RequestParam Integer userLogged) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getClienteByCodigoPostal(cp);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por la provincia del cliente
    @GetMapping(ApiConstants.CLIENTEAPI_PROVINCIA)
    public List<ClClientes_beca> getClienteProvincia(@RequestParam Integer provincia, @RequestParam Integer userLogged) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getClienteByProvincia(provincia);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por la localidad del cliente
    @GetMapping(ApiConstants.CLIENTEAPI_LOCALIDAD)
    public List<ClClientes_beca> getClienteProvincia(@RequestParam String localidad, @RequestParam Integer userLogged) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.getClientesByLocalidad(localidad);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //-------ESCRITURA----------
    //Guardar un cliente nuevo
    @PostMapping(ApiConstants.CLIENTEAPI_GUARDAR)
    public ResponseEntity<String> guardarCliente(@RequestParam Integer userLogged, @RequestBody ClClientes_beca clientesBeca) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            return this.clientesBecaService.guardarCliente(clientesBeca);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Modificar un cliente ya existente
    @PutMapping(ApiConstants.CLIENTEAPI_MODIFICAR)
    public ResponseEntity<String> actualizarCliente(@RequestParam Integer userLogged, @RequestBody ClClientes_beca clientesBeca) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        try {

            if (!userIdCiaSecure.equals(userLogged)){
                throw new IntranetException("Acceso no autorizado");
            }

            this.clientesBecaService.actualizarCliente(clientesBeca);
            return new ResponseEntity<>("Cliente actualizado",HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
