package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.EmEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.PeticionesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.definitions.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ConsultaVacacionesServiceImpl implements ConsultaVacacionesService {

    private static final Logger log = FsLogManager.getLogger(ConsultaVacacionesServiceImpl.class);

    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";
    @Autowired
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private PeticionesVacacionesRepository peticionesVacacionesRepository;



   /* @Autowired
    private ProyectosEmpleadosRepository proyectosEmpleadosRepository;*/

    /* Metodo que devuelve la lista de Peticiones vacaciones a los metodos de
     * getPeticionesVacacionesString (devuelve un ResponseEntity) y a getPeticionesVacacionesExcel (devuelve un ModelAndView) */

    /**
     *
     * @param periodo
     * @param idsCiaEmpleados
     * @param idsEmpleadosManager
     * @param estadoAbrev
     * @return
     */
    @Override
    public List<EmPeticionesVacaciones> getPeticionesVacaciones(String periodo, List<Integer> idsCiaEmpleados, List<Integer> idsEmpleadosManager, char estadoAbrev) {
        String[] fechas = periodo.split(" ");
        Date fInicio = Date.valueOf(fechas[0]);
        Date fFin = Date.valueOf(fechas[1]);

        List<EmPeticionesVacaciones> peticiones = new ArrayList<>();
        List<Integer> idsEmpleadosaConsultar = new ArrayList<>();
        List<Long> idsEstados = getIdsEstados(estadoAbrev); /* recuperamos los codigos de estado para la contulta */

        if(!idsCiaEmpleados.isEmpty()){  //Si hay filtro de empleados
            peticiones.addAll(peticionesVacacionesRepository.findPeticionesPorFechasYEmpleados(idsCiaEmpleados, fInicio, fFin, idsEstados));
            //imputacionesHoras.addAll(imputacionHorasRepository.ihEmpleadosIn(idsEmpleadosaConsultar, fInicio, fFin)); //Carga las imputaciones de los empleados
        } else if(!idsEmpleadosManager.isEmpty()){ //Si se ha seleccionado uno o varios manager  en el filtro
                idsEmpleadosaConsultar.addAll(empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(idsEmpleadosManager)); //Carga empleados de manager a consultar
          if(!idsEmpleadosaConsultar.isEmpty()) { //Si los manager tienen empleados asociados
                peticiones.addAll(peticionesVacacionesRepository.findPeticionesPorFechasYEmpleados(idsEmpleadosaConsultar, fInicio, fFin, idsEstados)); //Carga las peticiones de los empleados cargados anteriormente
            }
        }
        else{ //En el caso de no seleccionar ningún filtro, carga los datos de todos los empleados
           // peticiones.addAll(peticionesVacacionesRepository.findPeticionesPorFechas(fInicio, fFin, idsEstados));
        }

        if (!peticiones.isEmpty()) { // si se han cargado datos
            return peticiones;
        }
        return Collections.emptyList();
    }

    @Override
    public List<EmPeticionesVacaciones> getPeticionesVacacionesPL(String periodo, List<Integer> idsEmpleados, List<Long> idsProyectos, char estadoAbrev) {
        return null;
    }

    @Override
    public List<EmPeticionesVacaciones> getPeticionesVacacionesManager(String periodo, List<Integer> idsEmpleados, char estadoAbrev) {
        return null;
    }

    @Override
    public List<EmEmpleados> getEmpleadosManager(List<Long> idsEmpleados, Date fIni, Date fFin) {
        return null;
    }

    @Override
    public JSONObject serializaPeticionVacaciones(List<EmPeticionesVacaciones> peticiones, Date fInicio, Date fFin) {
        return null;
    }

    @Override
    public ModelAndView RetornarModelAndView(List<EmPeticionesVacaciones> peticiones) {
        return null;
    }

    private List<Long> getIdsEstados(char estadoAbrev){
        List<Long> idsEstados = new ArrayList<>();

        /* recuperamos los codigos de estado para la contulta */
        if(estadoAbrev=='P'){
            idsEstados.add(EstadoVacacionesEnum.PPL.getIdEstado()); //PPL
            idsEstados.add(EstadoVacacionesEnum.PM.getIdEstado()); //PM
            idsEstados.add(EstadoVacacionesEnum.PRRHH.getIdEstado()); //PRRHH
            idsEstados.add(EstadoVacacionesEnum.DPRRHH.getIdEstado()); //DPRRHH
        } else if(estadoAbrev=='R'){
            idsEstados.add(EstadoVacacionesEnum.RPL.getIdEstado()); //RPL
            idsEstados.add(EstadoVacacionesEnum.RM.getIdEstado()); //RM
            idsEstados.add(EstadoVacacionesEnum.RRRHH.getIdEstado()); //RRRHH
        } else if(estadoAbrev=='V'){
            idsEstados.add(EstadoVacacionesEnum.V.getIdEstado()); //Validado
        }  else if(estadoAbrev=='D'){
            idsEstados.add(EstadoVacacionesEnum.D.getIdEstado()); //Disfrutado
        } else if(estadoAbrev=='C'){
            idsEstados.add(EstadoVacacionesEnum.C.getIdEstado()); //Cancelado
        } else { /* todos los estados */
            idsEstados.add(EstadoVacacionesEnum.PPL.getIdEstado()); //PPL
            idsEstados.add(EstadoVacacionesEnum.PM.getIdEstado()); //PM
            idsEstados.add(EstadoVacacionesEnum.PRRHH.getIdEstado()); //PRRHH
            idsEstados.add(EstadoVacacionesEnum.RPL.getIdEstado()); //RPL
            idsEstados.add(EstadoVacacionesEnum.RM.getIdEstado()); //RM
            idsEstados.add(EstadoVacacionesEnum.RRRHH.getIdEstado()); //RRRHH
            idsEstados.add(EstadoVacacionesEnum.V.getIdEstado()); //Validado
            idsEstados.add(EstadoVacacionesEnum.C.getIdEstado()); //Cancelado
            idsEstados.add(EstadoVacacionesEnum.D.getIdEstado()); //Disfrutado
            idsEstados.add(EstadoVacacionesEnum.DPRRHH.getIdEstado()); //DPRRHH
        }

        return idsEstados;
    }
}
