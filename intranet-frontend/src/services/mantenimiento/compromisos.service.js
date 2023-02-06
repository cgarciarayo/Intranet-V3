import { AXIOS } from '@/plugins/axios'

export const compromisosService = {
  retrieveCommitments,
  addCommitment,
  deleteCommitment,
  updateCommitment,
  activateCommitment
}

// executes the request to get all commitments
function retrieveCommitments ( userTextFilter,pageOptions,filtroActivo) {

  return AXIOS({
    method: 'get',
    url: '/api/compromiso',
    params: {
      filtroActivo: filtroActivo,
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

// executes the request to add a new commitment
function addCommitment (commitment) {

  return AXIOS({
    method: 'post',
    url: '/api/compromiso',
    data: JSON.stringify({ nombre: commitment.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to delete an existing commitment
function deleteCommitment (id) {

  return AXIOS({
    method: 'delete',
    url: '/api/compromiso/' + id,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// executes the request to activate an existing commitment
function activateCommitment (commitment) {

  return AXIOS({
    method: 'put',
    url: '/api/activarCompromiso',
    data: commitment,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// executes the request to update an existing commitment
function updateCommitment (commitment) {
  return AXIOS({
    method: 'put',
    url: '/api/compromiso',
    data: commitment,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
