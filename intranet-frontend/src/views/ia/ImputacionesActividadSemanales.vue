<template>
  <div>
    <v-card color="background3" class="rounded-xl card-consultas pa-5 mb-10" elevation="0">
      <v-row class=" pl-7">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-card-subtitle>
        <v-card-subtitle class="pa-0 ma-0">
          <v-row>
            <v-col cols="auto">
              <span style="background-color:cornflowerblue; padding-right:19px; margin-right:5px"></span>
              <label>{{this.$t('lDayFuture')}}</label>
            </v-col>
            <v-col cols="auto" class="ml-4">
              <span style="background-color:yellowgreen; padding-right:19px; margin-right:5px"></span>
              <label>{{this.$t('lDayFestive')}}</label>
            </v-col>
            <v-col cols="auto" class="ml-4">
              <span style="background-color:lightpink; padding-right:19px; margin-right:5px"></span>
              <label>{{this.$t('lWorkingScheduleReduced')}}</label>
            </v-col>
            <v-col cols="auto" class="ml-4">
              <span style="background-color:darkblue; padding-right:19px; margin-right:5px"></span>
              <label>{{this.$t('lWorkingScheduleIntensive')}}</label>
            </v-col>

          </v-row>
        </v-card-subtitle>
      </v-card-subtitle>
    </v-card>
    <v-card elevation="2" color="background3" class="rounded-xl card-consultas pa-5 mb-10" v-if="iaRechazada">
          <v-row>
            <v-col cols="auto"><h3>{{ $t('lActivityAllocationRejected') }}</h3></v-col>
          </v-row>
          <v-spacer></v-spacer>
          <v-row>
            <v-col cols="12" sm="6">
              <span class=" font-weight-bold">{{ $t('lEstadoIAs') }}: </span>
              <span class="ml-4 green--text font-weight-bold">{{ $t('lAllocationValidated') }}</span>
              <span  class="ml-4 red--text font-weight-bold">{{ $t('lAllocationRejected') }}</span>
              <span  class="ml-4 font-weight-bold">{{ $t('lAllocationCompleted') }}</span>
            </v-col>
            <v-col cols="12" sm="6" align="right">
              <v-tooltip content-class="custom-tooltip" bottom>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn color="primary" tile fab small elevation="0" class="mx-2" v-bind="attrs" v-on="on" @click="saveIARechazada">
                    <v-icon>mdi-content-save-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{this.$t('bSave')}}</span>
              </v-tooltip>
              <v-tooltip content-class="custom-tooltip" bottom>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn color="primary" tile fab small elevation="0" class="mx-2" v-bind="attrs" v-on="on" @click="addRowRechazada()">
                    <v-icon>mdi-plus</v-icon>
                  </v-btn>
                </template>
                <span>{{this.$t('bAddRow')}}</span>
              </v-tooltip>
              <v-tooltip content-class="custom-tooltip" bottom>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn color="primary" tile fab small elevation="0" class="mx-2" v-bind="attrs" v-on="on" @click="removeRowRechazada()" :disabled="deleteEnabledRechazada">
                    <v-icon>mdi-trash-can</v-icon>
                  </v-btn>
                </template>
                <span>{{this.$t('bDeleteRow')}}</span>
              </v-tooltip>
            </v-col>
          </v-row>
      <tabla-imputacion-ias :rows="rowsRechazada" :headers="headers" :periodo="fechasAnterior"></tabla-imputacion-ias>
      <v-row>
        <v-col cols="auto" class="ml-4"><span class="font-weight-bold">{{$t('tNote')}}: </span>{{ $t('tMessageIA') }}</v-col>
      </v-row>
    </v-card>
    <v-card color="background3" class="rounded-xl card-consultas pa-5 mb-10" elevation="0">
      <v-card-title>
        <h3>{{ this.user.idCiaEmpleado }} - {{ this.user.nombre }} {{ this.user.primerApellido }} {{ this.user.segundoApellido }}</h3>
      </v-card-title>
      <!--<v-card-subtitle>
        departamento
      </v-card-subtitle> -->
      <v-card-text>
        <v-row class="pa-2">
          <v-icon color="primary">mdi-wifi-alert</v-icon>
          <p class="ml-5 mb-0">{{ $t('lEstadoIAs') }}: </p>
          <p class="ml-2 mb-0 text-red" v-if="estadoIA==='Pendiente'">{{ estadoIA }}</p>
          <p class="ml-2 mb-0 text-green" v-else>{{ estadoIA }}</p>
        </v-row>
        <v-row class="pa-2">
          <v-icon color="primary">mdi-calendar-multiselect</v-icon>
          <p class="ml-5 mb-0">{{ $t('lPeriod') }}: </p>
          <p class="ml-5 mb-0">{{ this.periodoSemanal}}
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
              <v-btn color="primary" tile fab small elevation="0" class="mx-2" v-bind="attrs" v-on="on" @click="saveIA()">
                <v-icon>mdi-content-save-outline</v-icon>
              </v-btn>
            </template>
              <span>{{this.$t('bSave')}}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="primary" tile fab small elevation="0" class="mx-2" v-bind="attrs" v-on="on" @click="addRow()">
                  <v-icon>mdi-plus</v-icon>
                </v-btn>
              </template>
              <span>{{this.$t('bAddRow')}}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="primary" tile fab small elevation="0" class="mx-2" v-bind="attrs" v-on="on" v-if="pastWeekButton"
                       @click="pastWeekIA(false)">
                  <v-icon>mdi-subdirectory-arrow-left</v-icon>
                </v-btn>
              </template>
              <span>{{this.$t('bPreviousWeek')}}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="primary" tile fab small elevation="0" class="mx-2" v-bind="attrs" v-on="on" v-if="currentWeekButton"
                       @click="pastWeekIA(true)">
                  <v-icon>mdi-subdirectory-arrow-left</v-icon>
                </v-btn>
              </template>
              <span>{{this.$t('bCurrentWeek')}}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="primary" tile fab small elevation="0" class="mx-2" v-bind="attrs" v-on="on" @click="removeRow()" :disabled="deleteEnabledRechazada">
                  <v-icon>mdi-trash-can</v-icon>
                </v-btn>
              </template>
              <span>{{this.$t('bDeleteRow')}}</span>
            </v-tooltip>
          </v-col>
        </v-row>
      </v-card-text>
      <tabla-imputacion-ias :rows="rows" :headers="headers" :periodo="fechasActual" @delete="deleteRows"></tabla-imputacion-ias>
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

