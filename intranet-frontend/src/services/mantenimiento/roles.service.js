import { AXIOS } from '@/plugins/axios'

export const rolesService = {
  retrieveRolesExcept,
  retrieveRoles,
  assignRoleToEmployees,
  assignRolesToEmployee,
  deleteRolesFromEmployee,
  getFilterOptionsForRoles,
  compruebaSiResponsable,
}

// executes the request to get all the employees with the desired role
function compruebaSiResponsable (idCiaEmpleado) {
  return AXIOS({
    method: 'get',
    url: 'api/compruebaSiResponsable',
    params: { idCiaEmpleado: idCiaEmpleado },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


// executes the request to get all the employees with the desired role
function retrieveRoles (idRol) {
  return AXIOS({
    method: 'get',
    url: 'api/rolesEmpleadosWithIdRol',
    params: { idRol: idRol },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all the employees without the desired role
function retrieveRolesExcept (idRol) {
  return AXIOS({
    method: 'get',
    url: 'api/rolesEmpleadosWithoutIdRol',
    params: { idRol: idRol },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to set a specific role to several employees
function assignRoleToEmployees (idRol, idCiasEmpleado) {
  return AXIOS({
    method: 'post',
    url: '/api/roles/assignRoleToEmployees/' + idRol,
    data: JSON.stringify( idCiasEmpleado ),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


// executes the request to set one or several roles to an employee
function assignRolesToEmployee (idCiaEmpleado, idRoles) {
  return AXIOS({
    method: 'post',
    url: '/api/roles/assignRolesToEmployee/' + idCiaEmpleado,
    data: JSON.stringify( idRoles ),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


// executes the request to delete one or several roles from an employee
function deleteRolesFromEmployee (idCiaEmpleado, idRoles) {
  return AXIOS({
    method: 'delete',
    url: '/api/roles/deleteRolesFromEmployee/' + idCiaEmpleado,
    data: JSON.stringify( idRoles ),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


// executes the request to get all the available filter options for the employee role
function getFilterOptionsForRoles (){
  return AXIOS({
    method: 'get',
    url: 'api/filterOptionsForRoles',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

