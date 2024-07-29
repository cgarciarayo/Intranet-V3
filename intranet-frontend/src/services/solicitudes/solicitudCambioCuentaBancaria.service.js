import { AXIOS } from '@/plugins/axios'

export const solicitudCambioCuentaBancariaService = {
  retrieveActualAccount,
  updateAccount
}

// Executes the request to get the current account
function retrieveActualAccount (idCiaEmpleado) {
  console.log("Id Empleado:", idCiaEmpleado);
  return AXIOS({
    method: 'get',
    url: '/api/Solicitudes/SolicitudCambioCuentaBancaria/mostrarCuentaBancariaEmpleado',
    params: { idCiaEmpleado: idCiaEmpleado },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  });
}

// Executes the request to change the account of the employee
function updateAccount (newAccount) {
  console.log("encrypted:", newAccount.encrypted, "salt:", newAccount.salt, "iv:", newAccount.iv);
  return AXIOS({
    method: 'post',
    url: '/api/Solicitudes/SolicitudCambioCuentaBancaria/actualizarCuentaBancariaEmpleado',
    data: {
      encrypted: newAccount.encrypted,
      salt: newAccount.salt,
      iv: newAccount.iv
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  });
}