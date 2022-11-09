export default {
    methods: {
        gestionarErrores(error) {

            if (error !== null && error !== undefined && error.status === 401) {
                this.$router.push('/');
            } else {
                console.error('error', error);
            }
        },
    },
};