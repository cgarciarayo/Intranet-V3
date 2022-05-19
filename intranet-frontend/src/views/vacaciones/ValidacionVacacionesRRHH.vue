<template>
  <div>
    <v-card elevation="0" color="background3" class="rounded-xl pa-5 mb-10">
      <v-row class=" px-5">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-row class=" px-5">
        <v-text-field
            class="text-field-class mr-6"
            outlined
            v-model="search"
            append-icon="mdi-magnify"
            :label="$t('lFilter')"
            single-line
            hide-details
        ></v-text-field>
      </v-row>
    </v-card>
    <v-card elevation="0" color="background3" class="rounded-xl pa-5">
        <v-tabs v-model="tab" show-arrows>
          <v-tabs-slider></v-tabs-slider>
          <v-tab>{{$t('tHolidaysValidationPendingRRHH')}}</v-tab>
          <v-tab>{{$t('tHolidaysPendingValidation')}}</v-tab>
          <v-tab>{{$t('lValidated')}}</v-tab>
          <v-tab>{{$t('lEnjoyed')}}</v-tab>
        </v-tabs>
        <v-tabs-items v-model="tab">
          <v-tab-item>
            <componente-tabla-expandible :elements="validacionRRHH" :call-accept="confirmarValidate"
                                         :call-reject="confirmarRechazo" :headers="headers" :search="search" :loading="loading">
            </componente-tabla-expandible>

          </v-tab-item>
          <v-tab-item>
          <!-------  Tabla de pendientes de validar ------------>
            <componente-tabla-expandible :elements="validacionPLandManager" :call-accept="confirmarValidate"
                                         :call-reject="confirmarRechazo" :headers="headers" :search="search" :loading="loading">
            </componente-tabla-expandible>
          </v-tab-item>
          <v-tab-item>
            <!------ Tabla de vacaciones validadas --------->
            <componente-tabla-expandible :elements="validadas"
                                         :call-reject="confirmarRechazo" :headers="headers" :search="search" :loading="loading">
            </componente-tabla-expandible>
          </v-tab-item>
          <v-tab-item>

            <!-----   Tabla de vacaciones disfrutadas   --------->
            <componente-tabla-expandible :elements="disfrutadas"
                                         :call-reject="confirmarRechazo" :headers="headers" :search="search" :loading="loading">
            </componente-tabla-expandible>
          </v-tab-item>
        </v-tabs-items>
    </v-card>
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

import validations from "@/mixins/validations";

export default {
  name: 'ValidacionVacacionesRRHH',
  components:{
    componenteTablaExpandible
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
      { text: this.$t('lCode'), value: 'solicitudesVacaciones.idCiaEmpleado', align: 'left', sortable: false},
      { text: this.$t('lEmployee'), value: 'solicitudesVacaciones.empleado.nombre',align: 'left', sortable: false},
      { text: this.$t('lJoiningDateVacationRequest'), value: 'solicitudesVacaciones.fechaAlta',align: 'center'},
      { text: this.$t('lNumPeriod'), value: 'periodosVacaciones',align: 'center', width: '15%'},
      { text: this.$t('lState'), value: 'solicitudesVacaciones.estadoVacaciones.estado', width: '20%', align: 'center' },
      { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '25%' },
      { text: '', value: 'data-table-expand', align: 'center', sortable: false, filterable: false }
    ],

    rules: {val: validations,},
  }
},

methods: {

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
        this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase(),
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
          this.$t('bCancel').toUpperCase(),this.$t('bReject').toUpperCase()).then((result) => {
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
  }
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

