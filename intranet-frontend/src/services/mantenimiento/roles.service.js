import { AXIOS } from '@/plugins/axios'

export const rolesService = {
  // retrieveRoles,
  // retrieveExistingRoles,
  retrieveRolesExcept,
  assignRoleToEmployees,
  assignRolesToEmployee,
  deleteRolesFromEmployee
}

// // executes the request to get all roles
// function retrieveRoles () {
//   return AXIOS({
//     method: 'get',
//     url: '/api/rolesEmpleados',
//     headers: {
//       'Content-Type': 'application/x-www-form-urlencoded',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }

// // executes the request to get all existing roles
// function retrieveExistingRoles () {
//   return AXIOS({
//     method: 'get',
//     url: '/api/existingRoles',
//     headers: {
//       'Content-Type': 'application/x-www-form-urlencoded',
//       Authorization: sessionStorage.getItem('token')
//     }
//   })
// }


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

