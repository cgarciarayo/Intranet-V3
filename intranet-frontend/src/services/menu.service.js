import { AXIOS } from '@/plugins/axios'

export const menuService = {
  navBar,
  userLogeado,
  versionIntranet
}

// executes the request to get the menu
function navBar () {
  return AXIOS({
    method: 'get',
    url: '/navBar',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function userLogeado () {
  return AXIOS({
    method: 'get',
    url: 'api/empleados/loggedIn',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function versionIntranet () {
  return AXIOS({
    method: 'get',
    url: 'app/getVersion',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
