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
                :expanded.sync="expanded"
                show-expand
                item-key="solicitudesVacaciones.idSolicitudVacaciones"
            >

              <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
              </template>
              <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                {{ new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString()}}
              </template>
              <template v-slot:[`item.periodosVacaciones.fechaInicio`]="{item}">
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
                        @click="rechazarVacaciones(item)"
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
              <template v-slot:item.solicitudesVacaciones.idSolicitudVacaciones="slotData">
                <div @click="clickColumn(slotData)">{{ slotData.item.solicitudesVacaciones.idSolicitudVacaciones }}</div>
              </template>
              <template v-slot:expanded-item="{ item }">
                <td :colspan="headers.length">
                  <div class="row">
                    <div class="col">
                      <h3>Periodos de Vacaciones</h3>
                      <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                        {{new Date(periodo.fechaInicio).toLocaleDateString()}} -  {{new Date(periodo.fechaFin).toLocaleDateString()}}
                      </div>
                    </div>

                  </div>
                </td>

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
                  :expanded.sync="expanded"
                  show-expand
                  item-key="solicitudesVacaciones.idSolicitudVacaciones"

              >

                <template v-slot:[`item.solicitudesVacaciones.empleado.nombre`]="{item}">
                  {{ item.solicitudesVacaciones.empleado.nombre}} {{ item.solicitudesVacaciones.empleado.primerApellido}} {{ item.solicitudesVacaciones.empleado.segundoApellido}}
                </template>

                <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                  {{ new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString()}}
                </template>

                <template v-slot:[`item.periodosVacaciones.fechaInicio`] = "{item}">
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
                          @click="rechazarVacaciones(item)"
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
                <template v-slot:item.solicitudesVacaciones.idSolicitudVacaciones="slotData">
                  <div @click="clickColumn(slotData)">{{ slotData.item.solicitudesVacaciones.idSolicitudVacaciones }}</div>
                </template>
                <template v-slot:expanded-item="{ item }">
                  <td :colspan="headers.length">
                  <div class="row">
                    <div class="col">
                      <h3>Periodos de Vacaciones</h3>
                      <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                        {{new Date(periodo.fechaInicio).toLocaleDateString()}} -  {{new Date(periodo.fechaFin).toLocaleDateString()}}
                      </div>
                    </div>

                   </div>
                  </td>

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

                <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                  {{ new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString()}}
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
                          @click="rechazarVacaciones(item)"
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

                <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                  {{ new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString()}}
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
                          @click="rechazarVacaciones(item)"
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

<!--          Modal para rechazar solicitudes de vacaciones-->
          <v-dialog v-model="dialogRechazarVacaciones" persistent max-width="50%">
            <v-form ref="form">
              <v-card tile>
                <v-card-title>
                  <span class="headline ml-2 mt-2">{{ 'Rechazar Vacaciones' }}</span>
                </v-card-title>
                <v-card-text>
                  <v-container>
                    <v-row>
                      <v-col cols="12">
                        <v-textarea
                            v-model="editedItem.descripcion"
                            :rules="[rules.val.required,rules.maxLength300]"
                        >
                          <template v-slot:label>
                            <div>
                              Motivo del Rechazo
                            </div>
                          </template>
                        </v-textarea>
                      </v-col>
                    </v-row>
                    <v-row>
                      <v-col class= "text-center pa-3 e red--text" >
                        *Este campo no puede estar vacío
                      </v-col>
                    </v-row>

                  </v-container>
                </v-card-text>
                <v-card-actions>

                  <v-spacer></v-spacer>
                  <v-btn color="secondary" @click="dialogRechazarVacaciones = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="confirmarRechazo(editedItem)">{{ $t('bSave') }}</v-btn>
                  <v-spacer></v-spacer>

                </v-card-actions>

              </v-card>
            </v-form>
          </v-dialog>
      </v-card>
      </v-card>
    </div>
  </div>
