<template>
  <div>

    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />

    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4">
        <v-card>

          <v-tabs v-model="tab" show-arrows>

            <v-tabs-slider></v-tabs-slider>
            <v-tab>{{$t('tHolidaysValidationPendingRRHH')}}</v-tab>
            <v-tab>{{$t('tHolidaysPendingValidation')}}</v-tab>
            <v-tab>{{$t('lValidated')}}</v-tab>
            <v-tab>{{$t('lEnjoyed')}}</v-tab>

          </v-tabs>
          <v-tabs-items v-model="tab">
            <v-tab-item>

            <v-card-title >
              <v-text-field
                  class="text-field-class mr-6"
                  outlined
                  v-model="search"
                  append-icon="mdi-magnify"
                  :label="$t('lFilter')"
                  single-line
                  hide-details
              ></v-text-field>
              <v-spacer></v-spacer>
              <v-spacer></v-spacer>
            </v-card-title>

            <v-data-table
                :headers="headers"
                :items="validacionRRHH"
                :search="search"
                :loading="loading"
                :loading-text="$t('lLoading')"
                :no-reults="this.validacionRRHH.length===0"
                :no-data-text="this.$t('tNoDataAvailable')"
                sort-by="fechaAlta"
                :footer-props="footerProps"
                show-expand
                item-key="solicitudesVacaciones.idSolicitudVacaciones"
            >

              <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
              </template>

              <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                {{ new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString($t('lDateStringFormat').toString())}}
              </template>

              <template v-slot:[`item.periodosVacaciones`]="{item}">
                {{ item.periodosVacaciones.length}}
              </template>

              <template v-slot:[`item.solicitudesVacaciones.estadoVacaciones.estado`]="{item}">
                <v-tooltip top>
                  <template v-slot:activator="{ on, attrs }">
                    <v-chip class="ma-2"
                            color="primary"
                            v-bind="attrs"
                            v-on="on"
                    >
                      {{item.solicitudesVacaciones.estadoVacaciones.estado}}
                    </v-chip>
                  </template>
                  <span>{{item.solicitudesVacaciones.estadoVacaciones.descripcion}}</span>
                </v-tooltip>
              </template>

              <template v-slot:[`item.actions`]="{ item }">
                <v-tooltip top>
                  <template v-slot:activator="{ on, attrs }">
                    <v-btn
                        right
                        hide-details
                        color="primary"
                        @click="confirmarValidate(item)"
                    ><v-icon
                        color="white"
                        class="mr-2"
                        v-bind="attrs"
                        v-on="on"
                    >
                      mdi-check
                    </v-icon>{{ $t('tValidate') }}
                    </v-btn>
                  </template>
                  <span>{{ $t('tValidate') }}</span>
                </v-tooltip>
                <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                    <v-btn
                        right
                        hide-details
                        color="error"
                        @click="confirmarRechazo(item)"
                    ><v-icon
                        color="white"
                        class="mr-2"
                        v-bind="attrs"
                        v-on="on"
                    >
                      mdi-block-helper
                    </v-icon>{{ $t('tReject') }}
                    </v-btn>
                  </template>
                    <span>{{ $t('tReject') }}</span>
                </v-tooltip>
              </template>

              <template v-slot:expanded-item="{ item }">
                <td :colspan="headers.length">
                  <div class="row">
                    <div class="col m1" >
                      <h3>{{ $t('lVacationPeriods') }}</h3>
                      <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                        {{new Date(periodo.fechaInicio).toLocaleDateString($t('lDateStringFormat').toString())}} -  {{new Date(periodo.fechaFin).toLocaleDateString($t('lDateStringFormat').toString())}}
                      </div>
                    </div>
                      <div class="col m1">
                        <h3>{{ $t('lVacationTotalDays') }}</h3>
                       <div>{{item.solicitudesVacaciones.diasPresenteConsumidos}}</div>
                      </div>
                    <div class="col m1"></div>
                    <div class="col m1"></div>
                    <div class="col m1"></div>
                  </div>
                </td>
              </template>

            </v-data-table>
            </v-tab-item>
            <v-tab-item>

            <!-------  Tabla de pendientes de validar ------------>

              <v-card-title>
                <v-text-field
                    class="text-field-class mr-6"
                    outlined
                    v-model="search"
                    append-icon="mdi-magnify"
                    :label="$t('lFilter')"
                    single-line
                    hide-details
                ></v-text-field>
                <v-spacer></v-spacer>
                <v-spacer></v-spacer>
              </v-card-title>

              <v-data-table
                  :headers="headers"
                  :items="validacionPLandManager"
                  :search="search"
                  :loading="loading"
                  :loading-text="$t('lLoading')"
                  :no-reults="this.validacionPLandManager.length===0"
                  :no-data-text="this.$t('tNoDataAvailable')"
                  sort-by="fechaAlta"
                  :footer-props="footerProps"
                  show-expand
                  item-key="solicitudesVacaciones.idSolicitudVacaciones"
              >
                <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                  {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
                </template>

                <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                  {{ new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString($t('lDateStringFormat').toString())}}
                </template>

                <template v-slot:[`item.periodosVacaciones`] = "{item}">
                      {{ item.periodosVacaciones.length}}
                </template>

                <template v-slot:[`item.solicitudesVacaciones.estadoVacaciones.estado`]="{item}">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-chip class="ma-2"
                              color="primary"
                              v-bind="attrs"
                              v-on="on"
                      >
                        {{item.solicitudesVacaciones.estadoVacaciones.estado}}
                      </v-chip>
                    </template>
                    <span>{{item.solicitudesVacaciones.estadoVacaciones.descripcion}}</span>
                  </v-tooltip>
                </template>

                <template v-slot:[`item.actions`]="{ item }">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-btn
                          right
                          hide-details
                          color="primary"
                          @click="confirmarValidate(item)"
                      ><v-icon
                          color="white"
                          class="mr-2"
                          v-bind="attrs"
                          v-on="on"
                      >
                        mdi-check
                      </v-icon>{{ $t('tValidate') }}
                      </v-btn>
                    </template>
                    <span>{{ $t('tValidate') }}</span>
                  </v-tooltip>
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-btn
                          right
                          hide-details
                          color="error"
                          @click="confirmarRechazo(item)"
                      ><v-icon
                          color="white"
                          class="mr-2"
                          v-bind="attrs"
                          v-on="on"
                      >
                        mdi-block-helper
                      </v-icon>{{ $t('tReject') }}
                      </v-btn>
                    </template>
                    <span>{{ $t('tReject') }}</span>
                  </v-tooltip>
                </template>

                <template v-slot:expanded-item="{ item }">
                  <td :colspan="headers.length">
                  <div class="row">
                    <div class="col">
                      <h3>{{ $t('lVacationPeriods') }}</h3>
                      <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                        {{new Date(periodo.fechaInicio).toLocaleDateString($t('lDateStringFormat').toString())}} -  {{new Date(periodo.fechaFin).toLocaleDateString($t('lDateStringFormat').toString())}}
                      </div>
                    </div>
                    <div class="col m1">
                      <h3>{{ $t('lVacationTotalDays') }}</h3>
                      <div>{{item.solicitudesVacaciones.diasPresenteConsumidos}}</div>
                    </div>
                    <div class="col m1"></div>
                    <div class="col m1"></div>
                    <div class="col m1"></div>
                   </div>
                  </td>
                </template>

              </v-data-table>
            </v-tab-item>
            <v-tab-item>

              <!------ Tabla de vacaciones validadas --------->

              <v-card-title>
                <v-text-field
                    class="text-field-class mr-6"
                    outlined
                    v-model="search"
                    append-icon="mdi-magnify"
                    :label="$t('lFilter')"
                    single-line
                    hide-details
                ></v-text-field>
                <v-spacer></v-spacer>
                <v-spacer></v-spacer>
              </v-card-title>

              <v-data-table
                  :headers="headers"
                  :items="validadas"
                  :search="search"
                  :loading="loading"
                  :loading-text="$t('lLoading')"
                  :no-reults="this.validadas.length===0"
                  :no-data-text="this.$t('tNoDataAvailable')"
                  sort-by="fechaAlta"
                  :footer-props="footerProps"
                  show-expand
                  item-key="solicitudesVacaciones.idSolicitudVacaciones"
              >

                <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                  {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
                </template>

                <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                  {{ new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString($t('lDateStringFormat').toString())}}
                </template>

                <template v-slot:[`item.periodosVacaciones`]="{item}">
                  {{ item.periodosVacaciones.length}}
                </template>

                <template v-slot:[`item.solicitudesVacaciones.estadoVacaciones.estado`]="{item}">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-chip class="ma-2"
                              color="primary"
                              v-bind="attrs"
                              v-on="on"
                      >
                        {{item.solicitudesVacaciones.estadoVacaciones.estado}}
                      </v-chip>
                    </template>
                    <span>{{item.solicitudesVacaciones.estadoVacaciones.descripcion}}</span>
                  </v-tooltip>
                </template>

                <template v-slot:[`item.actions`]="{ item }">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-btn
                          right
                          hide-details
                          color="error"
                          @click="confirmarRechazo(item)"
                      ><v-icon
                          color="white"
                          class="mr-2"
                          v-bind="attrs"
                          v-on="on"
                      >
                        mdi-block-helper
                      </v-icon>{{ $t('tReject') }}
                      </v-btn>
                    </template>
                    <span>{{ $t('tReject') }}</span>
                  </v-tooltip>
                </template>

                <template v-slot:expanded-item="{ item }">
                  <td :colspan="headers.length">
                    <div class="row">
                      <div class="col">
                        <h3>{{ $t('lVacationPeriods') }}</h3>
                        <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                          {{new Date(periodo.fechaInicio).toLocaleDateString($t('lDateStringFormat').toString())}} -  {{new Date(periodo.fechaFin).toLocaleDateString($t('lDateStringFormat').toString())}}
                        </div>
                      </div>
                      <div class="col m1">
                        <h3>{{ $t('lVacationTotalDays') }}</h3>
                        <div>{{item.solicitudesVacaciones.diasPresenteConsumidos}}</div>
                      </div>
                      <div class="col m1"></div>
                      <div class="col m1"></div>
                      <div class="col m1"></div>
                    </div>
                  </td>
                </template>

              </v-data-table>
            </v-tab-item>
            <v-tab-item>

              <!-----   Tabla de vacaciones disfrutadas   --------->

              <v-card-title>
                <v-text-field
                    class="text-field-class mr-6"
                    outlined
                    v-model="search"
                    append-icon="mdi-magnify"
                    :label="$t('lFilter')"
                    single-line
                    hide-details
                ></v-text-field>
                <v-spacer></v-spacer>
                <v-spacer></v-spacer>
              </v-card-title>
              <v-data-table
                  :headers="headers"
                  :items="disfrutadas"
                  :search="search"
                  :loading="loading"
                  :loading-text="$t('lLoading')"
                  :no-reults="this.disfrutadas.length===0"
                  :no-data-text="this.$t('tNoDataAvailable')"
                  sort-by="fechaAlta"
                  :footer-props="footerProps"
                  show-expand
                  item-key="solicitudesVacaciones.idSolicitudVacaciones"
              >

                <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                  {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
                </template>

                <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                  {{ new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString($t('lDateStringFormat').toString())}}
                </template>

                <template v-slot:[`item.periodosVacaciones`]="{item}">
                  {{ item.periodosVacaciones.length}}
                </template>

                <template v-slot:[`item.solicitudesVacaciones.estadoVacaciones.estado`]="{item}">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-chip class="ma-2"
                              color="primary"
                              v-bind="attrs"
                              v-on="on"
                      >
                        {{item.solicitudesVacaciones.estadoVacaciones.estado}}
                      </v-chip>
                    </template>
                    <span>{{item.solicitudesVacaciones.estadoVacaciones.descripcion}}</span>
                  </v-tooltip>
                </template>
                <template v-slot:[`item.actions`]="{ item }">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-btn
                          right
                          hide-details
                          color="error"
                          @click="confirmarRechazo(item)"
                      ><v-icon
                          color="white"
                          class="mr-2"
                          v-bind="attrs"
                          v-on="on"
                      >
                        mdi-block-helper
                      </v-icon>{{ $t('tReject') }}
                      </v-btn>
                    </template>
                    <span>{{ $t('tReject') }}</span>
                  </v-tooltip>
                </template>

                <template v-slot:expanded-item="{ item }">
                  <td :colspan="headers.length">
                    <div class="row">
                      <div class="col">
                        <h3>{{ $t('lVacationPeriods') }}</h3>
                        <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                          {{new Date(periodo.fechaInicio).toLocaleDateString($t('lDateStringFormat').toString())}} -  {{new Date(periodo.fechaFin).toLocaleDateString($t('lDateStringFormat').toString())}}
                        </div>
                      </div>
                      <div class="col m1">
                        <h3>{{ $t('lVacationTotalDays') }}</h3>
                        <div>{{item.solicitudesVacaciones.diasPresenteConsumidos}}</div>
                      </div>
                      <div class="col m1"></div>
                      <div class="col m1"></div>
                      <div class="col m1"></div>
                    </div>
                  </td>
                </template>
              </v-data-table>
            </v-tab-item>
          </v-tabs-items>

      </v-card>
      </v-card>
    </div>
  </div>
</template>
<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import LoadSpinner from "@/components/LoadSpinner"
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacionButtonStyle, mostrarSolicitudConfirmarOperacionConTextArea
} from "@/mixins/gestionAvisos";

import validations from "@/mixins/validations";

export default {
  name: 'ValidacionVacacionesRRHH',
  components: {
    LoadSpinner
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
    dialogLoadSpinner: false,
    message: null,
    progressColor: 'blue',

    footerProps: {
      'items-per-page-text': this.$t('lRowsPerPage'),
      'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
    },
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
        this.dialogLoadSpinner = true
        this.message = 'Procesando validación de vacaciones'
        vacacionesService.acceptValidationVacaction(item.solicitudesVacaciones.idSolicitudVacaciones,item ).then(() =>{
          this.getSolicitudesVacacionesPendienteValidarPLManager();
          this.getVacacionesValdiadas();
          this.getVacacionesDisfrutadas();
          this.getValidateByRRHH();
          gestionarAvisos('success',this.$t('tOkAlertVacationValidate'),this.$t('lOkAlertVacationValidate'))
          this.dialogLoadSpinner = false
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
          this.dialogLoadSpinner = true
          this.message = 'Procesando rechazo de vacaciones'
          vacacionesService.rejectValidationVacation(item.solicitudesVacaciones.idSolicitudVacaciones, item).then(() => {
            this.getSolicitudesVacacionesPendienteValidarPLManager();
            this.getVacacionesValdiadas();
            this.getVacacionesDisfrutadas();
            this.getValidateByRRHH();
            gestionarAvisos('success', this.$t('tOkAlertVacationReject'), this.$t('lOkAlertVacationReject'))
            this.dialogLoadSpinner = false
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

