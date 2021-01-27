package es.futurespace.intranet.dto.mantenimiento;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import java.util.Date;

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

    public Integer getIdUnidadEjecucion() {
        return idUnidadEjecucion;
    }

    public void setIdUnidadEjecucion(Integer id) {
        this.idUnidadEjecucion = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getIdCiaDirector() {
        return idCiaDirector;
    }

    public void setIdCiaDirector(Integer idCiaDirector) {
        this.idCiaDirector = idCiaDirector;
    }

    public Integer getIdCiaPM() {
        return idCiaPM;
    }

    public void setIdCiaPM(Integer idCiaPM) {
        this.idCiaPM = idCiaPM;
    }

    public EmEmpleados getEmpleadoPM() {
        return empleadoPM;
    }

    public void setEmpleadoPM(EmEmpleados empleadoPM) {
        this.empleadoPM = empleadoPM;
    }

    public EmEmpleados getEmpleadoDirector() {
        return empleadoDirector;
    }

    public void setEmpleadoDirector(EmEmpleados empleadoDirector) {
        this.empleadoDirector = empleadoDirector;
    }

    public Date getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    @Override
    public String toString() {
        return "UnidadesEjecucionDTO{" +
                "idUnidadEjecucion=" + idUnidadEjecucion +
                ", nombre='" + nombre + '\'' +
                ", idCiaDirector=" + idCiaDirector +
                ", idCiaPM=" + idCiaPM +
                ", empleadoPM=" + empleadoPM +
                ", empleadoDirector=" + empleadoDirector +
                ", fechaBaja=" + fechaBaja +
                '}';
    }
}
