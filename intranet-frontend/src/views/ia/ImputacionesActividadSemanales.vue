<template>
  <div id="ImputacionesActividadSemanal">
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        @close="closeDialog"
        :icon="icon"
        :persistent="isPersistent"
    >

    </dialog-avisos>
    <v-card color="background3" class="rounded-xl card-consultas pa-5 mb-10" elevation="0">
      <v-row class=" pl-7">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-card-subtitle>
        <v-card-subtitle class="pa-0 ma-0">
          <v-row>
            <v-col cols="auto" class="ml-4">
              <span style="background-color:#026FC1; padding-right:19px; margin-right:5px"></span>
              <label>{{this.$t('lDayFuture')}}</label>
            </v-col>
            <v-col cols="auto" class="ml-4">
              <span style="background-color:#F5207C; padding-right:19px; margin-right:5px"></span>
              <label>{{this.$t('lDayFestive')}}</label>
            </v-col>
            <v-col cols="auto" class="ml-4">
              <span style="background-color:#F3F7FB; padding-right:19px; margin-right:5px"></span>
              <label>{{this.$t('lWorkingScheduleReduced')}}</label>
            </v-col>
            <v-col cols="auto" class="ml-4">
              <span style="background-color:#132737; padding-right:19px; margin-right:5px"></span>
              <label>{{this.$t('lWorkingScheduleIntensive')}}</label>
            </v-col>
          </v-row>
        </v-card-subtitle>
      </v-card-subtitle>
    </v-card>
    <v-card color="background3" class="rounded-xl card-consultas pa-5 mb-10" elevation="0" v-if="iaRechazada">
      <v-card-title class="mx-0 px-0">
        <v-col class="mx-0 px-0" cols="auto"><h3>{{ $t('lActivityAllocationRejected') }}</h3></v-col>
      </v-card-title>
      <v-spacer></v-spacer>
      <v-row class="mb-2">
        <v-col cols="12" sm="2">
          <span class=" font-weight-bold">{{ $t('lEstadoIAs') }}: </span>
        </v-col>
        <v-col cols="12" sm="2">
          <span class="green--text font-weight-bold">{{ $t('lAllocationValidated') }}</span>
        </v-col>
        <v-col cols="12" sm="2">
          <span  class="red--text font-weight-bold">{{ $t('lAllocationRejected') }}</span>
        </v-col>
        <v-col cols="12" sm="3">
          <span  class="font-weight-bold">{{ $t('lAllocationCompleted') }}</span>
        </v-col>
        <v-col cols="12" sm="3" align="right">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" :disabled="saveButtonRechazada" @click="saveIARechazada">
                <v-icon>mdi-content-save-outline</v-icon>
              </v-btn>
            </template>
            <span>{{this.$t('bSave')}}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" @click="addRowRechazada()">
                <v-icon>mdi-plus</v-icon>
              </v-btn>
            </template>
            <span>{{this.$t('bAddRow')}}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" @click="removeRowRechazada()">
                <v-icon>mdi-trash-can</v-icon>
              </v-btn>
            </template>
            <span>{{this.$t('bDeleteRow')}}</span>
          </v-tooltip>
        </v-col>
      </v-row>
      <tabla-imputacion-ias
          :rows="rowsRechazada"
          :headers="headers"
          :periodo="fechasAnterior"
          @delete-rows="deleteRowsRechazada"
          :proyecto-original="proyecto0"
          :user="user"
          :calendario="calendario"
          :periodo-inicial="fechasAnterior[0]"
          :periodo-final="fechasAnterior[6]"
          :fechas-actual="fechasActual"
          ref="tablaImputaciones"
          @save-button="(disabled) => this.saveButtonRechazada = disabled"
          @rows-beginning="(value) => this.rowsRechazada = value"
      ></tabla-imputacion-ias>
      <v-row>
        <v-col cols="auto" class="mt-6"><span class="font-weight-bold">{{$t('tNote')}}: </span>{{ $t('tMessageIA') }}</v-col>
      </v-row>
    </v-card>
    <v-card color="background3" class="rounded-xl card-consultas pa-5 pb-16 mb-10" elevation="0">
      <v-card-title>
        <h3>{{ this.user.idCiaEmpleado }} - {{ this.user.nombre }} {{ this.user.primerApellido }} {{ this.user.segundoApellido }}</h3>
      </v-card-title>
      <v-card-text>
        <v-row class="pa-2 mt-1">
          <v-icon color="#026FC1">mdi-wifi-alert</v-icon>
          <p class="ml-5 mb-0">{{ $t('lEstadoIAs') }}: </p>
          <p class="ml-2 mb-0 color-pendiente" v-if="estadoIA==='Pendiente'">{{ estadoIA }}</p>
          <p class="ml-2 mb-0 color-completada" v-else>{{ estadoIA }}</p>
        </v-row>
        <v-row class="pa-2 mt-1">
          <v-icon color="#026FC1">mdi-calendar-multiselect</v-icon>
          <p class="ml-5 mb-0">{{ $t('lPeriod') }}: </p>
          <p class="ml-5 mb-0">{{getPeriodo()}}
          </p>
        </v-row>
        <v-row>
          <v-col cols="12" sm="2">
            <!--          Filtro por fecha inicio desde-->
            <!--<v-menu class="px-4 ma-4" v-model="calendarInitialDate" ref="menuStartDateEnd" :close-on-content-click="false"
                    min-width="auto" transition="scale-transition" offset-y>
              <template v-slot:activator="{ on, attrs }">
                <v-text-field outlined class="text-field-class" append-icon="mdi-calendar-month-outline"
                              :value="initialDate" readonly :label="$t('lStartDate')"
                              v-bind="attrs" v-on="on">
                </v-text-field>
              </template>
              <v-date-picker
                  @input="calendarInitialDate=false"
                  v-model="initialDate"
                  :min="finalDate"
                  width="300"
                  locale="es-ES">
              </v-date-picker>
            </v-menu> -->
          </v-col>
          <v-col cols="12" sm="2">
            <!--          Filtro por fecha inicio desde-->
            <!--  <v-menu class="px-4 ma-4" v-model="calendarFinalDate" ref="menuStartDateEnd" :close-on-content-click="false"
                      min-width="auto" transition="scale-transition" offset-y>
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field outlined class="text-field-class" append-icon="mdi-calendar-month-outline"
                                :value="finalDate" readonly :label="$t('lEndDate')"
                                v-bind="attrs" v-on="on">
                  </v-text-field>
                </template>
                <v-date-picker
                    @input="calendarFinalDate=false"
                    v-model="finalDate"
                    :max="initialDate"
                    width="300"
                    locale="es-ES">
                </v-date-picker>
              </v-menu> -->
          </v-col>
          <v-col cols="12" sm="8" align="right">
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" :disabled="saveButton" @click="saveIA()">
                  <v-icon>mdi-content-save-outline</v-icon>
                </v-btn>
              </template>
              <span>{{this.$t('bSave')}}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" @click="addRow()">
                  <v-icon>mdi-plus</v-icon>
                </v-btn>
              </template>
              <span>{{this.$t('bAddRow')}}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" v-show="pastWeekButton"
                       @click="pastWeekIA(false)">
                  <v-icon>mdi-subdirectory-arrow-left</v-icon>
                </v-btn>
              </template>
              <span>{{this.$t('bPreviousWeek')}}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" v-show="currentWeekButton"
                       @click="pastWeekIA(true)">
                  <v-icon>mdi-subdirectory-arrow-right</v-icon>
                </v-btn>
              </template>
              <span>{{this.$t('bCurrentWeek')}}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" @click="removeRow()">
                  <v-icon>mdi-trash-can</v-icon>
                </v-btn>
              </template>
              <span>{{this.$t('bDeleteRow')}}</span>
            </v-tooltip>
          </v-col>
        </v-row>
      </v-card-text>
      <tabla-imputacion-ias
          :rows="rows"
          :headers="headers"
          :periodo-inicial="fechasActual[0]"
          :periodo-final="fechasActual[6]"
          @delete-rows="deleteRows"
          :proyecto-original="proyecto0"
          :user="user"
          :calendario="calendario"
          :fechas-actual="fechasActual"
          :fechas-anterior="fechasAnterior"
          ref="tablaImputaciones"
          @save-button="(disabled) => this.saveButton = disabled"
          @rows-beginning="(value) => this.rows = value"
          @update-rows="(value) => this.rowsAux = value"
      >
      </tabla-imputacion-ias>
    </v-card>
  </div>
