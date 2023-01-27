package es.futurespace.intranet.utils.ia;

import es.futurespace.intranet.dto.ia.IAsPasadasDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;

/**
 * Clase de utilidad relativa a los servicios de periodo de imputaciones.
 */
public class PeriodoImputacionesUtil {

    private PeriodoImputacionesUtil() {}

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
        iAsPasadasDTO.setFechaInicio(periodoImputaciones.getFechaInicio());
        iAsPasadasDTO.setFechaFin(periodoImputaciones.getFechaFin());
        iAsPasadasDTO.setIdEstadoImputacion(periodoImputaciones.getIdEstadoImputacion());
        iAsPasadasDTO.setEstadoImputacion(periodoImputaciones.getEstadoImputacion().getNombre());

        return iAsPasadasDTO;
    }
}
