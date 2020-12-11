import { AXIOS } from '@/plugins/axios'

export const rolesService = {
  retrieveRoles,
  retrieveExistingRoles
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

// executes the request to get all existing roles
function retrieveExistingRoles () {
  return AXIOS({
    method: 'get',
    url: '/api/existingRoles',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}