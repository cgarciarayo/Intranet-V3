import { AXIOS } from '@/plugins/axios'

export const empleadosService = {
  getAllEmployees,
  getAllManagers,
  getEmployeesByIdPuesto,
  getEmployeesByIdRol,
  updateEmployee,
  exportEmpleadosManager,
  getAllEmpleadosManagerById,
  getManagerById,
  getAllEmpleadosManager,
}

// executes the request to get all employees actives
function  getAllEmployees (actives) {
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

function getAllManagers () {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/managers',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all employees with indicated idPuesto
function getEmployeesByIdPuesto (idPuesto) {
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

  function updateEmployee (empleado) {
    return AXIOS({
      method: 'post',
      url: '/api/empleado//update',
      data: JSON.stringify({
        idCiaEmpleado: empleado.idCiaEmpleado,
        tarjeta: empleado.tarjeta,
        horasSemanales: empleado.horasSemanales,
        fechaAltaCia: empleado.fechaAltaCia,
        fechaBajaCia: empleado.fechaBajaCia,
        nombre: empleado.nombre,
        primerApellido: empleado.primerApellido,
        segundoApellido: empleado.segundoApellido,
        email: empleado.email,
        idPuesto: empleado.idPuesto,
        idOficina: empleado.idOficina,
        excluidoNotificaciones: empleado.excluidoNotificaciones,
        idCiaManager: empleado.idCiaManager,
        diasVacaciones: empleado.diasVacaciones,
        diasVacacionesPasado: empleado.diasVacacionesPasado,
        diasVacacionesFuturo: empleado.diasVacacionesFuturo,
        idCiaUsuarioModi: empleado.idCiaUsuarioModi }),
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    })
  }

function getAllEmpleadosManagerById(manager){
  return AXIOS({
    method: 'post',
    url:'/api/empleadosDeManager/ManagerById',
    params: { manager : manager },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new position
function exportEmpleadosManager (idManager) {
  return AXIOS({
    method: 'post',
    url: '/api/empleadosDeManager/exportarInforme',
    //params: {idManager : idManager},
    data: JSON.stringify(idManager),
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getManagerById(manager) {
  return AXIOS({
    method: 'post',
    url: '/api/empleadosDeManager/managerById',
    data: JSON.stringify(manager),
    //params: {manager : manager},
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getAllEmpleadosManager (idManager) {
  return AXIOS({
    method: 'post',
    url: '/api/empleadosDeManager',
    data:JSON.stringify(idManager),
    //params: {idManager : idManager},
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

