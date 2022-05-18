package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface TipoGestorDocumentacionService {

     /* Devuelve una lista con todos los tipos de gestores de documentacion */
     List<CtTiposGestorDocumentacion> getAllTipoGestorDocumentacion() throws IntranetException;

}