package es.futurespace.intranet.utils.clientes;

import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

/**
 * Clase de utilidad relativa a los servicios de clientes.
 */
public class ClientesUtil {

    private ClientesUtil() {}

    /**
     * Método de utilidad que genera un objeto del tipo ClClientes a partir
     * de un objeto del mismo tipo
     *
     * @param cliente Objeto de tipo ClClientes
     * @return Objeto de tipo ClClientes
     */
    public static ClClientes generarCliente(ClClientes cliente) {
        ClClientes clienteGenerado = new ClClientes();
        clienteGenerado.setIdCliente(cliente.getIdCliente());
        clienteGenerado.setNombre(cliente.getNombre());
        clienteGenerado.setEmail(cliente.getEmail());
        clienteGenerado.setCif(cliente.getCif());
        clienteGenerado.setDireccion(cliente.getDireccion());
        clienteGenerado.setLocalidad(cliente.getLocalidad());
        clienteGenerado.setCodigoPostal(cliente.getCodigoPostal());
        clienteGenerado.setProvincia(cliente.getProvincia());
        clienteGenerado.setPais(cliente.getPais());
        clienteGenerado.setTelefono1(cliente.getTelefono1());
        clienteGenerado.setTelefono2(cliente.getTelefono2());
        clienteGenerado.setWeb(cliente.getWeb());
        clienteGenerado.setTipoCliente(cliente.getTipoCliente());
        clienteGenerado.setSector(cliente.getSector());
        clienteGenerado.setIdCiaEmpleadoTamSdm(cliente.getIdCiaEmpleadoTamSdm());
        if (cliente.getEmpleadoTAM() != null) {
            clienteGenerado.setEmpleadoTAM(new EmEmpleados(cliente.getEmpleadoTAM().getIdCiaEmpleado(), cliente.getEmpleadoTAM().getNombre(), cliente.getEmpleadoTAM().getPrimerApellido(), cliente.getEmpleadoTAM().getSegundoApellido(), cliente.getEmpleadoTAM().getEmail()));
        }
        clienteGenerado.setExCliente(cliente.getExCliente());

        return clienteGenerado;
    }
}
