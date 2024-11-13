import { AXIOS } from '@/plugins/axios'

export const rolesService = {
  retrieveRolesExcept,
  retrieveRoles,
  assignRoleToEmployees,
  assignRolesToEmployee,
  deleteRolesFromEmployee,
  compruebaSiResponsable,
}

// executes the request to get all the employees with the desired role
function compruebaSiResponsable (idCiaEmpleado, userLogged) {
  return AXIOS({
    method: 'get',
    url: 'api/compruebaSiResponsable',
    params: { 
      userLogged:userLogged,
      idCiaEmpleado: idCiaEmpleado
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


// executes the request to get all the employees with the desired role
function retrieveRoles (userTextFilter, idRol, pageOptions,userLogged) {
  return AXIOS({
    method: 'get',
    url: 'api/rolesEmpleadosWithIdRol',
    params: {
      userLogged:userLogged,
      idRol: idRol,
      page:pageOptions.page,
      size:pageOptions.itemsPerPage,
      sort:pageOptions.sorting,
      userTextFilter:userTextFilter,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to get all the employees without the desired role
function retrieveRolesExcept (idRol, userLogged) {
  return AXIOS({
    method: 'get',
    url: 'api/rolesEmpleadosWithoutIdRol',
    params: { 
      userLogged:userLogged,
      idRol: idRol 
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to set a specific role to several employees
function assignRoleToEmployees (idRol, idCiasEmpleado,userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/roles/assignRoleToEmployees/' + idRol,
    data: JSON.stringify( idCiasEmpleado ),
    params: {
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


// executes the request to set one or several roles to an employee
function assignRolesToEmployee (idCiaEmpleado, idRoles,userLogged) {
  return AXIOS({
    method: 'post',
    url: '/api/roles/assignRolesToEmployee/' + idCiaEmpleado,
    data: JSON.stringify( idRoles ),
    params: {
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


// executes the request to delete one or several roles from an employee
function deleteRolesFromEmployee (idCiaEmpleado, idRoles,userLogged) {
  return AXIOS({
    method: 'delete',
    url: '/api/roles/deleteRolesFromEmployee/' + idCiaEmpleado,
    data: JSON.stringify( idRoles ),
    params: {
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}



