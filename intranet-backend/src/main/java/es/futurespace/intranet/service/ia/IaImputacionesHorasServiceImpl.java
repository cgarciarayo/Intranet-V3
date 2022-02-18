package es.futurespace.intranet.service.ia;


import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.ImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;




@Service
public class IaImputacionesHorasServiceImpl implements IaImputacionesHorasService{

    private static final Logger log = LogManager.getLogger(IaImputacionesHorasServiceImpl.class);

    private final PeriodoImputacionesRepository periodoImputacionesRepository;
    private final IaImputacionesHorasRepository imputacionesHorasRepository;
    private final ImputacionesProyectosRepository imputacionesProyectosRepository;
    private final ProyectoRepository proyectosRepository;

    public IaImputacionesHorasServiceImpl(PeriodoImputacionesRepository periodoImputacionesRepository, IaImputacionesHorasRepository imputacionesHorasRepository, ImputacionesProyectosRepository imputacionesProyectosRepository, ProyectoRepository proyectosRepository) {
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.proyectosRepository = proyectosRepository;
    }

    /** método para devolver todas las IAs, sin implementar en el controller **/
    @Override
    public List<IaImputacionesHoras> getAllIas() {
        return imputacionesHorasRepository.findAll();
    }


    /**
     * Guarda las imputaciones de Largo Plazo en un periodo de tiempo sin incluir los fines de semana
     * @param idCiaEmpleado id del empleado para el que se va a imputar
     * @param fechaInicio fecha de inicio del periodo de largo plazo en el que se va a imputar
     * @param fechaFin fecha de fin del periodo de largo plazo en el que se va a imputar
     * @param idProyecto proyecto en el que se va a imputar
     * @param tipoActividad actividad en la que se va a imputar
     * @param idImputacionProyecto id de la imputación al proyecto
     * @param L lista de las horas que se van a imputar el lunes
     * @param M lista de las horas que se van a imputar el martes
     * @param X lista de las horas que se van a imputar el miércoles
     * @param J lista de las horas que se van a imputar el jueves
     * @param V lista de las horas que se van a imputar el viernes
     * @return true cuando se guardan las imputaciones correctamente
     * @throws Exception cuando no se guardan correctamente
     */
    public Boolean saveIALargoPlazo(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto,
                                    List<Integer> tipoActividad, /*List<Integer> idEstadoImputacion,*/ List<Integer> idImputacionProyecto,
                                    List<Float> L, List<Float> M, List<Float> X, List<Float> J, List<Float> V) {
        try {
            // Si no hay registros inserta uno nuevo
            List<IaPeriodoImputaciones> periodosImputaciones = periodoImputacionesRepository.getImputedProjectsIdsOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin);
            IaPeriodoImputaciones periodoImputaciones = new IaPeriodoImputaciones();
            if (periodosImputaciones.isEmpty()) {
                // Inserta un registro en iaPeriodoImputaciones con los datos recibidos
                periodoImputaciones.setIdCiaEmpleado(idCiaEmpleado);
                periodoImputaciones.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                periodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
                periodoImputaciones.setFechaInicio(fechaInicio);
                periodoImputaciones.setFechaFin(fechaFin);
//                periodoImputaciones.setIdEstadoImputacion(idEstado);
                periodoImputacionesRepository.save(periodoImputaciones);
                periodoImputaciones = periodoImputacionesRepository.getImputedProjectsIdsOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin).get(0);
            }
            else {
                periodoImputaciones = periodosImputaciones.get(0);
            }

            List<IaImputacionesProyectos> imputacionProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(periodoImputaciones.getIdPeriodoImputacion());

