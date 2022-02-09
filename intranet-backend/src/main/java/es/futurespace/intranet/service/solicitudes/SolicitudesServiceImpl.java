package es.futurespace.intranet.service.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.solicitudes.SolicitudesSobreesfuerzo;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static es.futurespace.intranet.exception.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_ADMIN;

@Service
public class SolicitudesServiceImpl implements SolicitudesService{

    private static final Logger log = FsLogManager.getLogger(SolicitudesServiceImpl.class);

    private static final Integer ID_ESTADO_PENDIENTE = 1;


    @Autowired
    SolicitudesSobreesfuerzo solicitudesSobreesfuerzoRepository;

    @Override
    public List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoPendienteValidar() throws IntranetException {
        this.checkAdminPermissions();
        return solicitudesSobreesfuerzoRepository.getSolicitudesSobreesfuerzoByIdEstado(ID_ESTADO_PENDIENTE);
    }


    /**
     * Método para comprobar si el empleado tiene rol de administrador
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkAdminPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }
}
