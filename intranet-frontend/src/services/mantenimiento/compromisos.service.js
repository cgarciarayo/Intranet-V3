import { AXIOS } from '@/plugins/axios'

export const compromisosService = {
  retrieveCommitments,
  addCommitment,
  deleteCommitment,
  updateCommitment
}

// executes the request to get all commitments
function retrieveCommitments (filtroActivo) {
  console.log(filtroActivo)
  return AXIOS({
    method: 'get',
    url: '/api/compromiso',
    // params: { filtroActivo: filtroActivo },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new commitment
function addCommitment (commitment) {
  console.log(commitment)
  console.log(commitment.nombre)
  return AXIOS({
    method: 'post',
    url: '/api/compromiso',
    data: JSON.stringify({ descripcion: commitment.descripcion }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to delete an existing commitment
function deleteCommitment (id) {
  console.log(id)
  return AXIOS({
    method: 'delete',
    url: '/api/compromiso/' + id,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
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
