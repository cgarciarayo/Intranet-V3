import { AXIOS } from '@/plugins/axios'

export const contactosService = {
  retrieveContacts,
  addContact,
  deleteContact,
  updateContact
}

// executes the request to get all contacts
function retrieveContacts () {
  return AXIOS({
    method: 'get',
    url: '/api/contactos',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new Contact
function addContact (contact) {
  return AXIOS({
    method: 'post',
    url: '/api/contactos',
    data: JSON.stringify(contact),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to delete an existing Contact
function deleteContact (idContacto,idCliente) {
  return AXIOS({
    method: 'delete',
    url: '/api/contactos/',
    params: { idContacto: idContacto, idCliente:idCliente},
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update an existing position
function updateContact (contact) {
  return AXIOS({
    method: 'put',
    url: '/api/contactos',
    // data: JSON.stringify({ id: position.idPuesto, descripcion: position.descripcion, costeHora: position.costeHora }),
    data: contact,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