export default {
  name: 'imputacionActividadSemanal',
  beforeRouteLeave (to, from, next) {
      mostrarSolicitudConfirmarOperacionDeny('question',this.$t('tSaveChanges'),this.$t('lSaveChanges'),
          this.$t('bCancel').toUpperCase(),this.$t('bYes').toUpperCase(),this.$t('bNo').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.saveIA()
          next()
        } else if (result.isDenied) {
          next()
        } else if (result.isDismissed) {
          next(false)
        }
      })
  },
  components: {
    tablaImputacionIas
  },
  data () {
    return {
      estadoIA: '',
      initialDate:'',
      calendarInitialDate:false,
      finalDate:'',
      calendarFinalDate:false,
      headers: [
        { text: this.$t('lCode'), value: 'idProyecto', sortable: false, align: 'start', width: '10%' },
        { text: this.$t('hProjectName'), value: 'nombre', sortable: false, filterable: false, width: '25%' },
        { text: this.$t('lActivity'), value: 'actividad', align: 'left', sortable: false, width: '20%' },
        { text: 'Dias', value: 'dias', sortable: false, width: '45%', align: 'end' },
      ],
      rows: [],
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
      alertHorasSaveIA: false,
      rowsToDelete:[],
      periodoSemanal:''
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
    isEnabled () {
      return this.rows.length > 1
    }
  },
  methods: {
    deleteRows(rowsDelete){
      this.rowsToDelete=[]
      this.rowsToDelete.push(rowsDelete)
    },
    activitiesDisabled(item) {
      return item.idTipoActividad === 1 || item.idTipoActividad === 2 || item.idTipoActividad === 13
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
        horas.push(parseFloat(row.L.toString().replace(",",".")),
            parseFloat(row.M.toString().replace(",",".")),
            parseFloat(row.X.toString().replace(",",".")),
            parseFloat(row.J.toString().replace(",",".")),
            parseFloat(row.V.toString().replace(",",".")),
            parseFloat(row.S.toString().replace(",",".")),
            parseFloat(row.D.toString().replace(",",".")))
        imputacion.horas = horas
        this.imputacionActividad.imputaciones.push(imputacion)
      })
    },
    saveIA() {
      this.rows.forEach(row => {
        if (row.actividad === null) {
          this.alertSaveIA = true
          row.actividadNull = true
        }
      })
      if (this.sumaColumnaL(this.rows) > 24 || this.sumaColumnaM(this.rows) > 24 || this.sumaColumnaX(this.rows) > 24 || this.sumaColumnaJ(this.rows) > 24 ||
          this.sumaColumnaV(this.rows) > 24 || this.sumaColumnaS(this.rows) > 24 || this.sumaColumnaD(this.rows) > 24) {
        this.alertHorasSaveIA = true
        return
      }
      if (this.alertSaveIA) {
        return
      }
      this.setRowsList(false)
      imputacionesActividadService.saveIA(this.imputacionActividad, 0).then(result => {
        gestionarAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'))
        this.rowsBeginning = []
        this.rows.forEach(row => {
          this.rowsBeginning.push(row)
        })
      }).catch(error => {
        gestionarAvisos('error',this.$t('e1104'),this.$t('e1105'))
        console.log(error)
      })
    },
    saveIARechazada() {
      this.rowsRechazada.forEach(row => {
        if (row.actividad === null) {
          this.alertSaveIA = true
          row.actividadNull = true
        }
      })
      if (this.alertSaveIA) {
        return
      }
      mostrarSolicitudConfirmarOperacion('warning',this.$t('tSendIA'),this.$t('lSendIA'),
          this.$t('bCancel').toUpperCase(),this.$t('bSend').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.setRowsList(true)
          imputacionesActividadService.saveIA(this.imputacionActividad, false).then(result => {
            gestionarAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'))
            this.iaRechazada = false
          }).catch(error => {
            gestionarAvisos('error',this.$t('e1104'),this.$t('e1105'))
            console.log(error)
          })
        } else if (result.isDismissed) {
          console.log("Dismissed")
        }
      })
    },
    pastWeekIA(actual) {
      this.rows = []
      console.log(actual)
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
              this.addDefaultDayTime({ ...this.proyecto0 }, true, true)
            );
            this.rowsBeginning.push({ ...this.proyecto0 });
          } else {
            resultIA.data.imputacionesProyectos.forEach((ia) => {
              let proyecto = { ...ia.proyecto };
              proyecto.actividad = ia.actividad;
              if (proyecto.idProyecto === 0) {
                proyecto.activities = this.proyecto0.activities;
              } else {
                proyecto.activities = [this.proyecto0.activities[2]];
              }
              proyecto.idImputacionProyecto = ia.idImputacionProyecto;
              proyecto = this.addDefaultDayTime(proyecto, true, true);
              proyecto.L = ia.horas[6].toString().replace(".", ",");
              proyecto.M = ia.horas[5].toString().replace(".", ",");
              proyecto.X = ia.horas[4].toString().replace(".", ",");
              proyecto.J = ia.horas[3].toString().replace(".", ",");
              proyecto.V = ia.horas[2].toString().replace(".", ",");
              proyecto.S = ia.horas[1].toString().replace(".", ",");
              proyecto.D = ia.horas[0].toString().replace(".", ",");
              proyecto.sumaFila = this.sumaFila(proyecto);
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
            this.addDefaultDayTime({ ...this.proyecto0 }, true, true)
          );
          this.rowsBeginning.push({ ...this.proyecto0 });
        });
    },
    setIdProyectoInput(id) {
      this.idProyectoInput = id
    },
    setProjectTextField(item) {
      console.log(item.idProyecto)
      if (item.idProyecto.toString() === "0") {
        this.rows.splice(
            this.rows.indexOf(item),
            1,
            this.addDefaultDayTime({...this.proyecto0}, true, true)
        );
        return
      }
      proyectoService.retrieveProjectInfo(item.idProyecto).then(
        (result) => {
          if (result.data) {
            result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo;
            result.data.proyecto.actividad = this.proyecto0.activities[2];
            result.data.proyecto.activities = [this.proyecto0.activities[2]];
            if (result.data.proyecto.idCiaRT === this.user.idCiaEmpleado) {
              result.data.proyecto.idEstado = 3;
            } else {
              result.data.proyecto.idEstado = 2;
            }
            this.rows.splice(
              this.rows.indexOf(item),
              1,
              this.addDefaultDayTime(result.data.proyecto, true, true)
            );
            this.dialogProyectoSelector = false;
          } else {
            result.data.proyecto.idEstado = 2
            item.idProyecto = this.idProyectoInput
          }
          this.dialogProyectoSelector = false
      }, (reason) => {
        console.log(reason)
        gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('tErrorProject') + item.idProyecto + this.$t('tErrordoesNotExistOrNotFound'))
        item.idProyecto = this.idProyectoInput
      })
    },
    setProjectTextFieldRechazada(item) {
      if (item.idProyecto.toString() === "0") {
        this.rowsRechazada.splice(
            this.rowsRechazada.indexOf(item),
            1,
            this.addDefaultDayTime({...this.proyecto0}, true, true)
        );
        return
      }
      proyectoService.retrieveProjectInfo(item.idProyecto).then(
        (result) => {
          if (result.data) {
            result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo;
            result.data.proyecto.actividad = this.proyecto0.activities[2];
            result.data.proyecto.activities = [this.proyecto0.activities[2]];
            if (result.data.proyecto.idCiaRT === this.user.idCiaEmpleado) {
              result.data.proyecto.idEstado = 3;
            } else {
              result.data.proyecto.idEstado = 2;
            }
            this.rowsRechazada.splice(
              this.rowsRechazada.indexOf(item),
              1,
              this.addDefaultDayTime(result.data.proyecto, true, true)
            );
            this.dialogProyectoSelector = false;
          } else {
            result.data.proyecto.idEstado = 2
            item.idProyecto = this.idProyectoInput
          }
          this.dialogProyectoSelector = false
      }, (reason) => {
        console.log(reason)
        gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('El proyecto con el código ' + item.idProyecto + ' no existe o no se encuentra activo'))
        item.idProyecto = this.idProyectoInput
      })
    },
    errorProyectoNotFound(item) {
      gestionarAvisos('error',this.$t('tErrorAlert'),this.$t('El proyecto con el código ' + item.idProyecto + ' no existe o no se encuentra activo'))
      item.idProyecto = this.idProyectoInput
    },
    openProyectoSelectorRechazada(item) {
      this.proyectoSelected = item
      this.dialogProyectoSelectorRechazada = true
    },
    addDefaultDayTime(item, horasDefault, actual) {
      let horas = []
      let colores = []
      let fechas = []
      if (actual) {
        fechas = this.fechasActual
      }
      else {
        fechas = this.fechasAnterior
      }
      this.calendario.data.forEach(element => {
        let index = fechas.indexOf(element.fechaCalendario)
        if (index != -1) {
          if (element.tipoJornada.nombre == 'Jornada Reducida') {
            colores[index] = "input-number rounded yellow"
          }
          else if (element.tipoJornada.nombre == 'Jornada Intensiva') {
            colores[index] = "input-number rounded green"
          }
          else {
            colores[index] = "input-number rounded"
          }
          if (element.idTipoDia === null) {
            horas[index] = 0
          }
          else if (element.idTipoDia === 1) {
            colores[index] = "input-number rounded blue"
            horas[index] = element.tipoJornada.horas
          }
          else if (element.idTipoDia === 2) {
            colores[index] = "input-number rounded red"
            horas[index] = element.tipoJornada.horas
          }
        }
      })
      if (!horasDefault) {
        item.L = Number(horas[0]).toString().replace(".",",")
        item.M = Number(horas[1]).toString().replace(".",",")
        item.X = Number(horas[2]).toString().replace(".",",")
        item.J = Number(horas[3]).toString().replace(".",",")
        item.V = Number(horas[4]).toString().replace(".",",")
        item.S = Number(horas[5]).toString().replace(".",",")
        item.D = Number(horas[6]).toString().replace(".",",")
      }
      else {
        item.L = 0
        item.M = 0
        item.X = 0
        item.J = 0
        item.V = 0
        item.S = 0
        item.D = 0
      }
      item.lClass=colores[0] || "input-number rounded"
      item.mClass=colores[1] || "input-number rounded"
      item.xClass=colores[2] || "input-number rounded"
      item.jClass=colores[3] || "input-number rounded"
      item.vClass=colores[4] || "input-number rounded"
      item.sClass=colores[5] || "input-number rounded grey"
      item.dClass=colores[6] || "input-number rounded grey"
      this.sumaFila(item)
      console.log(item)
      return item
    },
    addTextColor(item) {
      if (item.idEstado === 4) {
        item.textClass = "text-red"
      }
      else if (item.idEstado === 3) {
        item.textClass = "text-green"
      }
      return item
    },
    saveProyectoSelector(item) {
      this.dialogProyectoSelector = false
      proyectoService.retrieveProjectInfoIA(item[0].idProyecto).then((result) => {
        if (result.data.idProyecto === 0) {
          item[0].actividad = null
          item[0].activities = this.proyecto0.activities
        }
        else {
          item[0].actividad = this.proyecto0.activities[2]
          item[0].activities = [this.proyecto0.activities[2]]
        }
        if (result.data.idCiaRT === this.user.idCiaEmpleado) {
          item[0].idEstado = 3
        } else {
          item[0].idEstado = 2
        }
        this.rows.splice(this.rows.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0], true, true))
      }).catch(error => {
        console.log(error)
        gestionarAvisos('error',this.$t('e1101'),this.$t('e1103'))
      })
    },
    saveProyectoSelectorRechazada(item) {
      this.dialogProyectoSelectorRechazada = false
      proyectoService.retrieveProjectInfoIA(item[0].idProyecto).then((result) => {
        if (result.data.idProyecto === 0) {
          item[0].actividad = null
          item[0].activities = this.proyecto0.activities
        }
        else {
          item[0].actividad = this.proyecto0.activities[2]
          item[0].activities = [this.proyecto0.activities[2]]
        }
        if (result.data.idCiaRT === this.user.idCiaEmpleado) {
          item[0].idEstado = 3
        } else {
          item[0].idEstado = 5
        }
        this.rowsRechazada.splice(this.rowsRechazada.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0], true, false))
      }).catch(error => {
        console.log(error)
        gestionarAvisos('error',this.$t('e1101'),this.$t('e1103'))
      })
    },
    addRow (item) {
      this.rows.splice(this.rows.indexOf(item)+1,0,this.addDefaultDayTime({...this.proyecto0}, true, true))
      this.deleteEnabled = true
    },
    removeRow (item) {
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteImputation'),this.$t('lDeleteImputation'),
          this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase()).then((result) => {
        if (result.isConfirmed && this.rows.length > 2) {
          this.rows.splice(this.rows.indexOf(item), 1)
        } else if (result.isConfirmed && this.rows.length === 2) {
          this.rows.splice(this.rows.indexOf(item), 1)
          this.deleteEnabled = false
        } else if (result.isDismissed) {
          console.log("Dismissed")
        }
      })
    },
    addRowRechazada (item) {
      this.rowsRechazada.splice(this.rowsRechazada.indexOf(item)+1,0,this.addDefaultDayTime({...this.proyecto0}, true, false))
      this.deleteEnabledRechazada = true
    },
    removeRowRechazada (item) {
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteImputation'),this.$t('lDeleteImputation'),
          this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase()).then((result) => {
        if (result.isConfirmed && this.rowsRechazada.length > 2) {
          this.rowsRechazada.splice(this.rowsRechazada.indexOf(item), 1)
        } else if (result.isConfirmed && this.rowsRechazada.length === 2) {
          this.rowsRechazada.splice(this.rowsRechazada.indexOf(item), 1)
          this.deleteEnabledRechazada = false
        } else if (result.isDismissed) {
          console.log("Dismissed")
        }
      })
    },
    valueOr0 (item) {
      item.L = item.L || 0
      if (item.L > 24) item.L=24
      item.M = item.M || 0
      if (item.M > 24) item.M=24
      item.X = item.X || 0
      if (item.X > 24) item.X=24
      item.J = item.J || 0
      if (item.J > 24) item.J=24
      item.V = item.V || 0
      if (item.V > 24) item.V=24
      item.S = item.S || 0
      if (item.S > 24) item.S=24
      item.D = item.D || 0
      if (item.D > 24) item.D=24
      this.sumaFila(item)
      this.$forceUpdate()
    },
    onlyForCurrency ($event,item) {
      let keyCode = ($event.keyCode ? $event.keyCode : $event.which);

      // 44 coma
      // 46 punto
      if ((keyCode < 48 || keyCode > 57) && ((keyCode !== 44 && keyCode !== 46) || item.indexOf(',') !== -1 || item.indexOf('.') !== -1)) {
        $event.preventDefault();
      }

      if(item!=null && ((item.indexOf(",")>-1 && (item.split(',')[1].length > 1)) ||
          (item.indexOf(".")>-1 && (item.split('.')[1].length > 1)))){
        $event.preventDefault();
      }

      if(parseFloat(item + $event.key) > 99) {
        $event.preventDefault();
      }
    },
    sumaFila (item) {
      item.sumaFila = (parseFloat(item.L.toString().replace(",",".")) || 0) + (parseFloat(item.M.toString().replace(",",".")) || 0) + (parseFloat(item.X.toString().replace(",",".")) || 0) + (parseFloat(item.J.toString().replace(",",".")) || 0) + (parseFloat(item.V.toString().replace(",",".")) || 0) + (parseFloat(item.S.toString().replace(",",".")) || 0) + (parseFloat(item.D.toString().replace(",",".")) || 0)
      item.sumaFila = (+Number(item.sumaFila).toFixed(2)).toString().replace(".",",")
      this.$forceUpdate();
      return item.sumaFila
    },
    sumaColumnaL (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.L.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    colorL(items) {
      let suma = parseFloat(this.sumaColumnaL(items).toString().replace(",","."))
      if (suma > 24) {
        return "error"
      }
      else {
        return "primary"
      }
    },
    sumaColumnaM (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.M.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    colorM(items) {
      let suma = parseFloat(this.sumaColumnaM(items).toString().replace(",","."))
      if (suma > 24) {
        return "error"
      }
      else {
        return "primary"
      }
    },
    sumaColumnaX (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.X.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    colorX(items) {
      let suma = parseFloat(this.sumaColumnaX(items).toString().replace(",","."))
      if (suma > 24) {
        return "error"
      }
      else {
        return "primary"
      }
    },
    sumaColumnaJ (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.J.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    colorJ(items) {
      let suma = parseFloat(this.sumaColumnaJ(items).toString().replace(",","."))
      if (suma > 24) {
        return "error"
      }
      else {
        return "primary"
      }
    },
    sumaColumnaV (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.V.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    colorV(items) {
      let suma = parseFloat(this.sumaColumnaV(items).toString().replace(",","."))
      if (suma > 24) {
        return "error"
      }
      else {
        return "primary"
      }
    },
    sumaColumnaS (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.S.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    colorS(items) {
      let suma = parseFloat(this.sumaColumnaS(items).toString().replace(",","."))
      if (suma > 24) {
        return "error"
      }
      else {
        return "primary"
      }
    },
    sumaColumnaD (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.D.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    colorD(items) {
      let suma = parseFloat(this.sumaColumnaD(items).toString().replace(",","."))
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    sumaColumnaT (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.sumaFila.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    }
  },
  mounted() {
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
      return fechas;
    };
    let fecha = new Date();
    this.fechas = fecha.GetDaysOfWeek(true);
    this.fechasActual = fecha.GetDaysOfWeek(true);
    this.fechasAnterior = fecha.GetDaysOfWeek(false);
    this.estadoIA = "Pendiente";
    this.user = JSON.parse(this.$store.getters.user);
    proyectoService.retrieveProjectInfo(0).then((result) => {
      this.proyecto0 = result.data.proyecto;
      this.proyecto0.idEstado = 2;
      this.proyecto0.actividad = null;
      tipoActividadService
        .retrieveActivities(true)
        .then((resultActivities) => {
          this.proyecto0.activities = resultActivities.data;
          calendarioService
            .getCalendarByOfficeAndYear(
              this.user.oficina.idOficina,
              fecha.getFullYear()
            )
            .then((resultCalendario) => {
              this.calendario = resultCalendario;
              this.proyecto0 = this.addDefaultDayTime(
                this.proyecto0,
                true,
                true
              );
              imputacionesActividadService
                .getIAPorSemana(
                  this.fechas[0],
                  this.fechas[6],
                  this.user.idCiaEmpleado
                )
                .then((resultIA) => {
                  if (resultIA.data.length === 0) {
                    this.rows.push(
                      this.addDefaultDayTime(
                        { ...this.proyecto0 },
                        true,
                        true
                      )
                    );
                    this.rowsBeginning.push({ ...this.proyecto0 });
                  } else {
                    this.estadoIA = resultIA.data.estadoImputacion.nombre;
                    resultIA.data.imputacionesProyectos.forEach((ia) => {
                      let proyecto = { ...ia.proyecto };
                      proyecto.actividad = ia.actividad;
                      if (proyecto.idProyecto === 0) {
                        proyecto.activities = resultActivities.data;
                      } else {
                        proyecto.activities = [resultActivities.data[2]];
                      }
                      proyecto.idImputacionProyecto = ia.idImputacionProyecto;
                      proyecto = this.addDefaultDayTime(proyecto, true, true);
                      proyecto.L = ia.horas[6].toString().replace(".", ",");
                      proyecto.M = ia.horas[5].toString().replace(".", ",");
                      proyecto.X = ia.horas[4].toString().replace(".", ",");
                      proyecto.J = ia.horas[3].toString().replace(".", ",");
                      proyecto.V = ia.horas[2].toString().replace(".", ",");
                      proyecto.S = ia.horas[1].toString().replace(".", ",");
                      proyecto.D = ia.horas[0].toString().replace(".", ",");
                      proyecto.sumaFila = this.sumaFila(proyecto);
                      proyecto.idEstado =
                        ia.estadoImputacion.idEstadoImputacion;
                      this.rows.push({ ...proyecto });
                      this.rowsBeginning.push({ ...proyecto });
                      if (this.rows.length >= 2) {
                        this.deleteEnabled = true;
                      }
                      this.$forceUpdate();
                    });
                  }
                  imputacionesActividadService
                    .getIARechazada(
                      this.fechasAnterior[0],
                      this.fechasAnterior[6],
                      this.user.idCiaEmpleado
                    )
                    .then((resultRechazada) => {
                      if (resultRechazada.data.length === 0) {
                        this.rowsRechazada.push(
                          this.addDefaultDayTime(
                            { ...this.proyecto0 },
                            true,
                            true
                          )
                        );
                        this.rowsRechazadaBeginning.push({
                          ...this.proyecto0,
                        });
                      } else {
                        this.estadoIA =
                          resultRechazada.data.estadoImputacion.nombre;
                        resultRechazada.data.imputacionesProyectos.forEach(
                          (ia) => {
                            let proyecto = { ...ia.proyecto };
                            proyecto.actividad = ia.actividad;
                            if (proyecto.idProyecto === 0) {
                              proyecto.activities = resultActivities.data;
                            } else {
                              proyecto.activities = [
                                resultActivities.data[2],
                              ];
                            }
                            proyecto.idImputacionProyecto =
                              ia.idImputacionProyecto;
                            proyecto.idEstado =
                                ia.estadoImputacion.idEstadoImputacion;
                            proyecto = this.addTextColor(
                              this.addDefaultDayTime(
                                proyecto,
                                true,
                                true
                              )
                            );
                            proyecto.L = ia.horas[6]
                              .toString()
                              .replace(".", ",");
                            proyecto.M = ia.horas[5]
                              .toString()
                              .replace(".", ",");
                            proyecto.X = ia.horas[4]
                              .toString()
                              .replace(".", ",");
                            proyecto.J = ia.horas[3]
                              .toString()
                              .replace(".", ",");
                            proyecto.V = ia.horas[2]
                              .toString()
                              .replace(".", ",");
                            proyecto.S = ia.horas[1]
                              .toString()
                              .replace(".", ",");
                            proyecto.D = ia.horas[0]
                              .toString()
                              .replace(".", ",");
                            proyecto.sumaFila = this.sumaFila(proyecto);
                            this.rowsRechazada.push({ ...proyecto });
                            this.rowsRechazadaBeginning.push({ ...proyecto });
                            if (this.rowsRechazada.length >= 2) {
                              this.deleteEnabledRechazada = true;
                            }
                            this.iaRechazada = true;
                            this.$forceUpdate();
                          }
                        );
                      }
                    });
                })
                .catch((error) => {
                  console.log(error);
                  this.rows.push(
                    this.addDefaultDayTime({ ...this.proyecto0 }, true, true)
                  );
                  this.rowsBeginning.push({ ...this.proyecto0 });
                  this.rowsRechazada.push(
                    this.addDefaultDayTime({ ...this.proyecto0 }, true, false)
                  );
                  this.rowsRechazadaBeginning.push({ ...this.proyecto0 });
                });
            });
        });
      });
  },
}
</script>

<style scoped>
.input-number >>> input {
  text-align: center;
}

.text-red{
  color: red !important;
  font-weight: bold;
}
.text-green{
  color: green !important;
  font-weight: bold;
}

</style>
