<template>
  <div>
    <dialog-avisos v-if="this.$route.params.originView === 'mánager'"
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
    <componente-cabecera ref="componenteCabecera"
                        :pageTitle="pageTitle"
                        :flag-search="true"
                        :search="search"
                        :filter-search-function="filterSearchFunction"
                        />
    <ComponenteTablaPaginacionBack v-if="filteredElements && filteredElements.length > 0" :headers="headers"
                                   :elements="filteredElements"
                                   :total-pages="totalPages"
                                   :total-items="totalItems"
                                   :flag-rechazo-sobreesfuerzo-manager="true"
                                   :call-reject="confirmarRechazo"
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
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"

export default {
  components:{
    ComponenteTablaPaginacionBack,
    LoadSpinner,
    dialogAvisos,
    ComponenteCabecera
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
      //Validación
      validacion: [],
      vistaSolicitudes: false,
      //Pagincación
      totalPages: 0,
      totalItems: 0,
      //Búsqueda
      search: '',
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',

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
    filterSearchFunction(search) {
      this.search = search
    },
    fetchSolicitudesSobreesfuerzoValidacion(pageOptions) {
      if(pageOptions === undefined)
        pageOptions = {
          page:1,
          itemsPerPage:10,
         }
      // Activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      
      solicitudesService.retrieveSolicitudesSobreesfuerzoConsulta(this.$route.params.originView, pageOptions)
          .then((response) => {
            this.validacion = response.data.content
            this.totalPages = response.data.totalPages
            this.totalItems = response.data.totalElements
            if (this.validacion.length === 0) {
              this.dialogLoadSpinner = false
              this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoSobreesfuerzoValidation'), false, false)
              this.vistaSolicitudes = false
            } else{
              this.vistaSolicitudes = true
            }
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    fetchValidarSolicitudSobreesfuerzo(solicitud, idEstado, motivo) {
      this.buttonYesOrNo = false
      solicitudesService.validarSolicitudSobreesfuerzo(solicitud, idEstado, motivo)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), idEstado === 3 ? this.$t('lRejectAlert') : this.$t('lValidationAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
      this.fetchSolicitudesSobreesfuerzoValidacion()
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
    confirmarRechazo(solicitud) {
      this.confirmaOperacionConTextArea('question',this.$t('tOverexertionReject'),this.$t('lOverexertionValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'), true, true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.fetchValidarSolicitudSobreesfuerzo(solicitud, 3, result.value)
          }
      })
    },
  },
  computed: {
    pageTitle() {
      switch(this.$route.params.originView){
        case "administraciónRRHH":
          return this.$t('tOverexertionQueriesDaysAdmin')
        case "mánager":
          return this.$t('tOverexertionQueriesDaysManager')
        default: return ''
      }
    },
    headers(){
      let headers = [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', width: '80', align: 'left', class:'headerTableColor'},
        {text: this.$t('lEmployee'), value: 'empleado', width: '150', align: 'left', class:'headerTableColor'},
        {text: this.$t('hApplicant'), value: 'emSolicitor', width: '150', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('lDaysNumber'), value: 'numeroDias', width: '100', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('hJustification'), value: 'justificacion', width: '220', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('lState'), value: 'estadoSolicitud.estado', width: '80', align: 'left', filterable: false, class:'headerTableColor'},
      ]
      if(this.$route.params.originView === 'mánager'){
        let ob = { text: this.$t('bReject'), value: 'rechazarM', align: 'center', sortable:true, class:'headerTableColor'}
        headers.push(ob)
      }
      return headers
    },
    filteredElements(){
      return this.validacion.filter((element) => {
          let toSearch = element.empleado.nombre + element.empleado.primerApellido + element.empleado.segundoApellido
          + element.emSolicitor.nombre + element.emSolicitor.primerApellido + element.emSolicitor.segundoApellido

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
      this.fetchSolicitudesSobreesfuerzoValidacion()
  },
  created() {
    this.$watch(
      () => this.$route.params.originView, (toParams, previousParam) => {
        this.validacion = []
        this.vistaSolicitudes = false
        this.search = ''
        this.fetchSolicitudesSobreesfuerzoValidacion()
      }
    )
  }
}

</script>
