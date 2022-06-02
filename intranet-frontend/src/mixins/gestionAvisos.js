import swal from 'sweetalert2';
import { i18n } from "@/plugins/i18n"

export const gestionarAvisos = (icono,titulo,texto) => {
  swal.fire({
    icon: icono,
    title: titulo,
    text: texto,
    customClass: {
      confirmButton: "swal-button-ok",
    },
  })
};

export const gestionarAvisosSinBoton = (icono,titulo,texto) => {
  swal.fire({
    icon: icono,
    title: titulo,
    text: texto,
    showConfirmButton:false
  })
};

export const gestionarErrores = (error,icono,titulo,texto) => {
  console.log('error', error.status);
  if (error.status === 401) {
      this.$router.push('/').then();
  } else {
      console.error('error', error);
  }
  gestionarAvisos(icono,titulo,texto);
};

export const mostrarMensajeError = (mensaje) => {
  console.log('mensaje', mensaje);
};

export const mostrarSolicitudConfirmarOperacion = (icon, title, text, cancelButtonText, confirmButtonText)=>{
  return swal.fire({
    title: title,
    text: text,
    icon: icon,
    showCancelButton: true,
    confirmButtonText: confirmButtonText,
    cancelButtonText: cancelButtonText,
    buttonsStyling: true,
    reverseButtons: false,
    focusCancel: false,
    focusConfirm: false,
    allowEscapeKey: false,
    allowOutsideClick: false
  })
};

export const mostrarSolicitudConfirmarOperacionDeny = (icon, title, text, cancelButtonText, confirmButtonText, denyButtonText)=>{
  return swal.fire({
    title: title,
    text: text,
    icon: icon,
    showCancelButton: true,
    showDenyButton: true,
    denyButtonText: denyButtonText,
    cancelButtonText: cancelButtonText,
    confirmButtonText: confirmButtonText,
    customClass: {
      confirmButton: "swal-button-accept-primary",
      cancelButton: "swal-button-cancel",
      denyButton: "swal-button-accept"
    },
    buttonsStyling: true,
    reverseButtons: true,
    focusCancel: false,
    focusConfirm: false,
    allowEscapeKey: false,
    allowOutsideClick: false
  })
};

export const mostrarSolicitudConfirmarOperacionButtonStyle = (icon, title, text,
                                                    cancelButtonText, confirmButtonText,
                                                    cancelButtonStyle, confirmButtonStyle)=>{
  return swal.fire({
    title: title,
    text: text,
    icon: icon,
    showCancelButton: true,
    cancelButtonText: cancelButtonText,
    confirmButtonText: confirmButtonText,
    customClass: {
      confirmButton: confirmButtonStyle,
      cancelButton: cancelButtonStyle,
    },
    buttonsStyling: true,
    reverseButtons: true,
    focusCancel: false,
    focusConfirm: false,
    allowEscapeKey: false,
    allowOutsideClick: false
  })
};

export const mostrarSolicitudConfirmarOperacionConTextArea = (icon, title, text, inputPlaceholder,validationText,cancelButtonText,
                                                              confirmButtonText)=>{
  return swal.fire({
    title: title,
    text: text,
    input:'textarea',
    inputPlaceholder: inputPlaceholder,
    inputAttributes: {
      autocapitalize: 'off',
      maxlength: 300,
    },
    icon: icon,
    showCancelButton: true,
    cancelButtonText: cancelButtonText,
    confirmButtonText: confirmButtonText,
    customClass: {
      confirmButton: "swal-button-accept",
      cancelButton: "swal-button-cancel",
      input:"swal-text-area",
      validationMessage:"v-application",
    },
    buttonsStyling: true,
    reverseButtons: true,
    focusCancel: false,
    focusConfirm: false,
    allowEscapeKey: false,
    allowOutsideClick: false,
    inputValidator: (value) => {
      if (!value) {
        return validationText
      }
    }
  })
};