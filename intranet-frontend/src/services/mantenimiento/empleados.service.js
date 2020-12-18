import { AXIOS } from '@/plugins/axios'

export const empleadosService = {
  getAllEmpleados,
  getEployeesByIdPuesto,
  getEmployeesByIdRol
}

// executes the request to get all employees actives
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

// executes the request to get all employees with indicated idPuesto
function getEployeesByIdPuesto (idPuesto) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/puesto',
    params: {idPuesto: idPuesto},
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all employees with indicated idRol
function getEmployeesByIdRol (idRol) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/rol',
    params: {idRol: idRol},
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
