<template>
  <div>
    <componente-cabecera :page-title="pageTitle"
                         :search="search"
                         :filter-search-function="filterSearchFunction"
                         :flag-search="true"
                         class="pb-20 mb-40">
    </componente-cabecera>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"
    />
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
    <div style="margin-top: 30px !important;">
      <v-card elevation="0" color="background3" class=" pa-4 mx-3 mb-n12 rounded-xl" tile>
        <v-tabs v-model="tab"
                show-arrows
                hide-slider
                class="pb-5 mb-2 rounded-lg"
                background-color="background1"
                active-class="active-tab"
                centered
        >
          <v-tabs-slider></v-tabs-slider>
          <v-tab>{{ $t('tHolidaysValidationPendingRRHH') }}</v-tab>
          <v-tab>{{ $t('tHolidaysPendingValidation') }}</v-tab>
          <v-tab>{{ $t('lValidated') }}</v-tab>
          <v-tab>{{ $t('lEnjoyed') }}</v-tab>
        </v-tabs>
      </v-card>
      <v-tabs-items v-model="tab" class="transparent">
        <v-tab-item class="mb-3">
          <componente-tabla :elements="filteredValidacionRRHH" :call-accept="confirmarValidate"
                            :call-reject="confirmarRechazo" :headers="headers"
                            :loading-data="loading" :flag-validacion-vacaciones-manager="true">
          </componente-tabla>
        </v-tab-item>
        <v-tab-item class="mb-3">
          <!-------  Tabla de pendientes de validar
            <componente-tabla-expandible :elements="filteredValidacionPLandManager" :call-accept="confirmarValidate"
                                         :call-reject="confirmarRechazo" :headers="headers"
                                         :loading="loading" key-table="solicitudesVacaciones.idSolicitudVacaciones">
            </componente-tabla-expandible> ------------>
          <componente-tabla
              :elements="filteredValidacionPLandManager" :call-accept="confirmarValidate"
              :call-reject="confirmarRechazo" :headers="headers"
              :loading-data="loading" :flag-validacion-vacaciones-manager="true">
          </componente-tabla>
        </v-tab-item>
        <v-tab-item class="mb-3">
          <!------ Tabla de vacaciones validadas
          <componente-tabla-expandible :elements="filteredValidadas"
                                       :call-reject="confirmarRechazo" :headers="headers"
                                       :loading="loading" key-table="solicitudesVacaciones.idSolicitudVacaciones">
          </componente-tabla-expandible> --------->
          <componente-tabla
              :elements="filteredValidadas" :call-accept="confirmarValidate"
              :call-reject="confirmarRechazo" :headers="headers"
              :loading-data="loading" :flag-validacion-vacaciones-manager="true">
          </componente-tabla>

        </v-tab-item>
        <v-tab-item class="mb-3">

          <!-----   Tabla de vacaciones disfrutadas
          <componente-tabla-expandible :elements="filteredDisfrutadas"
                                       :call-reject="confirmarRechazo" :headers="headers"
                                       :loading="loading" key-table="solicitudesVacaciones.idSolicitudVacaciones">
          </componente-tabla-expandible> --------->
          <componente-tabla
              :elements="filteredDisfrutadas" :call-accept="confirmarValidate"
              :call-reject="confirmarRechazo" :headers="headers"
              :loading-data="loading" :flag-validacion-vacaciones-manager="true">
          </componente-tabla>
        </v-tab-item>
      </v-tabs-items>
    </div>
  </div>
</template>
<script>

import {vacacionesService} from '@/services/vacaciones/vacaciones.service'

import ComponenteCabecera from "@/components/ComponenteCabecera"
import validations from "@/mixins/validations";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import componenteTabla from "@/components/ComponenteTabla";


