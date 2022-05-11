package es.futurespace.intranet.dto.proyectos;
import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Objects;

/**
 * Esta clase es un DTO para el modal de alta y edición de proyectos
 */
public class ProyectosDTO {

    private static final Logger log = LogManager.getLogger(ProyectosDTO.class);

    private FichaProyectoDTO proyecto;

    private List<EmEmpleados> validadores;

    private List<EmEmpleados> equiposTrabajo;

    private List <EmpleadoEquipoDTO> empleadosEquipo;

    private List<PrPedidos> pedidos;

    private List<PrOfertas> ofertas;

    public ProyectosDTO(){};

    public ProyectosDTO(FichaProyectoDTO proyecto, List<EmEmpleados> validadores, List<EmEmpleados> equiposTrabajo, List<PrPedidos> pedidos, List<PrOfertas> ofertas) {
        this.proyecto = proyecto;
        this.validadores = validadores;
        this.equiposTrabajo = equiposTrabajo;
        this.pedidos = pedidos;
        this.ofertas = ofertas;
    }

    public ProyectosDTO(FichaProyectoDTO proyecto, List<EmEmpleados> validadores, List<EmEmpleados> equiposTrabajo, List<EmpleadoEquipoDTO> empleadosEquipo, List<PrPedidos> pedidos, List<PrOfertas> ofertas) {
        this.proyecto = proyecto;
        this.validadores = validadores;
        this.equiposTrabajo = equiposTrabajo;
        this.empleadosEquipo = empleadosEquipo;
        this.pedidos = pedidos;
        this.ofertas = ofertas;
    }

    public static Logger getLog() {
        return log;
    }

    public FichaProyectoDTO getProyecto() {
        return proyecto;
    }

    public void setProyecto(FichaProyectoDTO proyecto) {
        this.proyecto = proyecto;
    }

    public List<EmEmpleados> getValidadores() {
        return validadores;
    }

    public void setValidadores(List<EmEmpleados> validadores) {
        this.validadores = validadores;
    }

    public List<EmEmpleados> getEquiposTrabajo() {
        return equiposTrabajo;
    }

    public void setEquiposTrabajo(List<EmEmpleados> equiposTrabajo) {
        this.equiposTrabajo = equiposTrabajo;
    }

    public List<PrPedidos> getPedidos() {
        return pedidos;
    }

    public void setPedidos(List<PrPedidos> pedidos) {
        this.pedidos = pedidos;
    }

    public List<PrOfertas> getOfertas() {
        return ofertas;
    }

    public void setOfertas(List<PrOfertas> ofertas) {
        this.ofertas = ofertas;
    }

    public List<EmpleadoEquipoDTO> getEmpleadosEquipo() {
        return empleadosEquipo;
    }

    public void setEmpleadosEquipo(List<EmpleadoEquipoDTO> empleadosEquipo) {
        this.empleadosEquipo = empleadosEquipo;
    }

   /* @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProyectosDTO that = (ProyectosDTO) o;
        return Objects.equals(proyecto, that.proyecto) && Objects.equals(validadores, that.validadores) && Objects.equals(equiposTrabajo, that.equiposTrabajo) && Objects.equals(pedidos, that.pedidos) && Objects.equals(ofertas, that.ofertas);
    } */


  /*  @Override
    public int hashCode() {
        return Objects.hash(proyecto, validadores, equiposTrabajo, pedidos, ofertas);
    } */

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProyectosDTO that = (ProyectosDTO) o;
        return Objects.equals(proyecto, that.proyecto) && Objects.equals(validadores, that.validadores) && Objects.equals(equiposTrabajo, that.equiposTrabajo) && Objects.equals(empleadosEquipo, that.empleadosEquipo) && Objects.equals(pedidos, that.pedidos) && Objects.equals(ofertas, that.ofertas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(proyecto, validadores, equiposTrabajo, empleadosEquipo, pedidos, ofertas);
    }

    @Override
    public String toString() {
        return "ProyectosDTO{" +
                "proyecto=" + proyecto +
                ", validadores=" + validadores +
                ", equiposTrabajo=" + equiposTrabajo +
                ", pedidos=" + pedidos +
                ", ofertas=" + ofertas +
                '}';
    }
}


