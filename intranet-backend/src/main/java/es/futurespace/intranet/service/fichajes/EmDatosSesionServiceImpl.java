package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.repository.fichajes.EmDatosSesionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class EmDatosSesionServiceImpl implements EmDatosSesionService{
    static final long LOCK_ACCOUNT = 60;
    static final int CUENTA_HABILITADA = 1;
    static final int CUENTA_DESHABILITADA = 0;

    @Autowired
    private EmDatosSesionRepository emDatosSesionRepository;
    @Override

    public Date getUltimoInicioSesion(Integer idCiaEmpleado) {
        Date date=emDatosSesionRepository.getUltimoInicioSesion(idCiaEmpleado);
        return date;
    }

    @Override
    public void updateUltimaFecha(Integer idCiaEmpleado) {
        emDatosSesionRepository.updateUltimaFecha(idCiaEmpleado);
    }

    @Override
    public void primeraIncorporacion(Integer idCiaEmpleado) {
        emDatosSesionRepository.primeraIncorporacion(idCiaEmpleado);
    }

    /**
     * Este método actualiza el número de intentos fallidos de inicio de sesión hasta 10, deshabilita el usuario, y
     * determina una fecha de desbloqueo, a partir de la cual, se podrá volver a iniciar sesión.
     * @param idCiaEmpleado
     */
    @Override
    public void updateInicioSesionFallidos(Integer idCiaEmpleado){
        Integer numeroIniciosFallidos = emDatosSesionRepository.getIniciosSesionFallidos(idCiaEmpleado);
        Integer habilitada = emDatosSesionRepository.getHabilitada(idCiaEmpleado);
        Date fechaDesbloqueo = null;
        if(numeroIniciosFallidos == null) numeroIniciosFallidos = 0;
        if(numeroIniciosFallidos < 3 && habilitada == CUENTA_HABILITADA){
            numeroIniciosFallidos++;
            emDatosSesionRepository.updateInicioSesionFallido(numeroIniciosFallidos,idCiaEmpleado);
        } else if(numeroIniciosFallidos == 3 && habilitada == CUENTA_HABILITADA){
            fechaDesbloqueo = new Date(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(LOCK_ACCOUNT));
            emDatosSesionRepository.updateFechaDesbloqueo(fechaDesbloqueo, idCiaEmpleado);
            emDatosSesionRepository.updateHabilitada(CUENTA_DESHABILITADA, idCiaEmpleado);
        }
    }

    /**
     * Método que comprueba si la cuenta está habilitada o no, y si el tiempo actual es posterior al tiempo de desbloqueo,
     * en caso de que la cuenta este deshabilitada. habilitada = 0 [Cuenta deshabilitada] y habilitada = 1 [Cuenta habilitada]
     * @param idCiaEmpleado
     */
    public void desbloqueaCuenta(Integer idCiaEmpleado){
        Integer cuentaHabilitada = emDatosSesionRepository.getHabilitada(idCiaEmpleado);
        Date fechaDesbloqueo = emDatosSesionRepository.getFechaDesbloqueo(idCiaEmpleado);

        if(fechaDesbloqueo != null && cuentaHabilitada == 0
                && fechaDesbloqueo.before(new Date(System.currentTimeMillis()))){
            emDatosSesionRepository.updateHabilitada(CUENTA_HABILITADA, idCiaEmpleado);  // Se habilita la cuenta
            emDatosSesionRepository.updateInicioSesionFallido(0,idCiaEmpleado);          // Se resetean los inicios de sesion
        }
    }
}
