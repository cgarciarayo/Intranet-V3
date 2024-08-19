import { AXIOS } from '@/plugins/axios'

export const solicitudCambioCuentaBancariaService = {
  retrieveActualAccount,
  retrieveAccount,
  updateAccount
}

// executes the request to get all positions
function retrieveActualAccount (idCiaEmpleado) {
  return AXIOS({
    method: 'get',
    url: '/api/Solicitudes/SolicitudCambioCuentaBancaria/mostrarCuentaBancariaEmpleado',
    params: { idCiaEmpleado: idCiaEmpleado },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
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
// executes the request to change the account of the employ for a new one
function updateAccount(newAccount) {
  return AXIOS({
    method: 'post',
    url: '/api/Solicitudes/SolicitudCambioCuentaBancaria/actualizarCuentaBancariaEmpleado',
    data: newAccount,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}