            int contadorImputaciones = imputacionProyecto.size() - 1;
            List<Integer> listaImputacionesProyecto = new ArrayList<>();
            for (int i=0; i<idProyecto.size();i++) {
                IaImputacionesProyectos imputacionesProyectos = new IaImputacionesProyectos();
                boolean exists = false;
                for (IaImputacionesProyectos imputacionesProyectosAux : imputacionProyecto) {
                    log.info(tipoActividad.get(i)/*.intValueExact()*/ + " - " + idProyecto.get(i)/*.intValueExact()*/);
                    log.info(imputacionesProyectosAux.getIdTipoActividad() + " - " + imputacionesProyectosAux.getIdProyecto());
                    if (imputacionesProyectosAux.getIdTipoActividad() == tipoActividad.get(i)/*.intValueExact()*/ && imputacionesProyectosAux.getIdProyecto() == idProyecto.get(i)/*.intValueExact()*/) {
                        exists = true;
                        imputacionesProyectos = imputacionesProyectosAux;
                        listaImputacionesProyecto.add(imputacionesProyectos.getIdImputacionProyecto());
                        break;
                    }
                }
                // Si no hay registros inserta uno nuevo
                if (!exists) {
                    // Inserta un registro en iaImputacionesProyectos con los datos recibidos
                    PrProyectos proyecto = proyectosRepository.getProyectoById(idProyecto.get(i)/*.intValueExact()*/);
                    imputacionesProyectos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesProyectos.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesProyectos.setPeriodoImputacion(periodoImputaciones);
                    imputacionesProyectos.setIdPeriodoImputacion(periodoImputaciones.getIdPeriodoImputacion());
                    imputacionesProyectos.setProyecto(proyecto);
                    imputacionesProyectos.setIdProyecto(proyecto.getIdProyecto());
                    imputacionesProyectos.setIdTipoActividad(tipoActividad.get(i)/*.intValueExact()*/);
//                    imputacionesProyectos.setIdEstadoImputacion(idEstadoImputacion.get(i).intValueExact());

                    imputacionesProyectosRepository.save(imputacionesProyectos);

                    contadorImputaciones++;

                    // Inserta un registro en iaImputacionesProyectos por cada día laboral de la semana
                    IaImputacionesHoras imputacionesHoras = new IaImputacionesHoras();
                    List<IaImputacionesProyectos> imputacionesProyectosAux = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(imputacionesProyectos.getIdPeriodoImputacion());

                    imputacionesHoras.setImputacionProyecto(imputacionesProyectosAux.get(contadorImputaciones));
                    Integer idImputacionesProyecto = imputacionesProyectosAux.get(contadorImputaciones).getIdImputacionProyecto();
                    listaImputacionesProyecto.add(idImputacionesProyecto);
                    imputacionesHoras.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesHoras.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesHoras.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesHoras.setFechaImputacion(fechaInicio);
                    imputacionesHoras.setHorasImputadas(L.get(i));
                    log.info(imputacionesHoras);
                    imputacionesHorasRepository.save(imputacionesHoras);

                    imputacionesHoras = new IaImputacionesHoras();
                    Date fecha = addOneDay(fechaInicio);
                    imputacionesHoras.setImputacionProyecto(imputacionesProyectos);
                    imputacionesHoras.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesHoras.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesHoras.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesHoras.setFechaImputacion(fecha);
                    imputacionesHoras.setHorasImputadas(M.get(i));
                    imputacionesHorasRepository.save(imputacionesHoras);

                    imputacionesHoras = new IaImputacionesHoras();
                    fecha = addOneDay(fecha);
                    imputacionesHoras.setImputacionProyecto(imputacionesProyectos);
                    imputacionesHoras.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesHoras.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesHoras.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesHoras.setFechaImputacion(fecha);
                    imputacionesHoras.setHorasImputadas(X.get(i));
                    imputacionesHorasRepository.save(imputacionesHoras);

                    imputacionesHoras = new IaImputacionesHoras();
                    fecha = addOneDay(fecha);
                    imputacionesHoras.setImputacionProyecto(imputacionesProyectos);
                    imputacionesHoras.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesHoras.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesHoras.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesHoras.setFechaImputacion(fecha);
                    imputacionesHoras.setHorasImputadas(J.get(i));
                    imputacionesHorasRepository.save(imputacionesHoras);

                    imputacionesHoras = new IaImputacionesHoras();
                    fecha = addOneDay(fecha);
                    imputacionesHoras.setImputacionProyecto(imputacionesProyectos);
                    imputacionesHoras.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesHoras.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesHoras.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesHoras.setFechaImputacion(fecha);
                    imputacionesHoras.setHorasImputadas(V.get(i));
                    imputacionesHorasRepository.save(imputacionesHoras);
                }
                else {
                    // Si ya existen registros (se está modificando la IA) se actualizan los campos necesarios
                    periodoImputacionesRepository.updateIdEstado(periodoImputaciones.getIdPeriodoImputacion(), 3/*idEstado*/);
                    imputacionesProyectosRepository.updateTipoActividad(imputacionesProyectos.getIdImputacionProyecto(),
                            tipoActividad.get(i)/*.intValueExact()*/, 3/*idEstadoImputacion.get(i).intValueExact()*/);

                    List<IaImputacionesHoras> idsImputacion = imputacionesHorasRepository.getImputedHoursByImputacionProyecto(imputacionesProyectos.getIdImputacionProyecto());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(4).getIdImputacion(), L.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(3).getIdImputacion(), M.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(2).getIdImputacion(), X.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(1).getIdImputacion(), J.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(0).getIdImputacion(), V.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());
                }
            }
            log.info("Deleted " + imputacionesProyectosRepository.deleteImputaciones(listaImputacionesProyecto, periodoImputaciones.getIdPeriodoImputacion()) + " imputations");
            return true;
        } catch(Exception e) {
            log.error(e.toString() + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    private java.sql.Date addOneDay(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, 1);
        date = new Date(c.getTime().getTime());
        return date;
    }

                                    //////////////////// CONSULTA DINÁMICA ///////////////

    /** Método que devolvera una consulta u otra dependiendo de los parámetros que se le provean **/

    @Override
    public List<IaImputacionesHoras> searchIasEmployee(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion) {

        List<IaImputacionesHoras> ias;

        if(idUnidadEjecucion.isEmpty() && idProyecto.isEmpty()){
            try{
                ias = imputacionesHorasRepository.getIAsEmployeeDate(idCiaEmpleado,fechaInicio,fechaFin);
                return ias;
            }catch (Exception e){
                throw e;
            }
        }else if(idUnidadEjecucion.isEmpty()){

            try{
                ias = imputacionesHorasRepository.getIAsEmployeeDateAndProjects(idCiaEmpleado,fechaInicio,fechaFin, idProyecto);
                return ias;
            }catch (Exception e){
                throw e;
            }
        }else if(idProyecto.isEmpty()){
            try{
                ias = imputacionesHorasRepository.getIAsDateAndUnit(idCiaEmpleado,fechaInicio,fechaFin,idUnidadEjecucion);
                return ias;
            }catch (Exception e){
                throw e;
            }
        }else{
            try{
                ias = imputacionesHorasRepository.getIAsEmployeeDateProjectAndUnit(idCiaEmpleado,fechaInicio,fechaFin,idProyecto,idUnidadEjecucion);
                return ias;
            }catch (Exception e){
                throw e;
            }
        }


    }



}
