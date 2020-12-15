import { AXIOS } from '@/plugins/axios'

export const rolesService = {
  // retrieveRoles,
  // retrieveExistingRoles,
  retrieveRolesExcept,
  assignRoles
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
function assignRoles (){
  console.log('assignRoles')
}