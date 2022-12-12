<template>
<div>
  <dialog-avisos
      ref="modalDialog"
      :string="stringAviso"
      :title="titleAviso"
      :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon"
      :flag-button-cancel-or-reject="buttonAccpetOrReject"
      :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation"
      :text-area-label="labelTextArea"
      :persistent="isPersistent"
  >
  </dialog-avisos>
  <componente-cabecera
    ref="componenteCabecera"
    :page-title="pageTitle"
    :flag-selector-employee="true"
    :flag-num-dias-sobreesfuerzo="true"
    :flag-justificacion-sobreesfuerzo="true"
    :flag-selector-project="true"
    @save-solicitud-sobreesfuerzo="saveSobreesfuerzo" 
    />
                
</div>
</template>

<script>
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import {solicitudesService} from "@/services/solicitudes/solicitudes.service";
import dialogAvisos from "@/components/Avisos/Dialog";


export default {
  components: {
    ComponenteCabecera,
    dialogAvisos
  },
  data() {
    return {

      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      sobreesfuerzo: {
        idSolicitudSE: null,
        idCiaEmpleado: null,
        idCiaSolicitor: null,
        numeroDias: null,
        justificacion: null,
        idEstado: null,
        fechaAlta: null,
        fechaModi: null,
        idCiaUsuarioModi: null,
        idProyecto: null,
      },
      selectedEmpl:''
    }

  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    saveSobreesfuerzo(numerosDiasHijo,justificacionHijo,selectedEmpleadosHijo, selectedProyecto) {

      console.log(numerosDiasHijo,justificacionHijo,selectedEmpleadosHijo)

      this.sobreesfuerzo.numeroDias = numerosDiasHijo;
      this.sobreesfuerzo.justificacion = justificacionHijo;
      this.sobreesfuerzo.idProyecto = selectedProyecto[0].idProyecto
      this.selectedEmpl = selectedEmpleadosHijo;

      for (let empleado of this.selectedEmpl) {
          this.sobreesfuerzo.idCiaEmpleado = empleado.idCiaEmpleado;
          this.sobreesfuerzo.idCiaSolicitor = this.userLoggedInIdCia;
          console.log(this.sobreesfuerzo)
          solicitudesService.solicitudDiasSobreesfuerzoSave(this.sobreesfuerzo, 1)
          .then((response) => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('tOkoverexertiondays'), false, false)
            this.sobreesfuerzo.numeroDias = ''
            this.sobreesfuerzo.justificacion = null
            this.sobreesfuerzo.idCiaSolicitor = null
            this.sobreesfuerzo.idCiaEmpleado = null
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tOkoverexertiondays'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
      }
    },
    openDialogEmpleados() {
      this.dialogEmpleadoSelector = true
    },
    increment() {
      this.foo = parseInt(this.foo, 10) + 1
    },
    decrement() {
      this.foo = parseInt(this.foo, 10) - 1
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    userLoggedInIdCia(){
      let user = JSON.parse(this.$store.getters.user)
      return user.idCiaEmpleado
    }
  },
  
}
</script>

