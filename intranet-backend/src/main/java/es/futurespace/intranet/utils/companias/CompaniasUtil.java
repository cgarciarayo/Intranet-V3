package es.futurespace.intranet.utils.companias;

import es.futurespace.intranet.dto.mantenimiento.CompaniaDTO;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;

/**
 * Clase de utilidad relativa a los servicios de compañías.
 */
public class CompaniasUtil {

    private CompaniasUtil() {}

    /**
     * Método de utilidad que genera un objeto del tipo CoCompania a partir
     * de un objeto del mismo tipo
     *
     * @param compania Objeto de tipo CoCompania
     * @return Objeto de tipo CoCompania
     */
    public static CoCompania generarCompania(CoCompania compania) {
        CoCompania companiaGenerada = new CoCompania();
        companiaGenerada.setIdCompania(compania.getIdCompania());
        companiaGenerada.setNombre(compania.getNombre());
        companiaGenerada.setCif(compania.getCif());
        companiaGenerada.setDireccion(compania.getDireccion());
        companiaGenerada.setLocalidad(compania.getLocalidad());
        companiaGenerada.setCodigoPostal(compania.getCodigoPostal());
        companiaGenerada.setProvincia(compania.getProvincia());
        companiaGenerada.setPais(compania.getPais());
        companiaGenerada.setTelefono1(compania.getTelefono1());
        companiaGenerada.setTelefono2(compania.getTelefono2());
        companiaGenerada.setFax(compania.getFax());
        companiaGenerada.setWeb(compania.getWeb());
        companiaGenerada.setSector(compania.getSector());

        return companiaGenerada;
    }

    public static CompaniaDTO generarCompaniaDatosNecesarios(CoCompania compania){
        CompaniaDTO companiaGenerada = new CompaniaDTO();
        companiaGenerada.setIdCompania(compania.getIdCompania());
        companiaGenerada.setNombre(compania.getNombre());
        if(compania.getPais()!=null){
            companiaGenerada.setPais(compania.getPais().getNombre());
        }
        companiaGenerada.setCif(compania.getCif());
        return companiaGenerada;
    }

}
