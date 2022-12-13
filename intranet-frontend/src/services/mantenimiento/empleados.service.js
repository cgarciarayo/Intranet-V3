import { AXIOS } from '@/plugins/axios'

export const empleadosService = {
  getAllEmployees,
  getAllActiveEmployeesOnDateRange,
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
  getAllEmpleadosManagerById,
  getAllEmpleadosByManager,
  getCountEmpleadoAssigned2Manager,
  getEmpleadosCanBeAssigned2Manager,
  getRcs,
  getRts,
  getManagerUser,
  getEmployeeByIdCiaManager,
  getEmployeeByIdManagerList,
  getEmployeeByIdRTList,
  getEmployeesByIdsCia,
  getEmployeesByIdCiaValidador,
  getEmployeesByIdCiaRC,
  getSelectorEmpleados
}

// executes the request to get the logged in employee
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

/* executes the request to get all employees. The "active" variable indicates:
active = true  -> only active employees
active = false -> all employees
 */
function  getAllEmployees (active, originView) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados',
    params: { active: active, originView: originView },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

/**
 * Selector de empleados con paginación
 * @param active
 * @param originView
 * @param pagination
 * @returns {AxiosPromise}
 */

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
      idCiaEmpleado: params.idCiaEmpleado
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all active employees on date range
function  getAllActiveEmployeesOnDateRange (startDate, endDate) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/activos/rangoFechas',
    params: { fechaInicio: startDate, fechaFin: endDate },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// executes the request to get all managers, if activeManagers is true, then only the non terminated managers are getted
// if withRole is true, then only managers with manager role are getted
function getAllManagers (activeManagers) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/managers',
    params:{
      managersActive: activeManagers,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all RT, if activeRT is true, then only the non terminated managers are gotten
// if withRole is true, then only managers with RT role are gotten
function getAllRT (activeRT) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/rt',
    params:{
      activeRT: activeRT,
    },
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

// executes the request to get employee with indicated idCia
function getEmployeesByIdCia (idCia) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/idCia',
    params: {idCia: idCia},
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesByIdPuestoTamSdm () {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/puestoTamSdm',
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

// executes the request to create a new employee
function newEmployee (empleado) {
  return AXIOS({
    method: 'post',
    url: '/api/empleados/new',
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
      idPuesto: empleado.idPuesto,
      idOficina: empleado.idOficina,
      excluidoNotificaciones: empleado.excluidoNotificaciones,
      diasVacacionesPasado: empleado.diasVacacionesPasado,
      vacacionesPasadoNoCaducan: empleado.vacacionesPasadoNoCaducan,
      diasVacacionesPresente: empleado.diasVacacionesPresente,
      diasVacacionesFuturo: empleado.diasVacacionesFuturo,
      idCiaManager: empleado.idCiaManager}),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update an employee *** ¡¡¡ REVISAR SI LOS DIAS DE VACACIONES A FUTURO SON EDITABLES EN EMPLEADO DESDE MANTENIMIENTO !!! ***
function assignManagerToEmployee (idCiaEmpleado, idCiaManager) {
  return AXIOS({
    method: 'post',
    url: '/api/empleado/assignManager',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      idCiaManager : idCiaManager,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update an employee *** ¡¡¡ REVISAR SI LOS DIAS DE VACACIONES A FUTURO SON EDITABLES EN EMPLEADO DESDE MANTENIMIENTO !!! ***
function updateEmployee (empleado) {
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
      idPuesto: empleado.idPuesto,
      idOficina: empleado.idOficina,
      excluidoNotificaciones: empleado.excluidoNotificaciones,
      diasVacacionesPasado: empleado.diasVacacionesPasado,
      vacacionesPasadoNoCaducan: empleado.vacacionesPasadoNoCaducan,
      diasVacacionesPresente: empleado.diasVacacionesPresente,
      diasVacacionesFuturo: empleado.diasVacacionesFuturo,
      idCiaManager: empleado.idCiaManager}),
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
// executes the request to get all the active employees assigned to all managers listed
function getAllEmpleadosByManager (idManager) {
  return AXIOS({
    method: 'post',
    url: '/api/empleadosDeManager',
    data:JSON.stringify(idManager),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get the number of employees assigned to a manager
function getCountEmpleadoAssigned2Manager(idCiaList) {
  return AXIOS({
    method: 'post',
    url: '/api/empleados/countEmpleadosAssigned2Manager',
    data: JSON.stringify(idCiaList),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

//executes a request to get the employees that a manager can assign
function getEmpleadosCanBeAssigned2Manager(idCiaManager){
  return AXIOS({
    method: 'get',
    url: '/api/empleados/empleadosManagerCanAssign',
    params: { idCiaManager : idCiaManager},
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

//Get rts from project where user participates
function getRts() {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/getRts',
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

//Get rcs from project where user participates
function getRcs() {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/getRcs',
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getManagerUser () {
  return AXIOS({
    method: 'get',
    url: '/api/empleadosDeManager/managerUser',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeeByIdCiaManager(idCiaManager) {
  return AXIOS({
    method: 'get',
    url: '/api/empleadosDeManager/employeeByManager',
    params:{idCiaManager:idCiaManager},
    headers: {

      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getEmployeeByIdManagerList(idManagersList) {
  return AXIOS({
    method: 'get',
    url: '/api/empleadosDeManager/managersList',
    params:{
      idManagersList: idManagersList.toString()
    },
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeeByIdRTList(idRTList) {
  return AXIOS({
    method: 'get',
    url: '/api/empleadosDeRT/RTList',
    params:{
      idRTList: idRTList.toString()
    },
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesByIdsCia (empleadosIds) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/getEmpleadosByIdsCia',
    params: {empleadosIds: empleadosIds},
    headers: {
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesByIdCiaValidador (idCiaValidador) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/getEmpleadosByIdCiaValidador',
    params:{ idCiaValidador:idCiaValidador },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getEmployeesByIdCiaRC (idCiaRC) {
  return AXIOS({
    method: 'get',
    url: '/api/empleados/getEmpleadosByIdCiaRC',
    params:{ idCiaRC: idCiaRC },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