export default {
  name: 'ValidacionVacacionesRRHH',
  components: {
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos,
    componenteTabla
  },
  data() {
    return {
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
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


      validacionRRHH: {
        periodosVacaciones: {},
        solicitudesVacaciones: {},
      },
      disfrutadas: {
        periodosVacaciones: [],
        solicitudesVacaciones: {},

      },
      validadas: {
        periodosVacaciones: [],
        solicitudesVacaciones: {},
      },
      validacionPLandManager: {
        periodosVacaciones: [],
        solicitudesVacaciones: {},
      },


      tab: null,
      search: '',
      loading: false,
      descripcion: '',

      headers: [
        {
          text: this.$t('lCode'),
          value: 'solicitudesVacaciones.idCiaEmpleado',
          align: 'left',
          sortable: false,
          width: '5%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lEmployee'),
          value: 'solicitudesVacaciones.empleado',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          sortable: false,
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lNumPeriod'),
          value: 'periodosVacaciones',
          align: 'left',
          width: '20%',
          class: "headerTableColor"
        },
        {text: this.$t('lNumDaysHolidays'), value: 'diasTotalesPeriodo', width: '10%', class: "headerTableColor"},
        {
          text: this.$t('lState'),
          value: 'solicitudesVacaciones.estadoVacaciones',
          align: 'left',
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('tValidate'),
          value: 'validar',
          align: 'left',
          filterable: false,
          width: '5%',
          class: 'headerTableColor'
        },

      ],

      rules: {val: validations,},
    }
  },

  methods: {
    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivaSpinner() {
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      this.buttonAccpetOrReject = false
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

    filterSearchFunction(search) {
      this.search = search
    },

    getValidateByRRHH() {
      //activamos el LoadSpinner
      this.activarSpinner()
      this.message = this.$t('lPerformingSearch')

      this.validacionRRHH = []
      this.loading = true
      vacacionesService.getSolicitudesVacacionesPendienteValidarRRHH()
          .then((response) => {
            this.validacionRRHH = response.data
            this.calculateDays(this.validacionRRHH)
            this.loading = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })

    },

    getVacacionesDisfrutadas() {
      this.disfrutadas = []
      let idEstadoVacaciones = 18
      this.loading = true
      vacacionesService.getSolicitudVacacionesByIdEstadoVacaciones(idEstadoVacaciones)
          .then((response) => {
            this.disfrutadas = response.data
            this.calculateDays(this.disfrutadas)
            this.loading = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    getVacacionesValidadas() {
      this.validadas = []
      let idEstadoVacaciones = 16
      this.loading = true
      vacacionesService.getSolicitudVacacionesByIdEstadoVacaciones(idEstadoVacaciones)
          .then((response) => {
            this.validadas = response.data
            this.calculateDays(this.validadas)
            this.loading = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    getSolicitudesVacacionesPendienteValidarPLManager() {
      this.validacionPLandManager = []
      this.loading = true
      vacacionesService.getSolicitudesVacacionesPendienteValidarPLManager()
          .then((response) => {
            this.validacionPLandManager = response.data
            this.calculateDays(this.validacionPLandManager)
            this.loading = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })
    },

    confirmarValidate(item) {
      this.gestionAvisos('question', this.$t('tHolidaysValidation'), this.$t('lHolidaysValidationAccept'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activarSpinner()
              this.message = 'Procesando validación de vacaciones'
              vacacionesService.acceptValidationVacaction(item.solicitudesVacaciones.idSolicitudVacaciones, item)
                  .then(() => {
                    this.getSolicitudesVacacionesPendienteValidarPLManager();
                    this.getVacacionesValidadas();
                    this.getVacacionesDisfrutadas();
                    this.getValidateByRRHH();
                    this.gestionAvisos('success', this.$t('tOkAlertVacationValidate'), this.$t('lOkAlertVacationValidate'), false, false)
                  })
            }
          })
          .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false)
              })
          .finally(() => {
            this.desactivaSpinner()
          })

    },

    confirmarRechazo(item) {
      item.solicitudesVacaciones.idEstadoVacaciones = 15;
      this.confirmaOperacionConTextArea('question', this.$t('tHolidaysReject'), this.$t('lHolidaysValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'), this.$t('lVacationRefuseTextAreaMessageCanNotBeEmptyOrMaxLength'), true, true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {

              item.solicitudesVacaciones.descripcion = result.value;
              this.activarSpinner()
              this.message = 'Procesando rechazo de vacaciones'
              vacacionesService.rejectValidationVacation(item.solicitudesVacaciones.idSolicitudVacaciones, item).then(() => {
                this.getSolicitudesVacacionesPendienteValidarPLManager();
                this.getVacacionesValidadas();
                this.getVacacionesDisfrutadas();
                this.getValidateByRRHH();
                this.gestionAvisos('success', this.$t('tOkAlertVacationReject'), this.$t('lOkAlertVacationReject'), false, false)
              })
            }

          })
          .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false)
              }).finally(() => {
                  this.desactivaSpinner()
              })

    },
    calculateDays(validaciones) {

      for (let i = 0; i < validaciones.length; i++) {
        let diasPeriodo = 0
        let object = validaciones[i]
        for (let j = 0; j < validaciones[i].periodosVacaciones.length; j++) {
          let fechaInicio = new Date(validaciones[i].periodosVacaciones[j].fechaInicio)
          let fechaFin = new Date(validaciones[i].periodosVacaciones[j].fechaFin)
          let diferenciaTiempo = fechaFin - fechaInicio
          let diferenciaDias = diferenciaTiempo / (1000 * 60 * 60 * 24) + 1
          diasPeriodo += diferenciaDias
        }
        object['diasTotalesPeriodo'] = diasPeriodo
      }
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    filteredValidacionRRHH() {
      return this.validacionRRHH.filter((element) => {
        let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido
        return !this.search.toLowerCase().split(' ').some(
            p => !toSearch.toLowerCase().includes(p))

      })
    },
    filteredValidacionPLandManager() {
      return this.validacionPLandManager.filter((element) => {
        let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido

        return !this.search.toLowerCase().split(' ').some(
            p => !toSearch.toLowerCase().includes(p))

      })
    },
    filteredValidadas() {
      return this.validadas.filter((element) => {
        let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido

        return !this.search.toLowerCase().split(' ').some(
            p => !toSearch.toLowerCase().includes(p))

      })
    },
    filteredDisfrutadas() {
      return this.disfrutadas.filter((element) => {
        let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido

        return !this.search.toLowerCase().split(' ').some(
            p => !toSearch.toLowerCase().includes(p))

      })
    }
  },

  created() {
    this.getValidateByRRHH()
    this.getVacacionesDisfrutadas()
    this.getVacacionesValidadas()
    this.getSolicitudesVacacionesPendienteValidarPLManager()
  }
}

</script>
<style scoped>

</style>

