import { AXIOS } from '@/plugins/axios'

export const calendarioService = {
    retrieveCalendario,
    addDay,
    updateDay,
    deleteDay,
}

// executes the request to get all days
function retrieveCalendario (idOficina) {
    return AXIOS({
        method: 'get',
        url: 'api/calendario',
        params: { idOficina: idOficina },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new Sector
function addDay (calendario) {

}

// executes the request to add a new Sector
function updateDay (calendario) {

}

// executes the request to update a Sector
function deleteDay (calendario) {

}
