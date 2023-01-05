<template>
  <div>
  <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :flag-button-yes-or-no="buttonYesOrNo"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
  </dialog-avisos>
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="validacion"
                                   :card-title="pageTitle"
                                   :flag-title="true"
                                   :flag-search="true"
                                   :total-pages="totalPages"
                                   :total-items="totalItems"
                                    @updateData="fetchSolicitudesSobreesfuerzoValidacion"
    ></ComponenteTablaPaginacionBack>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"
    />
  </div>
</template>

<script>
/* Constantes comunes */
import {solicitudesService} from "@/services/solicitudes/solicitudes.service";
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import LoadSpinner from '../../components/LoadSpinner.vue'
import {gestionarAvisos, gestionarErrores,
} from "@/mixins/gestionAvisos";
import dialogAvisos from "@/components/Avisos/Dialog";
import Dialog from '../../components/Avisos/Dialog.vue';




const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"

export default {
  components:{
    ComponenteTablaPaginacionBack,
    LoadSpinner,
    Dialog,
    dialogAvisos
  },

  data() {
    return {
      validacion: [],
      vistaSolicitudes: false,
      totalPages: 0,
      totalItems: 0,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,
      buttonYesOrNo: false,

      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', width: '80', align: 'left', class:'headerTableColor'},
        {text: this.$t('lEmployee'), value: 'empleado', width: '150', align: 'left', class:'headerTableColor'},
        {text: this.$t('hApplicant'), value: 'emSolicitor', width: '150', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('lDaysNumber'), value: 'numeroDias', width: '100', align: 'left', filterable: false, class:'headerTableColor'},
        //{text: this.$t('hProjectCode'), value: 'codPro', width: '120', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('hJustification'), value: 'justificacion', width: '220', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('lState'), value: 'estadoSolicitud.estado', width: '80', align: 'left', filterable: false, class:'headerTableColor'},
      ],
      estadosSolicitudes: {
        pendiente: {
          id: 1,
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        validada: {
          id: 2,
          estado: ESTADO_VALIDADA,
          color: '#7DCEA0'
        },
        rechazada: {
          id: 3,
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        cancelada: {
          id: 4,
          estado: ESTADO_CANCELADA,
          color: '#C44437'
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
    }
  },
  methods: {

    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      this.buttonAccpetOrReject = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    confirmaOperacionConTextArea(icon, title, message, label, textAreaValidation,textArea, persistent, buttonAcceptOrReject){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.labelTextArea = label
      this.flagTextArea = textArea
      this.textAreaValidation = textAreaValidation
      this.isPersistent = persistent
      this.buttonAccpetOrReject = buttonAcceptOrReject
      this.buttonYesOrNo = false
    },
    fetchSolicitudesSobreesfuerzoValidacion(pageOptions) {
      if(pageOptions == undefined)
        pageOptions ={
          page:1,
          itemsPerPage:10,
         }
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      
      solicitudesService.retrieveSolicitudesSobreesfuerzoConsultaAdminPageable(pageOptions)
          .then((response) => {

            this.validacion = response.data.content
            this.totalPages = response.data.totalPages
            this.totalItems = response.data.totalElements
            if (this.validacion.length === 0) {
              this.dialogLoadSpinner = false
              this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoSobreesfuerzoValidation'), false, false)
              this.vistaSolicitudes = false
            } else
              this.vistaSolicitudes = true
            
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    fetchValidarSolicitudSobreesfuerzo(solicitud, idEstado, motivo) {
      solicitudesService.validarSolicitudSobreesfuerzo(solicitud, idEstado, motivo)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRejectAlert'), false, false)
            this.fetchSolicitudesSobreesfuerzoValidacion()
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            this.fetchSolicitudesSobreesfuerzoValidacion()
          })
    },

    statusColorRenderer: function (status) {
      switch (status) {
        case ESTADO_CANCELADA:
          return this.estadosSolicitudes.cancelada.color
        case ESTADO_VALIDADA:
          return this.estadosSolicitudes.validada.color
        case ESTADO_RECHAZADA:
          return this.estadosSolicitudes.rechazada.color
        case ESTADO_PENDIENTE:
          return this.estadosSolicitudes.pendiente.color
      }
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
  },
  mounted() {
      this.fetchSolicitudesSobreesfuerzoValidacion()
  },
}

</script>
