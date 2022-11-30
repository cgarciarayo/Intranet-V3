package es.futurespace.intranet.dto.fichajes;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AcTarjetasDTO {

    private String tarjeta;

    private Integer idCiaEmpleado;

    private Integer idUsuario;

    private String tipoTarjeta;

    private String descripcion;

    private Boolean accesoCPD;

    private Boolean accesoAlmacen;

    private String procedencia;

    private String fechaAltaTarjeta;

    private String fechaBajaTarjeta;

    public AcTarjetasDTO(String tarjeta, Integer idCiaEmpleado, Integer idUsuario, String tipoTarjeta,
                         String descripcion, Boolean accesoCPD, Boolean accesoAlmacen, String procedencia,
                         String fechaAltaTarjeta, String fechaBajaTarjeta) {

        this.tarjeta = tarjeta;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idUsuario = idUsuario;
        this.tipoTarjeta = tipoTarjeta;
        this.descripcion = descripcion;
        this.accesoCPD = accesoCPD;
        this.accesoAlmacen = accesoAlmacen;
        this.procedencia = procedencia;
        this.fechaAltaTarjeta = fechaAltaTarjeta;
        this.fechaBajaTarjeta = fechaBajaTarjeta;
    }
}
