package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.Validadores;
import java.util.List;

public interface ValidadoresService {

    void  setValidador(List<Validadores> lista) ;
    void deleteValidadores(List<Validadores> lista);
    List<Validadores> getValidador(Long id);
    Validadores getValidadorById( Long id);

}
