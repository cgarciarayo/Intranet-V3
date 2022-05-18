package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.repository.mantenimiento.DomiciliosEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.PaisRepository;
import es.futurespace.intranet.repository.mantenimiento.cliente.ProvinciaRepository;
import es.futurespace.intranet.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import java.sql.Date;
import java.util.List;

@Service
public class DomicilioEmpleadoImpl implements DomicilioEmpleadoService{

    private final DomiciliosEmpleadoRepository domiciliosEmpleadoRepository;


    @Autowired
    public DomicilioEmpleadoImpl(DomiciliosEmpleadoRepository domiciliosEmpleadoRepository){
        this.domiciliosEmpleadoRepository = domiciliosEmpleadoRepository;
    }

    /** implementación del metodo del repository para obtener domicilio habitual **/
    @Override
    public DomicilioDTO getHabitual(Integer idCiaEmpleado){
        EmDomiciliosEmpleado dom = domiciliosEmpleadoRepository.getHabitualAdress(idCiaEmpleado);
        return dom != null ? new DomicilioDTO(dom.getIdDomicilio(), dom.getIdCiaEmpleado(), dom.getDireccion(), dom.getCodigoPostal(), dom.getFechaInicio(), dom.getFechaFin(), dom.getIdPais(), dom.getIdProvincia(), dom.getIdTipoDomicilio(), dom.getLocalidad()) : null;
    }

    /** implementación del metodo del repository para obtener domicilio provisional **/
    @Override
    public DomicilioDTO getProvisional(Integer idCiaEmpleado) {
        EmDomiciliosEmpleado dom = domiciliosEmpleadoRepository.getProvisionalAdress(idCiaEmpleado);
        return dom != null ? new DomicilioDTO(dom.getIdDomicilio(), dom.getIdCiaEmpleado(), dom.getDireccion(), dom.getCodigoPostal(), dom.getFechaInicio(), dom.getFechaFin(), dom.getIdPais(), dom.getIdProvincia(), dom.getIdTipoDomicilio(), dom.getLocalidad()) : null;
    }

    /** Método para actualizar un domicilio **/
    @Transactional(rollbackFor = Exception.class, noRollbackFor = MessagingException.class,
            isolation = Isolation.SERIALIZABLE)
    @Override
    public void update(DomicilioDTO domicilio, Integer userUidCia){

        EmDomiciliosEmpleado updatedAdress = domiciliosEmpleadoRepository.getOne(domicilio.getIdDomicilio());
        updatedAdress.setIdPais(domicilio.getIdPais());
        updatedAdress.setIdProvincia(domicilio.getIdProvincia());
        updatedAdress.setLocalidad(domicilio.getLocalidad());
        updatedAdress.setCodigoPostal(domicilio.getCodigoPostal());
        updatedAdress.setDireccion(domicilio.getDireccion());
        updatedAdress.setFechaInicio(domicilio.getFechaInicio());
        updatedAdress.setFechaFin(domicilio.getFechaFin());
        updatedAdress.setFechaModi(new Date(System.currentTimeMillis()));
        updatedAdress.setIdCiaUsuarioModi(userUidCia);

        domiciliosEmpleadoRepository.updateAdress(updatedAdress.getIdDomicilio(),
                                                    updatedAdress.getIdCiaEmpleado(),
                                                    updatedAdress.getIdPais(),
                                                    updatedAdress.getIdProvincia(),
                                                    updatedAdress.getLocalidad(),
                                                    updatedAdress.getCodigoPostal(),
                                                    updatedAdress.getDireccion(),
                                                    updatedAdress.getFechaInicio(),
                                                    updatedAdress.getFechaFin(),
                                                    updatedAdress.getIdTipoDomicilio(),
                                                    updatedAdress.getFechaAlta(),
                                                    updatedAdress.getIdCiaUsuarioAlta(),
                                                    updatedAdress.getFechaModi(),
                                                    updatedAdress.getIdCiaUsuarioModi());

    }

    @Override
    public void newAdress(DomicilioDTO dom, Integer userUidCia) {
        EmDomiciliosEmpleado domicilio = new EmDomiciliosEmpleado(dom.getIdCiaEmpleado(), dom.getIdPais(), dom.getIdProvincia(), dom.getLocalidad(), dom.getCodigoPostal(), dom.getDireccion(), dom.getFechaInicio(), dom.getFechaFin(), dom.getIdTipoDomicilio(), new Date(System.currentTimeMillis()), userUidCia);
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
