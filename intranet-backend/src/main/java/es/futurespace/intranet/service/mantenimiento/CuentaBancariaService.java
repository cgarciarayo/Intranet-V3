package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.exception.IntranetException;
import java.util.Map;

public interface CuentaBancariaService {
    String desencriptarCuentaBancariaBBDD(String datosEncriptados, String saltBase64, String ivBase64) throws IntranetException;
    String encriptarCuentaBancariaBBDD(String datos, String saltBase64, String ivBase64) throws IntranetException;
    void updateCuentaBancaria(String nCuentaEncriptadaFront, String saltBase64, String ivBase64) throws IntranetException;
    Map<String, String> encriptarCuentaBancariaFront(String nCuenta) throws IntranetException;
    String desencriptarCuentaBancaria(String nCuentaCifrado, String saltBase64, String ivBase64) throws IntranetException;
}
