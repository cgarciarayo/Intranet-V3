import { AXIOS } from '@/plugins/axios';

export const solicitudCambioCuentaBancariaService = {
  retrieveActualAccount,
  updateAccount
};

/**
 * Solicita la cuenta bancaria actual de un empleado específico.
 * @param {number} idCiaEmpleado - ID del empleado.
 * @returns {Promise} - Promesa con la respuesta del servidor.
 */
function retrieveActualAccount(idCiaEmpleado) {
  console.log("Id Empleado:", idCiaEmpleado);
  return AXIOS({
    method: 'get',
    url: '/api/Solicitudes/SolicitudCambioCuentaBancaria/mostrarCuentaBancariaEmpleado',
    params: { idCiaEmpleado },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  });
}

/**
 * Actualiza la cuenta bancaria de un empleado.
 * @param {Object} newAccount - Objeto con la cuenta bancaria cifrada y sus metadatos.
 * @returns {Promise} - Promesa con la respuesta del servidor.
 */
function updateAccount(newAccount) {
  console.log("encrypted:", newAccount.encryptedAccount, "salt:", newAccount.salt, "iv:", newAccount.iv);
  return AXIOS({
    method: 'post',
    url: '/api/Solicitudes/SolicitudCambioCuentaBancaria/actualizarCuentaBancariaEmpleado',
    data: newAccount,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  });
}