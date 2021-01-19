package es.futurespace.intranet.dto.proyectos.adapters;

import com.google.gson.*;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;

public class RentabilidadEjecucionAdapter implements JsonDeserializer<RtEjecuciones> {
    private final Logger log = LogManager.getLogger(RentabilidadEjecucionAdapter.class);

    public RtEjecuciones deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
        log.info("RentabilidadEjecucionAdapter - Deserializando datos de Rentabilidad Ejecucion");
        RtEjecuciones listaEjecucion = null;
        try {
            Gson gson = new GsonBuilder().setDateFormat("yyyy-M-dd").create();
            int idTipoCal = gson.fromJson(json.getAsJsonObject().get("idTipoCal"), int.class);
            BigDecimal valor = gson.fromJson(json.getAsJsonObject().get("valor"), BigDecimal.class);
            if (valor != null) valor = valor.setScale(2, RoundingMode.DOWN);
            Date mes = gson.fromJson(json.getAsJsonObject().get("mes"), Date.class);
            listaEjecucion = new RtEjecuciones();
            listaEjecucion.setIdTipoCalculoRentabilidad(idTipoCal);
            listaEjecucion.setValor(valor);
            listaEjecucion.setMes(mes);

        }catch (Exception e) {
            log.info("RentabilidadEjecucionAdapter - Error Deserializando datos de Rentabilidad Ejecucion");
        }
            return listaEjecucion;
    }


}
