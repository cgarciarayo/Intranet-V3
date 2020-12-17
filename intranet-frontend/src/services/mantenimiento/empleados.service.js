import { AXIOS } from '@/plugins/axios'

export const empleadosService = {
  getAllEmpleados,
  getEmpleadosPM,
  getDirectores,
  getEmployeesByIdRol
}

function  getAllEmpleados (actives) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados',
    params: { actives: actives },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all PMs
function getEmpleadosPM () {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/empleadosPM',
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all directors
function getDirectores () {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/byRol/4',
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesByIdRol (idRol) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/byRol',
    params: {idRol: idRol},
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
