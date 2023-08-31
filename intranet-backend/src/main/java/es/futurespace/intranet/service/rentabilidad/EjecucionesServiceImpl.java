package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.MesEjecucionDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoEjecucionDTO;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.repository.mantenimiento.TipoCalculoRentabilidadRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Service
public class EjecucionesServiceImpl implements EjecucionesService {

    private static final String IA_CRON = "CRON VOLCADO DE DATOS IAS";

    private static final Logger log = LoggerFactory.getLogger(EjecucionesServiceImpl.class);

    private final AuthenticationFacade principal;

    private final EjecucionesRepository ejecucionesRepository;

    private final ProyectoRepository proyectoRepository;

    private final RtEstadosRentabilidadRepository estadosRentabilidadRepository;

    private final IaImputacionesHorasRepository iaImputacionesHorasRepository;

    private final EmpleadosRepository empleadosRepository;

    private final PuestosRepository puestosRepository;
    private final TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository;


    @Autowired
    public EjecucionesServiceImpl(EjecucionesRepository ejecucionesRepository,
                                  ProyectoRepository proyectoRepository,
                                  RtEstadosRentabilidadRepository estadosRentabilidadRepository,
                                  IaImputacionesHorasRepository iaImputacionesHorasRepository,
                                  EmpleadosRepository empleadosRepository,
                                  PuestosRepository puestosRepository,
                                  AuthenticationFacade principal,
                                  TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository) {
        this.ejecucionesRepository = ejecucionesRepository;
        this.proyectoRepository = proyectoRepository;
        this.estadosRentabilidadRepository = estadosRentabilidadRepository;
        this.iaImputacionesHorasRepository = iaImputacionesHorasRepository;
        this.empleadosRepository = empleadosRepository;
        this.puestosRepository = puestosRepository;
        this.principal = principal;
        this.tipoCalculoRentabilidadRepository = tipoCalculoRentabilidadRepository;
    }


    ////////////////////////////////////////////////Obtención de datos//////////////////////////////////////////////

    /**
     * Método para obtener los datos de ejecución de un proyecto
     *
     * @param idProyecto El id del proyecto del que se quieren los datos
     * @return un DTO con las ejecuciones divididas en Maps para cada tipo de dato y el map en formato <String,Double>
     * Con la fecha y el valor
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProyectoEjecucionDTO> getEjecucionesByIdProyecto(Integer idProyecto) {
        return ejecucionesRepository.getEjecucionesByIdProyecto(idProyecto, ProyectoEjecucionDTO.class);
    }

    /**
     * Método que devuelve una lista de DTO de la distribucion de ingresos por mes
     *
     * @param fechaInicio  fecha donde comienza la búsqueda
     * @param fechaFin     fecha donde acaba la búsqueda
     * @param idsProjects  lista de ids de los Proyectos
     * @param idsUnit      lista de ids de las Unidades de Ejecución
     * @param idsCostumers lista de ids de los clientes
     * @return una lista de DTO de la distribución de mensual de ingresos
     **/
    @Override
    public List<DistribucionRentabilidadDTO> getAllProjectsExecution(Date fechaInicio, Date fechaFin, List<Integer> idsProjects,
                                                                     List<Integer> idsUnit, List<Integer> idsCostumers, Boolean filterActive) {

        List<DistribucionRentabilidadDTO> result = new ArrayList<>();
        List<RtEjecuciones> projects = ejecucionesRepository.getAllEjecuciones(new java.sql.Date(fechaInicio.getTime()), new java.sql.Date(fechaFin.getTime()), idsProjects, idsUnit, idsCostumers, filterActive);
        DistribucionRentabilidadDTO project;
        for (RtEjecuciones element : projects) {
            project = new DistribucionRentabilidadDTO();

            project.setCode(element.getIdProyecto());
            project.setName(element.getProyecto().getNombre());
            project.setUnitExecution(element.getProyecto().getUnidadEjecucion() != null ? element.getProyecto().getUnidadEjecucion().getNombre() : "");
            project.setDevelopmentType(element.getProyecto().getTipoDesarrollo().getNombre());
            project.setClient(element.getProyecto().getCliente().getNombre());
            project.setFechaInicio(DateUtil.formatDate(element.getProyecto().getFechaInicio()));
            project.setFechaFin(DateUtil.formatDate(element.getProyecto().getFechaFin()));
            project.setFechaGarantia(element.getProyecto().getFechaGarantia() != null ? DateUtil.formatDate(element.getProyecto().getFechaGarantia()) : "");
            //consultamos uno a uno los proyectos para tener sus ejecuciones
            List<RtEjecuciones> list = ejecucionesRepository.getExecutionProject(new java.sql.Date(fechaInicio.getTime()), new java.sql.Date(fechaFin.getTime()), element.getIdProyecto());
            List<MesEjecucionDTO> listMesDTO = new ArrayList<>();
            //rellenamos la lista de meses con su estado de avance e ingreso mensual
            for (RtEjecuciones meses : list) {

                MesEjecucionDTO mes = new MesEjecucionDTO();
                mes.setMonth(DateUtil.formatMonthDate(meses.getMes()));
                    if (meses.getIdTipoCalculoRentabilidad() == 1) {
                        mes.setProgress(meses.getValor().floatValue());
                    }
                    if (meses.getIdTipoCalculoRentabilidad() == 2) {
                        mes.setEarnings(meses.getValor().floatValue());
                    }

                    if (mes.getProgress() != null || mes.getEarnings() != null) {
                        if(mes.getEarnings() == null){
                            mes.setEarnings(0.0F);
                        }
                        if(mes.getProgress() == null){
                            mes.setEarnings(0.0F);
                        }
                        listMesDTO.add(mes);
                    }
                }

            project.setMonths(listMesDTO);
            if (!result.contains(project) && !listMesDTO.isEmpty()) result.add(project);

        }
        return result;
    }

}
