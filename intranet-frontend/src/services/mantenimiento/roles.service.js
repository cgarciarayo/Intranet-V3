import { AXIOS } from '@/plugins/axios'

export const rolesService = {
  retrieveRolesExcept,
  assignRoleToEmployees,
  assignRolesToEmployee,
  deleteRolesFromEmployee
}


// executes the request to get all the employees without the desired role
function retrieveRolesExcept (idRol) {
  return AXIOS({
    method: 'get',
    url: 'api/rolesEmpleadosExcept',
    params: { idRol: idRol },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


//aaaaaaaaaaaaaa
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


//aaaaaaaaaaaaaa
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


//aaaaaaaaaaaaaa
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

