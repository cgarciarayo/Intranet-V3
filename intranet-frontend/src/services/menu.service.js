import { AXIOS } from '@/plugins/axios'

export const menuService = {
  versionIntranet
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
