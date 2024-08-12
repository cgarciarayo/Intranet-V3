package es.futurespace.intranet.service.mantenimiento;



import java.sql.Date;


/**
 * Interfaz con los Métodos para la gestion de operaciones relativas a Puestos
 */
public interface PuestosHistoricoService {



    double obtenerCosteHora(Integer idPuesto, Date proyectoFechaInicio);



}
