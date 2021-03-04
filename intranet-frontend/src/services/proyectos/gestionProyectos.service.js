import { AXIOS } from '@/plugins/axios'

export const gestionProyectosService = {
    retrieveProjects,
}

// executes the request to get all contacts
function retrieveProjects (filterActive,search,pagination,rol,unidadesEjecucionElegidas,idsCliente) {
    return AXIOS({
        method: 'post',
        url: '/api/gestionProyectos/getProyectosPageable',
        params: {page:pagination.page,
                 size:pagination.itemsPerPage,
                 sort:pagination.sorting,
                 activos: filterActive,
                 userTextFilter:search,
                 rol:rol,
                idsCliente:idsCliente
        },
        data: JSON.stringify(unidadesEjecucionElegidas),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
