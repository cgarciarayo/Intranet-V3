package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.Validadores;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ValidadoresServiceImpl implements ValidadoresService{

	private static final Logger log = LogManager.getLogger(ValidadoresServiceImpl.class);

	@Inject
	private ValidadoresRepository validadoresRepo;


	public void setValidador( List<Validadores> lista){
		log.debug("REST request to save Empleado-Proyecto : {}", lista);	
		
		if(lista.size() != 0){
			for(Validadores validador: lista){
				try {
					validador.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
				}catch (Exception e){
					log.info(e.getMessage());
				}
				Validadores result = validadoresRepo.save(validador);
				System.err.println(result);
			}
		}
	}

    public void deleteValidadores(List<Validadores> lista)  {
    	log.debug("REST request to delete Empleado-Proyecto : {}", lista);
    	for(Validadores validador: lista){    		    		
    		validadoresRepo.delete(validador);
    	}

    }

    public List<Validadores> getValidador(Long id) {
    	log.debug("REST request to get Proyecto :  {}", id);
    	
    	//System.err.println("entro aqui0");
    	List<Validadores> lista = validadoresRepo.findByIdProyecto(id);
        
        return Optional.ofNullable(lista)
            .orElse(new ArrayList<>());
    }

	public Validadores getValidadorById(Long id) {
		Validadores validador = validadoresRepo.findValidadorById(id);
		return validador;
	}

}
