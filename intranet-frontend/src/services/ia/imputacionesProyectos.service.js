import { AXIOS } from '@/plugins/axios'

export const imputacionesProyectosService = {
    getComprobarIAsProyectoPadre,
    deleteIAsProyectoPadre
};

function getComprobarIAsProyectoPadre(idProyectoPadre){
    return AXIOS.get(`/api/imputacionesProyectos/existen/${idProyectoPadre}`, {
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    });
}

function deleteIAsProyectoPadre(idProyectoPadre){
    return AXIOS.delete(`/api/imputacionesProyectos/eliminar/${idProyectoPadre}`, {
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    });
}
