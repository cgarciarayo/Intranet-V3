package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.ClClientes_beca;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.Cliente_becaRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.PaisRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.ProvinciaRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class Clientes_BecaServiceImpl implements Clientes_BecaService{

    private final Cliente_becaRepository cliente_becaRepository;
    private final PaisRepository paisRepository;
    private final ProvinciaRepository provinciaRepository;
    private final ProyectoRepository proyectoRepository;
    private final EmpleadosRepository empleadosRepository;

    public Clientes_BecaServiceImpl(Cliente_becaRepository cliente_becaRepository,
                                    ProyectoRepository proyectoRepository,
                                    EmpleadosRepository empleadosRepository, PaisRepository paisRepository, ProvinciaRepository provinciaRepository) {

        this.cliente_becaRepository = cliente_becaRepository;
        this.paisRepository = paisRepository;
        this.provinciaRepository = provinciaRepository;
        this.proyectoRepository = proyectoRepository;
        this.empleadosRepository = empleadosRepository;
    }

    //------------LECTURA-----------
    //Todos los clientes
    @Override
    public  List<ClClientes_beca> getAllClients(){
        try{

            return this.cliente_becaRepository.findByNombreIsNotNull();

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Todos los clientes pero con page
    @Override
    public Page<ClClientes_beca> getAllClientePageable(Pageable pageable) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Page<ClClientes_beca> clientes = this.cliente_becaRepository.findAll(pageable);
            return clientes;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Clientes registrados en una fecha determinada
    @Override
    public List<ClClientes_beca> getClientesByFecha(int anio, int mes, int dia){

        try{
            LocalDateTime inicio = LocalDateTime.of(anio,mes,dia,0,0);
            LocalDateTime fin = inicio.plusDays(1);
            return this.cliente_becaRepository.findByFecha(inicio,fin);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    //Clientes registrados en la fecha de hoy
    @Override
    public List<ClClientes_beca> getClientesHoy(){
        try{
            LocalDateTime inicio = LocalDateTime.now();
            LocalDateTime fin = inicio.plusDays(1);
            return this.cliente_becaRepository.findByFecha(inicio,fin);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Clientes con determinado nombre
    @Override
    public List<ClClientes_beca> getClientesByNombre(String nombre){
        String nombreFormateado = "%" + nombre + "%";
        try{

            return this.cliente_becaRepository.findByNombreLike(nombreFormateado);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Encontrar clientes por su id
    @Override
    public ClClientes_beca getClienteById(Integer id){
        return this.cliente_becaRepository.findByIdCliente(id);
    }

    //Encontrar clientes por su telefono
    @Override
    public List<ClClientes_beca> getClienteByTelefono(String telefono){
        String telefonoFormateado = "%" + telefono + "%";
        return this.cliente_becaRepository.findByTelefono1Like(telefonoFormateado);
    }

    //Encontrar clientes por pais
    @Override
    public  List<ClClientes_beca> getClienteByPais(Integer pais){
        Optional<CtPaises> paisCliente = this.paisRepository.findById(pais);
        return this.cliente_becaRepository.findByPais(paisCliente);
    }

    //Encontrar clientes por provincia
    @Override
    public  List<ClClientes_beca> getClienteByProvincia(Integer provincia){
        Optional<CtProvincias> provinciaCliente = this.provinciaRepository.findById(provincia);
        return this.cliente_becaRepository.findByProvincia(provinciaCliente);
    }

    //Por cp del cliente
    @Override
    public  List<ClClientes_beca> getClienteByCodigoPostal(String codigoPostal){
        return this.cliente_becaRepository.findByCodigoPostal(codigoPostal);
    }

    //Por localidad
    @Override
    public List<ClClientes_beca> getClientesByLocalidad(String Localidad){
        return this.cliente_becaRepository.findByLocalidad(Localidad);
    }

    //Clientes registradors a partir de fecha de Alta o Modificacion
    @Override
    public Page<ClClientes_beca> findByFechaAltaDesdeOrFechaModiDesde(LocalDateTime fecha, Pageable pageable) {
        return cliente_becaRepository.findByFechaAltaGreaterThanEqualOrFechaModiGreaterThanEqual(fecha, fecha, pageable);
    }


    //------------ESCRITURA-----------
    @Override
    public ResponseEntity<String> guardarCliente(ClClientes_beca cliente){
        try {
            this.cliente_becaRepository.save(cliente);
            return new ResponseEntity<>("Cliente guardado", HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_CLIENTE_EXIST, cliente.getCif(), IntranetException.class.getSimpleName());
            throw e;
        }
    }

    @Override
    public ResponseEntity<String> actualizarCliente(ClClientes_beca clienteActualizado){
        try {
            System.out.println(clienteActualizado.getIdCliente());
            ClClientes_beca cliente = this.cliente_becaRepository.findByIdCliente(clienteActualizado.getIdCliente());

            cliente.setNombre(clienteActualizado.getNombre());
            cliente.setTelefono1(clienteActualizado.getTelefono1());
            cliente.setTelefono2(clienteActualizado.getTelefono2());
            cliente.setLocalidad(clienteActualizado.getLocalidad());
            cliente.setPais(clienteActualizado.getPais());
            cliente.setCodigoPostal(clienteActualizado.getCodigoPostal());
            cliente.setWeb(clienteActualizado.getWeb());
            cliente.setCif(clienteActualizado.getCif());
            cliente.setDireccion(clienteActualizado.getDireccion());
            cliente.setProvincia(clienteActualizado.getProvincia());
            cliente.setTiposCliente(clienteActualizado.getTiposCliente());
            cliente.setIdSector(clienteActualizado.getIdSector());
            cliente.setIdCiaEmpleadoTamSdm(clienteActualizado.getIdCiaEmpleadoTamSdm());
            cliente.setExCliente(clienteActualizado.getExCliente());
            cliente.setFechaAlta(clienteActualizado.getFechaAlta());
            cliente.setFechaModi(LocalDateTime.now());
            cliente.setIdCiaUsuarioModi(clienteActualizado.getIdCiaUsuarioModi());

            this.cliente_becaRepository.save(cliente);
            return new ResponseEntity<>("Cliente guardado", HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_CLIENTE_EXIST, clienteActualizado.getCif(), IntranetException.class.getSimpleName());
            throw e;
        }
    }

}
