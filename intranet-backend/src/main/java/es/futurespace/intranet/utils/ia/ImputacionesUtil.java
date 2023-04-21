package es.futurespace.intranet.utils.ia;

import es.futurespace.intranet.dto.ia.ConsultaEstadoDTO;
import es.futurespace.intranet.dto.ia.IAsPasadasDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/**
 * Clase de utilidad relativa a los servicios de periodo de imputaciones.
 */
public class ImputacionesUtil {

    private ImputacionesUtil() {}

    /**
     * Método de utilidad que genera un objeto del tipo IAsPasadasDTO a partir
     * de un objeto del tipo IaPeriodoImputaciones
     *
     * @param periodoImputaciones Objeto de tipo IaPeriodoImputaciones
     * @return Objeto de tipo IAsPasadasDTO
     */
    public static IAsPasadasDTO generarIAsPasadasDTO(IaPeriodoImputaciones periodoImputaciones) {
        IAsPasadasDTO iAsPasadasDTO = new IAsPasadasDTO();
        iAsPasadasDTO.setIdPeriodoImputacion(periodoImputaciones.getIdPeriodoImputacion());
        iAsPasadasDTO.setIdCiaEmpleado(periodoImputaciones.getIdCiaEmpleado());
        iAsPasadasDTO.setFechaInicio(new java.sql.Date(periodoImputaciones.getFechaInicio().getTime()));
        iAsPasadasDTO.setFechaFin(new java.sql.Date(periodoImputaciones.getFechaFin().getTime()));
        iAsPasadasDTO.setIdEstadoImputacion(periodoImputaciones.getIdEstadoImputacion());
        iAsPasadasDTO.setEstadoImputacion(periodoImputaciones.getEstadoImputacion().getNombre());

        return iAsPasadasDTO;
    }

    /**
     * Método de utilidad que genera un objeto del tipo ConsultaEstadoDTO a partir
     * de un objeto del tipo EmEmpleados, lista de fechas y lista de estados
     *
     * @param empleado0 EmEmpleados
     * @param fechasInicioFullSize List<LocalDate> fechasInicioFullSize
     * @param estadosFullSize List<Integer> estadosFullSize
     * @return ConsultaEstadoDTO
     */
    public static ConsultaEstadoDTO generarConsultaEstadoDTO(EmEmpleados empleado0, List<LocalDate> fechasInicioFullSize,
                                                         List<Integer> estadosFullSize) {

        ConsultaEstadoDTO consultaEstadoDTO = new ConsultaEstadoDTO();
        consultaEstadoDTO.setIdCiaEmpleado(empleado0.getIdCiaEmpleado());
        consultaEstadoDTO.setNombre(empleado0.getNombre());
        consultaEstadoDTO.setPrimerApellido(empleado0.getPrimerApellido());
        consultaEstadoDTO.setSegundoApellido(empleado0.getSegundoApellido());
        consultaEstadoDTO.setFechaInicio(fechasInicioFullSize);
        consultaEstadoDTO.setIdEstadoImputacion(estadosFullSize);
        return consultaEstadoDTO;
    }

    /**
     * Generar ia imputaciones proyectos ia imputaciones proyectos.
     *
     * @param idPeriodoImputacion the id periodo imputacion
     * @param idProyecto          the id proyecto
     * @param idTipoActividad     the id tipo actividad
     * @param idEstadoImputacion  the id estado imputacion
     * @return the ia imputaciones proyectos
     * @throws IntranetException the intranet exception
     */
    public static IaImputacionesProyectos generarIaImputacionesProyectos(Integer idPeriodoImputacion, Integer idProyecto,
                                                                         Integer idTipoActividad, Integer idEstadoImputacion) throws IntranetException {
        IaImputacionesProyectos iaImputacionesProyectos = new IaImputacionesProyectos();
        iaImputacionesProyectos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
        iaImputacionesProyectos.setFechaAlta(new Date(System.currentTimeMillis()));
        iaImputacionesProyectos.setIdPeriodoImputacion(idPeriodoImputacion);
        iaImputacionesProyectos.setIdProyecto(idProyecto);
        iaImputacionesProyectos.setIdTipoActividad(idTipoActividad);
        iaImputacionesProyectos.setIdEstadoImputacion(idEstadoImputacion);
        return iaImputacionesProyectos;
    }

    /**
     * Método que genera un objeto de tipo IaPeriodoImputaciones
     * @param idCiaEmpleado idCia del empleado
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @param idEstadoImputacion id de estado de imputación de la ia
     * @return
     * @throws IntranetException
     */
    public static IaPeriodoImputaciones generarIaPeriodoImputaciones(Integer idCiaEmpleado,
                                                                     java.sql.Date fechaInicio,
                                                                     java.sql.Date fechaFin,
                                                                     Integer idEstadoImputacion) throws IntranetException {

        IaPeriodoImputaciones iaPeriodoImputaciones = new IaPeriodoImputaciones();
        iaPeriodoImputaciones.setIdCiaEmpleado(idCiaEmpleado);
        iaPeriodoImputaciones.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
        iaPeriodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
        iaPeriodoImputaciones.setFechaInicio(fechaInicio);
        iaPeriodoImputaciones.setFechaFin(fechaFin);
        iaPeriodoImputaciones.setIdEstadoImputacion(idEstadoImputacion);

        return iaPeriodoImputaciones;
    }


    /**
     * Método que genera un objeto de tipo IaImputacionesHoras a partir de la información proporcionada
     * @param imputacionProyecto Objeto de tipo IaImputacionesProyectos
     * @param idImputacionProyecto id con la imputación del proyecto
     * @param fechaImputacion fecha de la imputación
     * @param horasImputadas total de horas imputadas
     * @return
     * @throws IntranetException
     */
    public static IaImputacionesHoras generarIaImputacionesHoras(IaImputacionesProyectos imputacionProyecto,
                                                                 Integer idImputacionProyecto,
                                                                 java.sql.Date fechaImputacion,
                                                                 Float horasImputadas) throws IntranetException {

        IaImputacionesHoras iaImputacionesHoras = new IaImputacionesHoras();
        iaImputacionesHoras.setImputacionProyecto(imputacionProyecto);
        iaImputacionesHoras.setIdImputacionProyecto(idImputacionProyecto);
        iaImputacionesHoras.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
        iaImputacionesHoras.setFechaAlta(new Date(System.currentTimeMillis()));
        iaImputacionesHoras.setFechaImputacion(fechaImputacion);
        iaImputacionesHoras.setHorasImputadas(horasImputadas);

        return iaImputacionesHoras;
    }


}