</template>

<script>

import {gestionarAvisos, mostrarSolicitudConfirmarOperacion, mostrarSolicitudConfirmarOperacionDeny} from "@/mixins/gestionAvisos"
import {proyectoService} from "@/services/proyectos/proyecto.service"
import {tipoActividadService} from "@/services/mantenimiento/tipoActividades.service"
import {calendarioService} from "@/services/mantenimiento/calendario.service"
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service"
import tablaImputacionIas from "@/components/TablaImputacionIas"
import Avisos from "@/components/Avisos/Dialog.vue"
import DialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: 'imputacionActividadSemanal',
  beforeRouteLeave (to, from, next) {
    if (!this.rowsEquals(this.rows, this.rowsBeginning)) {

      this.titleAviso = this.$t('tSaveChanges')
      this.stringAviso = this.$t('lSaveChanges')
      this.buttonYesOrNo = true
      this.icon = 'question'

      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              let p1 = new Promise((resolve, reject) => {
                resolve(this.saveIA())
              });
              p1.then(value => {
                if (value) {
                  console.log('se cumple')
                  next()
                }else{
                  console.log('no se cumple')
                }
              })
            } else if (result.isDenied) {
              next()
            } else if (result.isDismissed) {
              next(false)
            }
          })

      //Recoger los datos del hijo aqui



      /*mostrarSolicitudConfirmarOperacionDeny('question',this.$t('tSaveChanges'),this.$t('lSaveChanges')
          ,this.$t('bYes'),this.$t('bNo')).then((result) => {
            console.log(result)
            if (result.isConfirmed) {
              let p1 = new Promise((resolve, reject) => {
              resolve(this.saveIA())
            });
            p1.then(value => {
              if (value) {
                next()
              }
            })
        } else if (result.isDenied) {
          next()
        } else if (result.isDismissed) {
          next(false)
        }
      })*/
    }
    else if (!this.rowsEquals(this.rowsRechazada, this.rowsRechazadaBeginning)) {
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          let p1 = new Promise((resolve, reject) => {
            resolve(this.saveIARechazadaLeave())
          });
          p1.then(value => {
            if (value) {
              next()
            }
          })
        } else if (result.isDenied) {
          next()
        } else if (result.isDismissed) {
          next(false)
        }
      })
    }
    else {
      next()
    }
  },
  components: {
    DialogAvisos,
    tablaImputacionIas,
  },
  data () {
    return {
      isPersistent: false,
      titleAviso: '',
      stringAviso: '',
      buttonYesOrNo: false,
      icon:'',
      result: null,
      estadoIA: '',
      initialDate:'',
      calendarInitialDate:false,
      finalDate:'',
      calendarFinalDate:false,
      headers: [
        { text: this.$t('lCode'), value: 'idProyecto', sortable: false, align: 'start', width: '8%', class: 'headerTableColor'},
        { text: this.$t('hProjectName'), value: 'nombre', align: 'start', sortable: false, filterable: false, width: '17%', class: 'headerTableColor'},
        { text: this.$t('lActivity'), value: 'actividad', align: 'start', sortable: false, width: '25%', class: 'headerTableColor' },
        { text: this.$t('lDaysOfWeek'), value: 'dias', sortable: false, width: '50%', align: 'start', class: 'headerTableColor' },
      ],
      rows: [],
      rowsAux: [],
      rowsBeginning: [],
      rowsRechazada: [],
      rowsRechazadaBeginning: [],
      user: {},
      iaRechazada: false,
      deleteEnabled: false,
      deleteEnabledRechazada: false,
      proyecto0: {},
      calendario: null,
      fechas: [],
      fechasAnterior: [],
      fechasActual: [],
      pastWeekButton: new Date().getDay() === 1 || new Date().getDay() === 2,
      currentWeekButton: false,
      currentWeek: true,
      imputationData:{},
      imputacionActividad: {},
      imputaciones: [],
      monthNames: ["enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
      ],
      alertSaveIA: false,
      alertSaveIARechazada: false,
      alertHorasSaveIA: false,
      rowsToDelete:[],
      rowsToDeleteRechazada:[],
      periodoSemanal:[],
      truerow:false,
      proyectoAuxiliar: {},
      saveButton: true,
      saveButtonRechazada: true
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
    isEnabled () {
      return this.rows.length > 1
    },
    isDark(){
      return this.$vuetify.theme.dark
    },
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      this.buttonYesOrNo ?
          this.$refs.modalDialog.popUpPromise():
          this.$refs.modalDialog.popUp()

    },
    closeDialog(){
      this.aviso == true ? this.aviso = false : ''
    },
    /*answer(value){
      if (value !== undefined ){
        console.log(value)
        return value
      }
    },*/
    getPeriodo(){
      if(this.currentWeek && this.fechasActual.length !== 0){
        return this.fechasActual[0].split('-')[2] + " " +
            this.monthNames[parseInt((this.fechasActual[0]).split('-')[1],10)-1] + " - " +
            this.fechasActual[6].split('-')[2] + " " +
            this.monthNames[parseInt(this.fechasActual[6].split('-')[1],10)-1]
      }
      else if (this.fechasAnterior.length !==0){
        return this.fechasAnterior[0].split('-')[2] + " " +
            this.monthNames[parseInt((this.fechasAnterior[0]).split('-')[1],10)-1] + " - " +
            this.fechasAnterior[6].split('-')[2] + " " +
            this.monthNames[parseInt(this.fechasAnterior[6].split('-')[1],10)-1]
      }
    },
    deleteRows(rowsDelete){
      this.rowsToDelete=rowsDelete
    },
    deleteRowsRechazada(rowsDelete){
      this.rowsToDeleteRechazada=rowsDelete
    },
    activitiesDisabled(item) {
      return item.idTipoActividad === 1 || item.idTipoActividad === 2 || item.idTipoActividad === 13
    },
    rowsEquals (rows, rows2) {
      let equals = true
      if (Object.keys(rows).length !== Object.keys(rows2).length) {
        equals = false
      }
      if(equals){
        let i = 0
        rows.forEach(row => {
          if ((row.actividad !== null && rows2[i].actividad !== null && row.actividad.idTipoActividad !== rows2[i].actividad.idTipoActividad) ||
              (row.actividad !== null && rows2[i].actividad === null) || (row.actividad === null && rows2[i].actividad !== null) ||
              row.dias[0].L !== rows2[i].dias[0].L ||
              row.dias[0].M !== rows2[i].dias[0].M ||
              row.dias[0].X !== rows2[i].dias[0].X ||
              row.dias[0].J !== rows2[i].dias[0].J ||
              row.dias[0].V !== rows2[i].dias[0].V ||
              row.dias[0].S !== rows2[i].dias[0].S ||
              row.dias[0].D !== rows2[i].dias[0].D) {
            equals = false
          }
          i++
        })
      }
      return equals
    },
    setRowsList(rechazada) {
      if (rechazada) {
        this.filas = this.rowsRechazada
        this.imputacionActividad.fechaInicio = this.fechasAnterior[0]
        this.imputacionActividad.fechaFin = this.fechasAnterior[6]
      }
      else {
        this.filas = this.rows
        if (this.currentWeek) {
          this.imputacionActividad.fechaInicio = this.fechas[0]
          this.imputacionActividad.fechaFin = this.fechas[6]
        }
        else {
          this.imputacionActividad.fechaInicio = this.fechasAnterior[0]
          this.imputacionActividad.fechaFin = this.fechasAnterior[6]
        }
      }
      this.imputacionActividad.idCiaEmpleado = this.user.idCiaEmpleado;
      this.imputacionActividad.idEstado = 2;
      if (
          this.sumaColumnaL(this.filas) === 0 ||
          this.sumaColumnaM(this.filas) === 0 ||
          this.sumaColumnaX(this.filas) === 0 ||
          this.sumaColumnaJ(this.filas) === 0 ||
          this.sumaColumnaV(this.filas) === 0 ||
          this.sumaColumnaS(this.filas) === 0 ||
          this.sumaColumnaD(this.filas) === 0
      ) {
        this.imputacionActividad.idEstado = 1;
      }
      this.imputacionActividad.imputaciones = []
      let imputacion = {}
      let horas = []
      this.filas.forEach(row => {
        imputacion = {}
        imputacion.idProyecto = row.idProyecto
        imputacion.idTipoActividad = row.actividad.idTipoActividad
        if (row.idEstado != 3 && rechazada) {
          row.idEstado = 5
        }
        imputacion.idEstado = row.idEstado
        imputacion.idImputacionProyecto = row.idImputacionProyecto
        horas = []
        horas.push(parseFloat(row.dias[0].L.toString().replace(",",".")),
            parseFloat(row.dias[0].M.toString().replace(",",".")),
            parseFloat(row.dias[0].X.toString().replace(",",".")),
            parseFloat(row.dias[0].J.toString().replace(",",".")),
            parseFloat(row.dias[0].V.toString().replace(",",".")),
            parseFloat(row.dias[0].S.toString().replace(",",".")),
            parseFloat(row.dias[0].D.toString().replace(",",".")))
        imputacion.horas = horas
        this.imputacionActividad.imputaciones.push(imputacion)
      })
    },
    saveIA() {
      this.alertSaveIA = false
      this.rows.forEach(row => {
        if (row.actividad === null) {this.alertSaveIA = this.truerow = true}
      })
      if (this.sumaColumnaL(this.rows) > 24 || this.sumaColumnaM(this.rows) > 24 || this.sumaColumnaX(this.rows) > 24 || this.sumaColumnaJ(this.rows) > 24 ||
          this.sumaColumnaV(this.rows) > 24 || this.sumaColumnaS(this.rows) > 24 || this.sumaColumnaD(this.rows) > 24) {
        this.alertHorasSaveIA = true
        return false
      }
      if (this.alertSaveIA) {
        return false
      }
      this.setRowsList(false)
      imputacionesActividadService.saveIA(this.imputacionActividad, 0).then(result => {

        this.gestionAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'),false, false)
        //gestionarAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'))
        this.rowsBeginning = []
        this.rows.forEach(row => {
          this.rowsBeginning.push(row)
        })
      }).catch(error => {
        //gestionarAvisos('error',this.$t('e1104'),this.$t('e1105'))
        this.gestionAvisos('error',this.$t('e1104'),this.$t('e1105'),false, false)
        console.log(error)
      })
      return true
    },

    saveIARechazada() {

      this.alertSaveIARechazada = false
      this.rowsRechazada.forEach(row => {
        if (row.actividad === null) {
          this.alertSaveIARechazada = true
          row.actividadNull = true
        }
      })
      if (this.sumaColumnaL(this.rowsRechazada) > 24 || this.sumaColumnaM(this.rowsRechazada) > 24 || this.sumaColumnaX(this.rowsRechazada) > 24 || this.sumaColumnaJ(this.rowsRechazada) > 24 ||
          this.sumaColumnaV(this.rowsRechazada) > 24 || this.sumaColumnaS(this.rowsRechazada) > 24 || this.sumaColumnaD(this.rowsRechazada) > 24) {
        this.alertHorasSaveIA = true
        return false
      }
      if (this.alertSaveIARechazada) {
        return false
      }

      new Promise((resolve, reject) => {
        mostrarSolicitudConfirmarOperacion('warning',this.$t('tSendIA'),this.$t('lSendIA'),
            this.$t('bCancel'),this.$t('bSend')).then((result) => {
          if (result.isConfirmed) {
            this.setRowsList(true)
            imputacionesActividadService.saveIA(this.imputacionActividad, 0).then(result => {
              //gestionarAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'))
              this.gestionAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'),false, false)
              this.iaRechazada = false

              resolve(true)
            }).catch(error => {
              //gestionarAvisos('error',this.$t('e1104'),this.$t('e1105'))
              this.gestionAvisos('error',this.$t('e1104'),this.$t('e1105'),false, false)

              console.log(error)
              resolve(false)
            })
          } else if (result.isDismissed) {
            console.log("Dismissed")
            resolve(false)
          }
          else {
            resolve(false)
          }
        })
      }).then(value => {
        //return value[0] 
        // ?? -> ¿por que value [0]? Value no es un array, ya que no es la respuesta de un promise.all. Debería ser un booleano.
        return value
      })
    },
    saveIARechazadaLeave() {
      this.alertSaveIARechazada = false
      this.rowsRechazada.forEach(row => {
        if (row.actividad === null) {
          this.alertSaveIARechazada = true
          row.actividadNull = true
        }
      })
      if (this.sumaColumnaL(this.rowsRechazada) > 24 || this.sumaColumnaM(this.rowsRechazada) > 24 || this.sumaColumnaX(this.rowsRechazada) > 24 || this.sumaColumnaJ(this.rowsRechazada) > 24 ||
          this.sumaColumnaV(this.rowsRechazada) > 24 || this.sumaColumnaS(this.rowsRechazada) > 24 || this.sumaColumnaD(this.rowsRechazada) > 24) {
        this.alertHorasSaveIA = true
        return false
      }
      if (this.alertSaveIARechazada) {
        return false
      }
        this.setRowsList(true)
        imputacionesActividadService.saveIA(this.imputacionActividad, 0).then(result => {
          //gestionarAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'))
          this.gestionAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'),false, false)

          this.iaRechazada = false
          return true
        }).catch(error => {

          //gestionarAvisos('error',this.$t('e1104'),this.$t('e1105'))
          this.gestionAvisos('error',this.$t('e1104'),this.$t('e1105'),false, false)

          console.log(error)
          return false
        })
      return true
    },
    pastWeekIA(actual) {
      this.rows = []
      if (actual) {
        var fechaInicio = this.fechas[0]
        var fechaFin = this.fechas[6]
        this.fechasActual = this.fechas
        this.pastWeekButton = true
        this.currentWeekButton = false
        this.currentWeek = true
      }
      else {
        var fechaInicio = this.fechasAnterior[0]
        var fechaFin = this.fechasAnterior[6]
        this.fechasActual = this.fechasAnterior
        this.pastWeekButton = false
        this.currentWeekButton = true
        this.currentWeek = false
      }
      imputacionesActividadService
          .getIAPorSemana(fechaInicio, fechaFin, this.user.idCiaEmpleado)
          .then((resultIA) => {
            if (resultIA.data.length === 0) {
              this.rows.push(
                  this.addDefaultDayTime({ ...this.proyecto0 }, true, true, false)
              );
              this.rowsBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})));
            } else {
              resultIA.data.imputacionesProyectos.forEach((ia) => {
                let proyecto = { ...ia.proyecto };
                proyecto.actividad = ia.actividad;
                if (proyecto.idProyecto === 0) {
                  proyecto.activities = this.proyecto0.activities;
                } else {
                  proyecto.activities = []
                  proyecto.activities.push(this.proyecto0.activities[2]);
                }
                proyecto.idImputacionProyecto = ia.idImputacionProyecto;
                proyecto = this.addDefaultDayTime(proyecto, true, true, false);
                proyecto.dias.L = ia.horas[6].toString().replace(".", ",");
                proyecto.dias.M = ia.horas[5].toString().replace(".", ",");
                proyecto.dias.X = ia.horas[4].toString().replace(".", ",");
                proyecto.dias.J = ia.horas[3].toString().replace(".", ",");
                proyecto.dias.V = ia.horas[2].toString().replace(".", ",");
                proyecto.dias.S = ia.horas[1].toString().replace(".", ",");
                proyecto.dias.D = ia.horas[0].toString().replace(".", ",");
                proyecto.dias[0].L = ia.horas[6].toString().replace(".", ",");
                proyecto.dias[0].M = ia.horas[5].toString().replace(".", ",");
                proyecto.dias[0].X = ia.horas[4].toString().replace(".", ",");
                proyecto.dias[0].J = ia.horas[3].toString().replace(".", ",");
                proyecto.dias[0].V = ia.horas[2].toString().replace(".", ",");
                proyecto.dias[0].S = ia.horas[1].toString().replace(".", ",");
                proyecto.dias[0].D = ia.horas[0].toString().replace(".", ",");
                proyecto.dias[0].sumaFila = this.sumaFila(proyecto.dias, false);
                proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion;
                this.rows.push({ ...proyecto });
              });
            }
            if (this.rows.length >= 2) {
              this.deleteEnabled = true;
            } else {
              this.deleteEnabled = false;
            }
          })
          .catch((error) => {
            console.log(error);
            this.rows.push(
                this.addDefaultDayTime({ ...this.proyecto0 }, true, true, false)
            );
            this.rowsBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})));
          });
    },
    sumaFila(item, rechazada) {
      item.sumaFila = (parseFloat((item.L + "").replace(",",".")) || 0) + (parseFloat((item.M + "").replace(",",".")) || 0) + (parseFloat((item.X + "").replace(",",".")) || 0) + (parseFloat((item.J + "").replace(",",".")) || 0) + (parseFloat((item.V + "").replace(",",".")) || 0) + (parseFloat((item.S + "").replace(",",".")) || 0) + (parseFloat((item.D + "").replace(",",".")) || 0)
      item.sumaFila = (+Number(item.sumaFila).toFixed(2)) + "".replace(".",",")
      this.$forceUpdate();
      if (parseInt(item.sumaFila) === 0) {
        if (rechazada) {
          this.saveButtonRechazada = true
        }
        else {
          this.saveButton = true
        }
      }
      else if (this.sumaColumnaL(this.rows) > 24 || this.sumaColumnaM(this.rows) > 24 || this.sumaColumnaX(this.rows) > 24 || this.sumaColumnaJ(this.rows) > 24 ||
          this.sumaColumnaV(this.rows) > 24 || this.sumaColumnaS(this.rows) > 24 || this.sumaColumnaD(this.rows) > 24 || !this.checkActivityNotNull()) {
        if (rechazada) {
          this.saveButtonRechazada = true
        }
        else {
          this.saveButton = true
        }
      }
      else {
        if (rechazada) {
          this.saveButtonRechazada = false
        }
        else {
          this.saveButton = false
        }
      }
      return item.sumaFila

    },
    checkActivityNotNull() {
      let aux = true
      this.rows.forEach(row => {
        if (row.actividad == null) {
          aux = false
        }
      })
      return aux
    },
    addDefaultDayTime(item, horasDefault, actual, rechazada) {
      let horas = []
      let fechas = []
      let dias= {}
      if (actual) {fechas = this.fechasActual}
      else {fechas = this.fechasAnterior}
      this.calendario.data.forEach(element => {
        let index = fechas.indexOf(element.fechaCalendario)
        if (index != -1) {
          if (element.idTipoDia === null) {
            horas[index] = 0
          } else {
            horas[index] = element.tipoJornada.horas
          }
        }
      })
      if (!horasDefault) {
        dias.L = Number(horas[0]).toString().replace(".",",")
        dias.M = Number(horas[1]).toString().replace(".",",")
        dias.X = Number(horas[2]).toString().replace(".",",")
        dias.J = Number(horas[3]).toString().replace(".",",")
        dias.V = Number(horas[4]).toString().replace(".",",")
        dias.S = Number(horas[5]).toString().replace(".",",")
        dias.D = Number(horas[6]).toString().replace(".",",")
      }
      else {
        dias.L = 0
        dias.M = 0
        dias.X = 0
        dias.J = 0
        dias.V = 0
        dias.S = 0
        dias.D = 0
      }
      item.dias = dias
      dias.sumaFila=this.sumaFila(item.dias, rechazada)
      item.dias = dias
      item.dias=[item.dias]
      return item
    },
    addRow () {
      this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, true, false))
      this.deleteEnabled = true
    },
    addRowRechazada () {
      this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, true, true))
      this.deleteEnabledRechazada = true
    },
    checkNotZero() {
      let aux = true
      let sumaFila = 0
      this.rowsAux.forEach(item => {
        sumaFila = (parseFloat((item.L + "").replace(",",".")) || 0) + (parseFloat((item.M + "").replace(",",".")) || 0) + (parseFloat((item.X + "").replace(",",".")) || 0) + (parseFloat((item.J + "").replace(",",".")) || 0) + (parseFloat((item.V + "").replace(",",".")) || 0) + (parseFloat((item.S + "").replace(",",".")) || 0) + (parseFloat((item.D + "").replace(",",".")) || 0)
        if (sumaFila === 0) {
          aux = false
        }
      })
      return aux
    },
    removeRow () {
      if(this.rowsToDelete.length !==0) {
        // TODO
        // Revisar este barrido (¿?)

        this.titleAviso =  this.$t('tDeleteImputation')
        this.stringAviso = this.$t('lDeleteImputation')
        this.buttonYesOrNo = true
        this.icon = 'error'
        this.isPersistent = true //Prop para que el dialog sea persistente
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              this.isPersistent = false
              let deletedRows = 0
              this.rowsToDelete.forEach(i =>{
                if (result.isConfirmed && this.rows.length > 1) {
                  //gestionarAvisos('success', '', this.$t('lInformDeleteActivity'))
                  this.gestionAvisos('success','',this.$t('lInformDeleteActivity'),false, false)

                  this.rows.splice(parseInt(i) - deletedRows, 1)
                  deletedRows++
                  this.saveButton = this.sumaColumnaL(this.rows) > 24 || this.sumaColumnaM(this.rows) > 24 || this.sumaColumnaX(this.rows) > 24 || this.sumaColumnaJ(this.rows) > 24 ||
                      this.sumaColumnaV(this.rows) > 24 || this.sumaColumnaS(this.rows) > 24 || this.sumaColumnaD(this.rows) > 24 || !this.checkActivityNotNull() || !this.checkNotZero()
                } else if (result.isConfirmed && this.rows.length === 1) {
                  //gestionarAvisos('success', '', this.$t('lInformDeleteActivity'))

                  this.gestionAvisos('success','',this.$t('lInformDeleteActivity'),false, false)

                  this.rows.splice(parseInt(i) - deletedRows, 1)
                  deletedRows++
                  this.deleteEnabled = false
                  this.saveButton = true
                  this.rows.push(this.proyecto0)
                } else if (result.isDismissed) {
                  //gestionarAvisos('error', '', this.$t('lInformCancelDeleteActivity'))
                  this.gestionAvisos('error','',this.$t('lInformCancelDeleteActivity'),false, false)

                }
              })
              // Empty rowsToDelete
              this.rowsToDelete = []
              this.$refs.tablaImputaciones.rowsToDelete = []
            })

       /* mostrarSolicitudConfirmarOperacion('error', this.$t('tDeleteImputation'), this.$t('lDeleteImputation'),
            this.$t('bCancel'), this.$t('bAccept')).then((result) => {
          let deletedRows = 0
          this.rowsToDelete.forEach(i =>{
            if (result.isConfirmed && this.rows.length > 1) {
              //gestionarAvisos('success', '', this.$t('lInformDeleteActivity'))

              this.titleAviso = ''
              this.stringAviso = this.$t('lInformDeleteActivity')
              this.buttonYesOrNo = false
              this.icon = 'success'
              this.$refs.modalDialog.popUp()

              this.rows.splice(parseInt(i) - deletedRows, 1)
              deletedRows++
              this.saveButton = this.sumaColumnaL(this.rows) > 24 || this.sumaColumnaM(this.rows) > 24 || this.sumaColumnaX(this.rows) > 24 || this.sumaColumnaJ(this.rows) > 24 ||
                  this.sumaColumnaV(this.rows) > 24 || this.sumaColumnaS(this.rows) > 24 || this.sumaColumnaD(this.rows) > 24 || !this.checkActivityNotNull() || !this.checkNotZero()
            } else if (result.isConfirmed && this.rows.length === 1) {
              //gestionarAvisos('success', '', this.$t('lInformDeleteActivity'))

              this.titleAviso = ''
              this.stringAviso = this.$t('lInformDeleteActivity')
              this.buttonYesOrNo = false
              this.icon = 'success'
              this.$refs.modalDialog.popUp()

              this.rows.splice(parseInt(i) - deletedRows, 1)
              deletedRows++
              this.deleteEnabled = false
              this.saveButton = true
              this.rows.push(this.proyecto0)
            } else if (result.isDismissed) {
              //gestionarAvisos('error', '', this.$t('lInformCancelDeleteActivity'))

              this.titleAviso = ''
              this.stringAviso = this.$t('lInformCancelDeleteActivity')
              this.buttonYesOrNo = false
              this.icon = 'error'
              this.$refs.modalDialog.popUp()
            }
          })
          // Empty rowsToDelete
          this.rowsToDelete = []
          this.$refs.tablaImputaciones.rowsToDelete = []
        })*/
      }
    },
    removeRowRechazada () {
      if(this.rowsToDeleteRechazada.length !==0) {
        // TODO
        // Revisar este barrido (¿?)
        console.log('ha entrado en borrar row rechazada')
        mostrarSolicitudConfirmarOperacion('error', this.$t('tDeleteImputation'), this.$t('lDeleteImputation'),
            this.$t('bCancel'), this.$t('bAccept')).then((result) => {
          let deletedRows = 0
          this.rowsToDeleteRechazada.forEach(i =>{
            if (result.isConfirmed && this.rowsRechazada.length > 1) {
              //gestionarAvisos('success', '', this.$t('lInformDeleteActivity'))

              this.titleAviso = ''
              this.stringAviso = this.$t('lInformDeleteActivity')
              this.buttonYesOrNo = false
              this.icon = 'success'
              this.$refs.modalDialog.popUp()

              this.rowsRechazada.splice(parseInt(i) - deletedRows, 1)
              deletedRows++
              this.saveButtonRechazada = false
            } else if (result.isConfirmed && this.rowsRechazada.length === 1) {
              //gestionarAvisos('success', '', this.$t('lInformDeleteActivity'))

              this.titleAviso = ''
              this.stringAviso = this.$t('lInformDeleteActivity')
              this.buttonYesOrNo = false
              this.icon = 'success'
              this.$refs.modalDialog.popUp()

              this.rowsRechazada.splice(parseInt(i) - deletedRows, 1)
              deletedRows++
              this.deleteEnabledRechazada = false
              this.saveButtonRechazada = true
              this.rowsRechazada.push(this.proyecto0)
            } else if (result.isDismissed) {
              //gestionarAvisos('error', '', this.$t('lInformCancelDeleteActivity'))

              this.titleAviso = ''
              this.stringAviso = this.$t('lInformCancelDeleteActivity')
              this.buttonYesOrNo = false
              this.icon = 'error'
              this.$refs.modalDialog.popUp()
            }
          })
          // Empty rowsToDelete
          this.rowsToDeleteRechazada = []
          this.$refs.tablaImputaciones.rowsToDeleteRechazada = []
        })
      }
    },
    addTextColor(item) {
      if (item.idEstado === 4) {
        item.textClass = "inputActivity red--text"
      }
      else if (item.idEstado === 3) {
        item.textClass = "inputActivity green--text"
      }
      return item
    },
    sumaColumnaL (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].L.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaM (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].M.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaX (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].X.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaJ (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].J.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaV (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].V.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaS (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].S.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaD (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].D.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaT (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].sumaFila.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
  },
  created() {
    Date.prototype.GetDaysOfWeek = function(actual) {
      let fechas = []
      if (actual) {
        fechas[0] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) )).toISOString().substring(0,10)
        fechas[1] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 1)).toISOString().substring(0,10)
        fechas[2] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 2)).toISOString().substring(0,10)
        fechas[3] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 3)).toISOString().substring(0,10)
        fechas[4] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 4)).toISOString().substring(0,10)
        fechas[5] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 5)).toISOString().substring(0,10)
        fechas[6] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 6)).toISOString().substring(0,10)
      }
      else {
        fechas[0] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) - 7)).toISOString().substring(0, 10)
        fechas[1] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 1)).toISOString().substring(0, 10)
        fechas[2] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 2)).toISOString().substring(0, 10)
        fechas[3] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 3)).toISOString().substring(0, 10)
        fechas[4] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 4)).toISOString().substring(0, 10)
        fechas[5] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 5)).toISOString().substring(0, 10)
        fechas[6] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 6)).toISOString().substring(0, 10)
      }
      return fechas
    }
    let fecha = new Date();
    this.fechas = fecha.GetDaysOfWeek(true);
    this.fechasActual = fecha.GetDaysOfWeek(true);
    this.fechasAnterior = fecha.GetDaysOfWeek(false);
    this.estadoIA = "Pendiente";
    this.user = JSON.parse(this.$store.getters.user);
    proyectoService.retrieveProjectInfo(0)
        .then((result) => {
          this.proyecto0 = result.data.proyecto
          this.proyecto0.idEstado = 2
          this.proyecto0.actividad = null
          tipoActividadService.retrieveActivities(true)
              .then((resultActivities) => {
                this.proyecto0.activities = resultActivities.data
                calendarioService.getCalendarByOfficeAndYear(this.user.oficina.idOficina, fecha.getFullYear())
                    .then((resultCalendario) => {
                      this.calendario = resultCalendario
                      this.proyecto0 = this.addDefaultDayTime(this.proyecto0, true, true, false)
                      imputacionesActividadService.getIAPorSemana(this.fechas[0], this.fechas[6], this.user.idCiaEmpleado)
                          .then((resultIA) => {
                            if (resultIA.data.length === 0 || resultIA.data.imputacionesProyectos.length === 0) {
                              this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, true, false))
                              this.rowsBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})))
                              this.saveButton = true
                            } else {
                              this.estadoIA = resultIA.data.estadoImputacion.nombre;
                              resultIA.data.imputacionesProyectos.forEach((ia) => {
                                let proyecto = {...ia.proyecto}
                                if (proyecto.idProyecto === 0) {
                                  proyecto.activities = this.proyecto0.activities
                                } else {
                                  proyecto.activities = []
                                  proyecto.activities.push(ia.actividad)
                                }
                                proyecto = this.addDefaultDayTime(proyecto, true, true, false)
                                proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion
                                proyecto.actividad = ia.actividad
                                proyecto.dias.L = ia.horas[6].toString().replace(".",",")
                                proyecto.dias.M = ia.horas[5].toString().replace(".",",")
                                proyecto.dias.X = ia.horas[4].toString().replace(".",",")
                                proyecto.dias.J = ia.horas[3].toString().replace(".",",")
                                proyecto.dias.V = ia.horas[2].toString().replace(".",",")
                                proyecto.dias.S = ia.horas[1].toString().replace(".",",")
                                proyecto.dias.D = ia.horas[0].toString().replace(".",",")
                                proyecto.dias[0].L = ia.horas[6].toString().replace(".",",")
                                proyecto.dias[0].M = ia.horas[5].toString().replace(".",",")
                                proyecto.dias[0].X = ia.horas[4].toString().replace(".",",")
                                proyecto.dias[0].J = ia.horas[3].toString().replace(".",",")
                                proyecto.dias[0].V = ia.horas[2].toString().replace(".",",")
                                proyecto.dias[0].S = ia.horas[1].toString().replace(".",",")
                                proyecto.dias[0].D = ia.horas[0].toString().replace(".",",")
                                proyecto.dias[0].sumaFila = this.sumaFila(proyecto.dias, false);
                                this.rows.push(JSON.parse(JSON.stringify({...proyecto})))
                                this.rowsBeginning.push(JSON.parse(JSON.stringify({...proyecto})))
                                if (this.rows.length >= 2) {
                                  this.deleteEnabled = true
                                }
                                this.$forceUpdate()
                              })
                            }
                          })
                          .catch((error) => {
                            console.log(error);
                            this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, true, false))
                            this.rowsBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})))
                            this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, false, true))
                            this.rowsRechazadaBeginning=(JSON.parse(JSON.stringify({...this.proyecto0})))
                            this.saveButton = true
                          })
                      imputacionesActividadService.getIARechazada(this.fechasAnterior[0], this.fechasAnterior[6], this.user.idCiaEmpleado)
                          .then((resultRechazada) => {
                            if (resultRechazada.data.length === 0) {
                              this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, true, true))
                              this.rowsRechazadaBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})))
                            } else {
                              this.estadoIA = resultRechazada.data.estadoImputacion.nombre
                              this.iaRechazada = true
                              resultRechazada.data.imputacionesProyectos.forEach((ia) => {
                                    let proyecto = {...ia.proyecto}
                                    proyecto.actividad = ia.actividad
                                    if (proyecto.idProyecto === 0) {
                                      proyecto.activities = resultActivities.data
                                    } else {
                                      proyecto.activities = []
                                      proyecto.activities.push(resultActivities.data[2])
                                    }
                                    proyecto.idImputacionProyecto = ia.idImputacionProyecto;
                                    proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion;
                                    proyecto = this.addTextColor(this.addDefaultDayTime(proyecto, true, true, true))
                                    proyecto.dias.L = ia.horas[6].toString().replace(".",",")
                                    proyecto.dias.M = ia.horas[5].toString().replace(".",",")
                                    proyecto.dias.X = ia.horas[4].toString().replace(".",",")
                                    proyecto.dias.J = ia.horas[3].toString().replace(".",",")
                                    proyecto.dias.V = ia.horas[2].toString().replace(".",",")
                                    proyecto.dias.S = ia.horas[1].toString().replace(".",",")
                                    proyecto.dias.D = ia.horas[0].toString().replace(".",",")
                                    proyecto.dias[0].L = ia.horas[6].toString().replace(".",",")
                                    proyecto.dias[0].M = ia.horas[5].toString().replace(".",",")
                                    proyecto.dias[0].X = ia.horas[4].toString().replace(".",",")
                                    proyecto.dias[0].J = ia.horas[3].toString().replace(".",",")
                                    proyecto.dias[0].V = ia.horas[2].toString().replace(".",",")
                                    proyecto.dias[0].S = ia.horas[1].toString().replace(".",",")
                                    proyecto.dias[0].D = ia.horas[0].toString().replace(".",",")
                                    proyecto.dias[0].sumaFila = this.sumaFila(proyecto.dias, true);
                                    proyecto.dias.sumaFila = this.sumaFila(proyecto, true);
                                    this.rowsRechazada.push(JSON.parse(JSON.stringify({...proyecto})))
                                    this.rowsRechazadaBeginning.push(JSON.parse(JSON.stringify({...proyecto})))
                                    if (this.rowsRechazada.length >= 2) {
                                      this.deleteEnabledRechazada = true
                                    }
                                    this.$forceUpdate()
                                  }
                              )
                            }
                          })
                    })
              })
        })


  }
}
</script>

<style scoped>
.input-number >>> input {
  text-align: center;
}

.text-red{
  color: #dd5555 !important;
  font-weight: bold;
}
.text-green{
  color: #54bd54 !important;
  font-weight: bold;
}
</style>
