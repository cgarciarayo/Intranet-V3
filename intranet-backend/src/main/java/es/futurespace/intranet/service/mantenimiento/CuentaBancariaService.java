package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.exception.IntranetException;

/**
 * Esta interfaz contiene los metodos para la gestion de las operaciones relacionadas con la cuenta bancaria del empleado.
 */
public interface CuentaBancariaService {

    /**
     * Desencripta la cadena de texto indicada usando la clave de encriptacion.
     * Utilizado para el desencriptado del numero de cuenta bancaria  al recuperarlo de base de de datos
     *
     * @param datosEncriptados Datos encriptados.
     * @return Informacion desencriptada.
     */
    String desencriptarCuentaBancariaBBDD(String datosEncriptados) throws IntranetException;


    /**
     * Aplica la encriptacion AES a la cadena de texto usando la clave indicada.
     * Utilizado para el encriptado del numero de cuenta bancaria  antes de su guardado en bbdd
     *
     * @param datos Cadena a encriptarCuentaBancariaBBDD.
     * @return Información encriptada.
     */
    String encriptarCuentaBancariaBBDD(String datos) throws IntranetException;

    /**
     * Metodo para actualizar el numero de cuenta de un empleado.
     * NOTA: La cuenta bancaria viene encriptada desde el Front con un algoritmo
     * distinto al que cifra la cuenta antes de guardarla en base de datos
     *
     * @param nCuentaEncriptadaFront - Numero de Cuenta del empleado.
     * @return
     */
    String updateCuentaBancaria(String nCuentaEncriptadaFront) throws Exception;

    /**
     * Aplica la encriptacion al numero de cuenta bancaria que vamos a mandar al front.
     * Recibe un numero de cuenta plano sin cifrar
     *
     * @param nCuenta numero de cuenta plano
     * @return Información encriptada con el algoritmo que encripta para enviar la informacion sensible al front.
     */
    String encriptarCuentaBancariaFront(String nCuenta) throws IntranetException;

    /**
     * Desencripta la informacion de la cuenta bancaria que viene del front (encriptada en front)
     * Recibe un numero de cuenta cifrado del front
     * Utilizado para el encriptado del numero de cuenta bancaria  antes de su guardado en bbdd
     *
     * @param nCuentaCifrado numero de cuenta plano
     * @return Información encriptada con el algoritmo que encripta el numero de cuenta para guardarlo en base de datos.
     */
    String desencriptarCuentaBancariaFront(String nCuentaCifrado) throws Exception;

    /**
     * Validamos el numero de cuenta bancaria en back
     *
     * @param nCuenta
     */
    void validarCuentaBancaria(String nCuenta) throws IntranetException;
}
