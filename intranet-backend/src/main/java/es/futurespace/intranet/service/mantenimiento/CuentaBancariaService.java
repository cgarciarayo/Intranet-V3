package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.exception.IntranetException;

public interface CuentaBancariaService {
    void updateCuentaBancaria(String encryptedAccount) throws IntranetException;
}
