<template>
  <div>
    <dialog-avisos v-if="this.$route.params.originView === 'manager'"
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
                        :flag-search-with-pagination-cia-code="true"
                         @datosParaBuscar="buscarInformacion"
                        />
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="validacion"
                                   :total-pages="totalPages"
                                   :total-items="totalItems"
                                   :flag-rechazo-sobreesfuerzo-manager="true"
                                   :call-reject="confirmarRechazo"
                                    @updateData="fetchSolicitudesSobreesfuerzoValidacion(undefined,false)"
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
      previousPage: 1,
      itemsPage: 10,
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

    }
  },
  methods: {
    activarSpinner(){
      this.dialogLoadSpinner = true
    },
    desactivarSpinner(){
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      this.buttonAccpetOrReject = false
      if(!this.buttonYesOrNo){
        this.$refs.modalDialog.popUp()
      }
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
    buscarInformacion(search) {
      this.search = search
      this.fetchSolicitudesSobreesfuerzoValidacion(undefined,false)
    },
    fetchSolicitudesSobreesfuerzoValidacion(pageOptions, showSpinner = true) {
      /*****************************************************************************************
       * Modificación: para que se quede guardado el número de items por página seleccionado,  *
       * se guarda el último valor en "itemsPerPage", así se carga siempre el último valor.    *
       *****************************************************************************************/
      if (pageOptions === undefined) {
        pageOptions ={
          page: this.previousPage,
          itemsPerPage: this.itemsPage,
        }
      } else {
          this.itemsPage = pageOptions.itemsPerPage
          this.previousPage = pageOptions.page;
          pageOptions={
            page: pageOptions.page,
            itemsPerPage: pageOptions.itemsPerPage,
          }
      }
      // Activamos el LoadSpinner salvo que se esté buscando en la barra
      if(showSpinner)
        this.activarSpinner()
      this.message = this.$t('lPerformingSearch')
      solicitudesService.retrieveSolicitudesSobreesfuerzoConsulta(this.$route.params.originView, pageOptions, this.search)
          .then((response) => {
            this.validacion = response.data.content
            this.totalPages = response.data.totalPages
            this.totalItems = response.data.totalElements
            if (showSpinner)
              this.desactivarSpinner()
            if (this.validacion.length === 0) {
              this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoSobreesfuerzoValidation'), false, false)
              this.vistaSolicitudes = false
            } else{
              this.vistaSolicitudes = true
            }
          })
          .catch((error) => {
            this.desactivarSpinner()
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    fetchValidarSolicitudSobreesfuerzo(solicitud, idEstado, motivo) {
      this.buttonYesOrNo = false
      this.message = this.$t('lPerformingOperation')
      this.activarSpinner()
      solicitudesService.validarSolicitudSobreesfuerzo(solicitud, idEstado, motivo)
          .then(() => {
            this.desactivarSpinner()
            this.gestionAvisos('success', this.$t('tOkAlert'), idEstado === 3 ? this.$t('lRejectAlert') : this.$t('lValidationAlert'), false, false)
          })
          .catch((error) => {
            this.desactivarSpinner()
            this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(()=>{
            this.fetchSolicitudesSobreesfuerzoValidacion()
          })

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
        case "manager":
          return this.$t('tOverexertionQueriesDaysManager')
        default: return ''
      }
    },
    headers(){
      let headers = [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', width: '8%', align: 'left', class:'headerTableColor'},
        {text: this.$t('lEmployee'), value: 'empleado', width: '10%', align: 'left', class:'headerTableColor'},
        {text: this.$t('hApplicant'), value: 'emSolicitor', width: '10%', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('lDaysNumber'), value: 'numeroDias', width: '4%', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('hJustification'), value: 'justificacion', width: '34%', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('lState'), value: 'estadoSolicitud.estado', width: '5%', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('hObservation'), value: 'observaciones', width: '600px', align: 'left', filterable: false, class:'headerTableColor'},
      ]
      if(this.$route.params.originView === 'manager'){
        let columnaRechazar = { text: this.$t('bReject'), value: 'rechazarM', align: 'center', sortable:true, class:'headerTableColor'}
        headers.push(columnaRechazar)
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
      () => this.$route.params.originView, () => {
        this.validacion = []
        this.vistaSolicitudes = false
        this.search = ''
        this.fetchSolicitudesSobreesfuerzoValidacion()
      }
    )
  }
}

</script>
