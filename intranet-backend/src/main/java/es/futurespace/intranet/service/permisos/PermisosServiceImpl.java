package es.futurespace.intranet.service.permisos;
import es.futurespace.intranet.dto.permisos.TipoPermisoDTO;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.permisos.PermisosRepository;
import es.futurespace.intranet.repository.permisos.SolicitudesPermisosRepository;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import io.swagger.models.auth.In;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Service
@Log4j2
public class PermisosServiceImpl implements PermisosService {

    private final PermisosRepository permisosRepository;

    private final SolicitudesPermisosRepository solicitudesPermisosRepository;

    @Autowired
    public PermisosServiceImpl(PermisosRepository permisosRepository,SolicitudesPermisosRepository solicitudesPermisosRepository){
        this.permisosRepository=permisosRepository;
        this.solicitudesPermisosRepository=solicitudesPermisosRepository;
    }



    public List<TipoPermisoDTO> getAllPermisos() throws IntranetException{
        try {
            //Obtengo todos los permisos
            List<CtTipoPermiso> permisos=permisosRepository.findAll();
            List<TipoPermisoDTO> result=new ArrayList<>();
            for (CtTipoPermiso permiso:permisos){
                TipoPermisoDTO permisoDTOS;
                //Miro si esta en uso el permiso
                Boolean enUso=solicitudesPermisosRepository.existsByIdTipoPermiso(permiso.getIdTipoPermiso());
                permisoDTOS=new TipoPermisoDTO(permiso,enUso);
                result.add(permisoDTOS);
            }
            return result;
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(TipoPermisoDTO.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * Método para dar de alta un nuevo permiso
     * @param permiso
     * @return permiso que se da de alta
     * @throws IntranetException en caso de que ya exista
     */
    public void createPermiso(TipoPermisoDTO permiso) throws IntranetException{
        try {
            //Compruebo si existe el permiso
            if(permisosRepository.existsByNombre(permiso.getNombre())){
                throw new IntranetException(ErroresEnum.PERMISSION_ALREADY_EXIST);
            }
            CtTipoPermiso permisoNuevo=new CtTipoPermiso();
            permisoNuevo.setNombre(permiso.getNombre());
            permisoNuevo.setDescripcion(permiso.getDescripcion());
            permisoNuevo.setCasoPorHoras(permiso.getCasoPorHoras());
            permisoNuevo.setDias(permiso.getDias());
            permisoNuevo.setCondicionEspecial(permiso.getCondicionEspecial());
            permisoNuevo.setDescCondicionEspecial(permiso.getDescCondicionEspecial());
            permisoNuevo.setDiasExtra(permiso.getDiasExtra());
            permisoNuevo.setIdActividad(permiso.getIdActividad());


            //Guardamos objeto en la Base de datos
            permisosRepository.save(permisoNuevo);
        }catch (IntranetException e){
            log.error(e);
            throw e;
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(CtTipoPermiso.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    /**
     * Método para actualizar un permiso
     * @param permiso
     * @return
     * @throws IntranetException
     */
    public CtTipoPermiso updatePermiso(TipoPermisoDTO permiso) throws IntranetException{
        try {
            //Obtengo el permiso antiguo por su id
            CtTipoPermiso oldPermission=permisosRepository.findById(permiso.getIdTipoPermiso())
                    .orElseThrow(()->new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));
            CtTipoPermiso permisoActualizado=new CtTipoPermiso();
            permisoActualizado.setNombre(permiso.getNombre());
            permisoActualizado.setDescripcion(permiso.getDescripcion());
            permisoActualizado.setDias(permiso.getDias());
            permisoActualizado.setCasoPorHoras(permiso.getCasoPorHoras());
            permisoActualizado.setDescCondicionEspecial(permiso.getDescCondicionEspecial());
            permisoActualizado.setDiasExtra(permiso.getDiasExtra());
            permisoActualizado.setCondicionEspecial(permiso.getCondicionEspecial());
            permisoActualizado.setIdTipoPermiso(permiso.getIdTipoPermiso());
            permisoActualizado.setIdActividad(permiso.getIdActividad());
            //Compruebo que el nombre no es el mismo
            if (permiso.getNombre().equals(oldPermission.getNombre())&& permisosRepository.existsByNombre(permiso.getNombre())){
                return permisosRepository.save(permisoActualizado);
            }else {
                throw new IntranetException(ErroresEnum.PERMISSION_NAME_SAME);
            }
        }catch (IntranetException e){
            log.error(e);
            throw e;
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(CtTipoPermiso.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Método para dar de baja en caso de que este en uso, o eliminar el permiso
     * @param idPermiso identificador del permiso que se quiere dar de baja
     * @return
     * @throws IntranetException
     */
    public void bajaPermiso(Integer idPermiso) throws IntranetException{
        try {
    //Obtengo el permiso con ese identificador
    CtTipoPermiso permiso=permisosRepository.findById(idPermiso)
            .orElseThrow(()->new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));
    //Comprobar si está en uso en la solicitud de permisos, en caso de no estar la elimino
        permiso.setFechaBaja(new Date(System.currentTimeMillis()));
        permisosRepository.save(permiso);
        }catch (Exception e){
    log.error(e);
    throw new IntranetException(CtTipoPermiso.class,HttpStatus.INTERNAL_SERVER_ERROR);
}
    }
    public void deletePermiso(Integer idPermiso) throws IntranetException{
        try {
            //Obtengo el permiso con ese identificador
            permisosRepository.findById(idPermiso)
                    .orElseThrow(()->new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));
            //Compruebo que existe alguna solicitud utilizando ese tipo de permiso
            if(!solicitudesPermisosRepository.existsByIdTipoPermiso(idPermiso)) {
                permisosRepository.deleteCtTipoPermisoByIdTipoPermiso(idPermiso);
            }
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(CtTipoPermiso.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    public CtTipoPermiso activarPermiso(Integer idPermiso)throws IntranetException{
        try {
            CtTipoPermiso permiso=permisosRepository.findById(idPermiso)
                    .orElseThrow(()->new IntranetException(ErroresEnum.PERMISSION_NOT_FOUND));
            CtTipoPermiso permisoConBajaNoNUll=permisosRepository.getByIdTipoPermisoFechaBajaNotNull(permiso.getIdTipoPermiso());
            if(permisoConBajaNoNUll ==null){
                throw new IntranetException(ErroresEnum.PERMISSION_ALREADY_CANCELED);
            }else {
                permisoConBajaNoNUll.setFechaBaja(null);
                return permisosRepository.save(permisoConBajaNoNUll);
            }
        }catch (IntranetException e){
            log.error(e);
            throw e;
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(CtTipoPermiso.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
