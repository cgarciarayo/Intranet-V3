import { AXIOS } from '@/plugins/axios'

export const empleadosService = {
  getAllEmployees,
  getAllManagers,
  getEmployeesByIdPuesto,
  getEmployeesByIdPuestoTamSdm,
  getEmployeesByIdRol,
  getUserLoggedIn,
  newEmployee,
  assignManagerToEmployee,
  updateEmployee,
  exportEmpleadosManager,
  getEmployeesByIdCia,
  getAllEmpleadosByManager,
  getCountEmpleadoAssigned2Manager,
  getRcs,
  getRts,
  getSelectorEmpleados,
  getEmployeesPlsMngsDirs,
  bajaEmpleado,
  calculaDiasAPagar,
  activateEmployee,
  existsByEmail,
}

function getUserLoggedIn () {
  return AXIOS({
    method: 'get',
    url: 'api/empleados/loggedIn',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getInfoEmpleadoPorManager () {
  return AXIOS({
    method: 'get',
    url: 'api/empleados/getInfoEmpleadosPorManager',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function  getAllEmployees (activos, userTextFilter, pageOptions, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados',
    params: {
      activos: activos,
      userTextFilter: userTextFilter,
      page:pageOptions.page,
      size:pageOptions.itemsPerPage,
      sort:pageOptions.sorting,
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function  getSelectorEmpleados (params) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/getSelectorEmpleados',
    params: {
      page:params.pageOptions.page,
      size:params.pageOptions.itemsPerPage,
      sort:params.pageOptions.sorting,
      userTextFilter: params.userTextFilter,
      activos: params.filterActive,
      originView: params.originView,
      idCiaEmpleado: params.idCiaEmpleado,
      userLogged:params.userLogged
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesPlsMngsDirs(activos, userTextFilter, pageOptions,userLogged){
  return AXIOS({
    method: 'get',
    url: 'api/empleados/findEmployeesPlMngDir',
    params: {
      activos: activos,
      userTextFilter: userTextFilter,
      page:pageOptions.page,
      size:pageOptions.itemsPerPage,
      sort:pageOptions.sorting,
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })

}

function getAllManagers (activeManagers,userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/managers',
    params:{
      managersActive: activeManagers,
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesByIdPuesto (idPuesto,userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/puesto',
    params: {
      idPuesto: idPuesto,
      userLogged:userLogged,
    },
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesByIdCia (idCia, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/idCia',
    params: {
      idCia: idCia,
      userLogged:userLogged,
    },
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesByIdPuestoTamSdm (userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/puestoTamSdm',
    headers: {
      Authorization: sessionStorage.getItem('token')
    },
    params: {
      userLogged:userLogged,
    },
  })
}

function getEmployeesByIdRol (idRol, userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/rol',
    params: {
      idRol: idRol,
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function newEmployee (empleado,userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/empleados/new',
    params: {
      userLogged:userLogged,
    },
    data: JSON.stringify({
      idCiaEmpleado: empleado.idCiaEmpleado,
      tarjeta: empleado.tarjeta,
      accesoCPD: empleado.accesoCPD,
      accesoAlmacen: empleado.accesoAlmacen,
      horasSemanales: empleado.horasSemanales,
      fechaAltaCia: empleado.fechaAltaCia,
      fechaBajaCia: empleado.fechaBajaCia,
      nombre: empleado.nombre,
      primerApellido: empleado.primerApellido,
      segundoApellido: empleado.segundoApellido,
      email: empleado.email,
      idUnidadEjecucion: empleado.idUnidadEjecucion,
      idPuesto: empleado.idPuesto,
      idOficina: empleado.idOficina,
      excluidoNotificaciones: empleado.excluidoNotificaciones,
      diasVacacionesPasado: empleado.diasVacacionesPasado,
      vacacionesPasadoNoCaducan: empleado.vacacionesPasadoNoCaducan,
      diasSobreesfuerzo: empleado.diasSobreesfuerzo,
      diasVacacionesPresente: empleado.diasVacacionesPresente,
      diasVacacionesFuturo: empleado.diasVacacionesFuturo,
      esManager: empleado.esManager,
      idCiaManager: empleado.idCiaManager}),
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

function assignManagerToEmployee (idCiaEmpleado, idCiaManager, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/empleado/assignManager',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      idCiaManager : idCiaManager,
      userLogged : userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function updateEmployee (empleado, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/empleado/update',
    data: JSON.stringify({
      idCiaEmpleado: empleado.idCiaEmpleado,
      tarjeta: empleado.tarjeta,
      accesoCPD: empleado.accesoCPD,
      accesoAlmacen: empleado.accesoAlmacen,
      horasSemanales: empleado.horasSemanales,
      fechaAltaCia: empleado.fechaAltaCia,
      fechaBajaCia: empleado.fechaBajaCia,
      nombre: empleado.nombre,
      primerApellido: empleado.primerApellido,
      segundoApellido: empleado.segundoApellido,
      email: empleado.email,
      idUnidadEjecucion: empleado.idUnidadEjecucion,
      idPuesto: empleado.idPuesto,
      idOficina: empleado.idOficina,
      excluidoNotificaciones: empleado.excluidoNotificaciones,
      diasVacacionesPasado: empleado.diasVacacionesPasado,
      vacacionesPasadoNoCaducan: empleado.vacacionesPasadoNoCaducan,
      diasSobreesfuerzo: empleado.diasSobreesfuerzo,
      diasVacacionesPresente: empleado.diasVacacionesPresente,
      diasVacacionesFuturo: empleado.diasVacacionesFuturo,
      esManager: empleado.esManager,
      idCiaManager: empleado.idCiaManager}),
    headers: {
      'Content-Type': 'application/json'
    },
    params: {
      userLogged:userLogged,
    }
  })
}

function bajaEmpleado (idCiaEmpleado, userLogged){
  return AXIOS({
    method: 'delete',
    url: '/api/empleadosDeManager/bajaEmpleado/' + idCiaEmpleado,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    },
    params: {
      userLogged:userLogged,
    },
  })
}

function calculaDiasAPagar (idEmpleado, fechaBajaCia, userLogged){
  return AXIOS({
    method: 'get',
    url: '/api/empleados/getDiasAPagar',
    params:{
      idEmpleado: idEmpleado,
      fechaBajaCia:fechaBajaCia,
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function exportEmpleadosManager (idManager, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/empleadosDeManager/exportarInforme',
    data: JSON.stringify(idManager),
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    },
    params: {
      userLogged:userLogged,
    }
  })
}

function getAllEmpleadosByManager (idManager, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/empleadosDeManager',
    data:JSON.stringify(idManager),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    },
    params: {
      userLogged:userLogged,
    }
  })
}

function getCountEmpleadoAssigned2Manager(idCiaList, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/empleados/countEmpleadosAssigned2Manager',
    data: JSON.stringify(idCiaList),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    },
    params: {
      userLogged:userLogged,
    }
  })
}

function getRts(userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/getRts',
    headers: {
      Authorization: sessionStorage.getItem('token')
    },
    params: {
      userLogged:userLogged,
    }
  })
}

function getRcs(userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/getRcs',
    headers: {
      Authorization: sessionStorage.getItem('token')
    },
    params: {
      userLogged:userLogged,
    }
  })
}

function activateEmployee (empleado, userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/empleado/activar',
    params: {
      userLogged:userLogged,
    },
    data: JSON.stringify({
      idCiaEmpleado: empleado.idCiaEmpleado
     }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function existsByEmail(email){
  return AXIOS({
    method: 'get',
    url: '/api/empleados/buscarEmail',
    params: {
      email:email,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}