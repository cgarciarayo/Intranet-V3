<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4">
        <v-card>

          <v-tabs v-model="tab" show-arrows>

            <v-tabs-slider></v-tabs-slider>
            <v-tab>Pendientes de validar por RRHH</v-tab>
            <v-tab>Pendientes de validar</v-tab>
            <v-tab>Validadas</v-tab>
            <v-tab>Disfrutadas</v-tab>

          </v-tabs>
          <v-tabs-items v-model="tab">
            <v-tab-item>

            <v-card-title>
              <v-text-field
                  v-model="search"
                  class="mr-6"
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
            >

              <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
              </template>

              <template v-slot:[`item.periodosVacaciones.fechaInicio`]="{item}">
                {{ new Date(item.periodosVacaciones[0].fechaInicio).toLocaleDateString()}}
                -
                {{ new Date(item.periodosVacaciones[0].fechaFin).toLocaleDateString()}}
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
                        @click="confirmarAceptacion(item)"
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
            </v-data-table>
            </v-tab-item>
            <v-tab-item>

<!--              Tabla de pendientes de validar-->

              <v-card-title>
                <v-text-field
                    v-model="search"
                    class="mr-6"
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
              >

                <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                  {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
                </template>

                <template v-slot:[`item.periodosVacaciones.fechaInicio`]="{item}">
                  {{ new Date(item.periodosVacaciones[0].fechaInicio).toLocaleDateString()}}
                  -
                  {{ new Date(item.periodosVacaciones[0].fechaFin).toLocaleDateString()}}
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
                          @click="confirmarAceptacion(item)"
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
              </v-data-table>
            </v-tab-item>
            <v-tab-item>

              <!--              Tabla de vacaciones validadas-->

              <v-card-title>
                <v-text-field
                    v-model="search"
                    class="mr-6"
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
              >

                <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                  {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
                </template>

                <template v-slot:[`item.periodosVacaciones.fechaInicio`]="{item}">
                  {{ new Date(item.periodosVacaciones[0].fechaInicio).toLocaleDateString()}}
                  -
                  {{ new Date(item.periodosVacaciones[0].fechaFin).toLocaleDateString()}}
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
              </v-data-table>
            </v-tab-item>
            <v-tab-item>

              <!--              Tabla de vacaciones disfrutadas-->

              <v-card-title>
                <v-text-field
                    v-model="search"
                    class="mr-6"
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
              >

                <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                  {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
                </template>

                <template v-slot:[`item.periodosVacaciones.fechaInicio`]="{item}">
                  {{ new Date(item.periodosVacaciones[0].fechaInicio).toLocaleDateString()}}
                  -
                  {{ new Date(item.periodosVacaciones[0].fechaFin).toLocaleDateString()}}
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
import {
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
  mostrarSolicitudConfirmarOperacionButtonStyle
} from "@/mixins/gestionAvisos";

export default {
  name: 'ValidacionVacacionesRRHH',
  components: {

  },
 data () {
  return {
    validacionRRHH: [],
    disfrutadas:[],
    validadas: [],
    validacionPLandManager: [],
    i: 0,
    tab: null,
    search: '',
    language: "es",
    loading: false,
    footerProps: {
      'items-per-page-text': this.$t('lRowsPerPage'),
      'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
    },
    headers: [
      { text: this.$t('lCode'), value: 'solicitudesVacaciones.empleado.idCiaEmpleado', align: 'left'},
      { text: this.$t('lEmployeeCompleteName'), value: 'solicitudesVacaciones.empleado.nombre'},
      { text: this.$t('lPeriod'), value: 'periodosVacaciones.fechaInicio'},
      { text: this.$t('lState'), value: 'solicitudesVacaciones.estadoVacaciones.estado', width: '30%', align: 'center' },
      { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '25%' }

    ],
    showCalendar: false,
  }
},

methods: {

  getValidateByRRHH () {
    this.validacionRRHH = []
    this.loading =true
    let idEstadoVacaciones = 12
    vacacionesService.getSolicitudVacacionesByIdEstadoVacaciones(idEstadoVacaciones)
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
          this.disfrutadas = response.data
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


  confirmarAceptacion(item){
    mostrarSolicitudConfirmarOperacionButtonStyle('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationAccept'),
        this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase(),
        'swal-button-cancel','swal-button-accept-primary').then((result) => {
      if (result.isConfirmed) {
        this.aceptarSolicitud(item)
      }
    })
  },
  aceptarSolicitud(item){
    console.log("aceptar")
    vacacionesService.acceptRequest(item.idSolicitud)
  },

  confirmarRechazo(item){
    mostrarSolicitudConfirmarOperacion('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationReject'),
        this.$t('bCancel').toUpperCase(),this.$t('bConfirm').toUpperCase()).then((result) => {
      if (result.isConfirmed) {
        this.rechazarSolicitud(item)
      }
    })
  },
  rechazarSolicitud(item){
    console.log("rechazar")
    vacacionesService.rejectRequest(item.idSolicitud)
  },

  showSuccessMessage (message) {
    this.$swal({
      icon: 'success',
      title: this.$t('tOkAlert'),
      text: message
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
<style scoped>

</style>

