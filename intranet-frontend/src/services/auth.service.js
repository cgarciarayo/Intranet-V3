import { AXIOS } from '@/plugins/axios'

export const authService = {
    authenticate,
    refreshToken,
    logout
}

// executes the authentication with the given username and password
function authenticate (username, password) {
    // set params
    const params = new URLSearchParams()
    params.append('username', username)
    params.append('password', password)
    /* params.append('takeOver', takeover)
    params.append('seed', new Date().getTime().toString()) */
    // execute the login
    return AXIOS.post('/api/authentication', { username, password })
}

// executes the refresh token after the access token expires
function refreshToken() {
  return AXIOS.get('/api/token/refresh')
}

// executes the logout for the given username
function logout () {
  return AXIOS.get('/auth/logout')
}
