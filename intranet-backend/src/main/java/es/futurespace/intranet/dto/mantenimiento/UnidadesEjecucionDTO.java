package es.futurespace.intranet.dto.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
public class UnidadesEjecucionDTO {

    private Integer idUnidadEjecucion;

    private String nombre;

    private Integer idCiaDirector;

    private Integer idCiaPM;

    private EmEmpleados empleadoPM;

    private EmEmpleados empleadoDirector;

    private Date fechaBaja;

    public UnidadesEjecucionDTO(CtUnidadesEjecucion unidadEjecucion) {
        this.idUnidadEjecucion = unidadEjecucion.getIdUnidadEjecucion();
        this.nombre = unidadEjecucion.getNombre();
        this.idCiaPM = unidadEjecucion.getIdCiaPM();
        this.idCiaDirector = unidadEjecucion.getIdCiaDirector();
        this.empleadoPM = new EmEmpleados();
        this.empleadoDirector = new EmEmpleados();
        this.fechaBaja = unidadEjecucion.getFechaBaja();
    }
}
