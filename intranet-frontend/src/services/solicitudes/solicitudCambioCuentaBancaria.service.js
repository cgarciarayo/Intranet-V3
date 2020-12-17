import { AXIOS } from '@/plugins/axios'

export const solicitudCambioCuentaBancariaService = {
  retrieveActualAccount,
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

// executes the request to change the account of the employ for a new one
function updateAccount (newAccount) {
  console.log(newAccount)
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
