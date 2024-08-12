import { AXIOS } from '@/plugins/axios';

export const solicitudCambioCuentaBancariaService = {
  retrieveActualAccount,
  retrieveAccount,
  updateAccount
};

/**
 * Solicita la cuenta bancaria actual de un empleado específico.
 * @returns {Promise} - Promesa con la respuesta del servidor.
 */
function retrieveActualAccount() {
  return AXIOS({
    method: 'get',
    url: '/api/Solicitudes/SolicitudCambioCuentaBancaria/mostrarCuentaBancariaEmpleado',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  });
}

function retrieveAccount(idEmleado) {
  return AXIOS({
    method: 'get',
    url: '/api/Solicitudes/SolicitudCambioCuentaBancaria/mostrarCuentaBancariaFromEmpleado',
    data: idEmleado,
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