import Swal from 'sweetalert2/dist/sweetalert2.js'

export const gestionarAvisos = (icono,titulo,texto) => {
  Swal.fire({
    icon: icono,
    title: titulo,
    text: texto
  }) 
};

export const gestionarErrores = (error,icono,titulo,texto) => {
  console.log('error', error.status);
  if (error !== null && error !== undefined && error.status === 401) {
      this.$router.push('/');
  } else {
      console.error('error', error);
  }
  gestionarAvisos(icono,titulo,texto);
};

export const mostrarMensajeError = (mensaje) => {
  console.log('mensaje', mensaje);
};