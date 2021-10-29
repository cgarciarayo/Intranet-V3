package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.CtTiposGestorDocumental;

import java.util.List;

public interface TiposGestorDocumentalService {

    List<CtTiposGestorDocumental> getAllTiposGestorDocumental(String trid);
}
