import { AXIOS } from '@/plugins/axios'

export const gestionProyectosService = {
    retrieveProjects,
    retrieveProjectsNumber
}

// executes the request to get all contacts
function retrieveProjects (filterActive,search,pagination,rol,unidadesEjecucionElegidas,idsCliente) {
    return AXIOS({
        method: 'get',
        url: '/api/gestionProyectos/getProyectosPageable',
        params: {page:pagination.page,
                 size:pagination.itemsPerPage,
                 sort:pagination.sorting,
                 activos: filterActive,
                 userTextFilter:search,
                 rol:rol,
                unidadesEjecucionElegidas:unidadesEjecucionElegidas,
                idsCliente:idsCliente
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function retrieveProjectsNumber () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionProyectos/getProyectosPageable/pages',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
