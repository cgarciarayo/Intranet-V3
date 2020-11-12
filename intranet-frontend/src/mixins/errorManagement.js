export default {
    methods: {
        gestionarErrores(error) {
            console.log('error', error.status);
            if (error !== null && error !== undefined && error.status === 401) {
                this.$router.push('/');
            } else {
                console.error('error', error);
            }
        },
        mostrarMensajeError(mensaje) {
            console.log('mensaje', mensaje);
        },
    },
};