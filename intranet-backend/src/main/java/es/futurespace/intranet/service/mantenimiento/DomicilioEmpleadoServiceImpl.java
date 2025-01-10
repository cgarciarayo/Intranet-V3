package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.DomicilioEmpleadoEmailDTO;
import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.PaisRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.ProvinciaRepository;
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

    private final PaisRepository paisRepository;

    private final ProvinciaRepository provinciaRepository;


    public DomicilioEmpleadoServiceImpl(DomiciliosEmpleadoRepository domiciliosEmpleadoRepository, EmailService emailService, EmpleadosRepository empleadosRepository,PaisRepository paisRepository,ProvinciaRepository provinciaRepository) {
        this.domiciliosEmpleadoRepository = domiciliosEmpleadoRepository;
        this.emailService = emailService;
        this.empleadosRepository = empleadosRepository;
        this.paisRepository = paisRepository;
        this.provinciaRepository=provinciaRepository;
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
            DomicilioEmpleadoEmailDTO direccionCompleta = new DomicilioEmpleadoEmailDTO();
            direccionCompleta.setDireccion(updatedAdress.getDireccion());
            direccionCompleta.setCodigoPostal(updatedAdress.getCodigoPostal());
            direccionCompleta.setLocalidad(updatedAdress.getLocalidad());
            direccionCompleta.setProvincia(provinciaRepository.getNombreProvinciaByIdProvincia(updatedAdress.getIdProvincia()));
            direccionCompleta.setPais(paisRepository.getNombrePaisByIdPais(updatedAdress.getIdPais()));
            if(updatedAdress.getIdTipoDomicilio() == 1){
                EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(userUidCia).get();
                emailService.emailAvisoCambioDomicilioHabitual(String.valueOf(userUidCia), emp,direccionCompleta);
            }
            else{
                EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(userUidCia).get();
                emailService.emailAvisoCambioDomicilioProvisional(String.valueOf(userUidCia), emp,direccionCompleta);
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
            DomicilioEmpleadoEmailDTO direccionCompleta = new DomicilioEmpleadoEmailDTO();
            direccionCompleta.setDireccion(domicilio.getDireccion());
            direccionCompleta.setCodigoPostal(domicilio.getCodigoPostal());
            direccionCompleta.setLocalidad(domicilio.getLocalidad());
            direccionCompleta.setProvincia(provinciaRepository.getNombreProvinciaByIdProvincia(domicilio.getIdProvincia()));
            direccionCompleta.setPais(paisRepository.getNombrePaisByIdPais(domicilio.getIdPais()));
            EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(userUidCia).get();
            if(domicilio.getIdTipoDomicilio() == 1){
                emailService.emailAvisoCambioDomicilioHabitual(String.valueOf(userUidCia), emp,direccionCompleta);
            }
            else{
                emailService.emailAvisoCambioDomicilioProvisional(String.valueOf(userUidCia), emp,direccionCompleta);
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
