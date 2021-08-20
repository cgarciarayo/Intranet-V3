import { AXIOS } from '@/plugins/axios'
export const gestionTarjetasService = {retrieveCards}

// executes the request to get all contacts
function retrieveCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetas',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function addCard(){

}

function editCard(){

}

function deleteCard(){

}