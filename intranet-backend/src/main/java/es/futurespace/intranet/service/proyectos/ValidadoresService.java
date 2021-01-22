package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface ValidadoresService {

    void  setValidador(List<PrValidadores> validadores,String userLoggedIn) throws IntranetException;

    void deleteValidadores(List<PrValidadores> validadores,String userLoggedIn) throws IntranetException;

    List<PrValidadores> getValidador(Integer idProyecto,String userLoggedIn) throws IntranetException;

    PrValidadores getValidadorById( Integer idProyecto,String userLoggedIn) throws IntranetException;

}
