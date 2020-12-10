import { AXIOS } from '@/plugins/axios'

export const empleadosService = {
  getEmpleadosPM,
  getDirectores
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
