<template>
  <div>
    <componente-cabecera  :page-title="pageTitle" 
                          :search="search" 
                          :filter-search-function="filterSearchFunction"
                          :flag-search="true">
    </componente-cabecera>    

    <v-card elevation="0" color="background3" class="rounded-xl pa-4 mx-3 mt-5" tile>
        <v-tabs v-model="tab" show-arrows>
          <v-tabs-slider></v-tabs-slider>
          <v-tab>{{$t('tHolidaysValidationPendingRRHH')}}</v-tab>
          <v-tab>{{$t('tHolidaysPendingValidation')}}</v-tab>
          <v-tab>{{$t('lValidated')}}</v-tab>
          <v-tab>{{$t('lEnjoyed')}}</v-tab>
        </v-tabs>
      </v-card>
        <v-tabs-items v-model="tab" class="transparent">
          <v-tab-item class="mb-3">
            <componente-tabla-expandible :elements="filteredValidacionRRHH" :call-accept="confirmarValidate"
                                         :call-reject="confirmarRechazo" :headers="headers"
                                         :loading="loading" key-table="solicitudesVacaciones.idSolicitudVacaciones">
            </componente-tabla-expandible>

          </v-tab-item>
          <v-tab-item class="mb-3">
          <!-------  Tabla de pendientes de validar ------------>
            <componente-tabla-expandible :elements="filteredValidacionPLandManager" :call-accept="confirmarValidate"
                                         :call-reject="confirmarRechazo" :headers="headers"
                                         :loading="loading" key-table="solicitudesVacaciones.idSolicitudVacaciones">
            </componente-tabla-expandible>
          </v-tab-item>
          <v-tab-item class="mb-3">
            <!------ Tabla de vacaciones validadas --------->
            <componente-tabla-expandible :elements="filteredValidadas"
                                         :call-reject="confirmarRechazo" :headers="headers"
                                         :loading="loading" key-table="solicitudesVacaciones.idSolicitudVacaciones">
            </componente-tabla-expandible>
          </v-tab-item>
          <v-tab-item class="mb-3">

            <!-----   Tabla de vacaciones disfrutadas   --------->
            <componente-tabla-expandible :elements="filteredDisfrutadas"
                                         :call-reject="confirmarRechazo" :headers="headers"
                                         :loading="loading" key-table="solicitudesVacaciones.idSolicitudVacaciones">
            </componente-tabla-expandible>
          </v-tab-item>
        </v-tabs-items>
  </div>
</template>
<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacionButtonStyle, mostrarSolicitudConfirmarOperacionConTextArea
} from "@/mixins/gestionAvisos";
import componenteTablaExpandible from "@/components/componenteTablaExpandible";

import ComponenteCabecera from "@/components/ComponenteCabecera"
import validations from "@/mixins/validations";

