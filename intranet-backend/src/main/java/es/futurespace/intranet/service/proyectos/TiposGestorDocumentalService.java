package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.TiposGestorDocumental;

import java.util.List;

public interface TiposGestorDocumentalService {

    List<TiposGestorDocumental> getAllTiposGestorDocumental(String trid);
}
