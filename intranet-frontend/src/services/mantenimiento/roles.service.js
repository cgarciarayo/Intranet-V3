import { AXIOS } from '@/plugins/axios'

export const rolesService = {
  retrieveRoles
}

// executes the request to get all roles
function retrieveRoles () {
  return AXIOS({
    method: 'get',
    url: '/api/rolesEmpleados',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
