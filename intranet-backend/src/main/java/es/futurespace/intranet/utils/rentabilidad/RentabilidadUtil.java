package es.futurespace.intranet.utils.rentabilidad;

import es.futurespace.intranet.utils.enums.RentabilidadEnum;

import java.util.ArrayList;
import java.util.List;

import static es.futurespace.intranet.utils.enums.PuestosEnum.*;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.*;

/**
 * Clase de utilidad relacionada con la rentabilidad.
 */
public class RentabilidadUtil {

    private RentabilidadUtil() {}

    /**
     * Obtener la lista de ids de Tipo Calculo rentabilidad
     *
     * @return lista de valores
     */
    public static List<Integer> obtenerIdsTipoCalRentabilidad() {
        List<Integer> result = new ArrayList<>();
        result.add(RentabilidadEnum.HORAS_OTROS.getIdTipoCal());
        result.add(RentabilidadEnum.HORAS_PL.getIdTipoCal());
        result.add(RentabilidadEnum.HORAS_DESIGNER.getIdTipoCal());
        result.add(RentabilidadEnum.HORAS_DEVELOPER.getIdTipoCal());
        result.add(RentabilidadEnum.HORAS_OTROS.getIdTipoCal());
        result.add(RentabilidadEnum.HORAS_BECARIO.getIdTipoCal());
        return result;
    }

    /**
     * Obtener el tipo de calculo de rentabilidad por puesto.
     *
     * @param puesto Puesto de empleado
     * @return Tipo de calculo de rentabilidad
     */
    public static int obtenerTipoCalPorPuesto(Integer puesto) {
        int idTipocal;

        if (puesto == PROJECT_LEADER.getIdPuesto()) {
            idTipocal = HORAS_PL.getIdTipoCal();
        } else if (puesto == DESIGNER.getIdPuesto()) {
            idTipocal = HORAS_DESIGNER.getIdTipoCal();
        } else if (puesto == DEVELOPER.getIdPuesto()) {
            idTipocal = HORAS_DEVELOPER.getIdTipoCal();
        } else if (puesto == BECARIO.getIdPuesto()) {
            idTipocal = HORAS_BECARIO.getIdTipoCal();
        } else if (puesto == ANALISTA_INTELIGENCIA.getIdPuesto()) {
            idTipocal = HORAS_ANALISTA_INTELIGENCIA.getIdTipoCal();
        } else if (puesto == ANALISTA_JUNIOR_INTELIGENCIA.getIdPuesto()) {
            idTipocal = HORAS_ANALISTA_JR_INTELIGENCIA.getIdTipoCal();
        } else if (puesto == ANALISTA_DATOS.getIdPuesto()) {
            idTipocal = HORAS_ANALISTA_DATOS.getIdTipoCal();
        } else if (puesto == ANALISTA_JUNIOR_DATOS.getIdPuesto()) {
            idTipocal = HORAS_ANALISTA_JR_DATOS.getIdTipoCal();
        } else {
            idTipocal = 4;
        }

        return idTipocal;
    }
}
