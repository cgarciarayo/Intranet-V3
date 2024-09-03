import { AXIOS } from '@/plugins/axios'

export const authService = {
    authenticate,
    refreshToken,
    logout
}

function authenticate(username, password, salt, iv) {
    return AXIOS.post('/api/authentication', { username, password, salt, iv });
}

// Ejecuta la actualización del token después de que el token de acceso expira
function refreshToken() {
    return AXIOS.get('/api/token/refresh');
}

function logout() {
    return AXIOS.post('/api/logout');
}