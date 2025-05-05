package es.futurespace.intranet.dto.fichajes;

import lombok.Data;

@Data
public class AcTarjetasDTO {
    private String tarjeta;
    private Integer idCiaEmpleado;
    private String nombre;
    private Integer idUsuario;
    private String tipoTarjeta;
    private String descripcion;
    private Boolean accesoCPD;
    private Boolean accesoAlmacen;
    private String procedencia;
    private String fechaAltaTarjeta;
    private String fechaBajaTarjeta;
}