export default {
  name: 'ValidacionVacacionesRRHH',
  components:{
    componenteTablaExpandible,
    ComponenteCabecera
  },
 data () {
  return {
    validacionRRHH:{
      periodosVacaciones:{},
      solicitudesVacaciones:{},
    },
    disfrutadas:{
      periodosVacaciones:[],
      solicitudesVacaciones:{},

    },
    validadas: {
      periodosVacaciones:[],
      solicitudesVacaciones:{},
    },
    validacionPLandManager: {
      periodosVacaciones:[],
      solicitudesVacaciones: {},
    },

    tab: null,
    search: '',
    loading: false,
    descripcion: '',

    headers: [
      { text: this.$t('lCode'), value: 'solicitudesVacaciones.idCiaEmpleado', align: 'left', sortable: false, width:'5%',class: "headerTableColor"},
      { text: this.$t('lEmployee'), value: 'solicitudesVacaciones.empleado.nombre', cellClass: 'text-truncate truncate-config', align: 'left', sortable: false,width:'15%',class: "headerTableColor"},
      { text: this.$t('lJoiningDateVacationRequest'), value: 'solicitudesVacaciones.fechaAlta',align: 'left',width:'35%',class: "headerTableColor"},
      { text: this.$t('lNumPeriod'), value: 'periodosVacaciones',align: 'left',width:'20%',class: "headerTableColor"},
      { text: this.$t('lState'), value: 'solicitudesVacaciones.estadoVacaciones', align: 'left',width:'10%',class: "headerTableColor"},
      {value: 'actions', align: 'right', sortable: false, filterable: false,width:'5%',class: "headerTableColor" },
      { text: '', value: 'data-table-expand', align: 'left', sortable: false, filterable: false ,width:'10%',class: "headerTableColor"}
    ],

    rules: {val: validations,},
  }
},

methods: {
    filterSearchFunction(search) {
      this.search = search
    },
  getValidateByRRHH () {
    this.validacionRRHH = []
    this.loading =true
    vacacionesService.getSolicitudesVacacionesPendienteValidarRRHH()
        .then((response) => {
          this.validacionRRHH = response.data
          this.loading=false
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })

  },

  getVacacionesDisfrutadas(){
    this.disfrutadas=[]
    let idEstadoVacaciones = 18
    this.loading =true
    vacacionesService.getSolicitudVacacionesByIdEstadoVacaciones(idEstadoVacaciones)
        .then((response) => {
          this.disfrutadas = response.data
          this.loading =false
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
  },

  getVacacionesValdiadas(){
    this.validadas=[]
    let idEstadoVacaciones = 16
    this.loading =true
    vacacionesService.getSolicitudVacacionesByIdEstadoVacaciones(idEstadoVacaciones)
        .then((response) => {
          this.validadas = response.data
          this.loading =false
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
  },

  getSolicitudesVacacionesPendienteValidarPLManager(){
    this.validacionPLandManager=[]
    this.loading =true
    vacacionesService.getSolicitudesVacacionesPendienteValidarPLManager()
        .then((response) => {
          this.validacionPLandManager = response.data
          this.loading =false
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
  },

  confirmarValidate(item){
    mostrarSolicitudConfirmarOperacionButtonStyle('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationAccept'),
        this.$t('bCancel'),this.$t('bAccept'),
        'swal-button-cancel','swal-button-accept-primary').then((result) => {
      if (result.isConfirmed) {
        this.message = 'Procesando validación de vacaciones'
        vacacionesService.acceptValidationVacaction(item.solicitudesVacaciones.idSolicitudVacaciones,item ).then(() =>{
          this.getSolicitudesVacacionesPendienteValidarPLManager();
          this.getVacacionesValdiadas();
          this.getVacacionesDisfrutadas();
          this.getValidateByRRHH();
          gestionarAvisos('success',this.$t('tOkAlertVacationValidate'),this.$t('lOkAlertVacationValidate'))
        }).catch((error) => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      }
    })

  },

  confirmarRechazo(item){
      item.solicitudesVacaciones.idEstadoVacaciones = 15;
      mostrarSolicitudConfirmarOperacionConTextArea('question',this.$t('tHolidaysReject'),this.$t('lHolidaysValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'),
          this.$t('bCancel'),this.$t('bReject')).then((result) => {
        if (result.isConfirmed) {
          item.solicitudesVacaciones.descripcion = result.value;
          this.message = 'Procesando rechazo de vacaciones'
          vacacionesService.rejectValidationVacation(item.solicitudesVacaciones.idSolicitudVacaciones, item).then(() => {
            this.getSolicitudesVacacionesPendienteValidarPLManager();
            this.getVacacionesValdiadas();
            this.getVacacionesDisfrutadas();
            this.getValidateByRRHH();
            gestionarAvisos('success', this.$t('tOkAlertVacationReject'), this.$t('lOkAlertVacationReject'))
          }).catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
        }
      })

  },


},
computed: {
  pageTitle: function () {
    return this.$route.meta.title
  },
  filteredValidacionRRHH(){
    return this.validacionRRHH.filter((element) => {
        let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido
        return !this.search.toLowerCase().split(' ').some(
        p => !toSearch.toLowerCase().includes(p))

      })
  },
  filteredValidacionPLandManager(){
    return this.validacionPLandManager.filter((element) => {
        let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido

        return !this.search.toLowerCase().split(' ').some(
        p => !toSearch.toLowerCase().includes(p))

      })
  },
  filteredValidadas(){
    return this.validadas.filter((element) => {
        let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido

        return !this.search.toLowerCase().split(' ').some(
        p => !toSearch.toLowerCase().includes(p))

      })
  },
  filteredDisfrutadas(){
    return this.disfrutadas.filter((element) => {
        let toSearch = element.solicitudesVacaciones.empleado.nombre + element.solicitudesVacaciones.empleado.primerApellido + " " + element.solicitudesVacaciones.empleado.segundoApellido

        return !this.search.toLowerCase().split(' ').some(
        p => !toSearch.toLowerCase().includes(p))

      })
  },
},

created () {
  this.getValidateByRRHH()
  this.getVacacionesDisfrutadas()
  this.getVacacionesValdiadas()
  this.getSolicitudesVacacionesPendienteValidarPLManager()

  }
}

</script>
<style>



</style>

