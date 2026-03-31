<template>
  <div id="ImputacionesActividadSemanal">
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
    <load-spinner
        :message="messageSpinner"
        :dialog-load-spinner="dialogLoadSpinner"
    ></load-spinner>
    <v-card color="background3" class="rounded-xl card-consultas pa-5 mb-10" elevation="0">
      <v-row class="d-flex justify-space-between align-center pl-7">
    <div class="my-5" v-if="pageTitle">
      <h2>{{ pageTitle }}</h2>
    </div>
    <v-btn
      :class="['mr-5', { btn_selector_light: !isDark, btn_selector_dark: isDark }]"
      @click="volver"
    >
      {{ $t("bReturn") }}
    </v-btn>
  </v-row>
      <v-card-subtitle>
        <v-card-subtitle class="pa-0 ma-0">
          <v-row>
            <v-col cols="auto" class="ml-4">
              <span style="background-color:#4287f580; padding-right:19px; margin-right:5px"></span>
              <label>{{ this.$t('lDayFuture') }}</label>
            </v-col>
            <v-col cols="auto" class="ml-4">
              <span style="background-color:#fa5a7d80; padding-right:19px; margin-right:5px"></span>
              <label>{{ this.$t('lDayFestive') }}</label>
            </v-col>
            <v-col cols="auto" class="ml-4" v-if="!isDark">
              <span style="background-color:#E6FBFE; padding-right:19px; margin-right:5px"></span>
              <label>{{ this.$t('lWorkingScheduleSpecial') }}</label> 
            </v-col>
            <v-col cols="auto" class="ml-4" v-else>
              <span style="background-color:#123142; padding-right:19px; margin-right:5px"></span>
              <label>{{ this.$t('lWorkingScheduleSpecial') }}</label>
            </v-col>
          </v-row>
        </v-card-subtitle>
      </v-card-subtitle>
    </v-card>
    <!-- RECHAZADA -->
    <v-card color="background3" class="rounded-xl card-consultas pa-5 mb-10" elevation="0"
      v-if="estadoIA === 'Rechazada'">
      <v-card-title class="mx-0 px-0">
        <v-col class="mx-0 px-0" cols="auto">
          <h3 class="mb-4">{{ $t('lActivityAllocationRejected') }}</h3>
          <h3>{{ this.selectedIA.idCiaEmpleado }} - {{ this.selectedIA.nombre }}</h3>
        </v-col>
      </v-card-title>
      <v-card-text>
        <v-row class="pa-2">
          <v-icon color="#026FC1">mdi-wifi-alert</v-icon>
          <p class="ml-5 mb-0">{{ $t('lEstadoIAs') }}: </p>
          <p class="ml-2 mb-0 red--text font-weight-bold" v-if="estadoIA === 'Rechazada'">{{
            $t('lAllocationRejected')
          }}</p>
          <p class="ml-2 mb-0 font-weight-bold" v-else>{{ $t('lAllocationCompleted') }}</p>
        </v-row>
        <v-row class="pa-2 mt-1">
          <v-icon color="#026FC1">mdi-calendar-multiselect</v-icon>
          <p class="ml-5 mb-0">{{ $t('lPeriod') }}: </p>
          <p class="ml-5 mb-0">{{ getPeriodo() }}</p>
        </v-row>
        <v-row class="mb-8">
          <v-col cols="12" sm="2"></v-col>
          <v-col cols="12" sm="2"></v-col>
          <v-col cols="12" sm="8" align="right" >
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary"
                 tile 
                 fab
                  small
                  elevation="0"
                  class="mx-2 btn-reporte-ias"
                  v-bind="attrs"
                  v-on="on" 
                  :disabled="saveButtonRechazada"
                  @click="saveIARechazada()">
                  <v-icon>mdi-content-save-outline</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t('bSave') }}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" 
                tile
                fab 
                small
                elevation="0"
                class="mx-2 btn-reporte-ias"
                v-bind="attrs"
                v-on="on"
                @click="addRowRechazada()">
                  <v-icon>mdi-plus</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t('bAddRow') }}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" :disabled="disableDeleteButton" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs"
                       v-on="on" @click="removeRowRechazada()">
                  <v-icon>mdi-trash-can</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t('bDeleteRow') }}</span>
            </v-tooltip>
          </v-col>
        </v-row>
      </v-card-text>
      <tabla-imputacion-ias
          :rows="rowsRechazada"
          :headers="headers"
          @delete-rows="deleteRowsRechazada"
          :proyecto-original="proyecto0"
          :user="user"
          :horasSemanales="horasSemanales"
          :calendario="calendario"
          :periodo-inicial="selectedIA.fechaInicio"
          :periodo-final="selectedIA.fechaFin"
          :fechas-actual="fechas"
          ref="tablaImputaciones"
        @save-button="(disabled) => this.saveButtonRechazada = disabled"
        @rows-beginning="(value) => this.rowsRechazada = value"
          @update-rows="(value) => this.rowsAux = value"
      ></tabla-imputacion-ias>
      <v-row>
        <v-col cols="auto" class="mt-6"><span class="font-weight-bold">{{ $t('tNote') }}: </span>{{ $t('tMessageIA') }}
        </v-col>
      </v-row>
    </v-card>
    <!-- Los demás estados -->
    <v-card color="background3" class="rounded-xl card-consultas pa-5 pb-16 mb-10" elevation="0" v-else>
      <v-card-title>
        <h3>{{ this.selectedIA.idCiaEmpleado }} - {{ this.selectedIA.nombre }}</h3>
      </v-card-title>
      <v-card-text>
        <v-row class="pa-2 mt-1">
          <v-icon color="#026FC1">mdi-wifi-alert</v-icon>
          <p class="ml-5 mb-0">{{ $t('lEstadoIAs') }}: </p>
          <p class="ml-2 mb-0 color-pendiente" v-if="estadoIA ==='Pendiente'">{{ estadoIA }}</p>
          <p class="ml-2 mb-0 color-validada" v-else-if="estadoIA === 'Validada'">{{ estadoIA }}</p>
          <p class="ml-2 mb-0 color-validada" v-else-if="estadoIA === 'Rechazada'">{{ estadoIA }}</p>
          <p class="ml-2 mb-0 color-completada" v-else>{{ estadoIA }}</p>
        </v-row>
        <v-row class="pa-2 mt-1">
          <v-icon color="#026FC1">mdi-calendar-multiselect</v-icon>
          <p class="ml-5 mb-0">{{ $t('lPeriod') }}: </p>
          <p class="ml-5 mb-0">{{ getPeriodo() }}
          </p>
        </v-row>
        <v-row class="mb-8">
          <v-col cols="12" sm="2">
          </v-col>
          <v-col cols="12" sm="2">
          </v-col>
          <v-col cols="12" sm="8" aligned="right">
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs"
                  v-on="on" :disabled="saveButton" @click="saveIA()">
                  <v-icon>mdi-content-save-outline</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t('bSave') }}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs"
                  v-on="on" @click="addRow()">
                  <v-icon>mdi-plus</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t('bAddRow') }}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn color="secondary" :disabled="disableDeleteButton"  tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs"
                       v-on="on" @click="removeRow()">
                  <v-icon>mdi-trash-can</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t('bDeleteRow') }}</span>
            </v-tooltip>
          </v-col>
        </v-row>
      </v-card-text>
      <tabla-imputacion-ias
          :rows="rows"
          :headers="headers"
          @delete-rows="deleteRows"
          :proyecto-original="proyecto0"
          :user="user"
          :horasSemanales="horasSemanales"
          :calendario="calendario"
          :periodo-inicial="selectedIA.fechaInicio"
          :periodo-final="selectedIA.fechaFin"
          :fechas-actual="fechas"
          ref="tablaImputaciones"
          @save-button="(disabled) => this.saveButton = disabled"
          @rows-beginning="(value) => this.rows = value"
          @update-rows="(value) => this.rowsAux = value"
      >
      </tabla-imputacion-ias>
    </v-card>
    <v-row v-if="mostrarAvisoJornadaEspecial" class="pr-10 justify-end">
      <p class="mb-0 font-weight-bold">{{ $t("lWorkingScheduleSpecialDetail") }}</p>
    </v-row>
  </div>
