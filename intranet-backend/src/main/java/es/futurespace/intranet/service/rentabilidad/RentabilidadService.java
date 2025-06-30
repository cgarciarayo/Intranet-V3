package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.ProyectoRentabilidadDTO;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;


public interface RentabilidadService {

    ProyectoRentabilidadDTO obtenerRentabilidad(Integer idProyecto) throws IntranetException;

    ProyectoRentabilidadDTO obtenerRentabilidadPlanning(Integer idProyecto) throws IntranetException;

    ProyectoRentabilidadDTO generarDTORentabilidad(Integer idProyecto) throws IntranetException;

    ProyectoRentabilidadDTO generarDTORentabilidadPlanning(Integer idProyecto) throws IntranetException;

    ProyectoRentabilidadDTO actualizarRentabilidad(Integer idProyecto, ProyectoRentabilidadDTO rentabilidad) throws IntranetException;

    ProyectoRentabilidadDTO actualizarPlanning(Integer idProyecto, ProyectoRentabilidadDTO rentabilidad) throws IntranetException;

    List<RtEjecuciones> generarEjecucionesVacias(Integer idProyecto) throws IntranetException;

    ProyectoRentabilidadDTO calcularRentabilidad(Integer idProyecto) throws IntranetException;

    List<RtEjecuciones> calcularDistribucionIngresos(Integer idProyecto) throws IntranetException;

    List<RtEjecuciones> obtenerHorasImputadasPorPuesto(Integer idProyecto) throws IntranetException;

    List<RtEjecuciones> calcularTotalHoras(Integer idProyecto) throws IntranetException;

    List<RtEjecuciones> calcularCosteTotal(Integer idProyecto) throws IntranetException;

    List<RtEjecuciones> calcularMargenBruto(Integer idProyecto) throws IntranetException;

    List<RtEjecuciones> calcularRentabilidadMes(Integer idProyecto) throws IntranetException;

    RtEstadosRentabilidad calcularRentabilidadTotal(Integer idProyecto);

    RtEstadosRentabilidad obtenerValorDeOferta(Integer idProyecto);

    boolean planningVacia(Integer idProyecto) throws IntranetException;
}