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
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    <!-- Renderizar el componente-tabla vacío si no hay elementos en elementsTable -->
    <componente-tabla
      v-if="elementsTable.length === 0"
      :elements="[]"
      :headers="headers"
      :flag-empleado-data="false"
      :empleado-data="null"
      :flag-validacion-vacaciones-manager="true"
      :flag-title="true"
      :card-title="pageTitle"
    >
    </componente-tabla>

    <!-- Renderizar la lista de elementos -->
    <v-list v-else>
      <v-list-item v-for="(item, index) in elementsTable" :key="index" class="py-0 transparent">
        <v-list-item v-if="searchFunction(item)" class="pa-0">
          <v-list-item-content class="py-0 mb-5">
            <componente-tabla 
              :elements="item.validacionesVacacionesDTOList" 
              :headers="headers" 
              :flag-empleado-data="true"
              :empleado-data="getDataEmpleado(item.empleado)" 
              :flag-validacion-vacaciones-manager="true"
              :call-accept="confirmarAceptacion"
              :call-reject="confirmarRechazo"
            >
            </componente-tabla>
          </v-list-item-content>
        </v-list-item>
      </v-list-item>
    </v-list>
  </div>
</template>

<script>

import {vacacionesService} from '@/services/vacaciones/vacaciones.service'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import LoadSpinner from "@/components/LoadSpinner";
import componenteTabla from "@/components/ComponenteTabla";
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  components: {
    LoadSpinner,
    componenteTabla,
    dialogAvisos
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,

      validacionManager: [],
      search: '',
      dialogLoadSpinner: false,
      progressColor: 'blue',

      footerProps: {
        'page-text': "{0}-{1} " + this.$t('lFooterOf') + " {2}",
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
      headers: [
        {
          text: this.$t('lDateRequest'),
          value: 'solicitudesVacaciones.fechaAlta',
          align: 'left',
          class: 'headerTableColor'
        },
        {
          text: this.$t('lNumPeriod'),
          value: 'periodosVacaciones',
          align: 'left',
          filterable: false,
          class: 'headerTableColor'
        },
        {
          text: this.$t('lVacationTotalDays'),
          value: 'diasTotalesConsumidos',
          align: 'left',
          filterable: false,
          class: 'headerTableColor'
        },
        {text: this.$t('tValidate'), value: 'validar', align: 'left', filterable: false, class: 'headerTableColor'},

      ],
    }
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
    },
    confirmaOperacionConTextArea(icon, title, message, label, textAreaValidation, textArea, persistent, buttonAcceptOrReject) {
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
    getDataEmpleado(empleado) {
      return {
        idCiaEmpleado: empleado.idCiaEmpleado,
        nombreCompleto: empleado.nombre + ' ' + empleado.primerApellido + ' ' + empleado.segundoApellido
      }
    },
    getFullName(empleado) {
      return empleado.idCiaEmpleado + ' - ' + empleado.nombre + ' ' + empleado.primerApellido + ' ' + empleado.segundoApellido
    },
    filterSearchFunction(search) {
      this.search = search
    },
    getValidations() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.validacionManager = []
      vacacionesService.getValidateByManager(userLogged)
          .then((response) => {
            this.validacionManager = response.data
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    confirmarAceptacion(item) {
      this.gestionAvisos('question', this.$t('tHolidaysValidation'), this.$t('lHolidaysValidationAccept'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.validateSolicitud(item)
            }
          })
    },

    confirmarRechazo(item) {
      this.confirmaOperacionConTextArea('question', this.$t('tHolidaysReject'), this.$t('lHolidaysValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'), this.$t('lVacationRefuseTextAreaMessageCanNotBeEmptyOrMaxLength'), true,
          true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.rejectSolicitud(item, result.value)
            }
          })
          .finally(() => {
            this.buttonAccpetOrReject = false
          })

    },
    getFechaConFormato(date) {
      if (date === null) {
        return null
      }
      let dateObject = new Date(date)

      return dateObject.toLocaleDateString(this.$t('lDateStringFormat').toString())
    },

    searchFunction(item) {
      let field2Filter = item.empleado.idCiaEmpleado + ' - ' +
          item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido

      return (field2Filter + '').toLowerCase().includes(this.search !== null ? this.search.toLowerCase() : '')
    },

    validateSolicitud(item) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.dialogLoadSpinner = true
      vacacionesService.responseValidationRequestFormManager(
          item.solicitudesVacaciones.idSolicitudVacaciones, true, '',userLogged)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lVacationValidated'), false, false)
            this.getValidations()
            this.dialogLoadSpinner = false
          }).catch((error) => {
        this.gestionAvisos( 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        this.dialogLoadSpinner = false
      })
    },
    rejectSolicitud(item, comment) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.dialogLoadSpinner = true
      vacacionesService.responseValidationRequestFormManager(
          item.solicitudesVacaciones.idSolicitudVacaciones, false, comment,userLogged)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            this.getValidations()
            this.dialogLoadSpinner = false
          }).catch((error) => {
        this.gestionAvisos( 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        this.dialogLoadSpinner = false
      })
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    message: function () {
      return this.$t('tProcessingValidationResponse')
    },

/**
 *  Calcula el total de días de los periodos de vacaciones solicitados. 
 *  @return Devuelve una lista de objetos con los datos de los empleados y de los periodos de vacaciones han solicitado.
 */
 elementsTable() {
      let elements = []
      this.validacionManager.forEach(function (item) {
        let object = {empleado: item.empleado}
        let solicitudes = []
        
        item.validacionesVacacionesDTOList.forEach(function (solicitud) {
          let diasPeriodo = 0
          
          for (let j = 0; j < solicitud.periodosVacaciones.length; j++) {
            let fechaInicio = new Date(solicitud.periodosVacaciones[j].fechaInicio)
            let fechaFin = new Date(solicitud.periodosVacaciones[j].fechaFin)
            let diferenciaTiempo = fechaFin - fechaInicio
            let diferenciaDias = diferenciaTiempo / (1000 * 60 * 60 * 24) + 1
            diasPeriodo += diferenciaDias
          }
          solicitud['diasTotalesConsumidos'] = diasPeriodo
          solicitudes.push(solicitud)
        })
        object['validacionesVacacionesDTOList'] = solicitudes
        elements.push(object)
      })
      return elements
    },
  },
  mounted() {
    this.getValidations()
  },
}
</script>
