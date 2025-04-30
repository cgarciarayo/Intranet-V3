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
        return dom != null ? new DomicilioDTO(dom.getIdDomicilio(), dom.getIdCiaEmpleado(),dom.getNombreVia(),dom.getTipoVia(),dom.getEscalera(),dom.getPiso(),dom.getPuerta(),dom.getBloque(), dom.getCodigoPostal(), dom.getFechaInicio(), dom.getFechaFin(), dom.getIdPais(), dom.getIdProvincia(), dom.getIdTipoDomicilio(), dom.getLocalidad()) : null;
    }

    /**
     * implementación del metodo del repository para obtener domicilio provisional
     **/
    @Override
    public DomicilioDTO getProvisional(Integer idCiaEmpleado) {
        EmDomiciliosEmpleado dom = domiciliosEmpleadoRepository.getProvisionalAdress(idCiaEmpleado);
        return dom != null ? new DomicilioDTO(dom.getIdDomicilio(), dom.getIdCiaEmpleado(),dom.getNombreVia(),dom.getTipoVia(),dom.getEscalera(),dom.getPiso(),dom.getPuerta(),dom.getBloque(), dom.getCodigoPostal(), dom.getFechaInicio(), dom.getFechaFin(), dom.getIdPais(), dom.getIdProvincia(), dom.getIdTipoDomicilio(), dom.getLocalidad()) : null;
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
        updatedAdress.setFechaInicio(domicilio.getFechaInicio());
        updatedAdress.setFechaFin(domicilio.getFechaFin());
        updatedAdress.setFechaModi(new Date(System.currentTimeMillis()));
        updatedAdress.setIdCiaUsuarioModi(userUidCia);
        updatedAdress.setBloque(domicilio.getBloque());
        updatedAdress.setEscalera(domicilio.getEscalera());
        updatedAdress.setPuerta(domicilio.getPuerta());
        updatedAdress.setTipoVia(domicilio.getTipoVia());
        updatedAdress.setNombreVia(domicilio.getNombreVia());
        updatedAdress.setPiso(domicilio.getPiso());

        domiciliosEmpleadoRepository.save(updatedAdress);

        try {
            DomicilioEmpleadoEmailDTO direccionCompleta = new DomicilioEmpleadoEmailDTO();
            if(updatedAdress.getBloque()==null){
                direccionCompleta.setBloque("");
            }
            else {
                direccionCompleta.setBloque(updatedAdress.getBloque());
            }

            if(updatedAdress.getEscalera()==null){
                direccionCompleta.setEscalera("");
            }
            else{
                direccionCompleta.setEscalera(updatedAdress.getEscalera());
            }
            if(updatedAdress.getPuerta()==null){
                direccionCompleta.setPuerta("");
            }
            else{
                direccionCompleta.setPuerta(updatedAdress.getPuerta());
            }
            direccionCompleta.setTipoVia(updatedAdress.getTipoVia());
            direccionCompleta.setNombreVia(updatedAdress.getNombreVia());
            if(updatedAdress.getPiso()==null){
                direccionCompleta.setPiso("");
            }
            else {
                direccionCompleta.setPiso(updatedAdress.getPiso());
            }
            if(updatedAdress.getFechaInicio() != null){
                direccionCompleta.setFechaInicio(updatedAdress.getFechaInicio().toString());
            }
            if(updatedAdress.getFechaFin() != null){
                direccionCompleta.setFechaFin(updatedAdress.getFechaFin().toString());
            }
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
                String managerEmail = empleadosRepository.findByIdCiaEmpleado(emp.getManager().getIdCiaEmpleado()).get().getEmail();
                emailService.emailAvisoCambioDomicilioProvisional(String.valueOf(userUidCia), emp,direccionCompleta, managerEmail);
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
        domicilio.setBloque(dom.getBloque());
        domicilio.setEscalera(dom.getEscalera());
        domicilio.setPuerta(dom.getPuerta());
        domicilio.setTipoVia(dom.getTipoVia());
        domicilio.setNombreVia(dom.getNombreVia());
        domicilio.setPiso(dom.getPiso());
        domicilio.setFechaInicio(dom.getFechaInicio());
        domicilio.setFechaFin(dom.getFechaFin());
        domicilio.setIdTipoDomicilio(dom.getIdTipoDomicilio());
        domicilio.setFechaAlta(new Date(System.currentTimeMillis()));
        domicilio.setIdCiaUsuarioAlta(userUidCia);
        domiciliosEmpleadoRepository.save(domicilio);

        try {
            DomicilioEmpleadoEmailDTO direccionCompleta = new DomicilioEmpleadoEmailDTO();
            direccionCompleta.setCodigoPostal(domicilio.getCodigoPostal());
            if(domicilio.getBloque()==null){
                direccionCompleta.setBloque("");
            }
            else {
                direccionCompleta.setBloque(domicilio.getBloque());
            }

            if(domicilio.getEscalera()==null){
                direccionCompleta.setEscalera("");
            }
            else{
                direccionCompleta.setEscalera(domicilio.getEscalera());
            }
            if(domicilio.getPuerta()==null){
                direccionCompleta.setPuerta("");
            }
            else{
                direccionCompleta.setPuerta(domicilio.getPuerta());
            }
            direccionCompleta.setTipoVia(domicilio.getTipoVia());
            if(domicilio.getFechaInicio() != null){
                direccionCompleta.setFechaInicio(domicilio.getFechaInicio().toString());
            }
            if(domicilio.getFechaFin() != null){
                direccionCompleta.setFechaFin(domicilio.getFechaFin().toString());
            }
            direccionCompleta.setNombreVia(domicilio.getNombreVia());
            if(domicilio.getPiso()==null){
                direccionCompleta.setPiso("");
            }
            else {
                direccionCompleta.setPiso(domicilio.getPiso());
            }
            if(domicilio.getLocalidad()==null){
                direccionCompleta.setLocalidad("");
            }
            else {
                direccionCompleta.setLocalidad(domicilio.getLocalidad());
            }
            direccionCompleta.setProvincia(provinciaRepository.getNombreProvinciaByIdProvincia(domicilio.getIdProvincia()));
            direccionCompleta.setPais(paisRepository.getNombrePaisByIdPais(domicilio.getIdPais()));
            EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(userUidCia).get();
            if(domicilio.getIdTipoDomicilio() == 1){
                emailService.emailAvisoCambioDomicilioHabitual(String.valueOf(userUidCia), emp,direccionCompleta);
            }
            else{
                String managerEmail = empleadosRepository.findByIdCiaEmpleado(emp.getManager().getIdCiaEmpleado()).get().getEmail();
                emailService.emailAvisoCambioDomicilioProvisional(String.valueOf(userUidCia), emp,direccionCompleta,managerEmail);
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
