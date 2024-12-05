package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.service.email.EmailService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.MessagingException;
import java.sql.Date;
import java.util.List;

@Service
public class DomicilioEmpleadoServiceImpl implements DomicilioEmpleadoService {

    private final DomiciliosEmpleadoRepository domiciliosEmpleadoRepository;

    private final EmailService emailService;

    private final EmpleadosRepository empleadosRepository;


    public DomicilioEmpleadoServiceImpl(DomiciliosEmpleadoRepository domiciliosEmpleadoRepository, EmailService emailService, EmpleadosRepository empleadosRepository) {
        this.domiciliosEmpleadoRepository = domiciliosEmpleadoRepository;
        this.emailService = emailService;
        this.empleadosRepository = empleadosRepository;
    }

    /**
     * implementación del metodo del repository para obtener domicilio habitual
     **/
    @Override
    public DomicilioDTO getHabitual(Integer idCiaEmpleado) {
        EmDomiciliosEmpleado dom = domiciliosEmpleadoRepository.getHabitualAdress(idCiaEmpleado);
        return dom != null ? new DomicilioDTO(dom.getIdDomicilio(), dom.getIdCiaEmpleado(), dom.getDireccion(), dom.getCodigoPostal(), dom.getFechaInicio(), dom.getFechaFin(), dom.getIdPais(), dom.getIdProvincia(), dom.getIdTipoDomicilio(), dom.getLocalidad()) : null;
    }

    /**
     * implementación del metodo del repository para obtener domicilio provisional
     **/
    @Override
    public DomicilioDTO getProvisional(Integer idCiaEmpleado) {
        EmDomiciliosEmpleado dom = domiciliosEmpleadoRepository.getProvisionalAdress(idCiaEmpleado);
        return dom != null ? new DomicilioDTO(dom.getIdDomicilio(), dom.getIdCiaEmpleado(), dom.getDireccion(), dom.getCodigoPostal(), dom.getFechaInicio(), dom.getFechaFin(), dom.getIdPais(), dom.getIdProvincia(), dom.getIdTipoDomicilio(), dom.getLocalidad()) : null;
    }

    /**
     * Método para actualizar un domicilio
     **/
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public void update(DomicilioDTO domicilio, Integer userUidCia) {

        EmDomiciliosEmpleado updatedAdress = domiciliosEmpleadoRepository.findById(domicilio.getIdDomicilio()).get();
        updatedAdress.setIdPais(domicilio.getIdPais());
        updatedAdress.setIdProvincia(domicilio.getIdProvincia());
        updatedAdress.setLocalidad(domicilio.getLocalidad());
        updatedAdress.setCodigoPostal(domicilio.getCodigoPostal());
        updatedAdress.setDireccion(domicilio.getDireccion());
        updatedAdress.setFechaInicio(domicilio.getFechaInicio());
        updatedAdress.setFechaFin(domicilio.getFechaFin());
        updatedAdress.setFechaModi(new Date(System.currentTimeMillis()));
        updatedAdress.setIdCiaUsuarioModi(userUidCia);

        domiciliosEmpleadoRepository.save(updatedAdress);

        try {
            if(updatedAdress.getIdTipoDomicilio() == 1){
                EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(userUidCia).get();
                emailService.emailAvisoCambioDomicilioHabitual(String.valueOf(userUidCia), emp,updatedAdress.getDireccion());
            }
            else{
                EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(userUidCia).get();
                emailService.emailAvisoCambioDomicilioProvisional(String.valueOf(userUidCia), emp,updatedAdress.getDireccion());
            }

        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void guardarDomicilio(DomicilioDTO dom, Integer userUidCia) {
        EmDomiciliosEmpleado domicilio = new EmDomiciliosEmpleado();
        domicilio.setIdCiaEmpleado(dom.getIdCiaEmpleado());
        domicilio.setIdPais(dom.getIdPais());
        domicilio.setIdProvincia(dom.getIdProvincia());
        domicilio.setLocalidad(dom.getLocalidad());
        domicilio.setCodigoPostal(dom.getCodigoPostal());
        domicilio.setDireccion(dom.getDireccion());
        domicilio.setFechaInicio(dom.getFechaInicio());
        domicilio.setFechaFin(dom.getFechaFin());
        domicilio.setIdTipoDomicilio(dom.getIdTipoDomicilio());
        domicilio.setFechaAlta(new Date(System.currentTimeMillis()));
        domicilio.setIdCiaUsuarioAlta(userUidCia);
        domiciliosEmpleadoRepository.save(domicilio);

        try {
            EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(userUidCia).get();
            if(domicilio.getIdTipoDomicilio() == 1){
                emailService.emailAvisoCambioDomicilioHabitual(String.valueOf(userUidCia), emp,domicilio.getDireccion());
            }
            else{
                emailService.emailAvisoCambioDomicilioProvisional(String.valueOf(userUidCia), emp,domicilio.getDireccion());
            }
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Obtiene todos los domicilios
     **/
    @Override
    public List<EmDomiciliosEmpleado> getAll() {
        return domiciliosEmpleadoRepository.findAll();
    }
}