</template>
<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
  mostrarSolicitudConfirmarOperacionButtonStyle
} from "@/mixins/gestionAvisos";
import validations from "@/mixins/validations";

export default {
  name: 'ValidacionVacacionesRRHH',
  components: {

  },
 data () {
  return {
    validacionRRHH:{
      periodosVacaciones:{},
      solicitudesVacaciones:{

      },
      empleado:[],
    },
    disfrutadas:{
      periodosVacaciones:[],
      solicitudesVacaciones:{

      },
      empleado:[],
    },
    validadas: {
      periodosVacaciones:[],
      solicitudesVacaciones:{

      },
      empleado:[],
    },
    validacionPLandManager: {
      periodosVacaciones:[],
      solicitudesVacaciones: {
      },
      empleado:[],
    },

    editedItem:{},
    expanded: [],
    tab: null,
    search: '',
    language: "es",
    loading: false,
    dialogRechazarVacaciones: false,
    descripcion: '',

    footerProps: {
      'items-per-page-text': this.$t('lRowsPerPage'),
      'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
    },
    headers: [
      { text: this.$t('lCode'), value: 'solicitudesVacaciones.idCiaEmpleado', align: 'left'},
      { text: this.$t('lEmployeeCompleteName'), value: 'empleado.nombre',align: 'left'},
      { text: this.$t('lJoiningDateVacationRequest'), value: 'solicitudesVacaciones.fechaAlta',align: 'center'},
      { text: this.$t('lNumPeriod'), value: 'periodosVacaciones.fechaInicio',align: 'center', width: '15%'},
      { text: this.$t('lState'), value: 'solicitudesVacaciones.estadoVacaciones.estado', width: '20%', align: 'center' },
      { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '25%' },
      { text: '', value: 'data-table-expand', align: 'center', sortable: false, filterable: false }
    ],
    showCalendar: false,
    rules: {
      val: validations,

      maxLength300: value => {
        return (!value || (value) && (value.trim().length <= 300)) || this.$t('lMaxLengthDefault')
      },

    },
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
    empleadosService.getEmployeesByIdCia(this.validacionRRHH.solicitudesVacaciones.idCiaEmpleado)
        .then((response) => {
          this.validacionRRHH.empleado = response.data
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
    empleadosService.getEmployeesByIdCia(this.disfrutadas.solicitudesVacaciones.idCiaEmpleado)
        .then((response) => {
          this.disfrutadas.empleado = response.data
          this.loading=false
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
    empleadosService.getEmployeesByIdCia(this.validadas.solicitudesVacaciones.idCiaEmpleado)
        .then((response) => {
          this.validadas.empleado = response.data
          this.loading=false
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
    empleadosService.getEmployeesByIdCia(this.validacionPLandManager.solicitudesVacaciones.idCiaEmpleado)
        .then((response) => {
          this.validacionPLandManager.empleado = response.data
          this.loading=false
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
  rechazarVacaciones(item){
    this.editedItem = Object.assign({}, item)
    this.dialogRechazarVacaciones = true
  },

  confirmarRechazo(item){
    if(this.validate()) {
      item.solicitudesVacaciones.idEstadoVacaciones = 15;
      item.solicitudesVacaciones.descripcion = item.descripcion;
      this.dialogRechazarVacaciones = false
      mostrarSolicitudConfirmarOperacion('question', this.$t('tHolidaysValidation'), this.$t('lHolidaysValidationReject'),
          this.$t('bCancel').toUpperCase(), this.$t('bConfirm').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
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
      this.clearValidations();
    }

  },

  validate() {
    return this.$refs.form.validate()
  },
  clearValidations() {
    if (this.$refs.form) {
      return this.$refs.form.reset()
    }
  },

  clickColumn(slotData) {
    const indexRow = slotData.index;
    const indexExpanded = this.expanded.findIndex(i => i === slotData.item);
    if (indexExpanded > -1) {
      this.expanded.splice(indexExpanded, 1)
    } else {
      this.expanded.push(slotData.item);
    }
  }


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

