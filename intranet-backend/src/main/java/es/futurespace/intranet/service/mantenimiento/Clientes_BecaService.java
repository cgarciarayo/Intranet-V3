package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.ClClientes_beca;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;


public interface Clientes_BecaService {

    //---------LECTURA------------
    //Todos los clientes
    List<ClClientes_beca> getAllClients() throws IntranetException;

    //Todos los clientes pero pageable
    public Page<ClClientes_beca>  getAllClientePageable(Pageable pageable) throws IntranetException;

    //Cliente por fecha de alta
    List<ClClientes_beca> getClientesByFecha(int anio, int mes, int dia);

    //Cliente por fecha de alta o modificacion
    Page<ClClientes_beca> findByFechaAltaDesdeOrFechaModiDesde(LocalDateTime fecha, Pageable pageable);

    //Cliente registrados hoy
    List<ClClientes_beca> getClientesHoy();

    //Clientes por nombre
    List<ClClientes_beca> getClientesByNombre(String nombre);

    //Clientes por su id
    ClClientes_beca getClienteById(Integer id);

    //Clientes por su telefono1
    List<ClClientes_beca> getClienteByTelefono(String telefono);

    //Clientes por su pais
    List<ClClientes_beca> getClienteByPais(Integer pais);

    //Clientes por su codigo postal
    List<ClClientes_beca> getClienteByCodigoPostal(String codigoPostal);

    //Clientes por su provincia
    List<ClClientes_beca> getClienteByProvincia(Integer provincia);

    //Clientes por su localidad
    List<ClClientes_beca> getClientesByLocalidad(String localidad);

    //--------------ESCRITURA------------
    //Guardar cliente nuevo
    ResponseEntity<String> guardarCliente(ClClientes_beca clientes);

    //Actualizar cliente
    ResponseEntity<String> actualizarCliente(ClClientes_beca clientes);
}
