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
  console.log(contact)
  console.log(contact.descripcion)
  console.log(contact.costeHora)
  return AXIOS({
    method: 'post',
    url: '/api/puestos',
    data: JSON.stringify({ descripcion: position.descripcion, costeHora: position.costeHora }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to delete an existing Contact
function deleteContact (id) {
  console.log(id)
  return AXIOS({
    method: 'delete',
    url: '/api/puestos/' + id,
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
    url: '/api/puestos',
    // data: JSON.stringify({ id: position.idPuesto, descripcion: position.descripcion, costeHora: position.costeHora }),
    data: contact,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
