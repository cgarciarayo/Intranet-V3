package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.PaisRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.ProvinciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import java.util.List;

@Service
public class DomicilioEmpleadoImpl implements DomicilioEmpleadoService{

    private final DomiciliosEmpleadoRepository domiciliosEmpleadoRepository;
    private final PaisRepository paisRepository;
    private final ProvinciaRepository provinciaRepository;


    @Autowired
    public DomicilioEmpleadoImpl(DomiciliosEmpleadoRepository domiciliosEmpleadoRepository, PaisRepository paisRepository, ProvinciaRepository provinciaRepository){
        this.domiciliosEmpleadoRepository = domiciliosEmpleadoRepository;
        this.paisRepository = paisRepository;
        this.provinciaRepository = provinciaRepository;
    }

    /** implementación del metodo del repository para obtener domicilio habitual **/
    @Override
    public EmDomiciliosEmpleado getHabitual(Integer idCiaEmpleado){
        return domiciliosEmpleadoRepository.getHabitualAdress(idCiaEmpleado);
    }

    /** implementación del metodo del repository para obtener domicilio provisional **/
    @Override
    public EmDomiciliosEmpleado getProvisional(Integer idCiaEmpleado) {
        return domiciliosEmpleadoRepository.getProvisionalAdress(idCiaEmpleado);
    }

    /** Método para actualizar un domicilio **/
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public void update(EmDomiciliosEmpleado domicilio){

        EmDomiciliosEmpleado updatedAdress = domiciliosEmpleadoRepository.getOne(domicilio.getIdDomicilio());
        updatedAdress.setIdPais(domicilio.getIdPais());
        updatedAdress.setIdProvincia(domicilio.getIdProvincia());
        updatedAdress.setLocalidad(domicilio.getLocalidad());
        updatedAdress.setCodigoPostal(domicilio.getCodigoPostal());
        updatedAdress.setDireccion(domicilio.getDireccion());
        updatedAdress.setFechaInicio(domicilio.getFechaInicio());
        updatedAdress.setFechaFin(domicilio.getFechaFin());
        updatedAdress.setIdTipoDomicilio(domicilio.getIdTipoDomicilio());
        updatedAdress.setFechaAlta(domicilio.getFechaAlta());
        updatedAdress.setIdCiaUsuarioAlta(domicilio.getIdCiaUsuarioAlta());
        updatedAdress.setFechaModi(domicilio.getFechaModi());
        updatedAdress.setIdCiaUsuarioModi(domicilio.getIdCiaUsuarioModi());

        //domiciliosEmpleadoRepository.save(updatedAdress);

        domiciliosEmpleadoRepository.updateAdress(domicilio.getIdDomicilio(),
                                                  domicilio.getIdCiaEmpleado(),
                                                  domicilio.getIdPais(),
                                                  domicilio.getIdProvincia(),
                                                  domicilio.getLocalidad(),
                                                  domicilio.getCodigoPostal(),
                                                  domicilio.getDireccion(),
                                                  domicilio.getFechaInicio(),
                                                  domicilio.getFechaFin(),
                                                  domicilio.getIdTipoDomicilio(),
                                                  domicilio.getFechaAlta(),
                                                  domicilio.getIdCiaUsuarioAlta(),
                                                  domicilio.getFechaModi(),
                                                  domicilio.getIdCiaUsuarioModi());

    }

    @Override
    public void newAdress(EmDomiciliosEmpleado domicilio) {
        domiciliosEmpleadoRepository.save(domicilio);
    }


    /** Implementación del método del repository para obtener todos los domicilios de un empleado **/
    @Override
    public List<EmDomiciliosEmpleado> getAllAdress(Integer idCiaEmpleado) {
        return domiciliosEmpleadoRepository.getAllAdress(idCiaEmpleado);
    }

    /** Obtiene todos los domicilios **/
    @Override
    public List<EmDomiciliosEmpleado> getAll() {
        return domiciliosEmpleadoRepository.findAll();
    }
}
