import { AXIOS } from '@/plugins/axios'

export const authService = {
    authenticate,
    refreshToken,
    logout
}

// Ejecuta la autenticación con el nombre de usuario y contraseña dados
function authenticate(username, password) {
    // Configurar los parámetros
    const seed = new Date().getTime().toString();
    // Ejecutar el login
    return AXIOS.post('/api/authentication', { username, password, seed });
}

// Ejecuta la actualización del token después de que el token de acceso expira
function refreshToken() {
    return AXIOS.get('/api/token/refresh');
}

// Ejecuta el logout para el nombre de usuario dado
function logout() {
    return AXIOS.get('/auth/logout');
}