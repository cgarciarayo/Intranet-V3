<template>
  <div>
    <componente-cabecera :page-title="pageTitle"
                         :search="search"
                         :filter-search-function="filterSearchFunction"
                         :flag-validacion-vacaciones-r-r-h-h="true"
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
          <tabla-validacion-paginacion-back
              :elements="disfrutadas" :call-accept="confirmarValidate"
              :call-reject="confirmarRechazo" :headers="headers"
              :loading-data="loading" :flag-validacion-vacaciones-manager="true"
              :update-elements="getVacacionesDisfrutadas" :total-elements="totalDisfrutadas"
              :pagination-options="paginationDisfrutadas" :page-count="totalPagesDisfrutadas">
          </tabla-validacion-paginacion-back>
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
import tablaValidacionPaginacionBack from "./components/TablaValidacionPaginacionBack.vue";


export default {
  name: 'ValidacionVacacionesRRHH',
  components: {
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos,
    componenteTabla,
	  tablaValidacionPaginacionBack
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
      disfrutadas: [],
	    paginationDisfrutadas: {
		    itemsPerPage: 10,
		    page: 1,
		    sortBy: null
	    },
	    totalDisfrutadas: 0,
	    totalPagesDisfrutadas: 0,
	    disfrutadasFilterEdited: false,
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
	    
	    headersDisfrutadas: [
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
			    sortable: false,
			    width: '20%',
			    class: "headerTableColor"
		    },
		    {
					text: this.$t('lNumDaysHolidays'),
			    value: 'diasTotalesPeriodo',
			    width: '10%',
			    sortable: false,
			    class: "headerTableColor"},
		    {
			    text: this.$t('lState'),
			    value: 'solicitudesVacaciones.estadoVacaciones',
			    align: 'left',
			    width: '10%',
			    sortable: false,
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.validacionRRHH = []
      this.loading = true
      vacacionesService.getSolicitudesVacacionesPendienteValidarRRHH(userLogged)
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
			let pagination = {
				itemsPerPage: this.paginationDisfrutadas.itemsPerPage === -1 ? this.totalDisfrutadas : this.paginationDisfrutadas.itemsPerPage,
				page: this.paginationDisfrutadas.page - 1,
				sortBy: null
			}
      
      let idEstadoVacaciones = 18
      this.loading = true
	    if(this.search === undefined || this.search === null){
				this.search = ''
	    }
      vacacionesService.getSolicitudVacacionesPageableByIdEstadoVacaciones(pagination,idEstadoVacaciones,this.search,userLogged)
          .then((response) => {
            this.disfrutadas = response.data.content
            this.calculateDays(this.disfrutadas)
	          this.totalDisfrutadas = response.data.totalElements
	          this.totalPagesDisfrutadas = response.data.totalPages
	          if (this.paginationDisfrutadas.page > this.totalPagesDisfrutadas){
							this.paginationDisfrutadas.page = this.totalPagesDisfrutadas
	          }
            this.loading = false
	          
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    getVacacionesValidadas() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.validadas = []
      let idEstadoVacaciones = 16
      this.loading = true
      vacacionesService.getSolicitudVacacionesByIdEstadoVacaciones(idEstadoVacaciones,userLogged)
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.loading = true
      vacacionesService.getSolicitudesVacacionesPendienteValidarPLManager(userLogged)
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.gestionAvisos('question', this.$t('tHolidaysValidation'), this.$t('lHolidaysValidationAccept'), true, true)
      this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.activarSpinner()
            this.message = 'Procesando validación de vacaciones'
            vacacionesService.acceptValidationVacaction(item.solicitudesVacaciones.idSolicitudVacaciones, item,userLogged)
              .then(() => {
                this.getSolicitudesVacacionesPendienteValidarPLManager();
                this.getVacacionesValidadas();
                this.getVacacionesDisfrutadas();
                this.getValidateByRRHH();
                this.gestionAvisos('success', this.$t('tOkAlertVacationValidate'), this.$t('lOkAlertVacationValidate'), false, false)
              })
              .catch((error) => {
                if(error.response.data.errorKey == 1216){
                  this.gestionAvisos('error', this.$t('tErrorValitationHollidays'),
                  this.$t('e1216'), false, false)
                }else{
                  this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
                }
              })
              .finally(() => {
                this.desactivaSpinner()
              })
          }
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
          this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    confirmarRechazo(item) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      item.solicitudesVacaciones.idEstadoVacaciones = 15;
      this.confirmaOperacionConTextArea('question', this.$t('tHolidaysReject'), this.$t('lHolidaysValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'), this.$t('lVacationRefuseTextAreaMessageCanNotBeEmptyOrMaxLength'), true, true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {

              item.solicitudesVacaciones.descripcion = result.value;
              this.activarSpinner()
              this.message = 'Procesando rechazo de vacaciones'
              vacacionesService.cancelVacationRequest(item.solicitudesVacaciones.idSolicitudVacaciones, item.solicitudesVacaciones.idCiaEmpleado,userLogged)
              .then(() => {
                this.getSolicitudesVacacionesPendienteValidarPLManager();
                this.getVacacionesValidadas();
                this.getVacacionesDisfrutadas();
                this.getValidateByRRHH();
                this.gestionAvisos('success', this.$t('tOkAlertVacationReject'), this.$t('lOkAlertVacationReject'), false, false)
              })
              .catch((error) => {
                if(error.response.data.errorKey == 1201){
                  this.gestionAvisos('error', this.$t('tErrorRejectHollidays'),
                  this.$t('e1201a'), false, false)
                }else{
                  this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
                }
              })
              .finally(() => {
                this.desactivaSpinner()
              })
            }

          })
          .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    calculateDays(validaciones) {

      for (const element of validaciones) {
	      let diasPeriodo = 0
	      let object = element
	      for (const periodo of element.periodosVacaciones) {
		      let fechaInicio = new Date(periodo.fechaInicio)
		      let fechaFin = new Date(periodo.fechaFin)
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
	    if(this.search !== undefined && this.search !== null){
		    return this.validacionRRHH.filter((element) => {
			    let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido
			    return !this.search.toLowerCase().split(' ').some(
					    p => !toSearch.toLowerCase().includes(p))
			    
		    })
	    }else{
		    return this.validacionRRHH
	    }
     
    },
    filteredValidacionPLandManager() {
			if(this.search !== undefined && this.search !== null){
				return this.validacionPLandManager.filter((element) => {
					let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido
					
					return !this.search.toLowerCase().split(' ').some(
							p => !toSearch.toLowerCase().includes(p))
					
				})
			}else{
				return this.validacionPLandManager
			}
    
    },
    filteredValidadas() {
	    if(this.search !== undefined && this.search !== null){
		    return this.validadas.filter((element) => {
			    let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido
			    
			    return !this.search.toLowerCase().split(' ').some(
					    p => !toSearch.toLowerCase().includes(p))
			    
		    })
	    }else{
				return this.validadas
	    }
     
    },
  },
	watch: {
		search: {
			handler () {
				// Si se esta visualizando la tabla de vacaciones disfrutadas
				if(this.tab===3){
					// this.disfrutadasFilterEdited= true
          this.getVacacionesDisfrutadas()
				}
			},
			deep: true,
		},

    tab(newTab, oldTab) {
      this.search = ''
      if (newTab == 0) {
        this.getValidateByRRHH()
      }else if(newTab == 1){
        this.getSolicitudesVacacionesPendienteValidarPLManager()
      }else if(newTab == 2){
        this.getVacacionesValidadas()
      }else if(newTab == 3){
        this.getVacacionesDisfrutadas()
      }
    },
    
	},

  created() {
    this.getValidateByRRHH()
    this.getVacacionesDisfrutadas()
    this.getVacacionesValidadas()
    this.getSolicitudesVacacionesPendienteValidarPLManager();
		
  }
	
}

</script>
<style scoped>

</style>

