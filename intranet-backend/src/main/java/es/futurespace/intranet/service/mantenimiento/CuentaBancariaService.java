package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.exception.IntranetException;
import java.util.Map;

public interface CuentaBancariaService {
    void updateCuentaBancaria(String encryptedAccount) throws IntranetException;
    Map<String, String> encriptarCuentaBancaria(String nCuenta) throws IntranetException;
    String desencriptarCuentaBancaria(String encryptedAccountData) throws IntranetException;
}