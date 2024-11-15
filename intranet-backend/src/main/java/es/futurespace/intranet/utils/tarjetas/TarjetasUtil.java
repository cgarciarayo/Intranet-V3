package es.futurespace.intranet.utils.tarjetas;

import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.TarjetasConstants;

import java.text.SimpleDateFormat;

/**
 * Clase de utilidad relativa a los servicios de tarjetas.
 */
public class TarjetasUtil {

    private TarjetasUtil() {}

    /**
     * Método de utilidad que genera un objeto del tipo AcTarjetasDTO a partir
     * de un objeto del mismo tipo
     *
     * @param tarjeta Objeto de tipo AcTarjetas
     * @return Objeto de tipo AcTarjetasDTO
     */
    public static AcTarjetasDTO generarAcTarjetasDTO(AcTarjetas tarjeta) {
        AcTarjetasDTO acTarjetasDTOGenerada = new AcTarjetasDTO();
        acTarjetasDTOGenerada.setTarjeta(tarjeta.getTarjeta());
        acTarjetasDTOGenerada.setIdCiaEmpleado(tarjeta.getIdCiaEmpleado());
        acTarjetasDTOGenerada.setIdUsuario(tarjeta.getIdUsuario());

        if (tarjeta.getTipoTarjeta() == TarjetasConstants.TIPO_TARJETA_1) {
            acTarjetasDTOGenerada.setTipoTarjeta(TarjetasConstants.PERMANENT);
        } else {
            acTarjetasDTOGenerada.setTipoTarjeta(TarjetasConstants.TEMPORAL);
        }

        acTarjetasDTOGenerada.setDescripcion(tarjeta.getDescripcion());
        acTarjetasDTOGenerada.setAccesoCPD(tarjeta.getAccesoCPD());
        acTarjetasDTOGenerada.setAccesoAlmacen(tarjeta.getAccesoAlmacen());
        acTarjetasDTOGenerada.setProcedencia(tarjeta.getProcedencia());
        SimpleDateFormat df = new SimpleDateFormat(Constants.SIMPLEDATEFORMAT);
        acTarjetasDTOGenerada.setFechaAltaTarjeta(df.format(tarjeta.getFechaAltaTarjeta()));
        if (tarjeta.getFechaBajaTarjeta() != null) {
            acTarjetasDTOGenerada.setFechaBajaTarjeta(df.format(tarjeta.getFechaBajaTarjeta()));
        }

        return acTarjetasDTOGenerada;
    }
}
