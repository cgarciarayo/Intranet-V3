import { AXIOS } from '@/plugins/axios'

export const gestionProyectosService = {
    retrieveProjects
}

// executes the request to get all contacts
function retrieveProjects (filterActive,search,pagination) {
    return AXIOS({
        method: 'get',
        url: '/api/gestionProyectos/getProyectosPageable',
        params: {page:pagination.page,size:pagination.itemsPerPage,sort:pagination.sorting, activos: filterActive,userTextFilter:search,rol:4 },
        headers: {
            'Access-Control-Allow-Origin': '*',
            'Access-Control-Allow-Methods': 'GET, POST, OPTIONS, PUT, PATCH, DELETE',
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
