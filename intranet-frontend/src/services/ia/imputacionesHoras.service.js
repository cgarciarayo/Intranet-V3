import { AXIOS } from '@/plugins/axios'

export const imputacionesHorasService = {
    getTotalHorasImputadas
}

function getTotalHorasImputadas(idProyectoPadre){
    return AXIOS({
        method: 'get',
        url: `/api/ia/totalHorasImputadas/${idProyectoPadre}`,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}