</template>

<script>

import {proyectoService} from "@/services/proyectos/proyecto.service"
import {tipoActividadService} from "@/services/mantenimiento/tipoActividades.service"
import {calendarioService} from "@/services/mantenimiento/calendario.service"
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service"
import tablaImputacionIas from "@/components/TablaImputacionIas"
import dialogAvisos from "@/components/Avisos/Dialog";
import LoadSpinner from "@/components/LoadSpinner";
import { empleadosService } from "@/services/mantenimiento/empleados.service";

const COMES_FROM_IAS_PASADAS = 1
const COMES_FROM_IAS_ADMINISTRACION = 2
const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_COMPLETADA= "Completada"
const ESTADO_MODIFICADA="Modificada"
//Añado constantes para tener en cuenta todos los estados de las ias
export default {
  name: 'imputacionActividadSemanal',
  beforeRouteLeave(to, from, next) {
    if (!this.rowsEquals(this.rows, this.rowsBeginning)) {
      this.gestionAvisos('question', this.$t('tSaveChanges'), this.$t('lSaveChanges'),
        true, true)
      this.$refs.modalDialog.popUpPromise()
        .then((result) => {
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
        })
    } else if (!this.rowsEquals(this.rowsRechazada, this.rowsRechazadaBeginning)) {
      this.gestionAvisos('question', this.$t('tSaveChanges'), this.$t('lSaveChanges'),
        true, true)
      this.$refs.modalDialog.popUpPromise()
        .then((result) => {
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
    } else {
      next()
    }
  },
  components: {
    LoadSpinner,
    tablaImputacionIas,
    dialogAvisos
  },
  data() {
    return {
      mostrarAvisoJornadaEspecial: false,
      dialogLoadSpinner: false,
      messageSpinner: '',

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
      disableDeleteButton:false,
      semana:  { //Objeto para mostrar las filas.
        idEstado: null,
        actividad: null,
        activities: null,
        idProyecto: null,
        nombre: null,
        dias:[
          {
            L:{hora: "0", tipoJornada: null, deshabilitado: true},M:{hora: "0", tipoJornada: null, deshabilitado: true},X:{hora: "0", tipoJornada: null, deshabilitado: true},
            J:{hora: "0", tipoJornada: null, deshabilitado: true},V:{hora: "0", tipoJornada: null, deshabilitado: true},
            S:{hora: "0", tipoJornada: null, deshabilitado: true},D:{hora: "0", tipoJornada: null, deshabilitado: true},
            sumaFila: "0"
          }
        ],
        desplegableDeshabilitado: 1,
      },
      contadorHoras: 0,
      contadorComprobante: 0,
      c: 0,

      selectedIA: [],
      estadoIA: '',
      headers: [
        {
          text: this.$t('lCode'),
          value: 'idProyecto',
          sortable: false,
          align: 'start',
          width: '8%',
          class: 'headerTableColor'
        },
        {
          text: this.$t('hProjectName'),
          value: 'nombre',
          align: 'start',
          sortable: false,
          filterable: false,
          width: '17%',
          class: 'headerTableColor'
        },
        {
          text: this.$t('lActivity'),
          value: 'actividad',
          align: 'start',
          sortable: false,
          width: '25%',
          class: 'headerTableColor'
        },
        {
          text: this.$t('lDaysOfWeek'),
          value: 'dias',
          sortable: false,
          width: '50%',
          align: 'start',
          class: 'headerTableColor'
        },
      ],
      rows: [],
      rowsAux: [],
      rowsBeginning: [],
      rowsRechazada: [],
      rowsRechazadaBeginning: [],
      user: {},
      deleteEnabled: false,
      deleteEnabledRechazada: false,
      proyecto0: {},
      calendario: null,
      fechas: [],
      imputacionActividad: {},
      imputaciones: [],
      monthNames: ["enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
      ],
      alertSaveIA: false,
      alertSaveIARechazada: false,
      alertHorasSaveIA: false,
      rowsToDelete: [],
      rowsToDeleteRechazada: [],
      saveButton: true,
      saveButtonRechazada: true,
      horasSemanales: null,
      empleado: null,
    }
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    isEnabled() {
      return this.rows.length > 1
    },
    isDark() {
      return this.$vuetify.theme.dark
    },
  },
  methods: {
    obtenerHorasSemanales(idCiaEmpleado, empleadoLogado) {
      empleadosService
        .getEmployeesByIdCia(idCiaEmpleado, empleadoLogado)
        .then((response) => {
          this.empleado = response.data;
          this.horasSemanales = this.empleado.horasSemanales;
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    volver() {
      this.$router.go(-1)
    },
    activaSpinner() {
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
      !this.buttonYesOrNo ?
        this.$refs.modalDialog.popUp() : ''
    },
    getPeriodo() {
      if (this.selectedIA.fechaFin != null && this.selectedIA.fechaInicio != null) {
        return this.selectedIA.fechaInicio.split('-')[2] + " " +
          this.monthNames[parseInt((this.selectedIA.fechaInicio).split('-')[1], 10) - 1] + " - " +
          this.selectedIA.fechaFin.split('-')[2] + " " +
          this.monthNames[parseInt(this.selectedIA.fechaFin.split('-')[1], 10) - 1]
      }
    },
    deleteRows(rowsDelete) {
      this.rowsToDelete = rowsDelete
      /**Modificacion: se añade una comprobación para deshabilitar el botón borrar si una de las filas seleccionadas pertenece a vacaciones
       * y la fila no está deshabilitada. */
      const selectedRows = this.rowsToDelete.map(index => this.rows[index]);
      const hasSpecificType = selectedRows.some(row => row && row.actividad?.idTipoActividad === 1 && row.desplegableDeshabilitado);
      this.disableDeleteButton = hasSpecificType;
    },
    deleteRowsRechazada(rowsDelete) {
      this.rowsToDeleteRechazada = rowsDelete
      /**Modificacion: se añade una comprobación para deshabilitar el botón borrar si una de las filas seleccionadas pertenece a vacaciones
       * y la fila no está deshabilitada. */      
      const selectedRows = this.rowsToDelete.map(index => this.rows[index]);
      const hasSpecificType = selectedRows.some(row => row && row.actividad?.idTipoActividad === 1 && row.desplegableDeshabilitado);
      this.disableDeleteButton = hasSpecificType;
    },
    activitiesDisabled(item) {
      return item.idTipoActividad === 1 || item.idTipoActividad === 2 || item.idTipoActividad === 13
    },
    rowsEquals(rows, rows2) {
      let equals = true
      if (Object.keys(rows).length !== Object.keys(rows2).length) {
        equals = false
      }
      if (equals) {
        let i = 0
        rows.forEach(row => {
          if ((row.actividad !== null && rows2[i].actividad !== null && row.actividad.idTipoActividad !== rows2[i].actividad.idTipoActividad) ||
            (row.actividad !== null && rows2[i].actividad === null) || (row.actividad === null && rows2[i].actividad !== null) ||
            row.dias[0].L.hora !== rows2[i].dias[0].L.hora ||
            row.dias[0].M.hora !== rows2[i].dias[0].M.hora ||
            row.dias[0].X.hora !== rows2[i].dias[0].X.hora ||
            row.dias[0].J.hora !== rows2[i].dias[0].J.hora ||
            row.dias[0].V.hora !== rows2[i].dias[0].V.hora ||
            row.dias[0].S.hora !== rows2[i].dias[0].S.hora ||
            row.dias[0].D.hora !== rows2[i].dias[0].D.hora) {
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
      } else {
        this.filas = this.rows
      }
      this.imputacionActividad.fechaInicio = this.fechas[0]
      this.imputacionActividad.fechaFin = this.fechas[6]
      this.imputacionActividad.idCiaEmpleado = this.selectedIA.idCiaEmpleado;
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
      let imputacion = {
        idProyecto: '',
        idTipoActividad: '',
        idEstado: '',
        idImputacionProyecto: '',
        horas: ''
      }
      let horas = []
      this.filas.forEach(row => {
        imputacion = {}
        imputacion.idProyecto = row.idProyecto
        imputacion.idTipoActividad = row.actividad.idTipoActividad
        if (row.idEstado !== 3 && rechazada) {
          row.idEstado = 5
        }
        imputacion.idEstado = row.idEstado
        imputacion.idImputacionProyecto = row.idImputacionProyecto
        horas = []
        horas.push(parseFloat(row.dias[0].L.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].M.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].X.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].J.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].V.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].S.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].D.hora.toString().replace(",", ".")))
        imputacion.horas = horas
        this.imputacionActividad.imputaciones.push(imputacion)
      })
    },
    saveIA() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.messageSpinner = this.$t('lSaving')
      this.dialogLoadSpinner = true
      this.alertSaveIA = false

      const backToIAsAdministracion = () => {
        return new Promise((resolve, reject) => {
          setTimeout(() => {
            this.dialogLoadSpinner = false
            resolve(this.$router.push({name: 'administracion'}));
          }, 2000)
        })
      }

      const backToIAsPasadas = () => {
        return new Promise((resolve, reject) => {
          setTimeout(() => {
            this.dialogLoadSpinner = false
            resolve(this.$router.push({name: 'iasPasadas'}));
          }, 2000)
        })
      }
      this.rows.forEach(row => {
        if (row.actividad === null) {
          this.alertSaveIA = true
        }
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

      if (this.selectedIA.controlVista === COMES_FROM_IAS_ADMINISTRACION) {
        this.imputacionActividad.idEstado = 3
      }else if(this.selectedIA.controlVista === COMES_FROM_IAS_PASADAS){
        this.imputacionActividad.idEstado = 5
      }

      imputacionesActividadService.saveIA(this.imputacionActividad, this.selectedIA.controlVista,userLogged)
        .then(result => {
          this.gestionAvisos('success', this.$t('tSaveIA'), this.$t('lSaveIA'), false, false)
          this.messageSpinner = this.$t('lReconecting')
          this.rowsBeginning = []
          this.rows.forEach(row => {
            this.rowsBeginning.push(row)
          })

          if (this.selectedIA.controlVista === COMES_FROM_IAS_ADMINISTRACION) {
            backToIAsAdministracion()
          } else if (this.selectedIA.controlVista === COMES_FROM_IAS_PASADAS) {
            backToIAsPasadas()
          }
        }).catch(error => {
          this.gestionAvisos('error', this.$t('e1104'), this.$t('e1105'), false, false)
        })
        .finally(() => {
          this.desactivaSpinner()
        })

    },

    saveIARechazada() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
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
        this.gestionAvisos('warning', this.$t('tSendIA'), this.$t('lSendIA'),
          true, true)
        this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.setRowsList(true)
              imputacionesActividadService.saveIA(this.imputacionActividad, 0,userLogged).then(result => {
                this.gestionAvisos('success', this.$t('tSaveIA'), this.$t('lSaveIA'), false, false)

                this.rowsRechazadaBeginning = []
                this.rowsRechazada.forEach(row => {
                  this.rowsRechazadaBeginning.push(row)
                })
                resolve(true)
              }).catch(error => {
                this.gestionAvisos('error', this.$t('e1104'), this.$t('e1105'), false, false)
                resolve(false)
              })
            } else if (result.isDismissed) {
              resolve(false)
            } else {
              resolve(false)
            }
          })
      }).then(value => {
        //return value[0]
        // ?? -> ¿por que value [0]? Value no es un array, ya que no es la respuesta de un promise.all. Debería ser un booleano.
        this.$router.push("iasPasadas")
        return value
      })
          .finally(()=>{
          this.desactivaSpinner()
        })
      return true
    },
    saveIARechazadaLeave() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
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
      imputacionesActividadService.saveIA(this.imputacionActividad, 0,userLogged).then(result => {
        this.gestionAvisos('success', this.$t('tSaveIA'), this.$t('lSaveIA'), false, false)
        this.rowsRechazadaBeginning = []
        this.rowsRechazada.forEach(row => {
          this.rowsRechazadaBeginning.push(row)
        })
        return true
      }).catch(error => {
        this.gestionAvisos('error', this.$t('e1104'), this.$t('e1105'), false, false)
        return false
      })
      return true
    },
    sumaFila(item, rechazada) {
      let rowsToSum = []

      if (rechazada) {
        rowsToSum = this.rowsRechazada
      } else {
        rowsToSum = this.rows
      }

      item.sumaFila = (parseFloat((item.L.hora + "").replace(",", ".")) || 0) + (parseFloat((item.M.hora + "").replace(",", ".")) || 0) + (parseFloat((item.X.hora + "").replace(",", ".")) || 0) + (parseFloat((item.J.hora + "").replace(",", ".")) || 0) + (parseFloat((item.V.hora + "").replace(",", ".")) || 0) + (parseFloat((item.S.hora + "").replace(",", ".")) || 0) + (parseFloat((item.D.hora + "").replace(",", ".")) || 0)
      item.sumaFila = (+Number(item.sumaFila).toFixed(2)) + "".replace(".", ",")
      
      this.$forceUpdate();

      if (parseInt(item.sumaFila) === 0) {
        if (rechazada) {
          this.saveButtonRechazada = true
        } else {
          this.saveButton = true
        }
      } else if (this.sumaColumnaL(rowsToSum) > 24 || this.sumaColumnaM(rowsToSum) > 24 || this.sumaColumnaX(rowsToSum) > 24 || this.sumaColumnaJ(rowsToSum) > 24 ||
        this.sumaColumnaV(rowsToSum) > 24 || this.sumaColumnaS(rowsToSum) > 24 || this.sumaColumnaD(rowsToSum) > 24 || !this.checkActivityNotNull()) {
        if (rechazada) {
          this.saveButtonRechazada = true
        } else {
          this.saveButton = true
        }
      } else {
        if (rechazada) {
          this.saveButtonRechazada = false
        } else {
          this.saveButton = false
        }
      }
      return item.sumaFila

    },

    checkActivityNotNull() {
      let aux = true
      let rowsToCheck = []
      if (this.estadoIA === "Rechazada") {
        rowsToCheck = this.rowsRechazada
      } else {
        rowsToCheck = this.rows
      }
      rowsToCheck.forEach(row => {
        if (row.actividad == null) {
          aux = false
        }
      })
      return aux
    },
    addDefaultDayTime(item, horasDefault, rechazada) {
      if (item.idProyecto == 0) {
        tipoActividadService.retrieveActivitiesProyecto0(true)
          .then((resultActivities) => {
            item.activities = resultActivities.data
          })
      } else if (item.idEstadoProyecto == 3) {
        tipoActividadService.retrieveActivitiesProyectoEstado(true)
          .then((resultActivities) => {
            item.activities = resultActivities.data
          })
      } else {
        tipoActividadService.retrieveActivitiesProyecto(true)
          .then((resultActivities) => {
            item.activities = resultActivities.data
          })
      }
      let diaSemanal = []
      let dias = {
        L: {hora: '', tipoJornada: ''},
        M: {hora: '', tipoJornada: ''},
        X: {hora: '', tipoJornada: ''},
        J: {hora: '', tipoJornada: ''},
        V: {hora: '', tipoJornada: ''},
        S: {hora: '', tipoJornada: ''},
        D: {hora: '', tipoJornada: ''}
      }

      this.calendario.data.forEach(element => {
        let index = this.fechas.indexOf(element.fechaCalendario)
        if (index !== -1) {
          if(item.idEstado === 4){
            diaSemanal[index] = {
              hora: element.tipoJornada.horas,
              tipoJornada: "Rechazada",
            };
          }
          else if (element.tipoJornada === null) {
            diaSemanal[index] = { hora: 8, tipoJornada: "Jornada Normal" };
          } else if(element.tipoDia?.nombre === "Dia Future"){
            diaSemanal[index] = {
              hora: element.tipoJornada.horas,
              tipoJornada: "Dia Future",
            };

          } else if(element.tipoDia?.nombre === "Dia Festivo"){
            diaSemanal[index] = {
              hora: element.tipoJornada.horas,
              tipoJornada: "Dia Festivo",
            };

          } else {
            diaSemanal[index] = {
              hora: element.tipoJornada.horas,
              tipoJornada: element.tipoJornada.nombre,
            };
          }
          }
      })

      for (let i = 0; i <= 6; i++) {
        if (diaSemanal[i] === undefined) {
          diaSemanal[i] = {hora: 8, tipoJornada: 'Jornada Normal'}
        }
      }

      if (!horasDefault) {
        dias.L.hora = Number(diaSemanal[0].hora).toString().replace(".", ",")
        dias.M.hora = Number(diaSemanal[1].hora).toString().replace(".", ",")
        dias.X.hora = Number(diaSemanal[2].hora).toString().replace(".", ",")
        dias.J.hora = Number(diaSemanal[3].hora).toString().replace(".", ",")
        dias.V.hora = Number(diaSemanal[4].hora).toString().replace(".", ",")
        dias.S.hora = Number(diaSemanal[5].hora).toString().replace(".", ",")
        dias.D.hora = Number(diaSemanal[6].hora).toString().replace(".", ",")

        dias.L.tipoJornada = diaSemanal[0].tipoJornada
        dias.M.tipoJornada = diaSemanal[1].tipoJornada
        dias.X.tipoJornada = diaSemanal[2].tipoJornada
        dias.J.tipoJornada = diaSemanal[3].tipoJornada
        dias.V.tipoJornada = diaSemanal[4].tipoJornada
        dias.S.tipoJornada = diaSemanal[5].tipoJornada
        dias.D.tipoJornada = diaSemanal[6].tipoJornada

      } else {
        dias.L.hora = 0
        dias.M.hora = 0
        dias.X.hora = 0
        dias.J.hora = 0
        dias.V.hora = 0
        dias.S.hora = 0
        dias.D.hora = 0


        dias.L.tipoJornada = diaSemanal[0].tipoJornada !== undefined ? diaSemanal[0].tipoJornada : 'Jornada Normal'
        dias.M.tipoJornada = diaSemanal[1].tipoJornada !== undefined ? diaSemanal[1].tipoJornada : 'Jornada Normal'
        dias.X.tipoJornada = diaSemanal[2].tipoJornada !== undefined ? diaSemanal[2].tipoJornada : 'Jornada Normal'
        dias.J.tipoJornada = diaSemanal[3].tipoJornada !== undefined ? diaSemanal[3].tipoJornada : 'Jornada Normal'
        dias.V.tipoJornada = diaSemanal[4].tipoJornada !== undefined ? diaSemanal[4].tipoJornada : 'Jornada Normal'
        dias.S.tipoJornada = diaSemanal[5].tipoJornada !== undefined ? diaSemanal[5].tipoJornada : 'Jornada Normal'
        dias.D.tipoJornada = diaSemanal[6].tipoJornada !== undefined ? diaSemanal[6].tipoJornada : 'Jornada Normal'
      }

      item.dias = dias
      dias.sumaFila = this.sumaFila(item.dias, rechazada)
      item.dias = dias
      item.dias = [item.dias]


      return item
    },
    addRow() {

      this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, false))
      this.deleteEnabled = true
    },
    addRowRechazada() {
      this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, true))
      this.deleteEnabledRechazada = true
    },
    checkNotZero() {
      let aux = true
      let sumaFila = 0
      this.rowsAux.forEach(item => {
        sumaFila = (parseFloat((item.L.hora + "").replace(",", ".")) || 0) + (parseFloat((item.M.hora + "").replace(",", ".")) || 0) + (parseFloat((item.X.hora + "").replace(",", ".")) || 0) + (parseFloat((item.J.hora + "").replace(",", ".")) || 0) + (parseFloat((item.V.hora + "").replace(",", ".")) || 0) + (parseFloat((item.S.hora + "").replace(",", ".")) || 0) + (parseFloat((item.D.hora + "").replace(",", ".")) || 0)
        if (sumaFila === 0) {
          aux = false
        }
      })
      return aux
    },
    removeRow() {
      if (this.rowsToDelete.length !== 0) {
        // TODO
        // Revisar este barrido (¿?)
        this.gestionAvisos('error', this.$t('tDeleteImputation'), this.$t('lDeleteImputation'),
          true, true)
        this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            let deletedRows = 0
            this.rowsToDelete.forEach(i => {
              if (result.isConfirmed && this.rows.length > 1) {
                this.gestionAvisos('success', '', this.$t('lInformDeleteActivity'), false, false)
                this.rows.splice(parseInt(i) - deletedRows, 1)
                deletedRows++
                this.saveButton = this.sumaColumnaL(this.rows) > 24 || this.sumaColumnaM(this.rows) > 24 || this.sumaColumnaX(this.rows) > 24 || this.sumaColumnaJ(this.rows) > 24 ||
                  this.sumaColumnaV(this.rows) > 24 || this.sumaColumnaS(this.rows) > 24 || this.sumaColumnaD(this.rows) > 24 || !this.checkActivityNotNull() || !this.checkNotZero()
              } else if (result.isConfirmed && this.rows.length === 1) {
                this.gestionAvisos('success', '', this.$t('lInformDeleteActivity'), false, false)
                this.rows.splice(parseInt(i) - deletedRows, 1)
                deletedRows++
                this.deleteEnabled = false
                this.saveButton = true
                this.rows.push(this.proyecto0)
              } else if (result.isDismissed) {
                this.gestionAvisos('error', '', this.$t('lInformCancelDeleteActivity'), false, false)
              }
            })
            // Empty rowsToDelete
            this.rowsToDelete = []
            this.$refs.tablaImputaciones.rowsToDelete = []
          })
      }
    },
    removeRowRechazada() {
      if (this.rowsToDeleteRechazada.length !== 0) {
        // TODO
        // Revisar este barrido (¿?)
        this.gestionAvisos('error', this.$t('tDeleteImputation'), this.$t('lDeleteImputation'),
          true, true)
        this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            let deletedRows = 0
            this.rowsToDeleteRechazada.forEach(i => {
              if (result.isConfirmed && this.rowsRechazada.length > 1) {
                this.gestionAvisos('success', '', this.$t('lInformDeleteActivity'), false, false)
                this.rowsRechazada.splice(parseInt(i) - deletedRows, 1)
                deletedRows++
                this.saveButtonRechazada = this.sumaColumnaL(this.rowsRechazada) > 24 || this.sumaColumnaM(this.rowsRechazada) > 24 || this.sumaColumnaX(this.rowsRechazada) > 24 || this.sumaColumnaJ(this.rowsRechazada) > 24 ||
                  this.sumaColumnaV(this.rowsRechazada) > 24 || this.sumaColumnaS(this.rowsRechazada) > 24 || this.sumaColumnaD(this.rowsRechazada) > 24 || !this.checkActivityNotNull() || !this.checkNotZero()
                //this.saveButtonRechazada = false
              } else if (result.isConfirmed && this.rowsRechazada.length === 1) {
                this.gestionAvisos('success', '', this.$t('lInformDeleteActivity'), false, false)
                this.rowsRechazada.splice(parseInt(i) - deletedRows, 1)
                deletedRows++
                this.deleteEnabledRechazada = false
                this.saveButtonRechazada = true
                this.rowsRechazada.push(this.proyecto0)
              } else if (result.isDismissed) {
                this.gestionAvisos('error', '', this.$t('lInformCancelDeleteActivity'), false, false)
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
      } else if (item.idEstado === 3) {
        item.textClass = "inputActivity green--text"
      }
      return item
    },
    sumaColumnaL(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].L.hora.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaM(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].M.hora.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaX(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].X.hora.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaJ(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].J.hora.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaV(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].V.hora.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaS(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].S.hora.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaD(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].D.hora.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2))
    },
    sumaColumnaT(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.dias[0].sumaFila.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },

    getIAsFestivosPendientes(fechaInicio, fechaFin) {
      return new Promise ((resolve) => {

        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;

        imputacionesActividadService
          .getIAPorSemana(fechaInicio, fechaFin, this.selectedIA.idCiaEmpleado, userLogged)
          .then((resultIA) => {
              resultIA.data.imputacionesProyectos.forEach((ia) => {
                  // Comprobamos si son Fiestas Oficiales
                  if (ia.actividad.idTipoActividad === 2 || ia.actividad.idTipoActividad === 13) { 
  
                      let proyecto = { ...ia.proyecto };
                      proyecto.activities = this.proyecto0.activities;
                      
                      proyecto = this.addDefaultDayTime(proyecto, true, true, false); // Crear proyecto base para Fiestas Oficiales
                      proyecto.actividad = ia.actividad;
  
                      // Asignar horas a los días de la semana 
                      proyecto.dias[0].L.hora = ia.horas[6]?.toString()?.replace(".", ",") || "0";
                      proyecto.dias[0].M.hora = ia.horas[5]?.toString()?.replace(".", ",") || "0";
                      proyecto.dias[0].X.hora = ia.horas[4]?.toString()?.replace(".", ",") || "0";
                      proyecto.dias[0].J.hora = ia.horas[3]?.toString()?.replace(".", ",") || "0";
                      proyecto.dias[0].V.hora = ia.horas[2]?.toString()?.replace(".", ",") || "0";
                      proyecto.dias[0].S.hora = ia.horas[1]?.toString()?.replace(".", ",") || "0";
                      proyecto.dias[0].D.hora = ia.horas[0]?.toString()?.replace(".", ",") || "0";
                      // Calcular la suma de la fila
                      proyecto.dias[0].sumaFila = this.sumaFila(proyecto.dias[0], false);

                      // Deshabilitar edición para los festivos y seleccionable de Actividades en Festivos y días FutureSpace
                      this.deshabilitarEdicion(proyecto);
  
                      if (this.estadoIA === ESTADO_RECHAZADA) {
                        this.rowsRechazada.push(JSON.parse(JSON.stringify({...proyecto})))
                        this.rowsRechazadaBeginning = (JSON.parse(JSON.stringify({...proyecto})))

                        if (this.rowsRechazada.length >= 2) {
                            this.deleteEnabled = true
                          }

                      } else {
                        this.rows.push(JSON.parse(JSON.stringify({...proyecto})))
                        this.rowsBeginning.push(JSON.parse(JSON.stringify({...proyecto})))
                        
                        if (this.rows.length >= 2) {
                          this.deleteEnabled = true
                        }
                      }
                  }
              });
  
              this.$forceUpdate();
              resolve(true) // Se cargan datos para la semana
          })
          .catch((error) => {
              console.error("Error al obtener los datos de la semana:", error);
              resolve(false) //No se cargan datos para la semana
              // Manejar errores según sea necesario
          });
      })
    },

    compruebaSiExistenJornadasEspeciales() {
      this.mostrarAvisoJornadaEspecial=false;
      this.calendario.data.forEach((element) => {
        if (this.fechas.includes(element.fechaCalendario) && element.tipoJornada.nombre === "Jornada Especial") {
          if(this.empleado.horasSemanales == 40){
            this.horasSemanales -= 0.5;
          }
          this.mostrarAvisoJornadaEspecial=true;
        }
      });
    },

    getIAsPendientes() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

      this.compruebaSiExistenJornadasEspeciales();

      imputacionesActividadService.getIAPorSemana(this.fechas[0], this.fechas[6], this.selectedIA.idCiaEmpleado,userLogged)
       
      .then((resultIA) => {
        if (resultIA.data.length === 0 || resultIA.data.imputacionesProyectos.length === 0) {
          Promise.all([
                  this.getIAsVacacionesPendientes(),
                  this.getIAsFestivosPendientes(this.fechas[0], this.fechas[6])])
              .then(([vacaciones, festivios]) => {

                if(!vacaciones && !festivios){
                  this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, false));
                  this.rowsBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})));
                  this.saveButton = true;
                }
            });

          }else {
            setTimeout(() => {
              this.getIAsVacacionesPendientes();
            }, 50);
            
            this.getIAsFestivosPendientes(this.fechas[0], this.fechas[6]);

            this.estadoIA = resultIA.data.estadoImputacion.nombre;

            /************ 
             * 
             * Nota: Parece que ya se guarda bien la imputación, sin duplicados.
             * Investigar por qué después de guardar se sale de la pantalla de IAs Pasadas.
             * 
             * *************/
            //Se recorren las imputaciones y se añade la actividad de cada proyecto en el seleccionable 
            resultIA.data.imputacionesProyectos.forEach((ia) => {
              if(ia.actividad.idTipoActividad !== 2 && ia.actividad.idTipoActividad !== 13){
                let proyecto = {...ia.proyecto}

                if(proyecto.idProyecto==0){
                proyecto.activities = this.proyecto0.activities

                }
                else if(ia.actividad.idTipoActividad == 20){
                  proyecto.activities=["Actividad Comercial/Preventa"]

                }
                else if(ia.actividad.idTipoActividad == 21){
                  proyecto.activities=["Desarrollo del Proyecto/Producto"]

                }

                proyecto = this.addDefaultDayTime(proyecto, true, false)
                proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion
                proyecto.actividad = ia.actividad

                proyecto.dias[0].L.hora = ia.horas[6].toString().replace(".", ",")
                proyecto.dias[0].M.hora = ia.horas[5].toString().replace(".", ",")
                proyecto.dias[0].X.hora = ia.horas[4].toString().replace(".", ",")
                proyecto.dias[0].J.hora = ia.horas[3].toString().replace(".", ",")
                proyecto.dias[0].V.hora = ia.horas[2].toString().replace(".", ",")
                proyecto.dias[0].S.hora = ia.horas[1].toString().replace(".", ",")
                proyecto.dias[0].D.hora = ia.horas[0].toString().replace(".", ",")
                proyecto.dias[0].sumaFila = this.sumaFila(proyecto.dias[0], false);

                  this.rows.push(JSON.parse(JSON.stringify({...proyecto})))

                  this.rowsBeginning.push(JSON.parse(JSON.stringify({...proyecto})))
              }

              if (this.rows.length >= 2) {
                this.deleteEnabled = true
              }
              this.$forceUpdate()
            })
          }
        })
        .catch((error) => {
          this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, false))
          this.rowsBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})))
          //this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, true))
          //this.rowsRechazadaBeginning = (JSON.parse(JSON.stringify({...this.proyecto0})))
          this.saveButton = true
        })
    },

    /***************************************************************************************************************************
     * Modificación: se ha realizado un nuevo método para poder representar tanto días sueltos como periodos de vacaciones, se *
     * tiene en cuenta cuantas horas son distintas de cero por cada semana que llega. Si con la primera semana llegan varios   *
     * dias con sus horas distintas de cero, corresponderá a un periodo de vacaciones, de llegar solo un día con sus horas     *
     * distintas de cero, corresponderá a días sueltos, por lo que se esperarán más semanas (una semana por cada día           *
     * solicitado)                                                                                                             *
     ***************************************************************************************************************************/

    getIAsVacacionesPendientes() {
      return new Promise((resolve) => {
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        imputacionesActividadService.getIAVacacionesPorSemana(this.fechas[0], this.fechas[6], this.selectedIA.idCiaEmpleado,userLogged)
          .then((resultIA) => {
            const contadorVacaciones = resultIA.data.length;

            if (resultIA.data.length != 0) {
              resultIA.data.forEach((ia) => {
                let proyecto = {...ia.imputacionesProyectos[0].proyecto}

                if(contadorVacaciones == 1){
                  proyecto.activities = this.proyecto0.activities
                  
                  proyecto = this.addDefaultDayTime(proyecto, true, false)
                  
                  proyecto.idEstado = ia.imputacionesProyectos[0].estadoImputacion.idEstadoImputacion
                  proyecto.actividad = ia.imputacionesProyectos[0].actividad
                  
                  proyecto.dias[0].L.hora = ia.imputacionesProyectos[0].horas[6].toString().replace(".", ",")
                  proyecto.dias[0].M.hora = ia.imputacionesProyectos[0].horas[5].toString().replace(".", ",")
                  proyecto.dias[0].X.hora = ia.imputacionesProyectos[0].horas[4].toString().replace(".", ",")
                  proyecto.dias[0].J.hora = ia.imputacionesProyectos[0].horas[3].toString().replace(".", ",")
                  proyecto.dias[0].V.hora = ia.imputacionesProyectos[0].horas[2].toString().replace(".", ",")
                  proyecto.dias[0].S.hora = ia.imputacionesProyectos[0].horas[1].toString().replace(".", ",")
                  proyecto.dias[0].D.hora = ia.imputacionesProyectos[0].horas[0].toString().replace(".", ",")
                  
                  proyecto.dias[0].sumaFila = this.sumaFila(proyecto.dias[0], false);
                  
                  this.deshabilitarEdicion(proyecto);

                  if (this.estadoIA === ESTADO_RECHAZADA) {
                    this.rowsRechazada.push(JSON.parse(JSON.stringify({...proyecto})))
                    this.rowsRechazadaBeginning = (JSON.parse(JSON.stringify({...proyecto})))

                    if (this.rowsRechazada.length >= 2) {
                        this.deleteEnabled = true
                      }

                  } else {
                    this.rows.push(JSON.parse(JSON.stringify({...proyecto})))
                    this.rowsBeginning.push(JSON.parse(JSON.stringify({...proyecto})))
                    
                    if (this.rows.length >= 2) {
                      this.deleteEnabled = true
                    }
                  }
                  
                  this.$forceUpdate()

                  resolve(true); //Se encontraron datos
                }
                  else //Caso de ----> Días Sueltos de Vacaciones.
                {
                  this.c++;
                  let vacacionesFila = null;

                  if (!vacacionesFila) {
                    // Inicializar fila de vacaciones si no existe
                    vacacionesFila = JSON.parse(
                      JSON.stringify(this.addDefaultDayTime(proyecto, true, true, false))
                    );
                    vacacionesFila.activities = this.activitiesNoFilter;
                    vacacionesFila.idEstado = ia.imputacionesProyectos[0].estadoImputacion.idEstadoImputacion;
                    vacacionesFila.actividad = ia.imputacionesProyectos[0].actividad;
                  }
                  
                  vacacionesFila.activities = this.proyecto0.activities
  
                  //proyecto = this.addDefaultDayTime(proyecto, true, false)
                  vacacionesFila.idEstado = ia.imputacionesProyectos[0].estadoImputacion.idEstadoImputacion
                  vacacionesFila.actividad = ia.imputacionesProyectos[0].actividad
  
                  vacacionesFila.dias[0].L.hora = ia.imputacionesProyectos[0].horas[6].toString().replace(".", ",")
                  vacacionesFila.dias[0].M.hora = ia.imputacionesProyectos[0].horas[5].toString().replace(".", ",")
                  vacacionesFila.dias[0].X.hora = ia.imputacionesProyectos[0].horas[4].toString().replace(".", ",")
                  vacacionesFila.dias[0].J.hora = ia.imputacionesProyectos[0].horas[3].toString().replace(".", ",")
                  vacacionesFila.dias[0].V.hora = ia.imputacionesProyectos[0].horas[2].toString().replace(".", ",")
                  vacacionesFila.dias[0].S.hora = ia.imputacionesProyectos[0].horas[1].toString().replace(".", ",")
                  vacacionesFila.dias[0].D.hora = ia.imputacionesProyectos[0].horas[0].toString().replace(".", ",")
                  vacacionesFila.dias[0].sumaFila = this.sumaFila(vacacionesFila.dias[0], false);
                  

                  this.semana.activities = this.proyecto0.activities //Se rellena el objeto a mostrar en cada fila.
                  this.semana.idEstado = ia.imputacionesProyectos[0].estadoImputacion.idEstadoImputacion
                  this.semana.actividad = ia.imputacionesProyectos[0].actividad
                  this.semana.idProyecto = vacacionesFila.idProyecto
                  this.semana.nombre = vacacionesFila.nombre
                  
                  const diasSemana = ["L", "M", "X", "J", "V", "S", "D"];

                  diasSemana.forEach((dia, index) => {
                    if (vacacionesFila.dias[0][dia].hora != 0) {
                      this.semana.dias[0][dia].hora = vacacionesFila.dias[0][dia].hora;
                    }
                    this.semana.dias[0][dia].tipoJornada = vacacionesFila.dias[0][dia].tipoJornada;
                    this.contadorHoras += parseFloat((vacacionesFila.dias[0][dia].hora || "0").toString().replace(",","."));
                  });

                  this.semana.dias[0].sumaFila = parseFloat(this.contadorHoras);

                    if(this.c /*> 1*/== resultIA.data.length) //Este "if" con "c" sirve para que "fusione" en una sola fila todos los días sueltos y no muestre una fila...
                  {             //...por cada día suelto de vacaciones solicitado.
                      if (this.estadoIA === ESTADO_RECHAZADA) {
                        this.rowsRechazada.push(JSON.parse(JSON.stringify({...this.semana})))
                        this.rowsRechazadaBeginning = (JSON.parse(JSON.stringify({...this.semana})))

                        if (this.rowsRechazada.length >= 2) {
                            this.deleteEnabled = true
                          }

                      } else {
                        this.rows.push(JSON.parse(JSON.stringify({...this.semana})))
                        this.rowsBeginning.push(JSON.parse(JSON.stringify({...this.semana})))
                        
                        if (this.rows.length >= 2) {
                          this.deleteEnabled = true
                        }
                      }
                    this.$forceUpdate()
                  }
                  resolve(true)
                }
              })
            }
          })
          .catch((error) => {
              this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, false))
              this.rowsBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})))
              this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, true))
              this.rowsRechazadaBeginning = (JSON.parse(JSON.stringify({...this.proyecto0})))
              this.saveButton = true
              resolve(false) //No se encontraron datos
          })

      })
    },

    /**
   * Recupera IAs Rechazadas por el PL, Validador o mánager. Muestra el periodo de imputación semanal agregando el
   * color rojo a la imputación a proyecto que ha sido rechazada.
   */
    getIAsRechazadas() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService.getIARechazada(this.fechas[0], this.fechas[6], this.selectedIA.idCiaEmpleado,userLogged)
        .then((resultRechazada) => {

          if (resultRechazada.data.length === 0||resultRechazada.data.imputacionesProyectos.length === 0) {
            Promise.all([
              this.getIAsVacacionesPendientes(),
              this.getIAsFestivosPendientes(this.fechas[0], this.fechas[6])]).then(([vacaciones, festivios]) => {
                if(!vacaciones && !festivios){
                  this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, false));
                  this.rowsRechazadaBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})));
                  this.saveButton = true;
                }
            });

          } else {
            this.getIAsVacacionesPendientes();

            this.estadoIA = resultRechazada.data.estadoImputacion.nombre

            resultRechazada.data.imputacionesProyectos.forEach((ia) => {
              let proyecto = {...ia.proyecto}
              proyecto.actividad = ia.actividad
              
              if(proyecto.idProyecto==0){
              proyecto.activities = this.proyecto0.activities

              }
              else if(ia.actividad.idTipoActividad == 20){
                  proyecto.activities=["Actividad Comercial/Preventa"]

              }
              else if(ia.actividad.idTipoActividad == 21){
                proyecto.activities=["Desarrollo del Proyecto/Producto"]

              }

              proyecto.idImputacionProyecto = ia.idImputacionProyecto;
              proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion;

              proyecto = this.addTextColor(this.addDefaultDayTime(proyecto, true, true))
             
              proyecto.dias[0].L.hora = ia.horas[6].toString().replace(".", ",")
              proyecto.dias[0].M.hora = ia.horas[5].toString().replace(".", ",")
              proyecto.dias[0].X.hora = ia.horas[4].toString().replace(".", ",")
              proyecto.dias[0].J.hora = ia.horas[3].toString().replace(".", ",")
              proyecto.dias[0].V.hora = ia.horas[2].toString().replace(".", ",")
              proyecto.dias[0].S.hora = ia.horas[1].toString().replace(".", ",")
              proyecto.dias[0].D.hora = ia.horas[0].toString().replace(".", ",")
              proyecto.dias[0].sumaFila = this.sumaFila(proyecto.dias[0], true);

              this.deshabilitarEdicion(proyecto);

              this.rowsRechazada.push(JSON.parse(JSON.stringify({...proyecto})))
              this.rowsRechazadaBeginning.push(JSON.parse(JSON.stringify({...proyecto})))

              if (this.rowsRechazada.length >= 2) {
                this.deleteEnabledRechazada = true
              }
              this.$forceUpdate()
            })
          }
        }).catch((error) => {
            this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, false))
            this.rowsBeginning.push(JSON.parse(JSON.stringify({...this.proyecto0})))
            this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, true))
            this.rowsRechazadaBeginning = (JSON.parse(JSON.stringify({...this.proyecto0})))
            this.saveButton = true
        })
    },

    /**
     * Metodo para deshabilitar la edición de una actividad y/0 las horas de una imputación a proyecto.
     * @param {*} proyecto Objeto con las imputaciones a poryectos de un periodo imputación determinado
     */
    deshabilitarEdicion(proyecto) {
      let vacaciones = proyecto.actividad.nombre === "Vacaciones";
      let festivos = proyecto.actividad.nombre === "Fiestas Oficiales";
      let diasFuture = proyecto.actividad.nombre === "Dias Future Space";

      /* Verifica si la actividad es vacaciones o festivos y deshabilita la edición de las horas*/
      if (vacaciones ||  festivos) {
        const dias = ["L", "M", "X", "J", "V", "S", "D"];

        dias.forEach((dia) => {
          proyecto.dias[0][dia].deshabilitado = true;
        });
       
      }
      /* Verifica si la actividad es vacaciones, dias Future Space o festivos y deshabilita el seleccionable de actividad */
      if (vacaciones ||  festivos || diasFuture) {
          proyecto.desplegableDeshabilitado = true;
        }

      return proyecto;
    },
  },
  created() {
    this.messageSpinner = this.$t('lOnlyLoading')
    this.activaSpinner()
    
    this.selectedIA = this.$route.params;
    //Se guarda el id del empleado que se van a mostrar sus imputaciones
    const idCiaEmpleadoConsulta = this.selectedIA.idCiaEmpleado;
    const empleadoLogado = JSON.parse(this.$store.getters.user).idCiaEmpleado;
    //Se obtiene las horas que trabaja a la semana
    this.obtenerHorasSemanales(idCiaEmpleadoConsulta, empleadoLogado);

    Date.prototype.GetDaysOfWeek = function (date) {
      let fechas = []
      fechas[0] = new Date(date.setDate(date.getDate() - date.getDay() + (date.getDay() === 0 ? -6 : 1))).toISOString().substring(0, 10)
      fechas[1] = new Date(date.setDate(date.getDate() - date.getDay() + (date.getDay() === 0 ? -6 : 1) + 1)).toISOString().substring(0, 10)
      fechas[2] = new Date(date.setDate(date.getDate() - date.getDay() + (date.getDay() === 0 ? -6 : 1) + 2)).toISOString().substring(0, 10)
      fechas[3] = new Date(date.setDate(date.getDate() - date.getDay() + (date.getDay() === 0 ? -6 : 1) + 3)).toISOString().substring(0, 10)
      fechas[4] = new Date(date.setDate(date.getDate() - date.getDay() + (date.getDay() === 0 ? -6 : 1) + 4)).toISOString().substring(0, 10)
      fechas[5] = new Date(date.setDate(date.getDate() - date.getDay() + (date.getDay() === 0 ? -6 : 1) + 5)).toISOString().substring(0, 10)
      fechas[6] = new Date(date.setDate(date.getDate() - date.getDay() + (date.getDay() === 0 ? -6 : 1) + 6)).toISOString().substring(0, 10)

      return fechas
    }

    let fecha = new Date();
    let fechaFormato = fecha.toISOString().substring(0, 10);

    this.fechas = fecha.GetDaysOfWeek(new Date(this.selectedIA.fechaInicio));
    /*En función de donde se haya redirigido a esta vista el objeto selectedIA viene de una forma u otra por eso
    se evalua el tipo en la linea de abajo
     */
    typeof (this.selectedIA.estadoImputacion) == "object" ? this.estadoIA = this.selectedIA.estadoImputacion.nombre :
      this.estadoIA = this.selectedIA.estadoImputacion


    this.user = JSON.parse(this.$store.getters.user);
    let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
    proyectoService.retrieveProjectInfo(0,userLogged)
      .then((result) => {

        this.proyecto0 = result.data.proyecto
        this.proyecto0.idEstado = 2
        this.proyecto0.actividad = null

        tipoActividadService.retrieveActivitiesProyecto0(true)
          .then((resultActivities) => {
            this.proyecto0.activities = resultActivities.data

            calendarioService.getCalendarByOfficeAndYear(this.user.oficina.idOficina, fecha.getFullYear())
              .then((resultCalendario) => {
                this.calendario = resultCalendario
                this.proyecto0 = this.addDefaultDayTime(this.proyecto0, true, false)

                if (this.estadoIA === ESTADO_RECHAZADA) {
                  this.getIAsRechazadas();
                  /**Modificacion: añado esta comprobación y llamo al método getIasPendientes para que los datos correspondientes a la ia a editar aparezcan. */
                } else if(this.estadoIA === ESTADO_PENDIENTE||this.estadoIA === ESTADO_COMPLETADA ||this.estadoIA === ESTADO_VALIDADA ||this.estadoIA === ESTADO_MODIFICADA){
                  this.getIAsPendientes();
                }
              })
          })

      })
      .finally(() => {
        this.desactivaSpinner()
      })
  }
}
</script>

<style scoped>
.input-number >>> input {
  text-align: center;
}

.text-red {
  color: #dd5555 !important;
  font-weight: bold;
}

.text-green {
  color: #54bd54 !important;
  font-weight: bold;
}
</style>
