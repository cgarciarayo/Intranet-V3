<template>
  <div id="ImputacionesActividadSemanal">
    <dialog-avisos
      ref="modalDialog"
      :string="stringAviso"
      :title="titleAviso"
      :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon"
      :persistent="isPersistent"
    >
    </dialog-avisos>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner" :message="message" />
    <v-card color="background3" class="rounded-xl cabeceraStyle" elevation="0">
      <v-row class="mt-5 mb-5 ml-0">
        <div v-if="pageTitle">
          <h2>{{ this.pageTitle }}</h2>
        </div>
      </v-row>
      <v-card-subtitle class="pa-0 ma-0">
        <v-row>
          <v-col cols="auto">
            <span
              style="background-color:#026FC1; border-radius: 3px; padding-right:19px; margin-right:5px"
            ></span>
            <label>{{ this.$t("lDayFuture") }}</label>
          </v-col>
          <v-col cols="auto" class="ml-4">
            <span
              style="background-color:#F5207C; border-radius: 3px; padding-right:19px; margin-right:5px"
            ></span>
            <label>{{ this.$t("lDayFestive") }}</label>
          </v-col>
          <v-col cols="auto" class="ml-4" v-if="!isDark">
            <span
              style="background-color:#E6FBFE; border-radius: 3px; padding-right:19px; margin-right:5px"
            ></span>
            <label>{{ this.$t("lWorkingScheduleSpecial") }}</label>
          </v-col>
          <v-col cols="auto" class="ml-4" v-else>
            <span
              style="background-color: #123142; border-radius: 3px; padding-right:19px; margin-right:5px"
            ></span>
            <label>{{ this.$t("lWorkingScheduleSpecial") }}</label>
          </v-col>
        </v-row>
      </v-card-subtitle>
    </v-card>
    <v-card
      color="background3"
      class="rounded-xl card-consultas mt-5 mr-3 ml-3 px-3 mx-2 pa-5 pb-16 mb-10"
      elevation="0"
      v-if="iaRechazada"
    >
      <v-card-title class="mx-0 px-0">
        <v-row>
          <h3 class="ml-5 my-3">{{ $t("lActivityAllocationRejected") }}</h3>
        </v-row>
      </v-card-title>
      <v-spacer></v-spacer>
      <v-row class="mb-2 d-flex justify-space-between">
        <div style="width: 50% !important;">
          <v-row class="ml-3 mt-3">
            <p class=" font-weight-bold ml-2">{{ $t("lEstadoIAs") }}:</p>
            <p
              class="ml-2 mb-0 color-pendiente"
              v-if="estadoIARechazada === 'Pendiente'"
            >
              {{ estadoIARechazada }}
            </p>
            <p
              class="ml-2 mb-0 color-completada"
              v-else-if="estadoIARechazada === 'Completada'"
            >
              {{ estadoIARechazada }}
            </p>
            <p
              class="ml-2 mb-0 color-rechazada"
              v-else-if="estadoIARechazada === 'Rechazada'"
            >
              {{ estadoIARechazada }}
            </p>
            <p class="ml-2 mb-0 color-modificada" v-else>
              {{ estadoIARechazada }}
            </p>
          </v-row>
        </div>
        <div class="mr-5">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                color="secondary"
                tile
                fab
                small
                elevation="0"
                class="mx-2 btn-reporte-ias"
                v-bind="attrs"
                v-on="on"
                @click="addRowRechazada()"
              >
                <v-icon>mdi-plus</v-icon>
              </v-btn>
            </template>
            <span>{{ this.$t("bAddRow") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                color="secondary"
                tile
                fab
                small
                elevation="0"
                class="mx-2 btn-reporte-ias"
                v-bind="attrs"
                v-on="on"
                :disabled="saveButtonRechazada"
                @click="saveIARechazada"
              >
                <v-icon>mdi-content-save-outline</v-icon>
              </v-btn>
            </template>
            <span>{{ this.$t("bSave") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                color="secondary"
                tile
                fab
                small
                elevation="0"
                class="mx-2 btn-reporte-ias"
                v-bind="attrs"
                v-on="on"
                @click="removeRowRechazada()"
              >
                <v-icon>mdi-trash-can</v-icon>
              </v-btn>
            </template>
            <span>{{ this.$t("bDeleteRow") }}</span>
          </v-tooltip>
        </div>
      </v-row>
      <tabla-imputacion-ias
        class="mt-10"
        :rows="rowsRechazada"
        :headers="headers"
        :horasSemanales="horasSemanales"
        :periodo="fechasAnterior"
        @delete-rows="deleteRowsRechazada"
        :proyecto-original="proyecto0"
        :user="user"
        :calendario="calendario"
        :periodo-inicial="fechasAnterior[0]"
        :periodo-final="fechasAnterior[6]"
        :fechas-actual="fechasActual"
        ref="tablaImputaciones"
        @save-button="(disabled) => (this.saveButtonRechazada = disabled)"
        @rows-beginning="(value) => (this.rowsRechazada = value)"
      ></tabla-imputacion-ias>
      <v-row>
        <v-col cols="auto" class="mt-6"
          ><span class="font-weight-bold">{{ $t("tNote") }}: </span
          >{{ $t("tMessageIA") }}
        </v-col>
      </v-row>
    </v-card>
    <v-card
      color="background3"
      class="rounded-xl card-consultas mt-5 mr-3 ml-3 px-3 mx-2 pa-5 pb-16 mb-10"
      elevation="0"
    >
      <v-card-title>
        <h3 class="ml-2">
          {{ this.user.idCiaEmpleado }} - {{ this.user.nombre }}
          {{ this.user.primerApellido }} {{ this.user.segundoApellido }}
        </h3>
      </v-card-title>
      <v-card-text>
        <v-row class="pa-2 mt-1 ml-1">
          <v-icon color="#026FC1">mdi-wifi-alert</v-icon>
          <p class="ml-5 mb-0">{{ $t("lEstadoIAs") }}:</p>
          <p class="ml-2 mb-0 color-pendiente" v-if="estadoIA === 'Pendiente'">
            {{ estadoIA }}
          </p>
          <p
            class="ml-2 mb-0 color-completada"
            v-else-if="estadoIA === 'Completada'"
          >
            {{ estadoIA }}
          </p>
          <p
            class="ml-2 mb-0 color-rechazada"
            v-else-if="estadoIA === 'Rechazada'"
          >
            {{ estadoIA }}
          </p>
          <p class="ml-2 mb-0 color-completada" v-else>{{ estadoIA }}</p>
        </v-row>
        <v-row class="pa-2 mt-1 ml-1">
          <v-icon color="#026FC1">mdi-calendar-multiselect</v-icon>
          <p class="ml-5 mb-0">{{ $t("lPeriod") }}:</p>
          <p class="ml-5 mb-0">{{ getPeriodo() }}</p>
        </v-row>
        <v-row>
          <v-col cols="12" sm="2"> </v-col>
          <v-col cols="12" sm="2"> </v-col>
          <v-col cols="12" sm="8" align="right">
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                  color="secondary"
                  tile
                  fab
                  small
                  elevation="0"
                  class="mx-2 btn-reporte-ias"
                  v-bind="attrs"
                  v-on="on"
                  @click="addRow()"
                >
                  <v-icon>mdi-plus</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t("bAddRow") }}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                  color="secondary"
                  tile
                  fab
                  small
                  elevation="0"
                  class="mx-2 btn-reporte-ias"
                  v-bind="attrs"
                  v-on="on"
                  :disabled="saveButtonDisabled"
                  @click="saveIA()"
                >
                  <v-icon>mdi-content-save-outline</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t("bSave") }}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                  color="secondary"
                  tile
                  fab
                  small
                  elevation="0"
                  class="mx-2 btn-reporte-ias"
                  v-bind="attrs"
                  v-on="on"
                  v-show="pastWeekButton"
                  @click="changeWeekIA(false)"
                >
                  <v-icon>mdi-subdirectory-arrow-left</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t("bPreviousWeek") }}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                  color="secondary"
                  tile
                  fab
                  small
                  elevation="0"
                  class="mx-2 btn-reporte-ias"
                  v-bind="attrs"
                  v-on="on"
                  v-show="currentWeekButton"
                  @click="changeWeekIA(true)"
                >
                  <v-icon>mdi-subdirectory-arrow-right</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t("bCurrentWeek") }}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                  color="secondary"
                  tile
                  fab
                  small
                  elevation="0"
                  class="mx-2 btn-reporte-ias"
                  v-bind="attrs"
                  v-on="on"
                  @click="removeRow()"
                  :disabled="removeRowButtonDisabled"
                >
                  <v-icon>mdi-trash-can</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t("bDeleteRow") }}</span>
            </v-tooltip>
          </v-col>
        </v-row>
      </v-card-text>
      <tabla-imputacion-ias
        class="mt-10"
        :rows="rows"
        :headers="headers"
        :horas-semanales="horasSemanales"
        :periodo-inicial="fechasActual[0]"
        :periodo-final="fechasActual[6]"
        @delete-rows="deleteRows"
        :proyecto-original="proyecto0"
        :user="user"
        :calendario="calendario"
        :fechas-actual="fechasActual"
        :fechas-anterior="fechasAnterior"
        ref="tablaImputaciones"
        :id-estado-imputacion="idEstadoImputacion"
        @save-button="(disabled) => (this.saveButton = disabled)"
        @rows-beginning="(value) => (this.rows = value)"
        @update-rows="(value) => (this.rowsAux = value)"
      >
      </tabla-imputacion-ias>
    </v-card>
  </div>
</template>

<script>
import { proyectoService } from "@/services/proyectos/proyecto.service";
import { calendarioService } from "@/services/mantenimiento/calendario.service";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import tablaImputacionIas from "@/components/TablaImputacionIas";
import LoadSpinner from "../../components/LoadSpinner.vue";
import DialogAvisos from "@/components/Avisos/Dialog";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service";
import { empleadosService } from "@/services/mantenimiento/empleados.service";

const ESTADO_VALIDADA = 3;
const PENDIENTE = "Pendiente";
const FESTIVO = "Dia Festivo";
const FUTURE = "Dia Future";

export default {
  name: "imputacionActividadSemanal",

  beforeRouteLeave(to, from, next) {
    let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
    if (!this.iaRechazada) {
      if (!this.rowsEquals(this.rows, this.rowsBeginning)) {
        this.gestionAvisos(
          "question",
          this.$t("tSaveChanges"),
          this.$t("lSaveChanges"),
          false,
          true
        );
        this.$refs.modalDialog.popUpPromise().then((result) => {
          if (result.isConfirmed) {
            let saveIA = new Promise((resolve) => {
              this.alertSaveIA = false;
              let resultado = false;
              this.rows.forEach((row) => {
                if (row.actividad === null) {
                  this.gestionAvisos(
                    "error",
                    "Error",
                    "No se pueden guardar filas sin actividades seleccionadas",
                    false,
                    false
                  );
                  this.alertSaveIA = true;
                }
              });
              if (
                this.sumaColumnaL(this.rows) > 24 ||
                this.sumaColumnaM(this.rows) > 24 ||
                this.sumaColumnaX(this.rows) > 24 ||
                this.sumaColumnaJ(this.rows) > 24 ||
                this.sumaColumnaV(this.rows) > 24 ||
                this.sumaColumnaS(this.rows) > 24 ||
                this.sumaColumnaD(this.rows) > 24
              ) {
                this.alertHorasSaveIA = true;
                resultado = false;
              }
              if (this.alertSaveIA) {
                resultado = false;
              }
              this.remapeoPrevioAlEnvioDeDatos(false);

              this.message = this.$t("lOnlySaving");
              this.activaSpinner();
              imputacionesActividadService
                .saveIA(this.imputacionActividad, 0,userLogged)
                .then(() => {
                  this.gestionAvisos(
                    "success",
                    this.$t("tSaveIA"),
                    this.$t("lSaveIA"),
                    false,
                    false
                  );
                  this.rowsBeginning = [];
                  this.rows.forEach((row) => {
                    this.rowsBeginning.push(row);
                  });
                  resultado = true;
                })
                .catch((error) => {
                  resultado = false;
                  this.gestionAvisos(
                    "error",
                    this.$t("tErrorAlert"),
                    this.$t("e" + error.response.headers["errorKey"]),
                    false,
                    false
                  );
                })
                .finally(() => {
                  this.desactivaSpinner();
                  setTimeout(resolve(resultado), 500);
                });
            });
            saveIA.then((value) => {
              if (value) {
                next();
              }
            });
          } else if (result.isDenied) {
            next();
          } else if (result.isDismissed) {
            next(false);
          }
        });
      } else {
        next();
      }
    } else if (this.iaRechazada) {
      if (this.rowsEquals(this.rowsRechazada, this.rowsRechazadaBeginning)) {
        this.gestionAvisos(
          "question",
          this.$t("tSaveChanges"),
          this.$t("lSaveChanges"),
          false,
          true
        );
        this.$refs.modalDialog.popUpPromise().then((result) => {
          if (result.isConfirmed) {
            let saveIaRechazadaLeave = new Promise((resolve) => {
              this.alertSaveIARechazada = false;
              let resultado = false;
              this.rowsRechazada.forEach((row) => {
                if (row.actividad === null) {
                  this.alertSaveIARechazada = true;
                  row.actividadNull = true;
                }
                //this.idsProyectos.push(row.idProyecto)
              });
              if (
                this.sumaColumnaL(this.rowsRechazada) > 24 ||
                this.sumaColumnaM(this.rowsRechazada) > 24 ||
                this.sumaColumnaX(this.rowsRechazada) > 24 ||
                this.sumaColumnaJ(this.rowsRechazada) > 24 ||
                this.sumaColumnaV(this.rowsRechazada) > 24 ||
                this.sumaColumnaS(this.rowsRechazada) > 24 ||
                this.sumaColumnaD(this.rowsRechazada) > 24
              ) {
                this.alertHorasSaveIA = true;
                resultado = false;
              }
              if (this.alertSaveIARechazada) {
                resultado = false;
              }
              this.message = this.$t("lOnlySaving");
              this.activaSpinner();
              this.remapeoPrevioAlEnvioDeDatos(true);

              imputacionesActividadService
                .saveIA(this.imputacionActividad, 0,userLogged)
                .then(() => {
                  this.rowsRechazadaBeginning = [];
                  this.rowsRechazada.forEach((row) => {
                    this.rowsRechazadaBeginning.push(row);
                  });
                  this.iaRechazada = false;
                  this.gestionAvisos(
                    "success",
                    this.$t("tSaveIA"),
                    this.$t("lSaveIA"),
                    false,
                    false
                  );
                  resultado = true;
                })
                .catch(() => {
                  this.gestionAvisos(
                    "error",
                    this.$t("e1104"),
                    this.$t("e1105"),
                    false,
                    false
                  );
                  resultado = false;
                })
                .finally(() => {
                  this.desactivaSpinner();
                  resolve(resultado);
                });
            });
            saveIaRechazadaLeave.then((value) => {
              if (value) {
                next();
              }
            });
          } else if (result.isDenied) {
            next();
          } else if (result.isDismissed) {
            next(false);
          }
        });
      } else {
        next();
      }
    }
  },
  components: {
    DialogAvisos,
    tablaImputacionIas,
    LoadSpinner,
  },
  data() {
    return {
      semana: {
        //Objeto para mostrar las filas.
        idEstado: null,
        actividad: null,
        activities: null,
        idProyecto: null,
        nombre: null,
        dias: [
          {
            L: { hora: "0", deshabilitado: true },
            M: { hora: "0", deshabilitado: true },
            X: { hora: "0", deshabilitado: true },
            J: { hora: "0", deshabilitado: true },
            V: { hora: "0", deshabilitado: true },
            S: { hora: "0", deshabilitado: true },
            D: { hora: "0", deshabilitado: true },
            sumaFila: "0",
          },
        ],
        desplegableDeshabilitado: true,
      },
      contadorHoras: 0,
      contadorComprobante: 0,
      c: 0,

      horasSemanales: null,
      empleado: null,
      isPersistent: false,
      titleAviso: "",
      stringAviso: "",
      buttonYesOrNo: false,
      icon: "",
      result: null,
      estadoIA: "",
      estadoIARechazada: "",
      initialDate: "",
      calendarInitialDate: false,
      finalDate: "",
      calendarFinalDate: false,
      headers: [
        {
          text: this.$t("lCode"),
          value: "idProyecto",
          sortable: false,
          align: "start",
          width: "8%",
          class: "headerTableColor",
        },
        {
          text: this.$t("hProjectName"),
          value: "nombre",
          align: "start",
          sortable: false,
          filterable: false,
          width: "17%",
          class: "headerTableColor",
        },
        {
          text: this.$t("lActivity"),
          value: "actividad",
          align: "start",
          sortable: false,
          width: "25%",
          class: "headerTableColor",
        },
        {
          text: this.$t("lDaysOfWeek"),
          value: "dias",
          sortable: false,
          width: "50%",
          align: "start",
          class: "headerTableColor",
        },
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
      activitiesNoFilter: [],
      calendario: null,
      fechas: [],
      fechasAnterior: [],
      fechasActual: [],
      fechaInicio: '',
      fechaFin: '',
      pastWeekButton: new Date().getDay() === 1 || new Date().getDay() === 2,
      currentWeekButton: false,
      currentWeek: true,
      imputationData: {},
      imputacionActividad: {},
      imputaciones: [],
      monthNames: [
        "enero",
        "febrero",
        "marzo",
        "abril",
        "mayo",
        "junio",
        "julio",
        "agosto",
        "septiembre",
        "octubre",
        "noviembre",
        "diciembre",
      ],
      alertSaveIA: false,
      alertSaveIARechazada: false,
      alertHorasSaveIA: false,
      rowsToDelete: [],
      rowsToDeleteRechazada: [],
      periodoSemanal: [],
      truerow: false,
      proyectoAuxiliar: {},
      saveButton: true,
      saveButtonRechazada: true,
      idEmpleadoManager: null,
      idCiasRTs: [],
      idsProyectos: [],
      rts: [],

      idEstadoImputacion: null,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: "",

      diaFestivo: false,
      diaFuture: false,
      diasFuture: [],
      diasFestivos: [],
      diasVacacionesValidados: [],
      fechasPermisos: [],
      diasPermisosValidados: [],
      diasVacacionesImputacion: [],
    };
  },
  computed: {
    saveButtonDisabled() {
      return this.saveButton;
    },
    removeRowButtonDisabled() {
      return this.rows.length === (0 || 1);
    },
    pageTitle() {
      return this.$route.meta.title;
    },
    isEnabled() {
      return this.rows.length > 1;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  methods: {
    obtenerHorasSemanales() {
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado;
      empleadosService
        .getEmployeesByIdCia(this.idCiaEmpleado,this.idCiaEmpleado)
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
    activaSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactivaSpinner() {
      this.dialogLoadSpinner = false;
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;

      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    getPeriodo() {
      if (this.currentWeek && this.fechasActual.length !== 0) {
        return (
          this.fechasActual[0].split("-")[2] +
          " " +
          this.monthNames[
            parseInt(this.fechasActual[0].split("-")[1], 10) - 1
          ] +
          " - " +
          this.fechasActual[6].split("-")[2] +
          " " +
          this.monthNames[parseInt(this.fechasActual[6].split("-")[1], 10) - 1]
        );
      } else if (this.fechasAnterior.length !== 0) {
        return (
          this.fechasAnterior[0].split("-")[2] +
          " " +
          this.monthNames[
            parseInt(this.fechasAnterior[0].split("-")[1], 10) - 1
          ] +
          " - " +
          this.fechasAnterior[6].split("-")[2] +
          " " +
          this.monthNames[
            parseInt(this.fechasAnterior[6].split("-")[1], 10) - 1
          ]
        );
      }
    },
    deleteRows(rowsDelete) {
      this.rowsToDelete = rowsDelete;
    },
    deleteRowsRechazada(rowsDelete) {
      this.rowsToDeleteRechazada = rowsDelete;
    },

    rowsEquals(rows, rows2) {
      let equals = true;

      if (Object.keys(rows).length !== Object.keys(rows2).length) {
        if (this.validaImputaciones(rows)) {
          equals = false;
        }
      } else {
        if (this.validaImputaciones(rows)) {
          let i = 0;
          rows.forEach((row) => {
            if (
              (row.actividad !== null &&
                rows2[i].actividad !== null &&
                row.actividad.idTipoActividad !==
                  rows2[i].actividad.idTipoActividad) ||
              (row.actividad !== null && rows2[i].actividad == null) ||
              (row.actividad == null && rows2[i].actividad !== null) ||
              row.dias[0].L.hora !== rows2[i].dias[0].L.hora ||
              row.dias[0].M.hora !== rows2[i].dias[0].M.hora ||
              row.dias[0].X.hora !== rows2[i].dias[0].X.hora ||
              row.dias[0].J.hora !== rows2[i].dias[0].J.hora ||
              row.dias[0].V.hora !== rows2[i].dias[0].V.hora ||
              row.dias[0].S.hora !== rows2[i].dias[0].S.hora ||
              row.dias[0].D.hora !== rows2[i].dias[0].D.hora
            ) {
              equals = false;
            }

            i++;
          });
        }
      }

      return equals;
    },
    validaImputaciones(rows) {
      let valida = false;

      rows.forEach((row) => {
        if (
          row.actividad === null ||
          row.actividad === undefined ||
          (row.dias[0].L.hora == 0 &&
            row.dias[0].M.hora == 0 &&
            row.dias[0].X.hora == 0 &&
            row.dias[0].J.hora == 0 &&
            row.dias[0].V.hora == 0 &&
            row.dias[0].S.hora == 0 &&
            row.dias[0].D.hora == 0)
        ) {
          valida = false;
        } else {
          valida = true;
        }
      });

      return valida;
    },
    remapeoPrevioAlEnvioDeDatos(rechazada) {
      if (rechazada) {
        this.filas = this.rowsRechazada;
        this.imputacionActividad.fechaInicio = this.fechasAnterior[0];
        this.imputacionActividad.fechaFin = this.fechasAnterior[6];
      } else {
        this.filas = this.rows;
        if (this.currentWeek) {
          this.imputacionActividad.fechaInicio = this.fechas[0];
          this.imputacionActividad.fechaFin = this.fechas[6];
        } else {
          this.imputacionActividad.fechaInicio = this.fechasAnterior[0];
          this.imputacionActividad.fechaFin = this.fechasAnterior[6];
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
      this.imputacionActividad.imputaciones = [];
      let imputacion = {};
      let horas = [];
      this.filas.forEach((row) => {
        if(row.actividad.idTipoActividad != 1){
          imputacion = {};
        imputacion.idProyecto = row.idProyecto;
        imputacion.idTipoActividad = row.actividad.idTipoActividad;
        if (row.idEstado !== 3 && rechazada) {
          row.idEstado = 5;
        }
        imputacion.idEstado = row.idEstado;
        imputacion.idImputacionProyecto = row.idImputacionProyecto;

        horas = [];
        horas.push(
          parseFloat(row.dias[0].L.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].M.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].X.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].J.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].V.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].S.hora.toString().replace(",", ".")),
          parseFloat(row.dias[0].D.hora.toString().replace(",", "."))
        );
        imputacion.horas = horas;
        this.imputacionActividad.imputaciones.push(imputacion);
        }
        
      });
    },
    saveIA() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.alertSaveIA = false;
      this.rows.forEach((row) => {
        if (row.actividad === null) {
          this.alertSaveIA = this.truerow = true;
        }
      });
      if (
        this.sumaColumnaL(this.rows) > 24 ||
        this.sumaColumnaM(this.rows) > 24 ||
        this.sumaColumnaX(this.rows) > 24 ||
        this.sumaColumnaJ(this.rows) > 24 ||
        this.sumaColumnaV(this.rows) > 24 ||
        this.sumaColumnaS(this.rows) > 24 ||
        this.sumaColumnaD(this.rows) > 24
      ) {
        this.alertHorasSaveIA = true;
        return false;
      }
      if (this.alertSaveIA) {
        return false;
      }
      this.remapeoPrevioAlEnvioDeDatos(false);

      this.message = this.$t("lSaving");
      this.activaSpinner();
      imputacionesActividadService
        .saveIA(this.imputacionActividad, 0,userLogged)
        .then(() => {
          this.gestionAvisos(
            "success",
            this.$t("tSaveIA"),
            this.$t("lSaveIA"),
            false,
            false
          );
          this.rowsBeginning = [];
          this.rows.forEach((row) => {
            this.rowsBeginning.push(row);
          });
        })
        .catch((error) => {
          if(error.response.data.errorKey == '1112' && 
          error.response.data.message == 'No se puede imputar a un proyecto fuera de su fecha de finalización o de garantía.'){
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t('e1112'), false, false);
          }else{
            this.gestionAvisos(
              "error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
          }
          this.limpiarfilas();
        })
        .finally(() => {
          this.desactivaSpinner();
          this.getEstado();
        });
      return true;
    },

    limpiarfilas(){
      this.rows = [];
      this.cargarInformacionNecesariaParaLasIAs();
    },

    saveIARechazadaLeave() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.alertSaveIARechazada = false;
      let resultado = false;
      this.rowsRechazada.forEach((row) => {
        if (row.actividad === null) {
          this.alertSaveIARechazada = true;
          row.actividadNull = true;
        }
        //this.idsProyectos.push(row.idProyecto)
      });
      if (
        this.sumaColumnaL(this.rowsRechazada) > 24 ||
        this.sumaColumnaM(this.rowsRechazada) > 24 ||
        this.sumaColumnaX(this.rowsRechazada) > 24 ||
        this.sumaColumnaJ(this.rowsRechazada) > 24 ||
        this.sumaColumnaV(this.rowsRechazada) > 24 ||
        this.sumaColumnaS(this.rowsRechazada) > 24 ||
        this.sumaColumnaD(this.rowsRechazada) > 24
      ) {
        this.alertHorasSaveIA = true;
        resultado = false;
      }
      if (this.alertSaveIARechazada) {
        resultado = false;
      }
      this.message = this.$t("lOnlySaving");
      this.activaSpinner();
      this.remapeoPrevioAlEnvioDeDatos(true);
      imputacionesActividadService
        .saveIA(this.imputacionActividad, 0,userLogged)
        .then(() => {
          this.rowsRechazadaBeginning = [];
          this.rowsRechazada.forEach((row) => {
            this.rowsRechazadaBeginning.push(row);
          });
          this.iaRechazada = false;
          resultado = true;
        })
        .catch(() => {
          resultado = false;
        })
        .finally(() => {
          this.desactivaSpinner();
          if (resultado) {
            this.gestionAvisos(
              "success",
              this.$t("tSaveIA"),
              this.$t("lSaveIA"),
              false,
              false
            );
            return resultado;
          } else {
            this.gestionAvisos(
              "error",
              this.$t("e1104"),
              this.$t("e1105"),
              false,
              false
            );
            return resultado;
          }
        });
    },
    /**
     * Método basado en getIAsVacacionesPendientes, para volcar en la ia los permisos que estén aprobados dentro de un rango de fechas y de un empleado concreto
     * @param {*} fechaInicio
     * @param {*} fechaFin
     */
    getIAsPermisosPendientes(
      fechaInicio = this.fechas[0], //Parametro por defecto fecha actual
      fechaFin = this.fechas[6]
    ) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService
        .getIAPermisosPorSemana(fechaInicio, fechaFin, this.user.idCiaEmpleado,userLogged)
        .then((resultIA) => {
          let groupedData = {};

          resultIA.data.forEach((ia) => {
            let actividad = ia.imputacionesProyectos[0].actividad;
            let { idTipoActividad } = actividad;
            let proyecto = ia.imputacionesProyectos[0].proyecto;
            let horas = ia.imputacionesProyectos[0].horas;
            let estadoImputacion = ia.imputacionesProyectos[0].estadoImputacion;

            if (!groupedData[idTipoActividad]) {
              groupedData[idTipoActividad] = {
                proyecto: {
                  ...proyecto,
                  dias: [{}],
                  activities: this.activitiesNoFilter,
                },
                totalHoras: 0,
              };

              // Inicializa las horas a 0 para cada día de la semana
              groupedData[idTipoActividad].proyecto.dias[0] = {
                L: { hora: 0, deshabilitado: true },
                M: { hora: 0, deshabilitado: true },
                X: { hora: 0, deshabilitado: true },
                J: { hora: 0, deshabilitado: true },
                V: { hora: 0, deshabilitado: true },
                S: { hora: 0, deshabilitado: true },
                D: { hora: 0, deshabilitado: true },
                sumaFila: 0,
              };
            }

            let group = groupedData[idTipoActividad];

            // Agrega horas a los días correspondientes
            group.proyecto.dias[0].L.hora += parseFloat(
              horas[6].toString().replace(",", ".")
            );
            group.proyecto.dias[0].M.hora += parseFloat(
              horas[5].toString().replace(",", ".")
            );
            group.proyecto.dias[0].X.hora += parseFloat(
              horas[4].toString().replace(",", ".")
            );
            group.proyecto.dias[0].J.hora += parseFloat(
              horas[3].toString().replace(",", ".")
            );
            group.proyecto.dias[0].V.hora += parseFloat(
              horas[2].toString().replace(",", ".")
            );
            group.proyecto.dias[0].S.hora += parseFloat(
              horas[1].toString().replace(",", ".")
            );
            group.proyecto.dias[0].D.hora += parseFloat(
              horas[0].toString().replace(",", ".")
            );
            group.proyecto.desplegableDeshabilitado = true;
            // Actualiza sumaFila y totalHoras
            group.proyecto.dias[0].sumaFila = this.sumaFila(
              group.proyecto.dias[0],
              false
            );
            group.totalHoras += parseFloat(
              horas
                .reduce((acc, h) => acc + h, 0)
                .toString()
                .replace(",", ".")
            );

            group.proyecto.idEstado = estadoImputacion.idEstadoImputacion;
            group.proyecto.actividad = actividad;
          });

          this.rows = [];
          this.rowsBeginning = [];

          for (let idTipoActividad in groupedData) {
            let group = groupedData[idTipoActividad];
            this.rows.push(JSON.parse(JSON.stringify(group.proyecto)));
            this.rowsBeginning.push(JSON.parse(JSON.stringify(group.proyecto)));
          }

          if (this.rows.length >= 2) {
            this.deleteEnabled = true;
          } else if (this.rows.length == 0) {
            this.rows.push(
              this.addDefaultDayTime({ ...this.proyecto0 }, true, true, false)
            );
            this.rowsBeginning.push(
              JSON.parse(JSON.stringify({ ...this.proyecto0 }))
            );
          }

          this.$forceUpdate();
        })
        .catch((error) => {
          this.rows.push(
            this.addDefaultDayTime({ ...this.proyecto0 }, true, false)
          );
          this.rowsBeginning.push(
            JSON.parse(JSON.stringify({ ...this.proyecto0 }))
          );
          this.rowsRechazada.push(
            this.addDefaultDayTime({ ...this.proyecto0 }, true, true)
          );
          this.rowsRechazadaBeginning = JSON.parse(
            JSON.stringify({ ...this.proyecto0 })
          );
          this.saveButton = true;
        });
    },

    getIAsFestivosPendientes(
      fechaInicio,
      fechaFin
    ) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;

      imputacionesActividadService
        .getIAPorSemana(fechaInicio, fechaFin, this.user.idCiaEmpleado, userLogged)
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

                    // Deshabilitar edición para los festivos
                    proyecto.dias[0].L.deshabilitado = true;
                    proyecto.dias[0].M.deshabilitado = true;
                    proyecto.dias[0].X.deshabilitado = true;
                    proyecto.dias[0].J.deshabilitado = true;
                    proyecto.dias[0].V.deshabilitado = true;
                    proyecto.dias[0].S.deshabilitado = true;
                    proyecto.dias[0].D.deshabilitado = true;
                    proyecto.desplegableDeshabilitado = true;

                    // Añadir proyecto a las filas
                    this.rows.push(JSON.parse(JSON.stringify(proyecto)));
                    this.rowsBeginning.push(JSON.parse(JSON.stringify(proyecto)));

                    if (this.rows.length >= 2) {
                        this.deleteEnabled = true;
                    }
                }
            });

            this.$forceUpdate();
        })
        .catch((error) => {
            console.error("Error al obtener los datos de la semana:", error);
            // Manejar errores según sea necesario
        });
    },



    getIAsVacacionesPendientes(
      fechaInicio = this.fechas[0],
      fechaFin = this.fechas[6]
    ) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService
        .getIAVacacionesPorSemana(
          fechaInicio,
          fechaFin,
          this.user.idCiaEmpleado,
          userLogged
        )
        .then((resultIA) => {
          resultIA.data.forEach((ia) => {
            //this.estadoIA = ia.estadoImputacion.nombre; //Comentado porque el estado de las vacaciones afectaba al estado de toda la imputación

            let proyecto = { ...ia.imputacionesProyectos[0].proyecto };

            this.contadorComprobante = 0; //Se comprueban cuantos días vienen distintos de cero en la semana, si hay...
            for (
              let i = 0;
              i < 7;
              i++ //...más de uno a la primera, quiere decir que es un periodo de vacaciones... //...y si solo viene un día distinto de cero, quiere decir que son días sueltos de vacaciones.
            ) {
              if (ia.imputacionesProyectos[0].horas[i] != 0) {
                this.contadorComprobante++;
              }
            }

            if (this.contadorComprobante > 1) {
              //Caso de ----> Periodo de Vacaciones.
              proyecto.activities = this.activitiesNoFilter;

              proyecto = this.addDefaultDayTime(proyecto, true, false);
              proyecto.idEstado =
                ia.imputacionesProyectos[0].estadoImputacion.idEstadoImputacion;
              proyecto.actividad = ia.imputacionesProyectos[0].actividad;

              proyecto.dias[0].L.hora = ia.imputacionesProyectos[0].horas[6]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].M.hora = ia.imputacionesProyectos[0].horas[5]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].X.hora = ia.imputacionesProyectos[0].horas[4]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].J.hora = ia.imputacionesProyectos[0].horas[3]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].V.hora = ia.imputacionesProyectos[0].horas[2]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].S.hora = ia.imputacionesProyectos[0].horas[1]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].D.hora = ia.imputacionesProyectos[0].horas[0]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].sumaFila = this.sumaFila(
                proyecto.dias[0],
                false
              );

              proyecto.dias[0].L.deshabilitado = true; //Se añaden los campos necesarios para hacer la fila "no editable" directamente en el front.
              proyecto.dias[0].M.deshabilitado = true;
              proyecto.dias[0].X.deshabilitado = true;
              proyecto.dias[0].J.deshabilitado = true;
              proyecto.dias[0].V.deshabilitado = true;
              proyecto.dias[0].S.deshabilitado = true;
              proyecto.dias[0].D.deshabilitado = true;
              proyecto.desplegableDeshabilitado = true;

              this.rows.push(JSON.parse(JSON.stringify({ ...proyecto })));

              this.rowsBeginning.push(
                JSON.parse(JSON.stringify({ ...proyecto }))
              );

              if (this.rows.length >= 2) {
                this.deleteEnabled = true;
              }
              this.$forceUpdate();
            } //Caso de ----> Días Sueltos de Vacaciones.
            else {
              this.c++;

              proyecto.activities = this.activitiesNoFilter;

              proyecto = this.addDefaultDayTime(proyecto, true, false);
              proyecto.idEstado =
                ia.imputacionesProyectos[0].estadoImputacion.idEstadoImputacion;
              proyecto.actividad = ia.imputacionesProyectos[0].actividad;

              proyecto.dias[0].L.hora = ia.imputacionesProyectos[0].horas[6]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].M.hora = ia.imputacionesProyectos[0].horas[5]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].X.hora = ia.imputacionesProyectos[0].horas[4]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].J.hora = ia.imputacionesProyectos[0].horas[3]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].V.hora = ia.imputacionesProyectos[0].horas[2]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].S.hora = ia.imputacionesProyectos[0].horas[1]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].D.hora = ia.imputacionesProyectos[0].horas[0]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].sumaFila = this.sumaFila(
                proyecto.dias[0],
                false
              );

              this.semana.activities = this.activitiesNoFilter; //Se rellena el objeto a mostrar en cada fila.
              this.semana.idEstado =
                ia.imputacionesProyectos[0].estadoImputacion.idEstadoImputacion;
              this.semana.actividad = ia.imputacionesProyectos[0].actividad;
              this.semana.idProyecto = proyecto.idProyecto;
              this.semana.nombre = proyecto.nombre;

              if (proyecto.dias[0].L.hora != 0) {
                //Se va comprobando las horas de cada día y se guardan en el objeto a mostrar en la web.
                this.semana.dias[0].L.hora = proyecto.dias[0].L.hora;
                this.contadorHoras += parseFloat(proyecto.dias[0].L.hora); //Ojo: deben ser de tipo "float".
              } else if (proyecto.dias[0].M.hora != 0) {
                this.semana.dias[0].M.hora = proyecto.dias[0].M.hora;
                this.contadorHoras += parseFloat(proyecto.dias[0].M.hora);
              } else if (proyecto.dias[0].X.hora != 0) {
                this.semana.dias[0].X.hora = proyecto.dias[0].X.hora;
                this.contadorHoras += parseFloat(proyecto.dias[0].X.hora);
              } else if (proyecto.dias[0].J.hora != 0) {
                this.semana.dias[0].J.hora = proyecto.dias[0].J.hora;
                this.contadorHoras += parseFloat(proyecto.dias[0].J.hora);
              } else if (proyecto.dias[0].V.hora != 0) {
                this.semana.dias[0].V.hora = proyecto.dias[0].V.hora;
                this.contadorHoras += parseFloat(proyecto.dias[0].V.hora);
              }
              this.semana.dias[0].sumaFila = parseFloat(this.contadorHoras);

              if (this.c /*> 1*/ == resultIA.data.length) {
                //Este "if" con "c" sirve para que "fusione" en una sola fila todos los días sueltos y no muestre una fila...
                //...por cada día suelto de vacaciones solicitado.
                this.rows.push(JSON.parse(JSON.stringify({ ...this.semana })));
                this.rowsBeginning.push(
                  JSON.parse(JSON.stringify({ ...this.semana }))
                );

                if (this.rows.length >= 2) {
                  this.deleteEnabled = true;
                }
                this.$forceUpdate();
              }
            }
          });
        })
        .catch((error) => {
          this.rows.push(
            this.addDefaultDayTime({ ...this.proyecto0 }, true, false)
          );
          this.rowsBeginning.push(
            JSON.parse(JSON.stringify({ ...this.proyecto0 }))
          );
          this.rowsRechazada.push(
            this.addDefaultDayTime({ ...this.proyecto0 }, true, true)
          );
          this.rowsRechazadaBeginning = JSON.parse(
            JSON.stringify({ ...this.proyecto0 })
          );
          this.saveButton = true;
        });
    },

    saveIARechazada() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;
      this.alertSaveIARechazada = false;
      this.rowsRechazada.forEach((row) => {
        if (row.actividad === null) {
          this.alertSaveIARechazada = true;
          row.actividadNull = true;
        }
        //this.idsProyectos.push(row.idProyecto)
      });
      if (
        this.sumaColumnaL(this.rowsRechazada) > 24 ||
        this.sumaColumnaM(this.rowsRechazada) > 24 ||
        this.sumaColumnaX(this.rowsRechazada) > 24 ||
        this.sumaColumnaJ(this.rowsRechazada) > 24 ||
        this.sumaColumnaV(this.rowsRechazada) > 24 ||
        this.sumaColumnaS(this.rowsRechazada) > 24 ||
        this.sumaColumnaD(this.rowsRechazada) > 24
      ) {
        this.alertHorasSaveIA = true;
        return false;
      }
      if (this.alertSaveIARechazada) {
        return false;
      }
      new Promise((resolve) => {
        this.gestionAvisos(
          "warning",
          this.$t("tSendIA"),
          this.$t("lSendIA"),
          true,
          true
        );
        this.$refs.modalDialog.popUpPromise().then((result) => {
          if (result.isConfirmed) {
            this.message = this.$t("lSaving");
            this.activaSpinner();
            this.remapeoPrevioAlEnvioDeDatos(true);
            imputacionesActividadService
              .saveIA(this.imputacionActividad, 0,userLogged)
              .then(() => {
                this.rowsRechazadaBeginning = [];
                this.rowsRechazada.forEach((row) => {
                  this.rowsRechazadaBeginning.push(row);
                });
                this.gestionAvisos(
                  "success",
                  this.$t("tSaveIA"),
                  this.$t("lSaveIA"),
                  false,
                  false
                );
                this.iaRechazada = false;
                resolve(true);
              })
              .catch(() => {
                this.gestionAvisos(
                  "error",
                  this.$t("e1104"),
                  this.$t("e1105"),
                  false,
                  false
                );
                resolve(false);
              })
              .finally(() => {
                this.desactivaSpinner();
              });
          } else if (result.isDismissed) {
            resolve(false);
          } else {
            resolve(false);
          }
        });
      }).then((value) => {
        //return value[0]
        // ?? -> ¿por que value [0]? Value no es un array, ya que no es la respuesta de un promise.all. Debería ser un booleano.
        return value;
      });
    },

    goLastWeek() {
      this.fechaInicio = this.fechasAnterior[0];
      this.fechaFin = this.fechasAnterior[6];
      this.fechasActual = this.fechasAnterior;
      this.pastWeekButton = false;
      this.currentWeekButton = true;
      this.currentWeek = false;
    },
    goCurrentWeek() {
      this.fechaInicio = this.fechas[0];
      this.fechaFin = this.fechas[6];
      this.fechasActual = this.fechas;
      this.pastWeekButton = true;
      this.currentWeekButton = false;
      this.currentWeek = true;
    },
    changeWeekIA(actual) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (actual) {
        this.$router.go(0);
        //window.location.reload(); //Genera el mismo efecto que this.$router.go(0), pero recarga toda la página
        /*
        this.goCurrentWeek();
        this.rowsBeginning = [];
        this.rows = [];
        this.message = this.$t("lOnlyLoading");
        this.activaSpinner();
        
        imputacionesActividadService
          .getIAPorSemana(
            this.fechaInicio,
            this.fechaFin,
            this.user.idCiaEmpleado
          )
          .then((resultIA) => {
            this.desactivaSpinner();
            if (resultIA.data.length === 0) {
              this.rows.push(
                this.addDefaultDayTime({ ...this.proyecto0 }, true, true, false)
              );
              this.rowsBeginning.push(
                JSON.parse(JSON.stringify({ ...this.proyecto0 }))
              );
              this.getIAsPermisosPendientes(this.fechaInicio, this.fechaFin);
            } else {
              resultIA.data.imputacionesProyectos.forEach((ia) => {
                let proyecto = { ...ia.proyecto };
                proyecto.actividad = ia.actividad;

                if (proyecto.idProyecto == 0) {
                  if (
                    ia.actividad.nombre === "Vacaciones" 
                  ) {
                    proyecto.activities = this.activitiesNoFilter;
                  } else {
                    proyecto.activities = this.proyecto0.activities;
                  }
                } else if (proyecto.idEstadoProyecto == 3) {
                  proyecto.activities = ["Actividad Comercial/Preventa"];
                } else {
                  proyecto.activities = ["Desarrollo del Proyecto/Producto"];
                }
                proyecto.idImputacionProyecto = ia.idImputacionProyecto;
                proyecto = this.addDefaultDayTime(proyecto, true, true, false);

                proyecto.dias[0].L.hora = ia.horas[6]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].M.hora = ia.horas[5]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].X.hora = ia.horas[4]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].J.hora = ia.horas[3]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].V.hora = ia.horas[2]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].S.hora = ia.horas[1]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].D.hora = ia.horas[0]
                  .toString()
                  .replace(".", ",");

                proyecto.dias[0].sumaFila = this.sumaFila(
                  proyecto.dias[0],
                  false
                );
                proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion;

                proyecto = this.deshabilitarEdicion(proyecto);

                this.rows.push({ ...proyecto });
                this.rowsBeginning.push(
                  JSON.parse(JSON.stringify({ ...proyecto }))
                );
              });
            }

            //añadido para el error de volver a la IA de la semana actual
            if (this.rows.length == 0) {
              this.rows.push(
                this.addDefaultDayTime({ ...this.proyecto0 }, true, true, false)
              );
              this.rowsBeginning.push(
                JSON.parse(JSON.stringify({ ...this.proyecto0 }))
              );
            }

            this.deleteEnabled = this.rows.length >= 2;

            this.idEstadoImputacion =
              resultIA.data.estadoImputacion.idEstadoImputacion;
            this.estadoIA = resultIA.data.estadoImputacion.nombre;

            if (!actual) this.proveIsValidated();
          })
          .catch(() => {
            this.rows = [];
            this.rows.push(
              this.addDefaultDayTime({ ...this.proyecto0 }, true, true, false)
            );
            this.rowsBeginning.push(
              JSON.parse(JSON.stringify({ ...this.proyecto0 }))
            );
          });*/
      } else {
        if (!this.rowsEquals(this.rows, this.rowsBeginning)) {
          this.gestionAvisos(
            "question",
            this.$t("tSaveChanges"),
            this.$t("lSaveChanges"),
            false,
            true
          );
          this.$refs.modalDialog.popUpPromise().then((result) => {
            this.alertSaveIA = false;
            //let resultado = false
            if (result.isConfirmed) {
              this.rows.forEach((row) => {
                if (row.actividad === null) {
                  this.gestionAvisos(
                    "error",
                    "Error",
                    "No se pueden guardar filas sin actividades seleccionadas",
                    false,
                    false
                  );
                  this.alertSaveIA = true;
                }
              });
              if (
                this.sumaColumnaL(this.rows) > 24 ||
                this.sumaColumnaM(this.rows) > 24 ||
                this.sumaColumnaX(this.rows) > 24 ||
                this.sumaColumnaJ(this.rows) > 24 ||
                this.sumaColumnaV(this.rows) > 24 ||
                this.sumaColumnaS(this.rows) > 24 ||
                this.sumaColumnaD(this.rows) > 24
              ) {
                this.alertHorasSaveIA = true;
                resultado = false;
              }
              if (this.alertSaveIA) {
                resultado = false;
              }
              this.currentWeek = true;

              this.remapeoPrevioAlEnvioDeDatos(false);
              this.activaSpinner();
              imputacionesActividadService
                .saveIA(this.imputacionActividad, 0,userLogged)
                .then(() => {
                  this.gestionAvisos(
                    "success",
                    this.$t("tSaveIA"),
                    this.$t("lSaveIA"),
                    false,
                    false
                  );
                  this.rowsBeginning = [];
                  this.rows.forEach((row) => {
                    this.rowsBeginning.push(row);
                  });
                  this.rowsBeginning = [];
                  this.rows = [];
                  this.message = this.$t("lOnlyLoading");
                  this.activaSpinner();
                  imputacionesActividadService
                    .getIAPorSemana(
                      this.fechaInicio,
                      this.fechaFin,
                      this.user.idCiaEmpleado,
                      userLogged
                    )
                    .then((resultIA) => {
                      this.desactivaSpinner();
                      if (resultIA.data.length === 0) {
                        this.rows.push(
                          this.addDefaultDayTime(
                            { ...this.proyecto0 },
                            true,
                            true,
                            false
                          )
                        );

                        this.rowsBeginning.push(
                          JSON.parse(JSON.stringify({ ...this.proyecto0 }))
                        );
                        this.getIAsVacacionesPendientes(
                          this.fechaInicio,
                          this.fechaFin
                        );
                        this.getIAsPermisosPendientes(
                          this.fechaInicio,
                          this.fechaFin
                        );
                      } else {
                        resultIA.data.imputacionesProyectos.forEach((ia) => {
                          let proyecto = { ...ia.proyecto };
                          proyecto.actividad = ia.actividad;

                          if (proyecto.idProyecto == 0) {
                            if (
                              ia.actividad.nombre === "Vacaciones"
                            ) {
                              proyecto.activities = this.activitiesNoFilter;
                            } else {
                              proyecto.activities = this.proyecto0.activities;
                            }
                          } else if (proyecto.idEstadoProyecto == 3) {
                            proyecto.activities = [
                              "Actividad Comercial/Preventa",
                            ];
                          } else {
                            proyecto.activities = [
                              "Desarrollo del Proyecto/Producto",
                            ];
                          }
                          proyecto.idImputacionProyecto =
                            ia.idImputacionProyecto;
                          proyecto = this.addDefaultDayTime(
                            proyecto,
                            true,
                            true,
                            false
                          );

                          proyecto.dias[0].L.hora = ia.horas[6]
                            .toString()
                            .replace(".", ",");
                          proyecto.dias[0].M.hora = ia.horas[5]
                            .toString()
                            .replace(".", ",");
                          proyecto.dias[0].X.hora = ia.horas[4]
                            .toString()
                            .replace(".", ",");
                          proyecto.dias[0].J.hora = ia.horas[3]
                            .toString()
                            .replace(".", ",");
                          proyecto.dias[0].V.hora = ia.horas[2]
                            .toString()
                            .replace(".", ",");
                          proyecto.dias[0].S.hora = ia.horas[1]
                            .toString()
                            .replace(".", ",");
                          proyecto.dias[0].D.hora = ia.horas[0]
                            .toString()
                            .replace(".", ",");

                          proyecto.dias[0].sumaFila = this.sumaFila(
                            proyecto.dias[0],
                            false
                          );
                          proyecto.idEstado =
                            ia.estadoImputacion.idEstadoImputacion;

                          proyecto = this.deshabilitarEdicion(proyecto);

                          this.rows.push({ ...proyecto });
                          this.rowsBeginning.push(
                            JSON.parse(JSON.stringify({ ...proyecto }))
                          );
                        });
                      }

                      //añadido para el error de volver a la IA de la semana actual
                      if (this.rows.length == 0) {
                        this.rows.push(
                          this.addDefaultDayTime(
                            { ...this.proyecto0 },
                            true,
                            true,
                            false
                          )
                        );
                        this.rowsBeginning.push(
                          JSON.parse(JSON.stringify({ ...this.proyecto0 }))
                        );
                      }

                      this.deleteEnabled = this.rows.length >= 2;

                      this.idEstadoImputacion =
                        resultIA.data.estadoImputacion.idEstadoImputacion;
                      this.estadoIA = resultIA.data.estadoImputacion.nombre;

                     if (!actual) this.proveIsValidated();
                    })
                    .catch(() => {
                      this.rows = [];
                      this.rows.push(
                        this.addDefaultDayTime(
                          { ...this.proyecto0 },
                          true,
                          true,
                          false
                        )
                      );
                      this.rowsBeginning.push(
                        JSON.parse(JSON.stringify({ ...this.proyecto0 }))
                      );
                    });
                })
                .catch((error) => {
                  this.gestionAvisos(
                    "error",
                    this.$t("tErrorAlert"),
                    this.$t("e" + error.response.headers["errorKey"]),
                    false,
                    false
                  );
                })
                .finally(() => {
                  this.desactivaSpinner();
                });
              this.goLastWeek();
            } else if (result.isDenied) {
              this.goLastWeek();
              this.rowsBeginning = [];
              this.rows = [];
              this.message = this.$t("lOnlyLoading");
              this.activaSpinner();
              imputacionesActividadService
                .getIAPorSemana(
                  this.fechaInicio,
                  this.fechaFin,
                  this.user.idCiaEmpleado,
                  userLogged
                )
                .then((resultIA) => {
                  this.desactivaSpinner();
                  if (resultIA.data.length === 0) {
                    this.rows.push(
                      this.addDefaultDayTime(
                        { ...this.proyecto0 },
                        true,
                        true,
                        false
                      )
                    );

                    this.rowsBeginning.push(
                      JSON.parse(JSON.stringify({ ...this.proyecto0 }))
                    );
                    this.getIAsVacacionesPendientes(
                      this.fechaInicio,
                      this.fechaFin
                    );
                    this.getIAsPermisosPendientes(
                      this.fechaInicio,
                      this.fechaFin
                    );
                  } else {
                    resultIA.data.imputacionesProyectos.forEach((ia) => {
                      let proyecto = { ...ia.proyecto };
                      proyecto.actividad = ia.actividad;

                      if (proyecto.idProyecto == 0) {
                        if (
                          ia.actividad.nombre === "Vacaciones"
                        ) {
                          proyecto.activities = this.activitiesNoFilter;
                        } else {
                          proyecto.activities = this.proyecto0.activities;
                        }
                      } else if (proyecto.idEstadoProyecto == 3) {
                        proyecto.activities = ["Actividad Comercial/Preventa"];
                      } else {
                        proyecto.activities = [
                          "Desarrollo del Proyecto/Producto",
                        ];
                      }
                      proyecto.idImputacionProyecto = ia.idImputacionProyecto;
                      proyecto = this.addDefaultDayTime(
                        proyecto,
                        true,
                        true,
                        false
                      );

                      proyecto.dias[0].L.hora = ia.horas[6]
                        .toString()
                        .replace(".", ",");
                      proyecto.dias[0].M.hora = ia.horas[5]
                        .toString()
                        .replace(".", ",");
                      proyecto.dias[0].X.hora = ia.horas[4]
                        .toString()
                        .replace(".", ",");
                      proyecto.dias[0].J.hora = ia.horas[3]
                        .toString()
                        .replace(".", ",");
                      proyecto.dias[0].V.hora = ia.horas[2]
                        .toString()
                        .replace(".", ",");
                      proyecto.dias[0].S.hora = ia.horas[1]
                        .toString()
                        .replace(".", ",");
                      proyecto.dias[0].D.hora = ia.horas[0]
                        .toString()
                        .replace(".", ",");

                      proyecto.dias[0].sumaFila = this.sumaFila(
                        proyecto.dias[0],
                        false
                      );
                      proyecto.idEstado =
                        ia.estadoImputacion.idEstadoImputacion;

                      proyecto = this.deshabilitarEdicion(proyecto);

                      this.rows.push({ ...proyecto });
                      this.rowsBeginning.push(
                        JSON.parse(JSON.stringify({ ...proyecto }))
                      );
                    });
                  }

                  //añadido para el error de volver a la IA de la semana actual
                  if (this.rows.length == 0) {
                    this.rows.push(
                      this.addDefaultDayTime(
                        { ...this.proyecto0 },
                        true,
                        true,
                        false
                      )
                    );
                    this.rowsBeginning.push(
                      JSON.parse(JSON.stringify({ ...this.proyecto0 }))
                    );
                  }

                  this.deleteEnabled = this.rows.length >= 2;

                  this.idEstadoImputacion =
                    resultIA.data.estadoImputacion.idEstadoImputacion;
                  this.estadoIA = resultIA.data.estadoImputacion.nombre;

                  if (!actual) this.proveIsValidated();
                })
                .catch(() => {
                  this.rows = [];
                  this.rows.push(
                    this.addDefaultDayTime(
                      { ...this.proyecto0 },
                      true,
                      true,
                      false
                    )
                  );
                  this.rowsBeginning.push(
                    JSON.parse(JSON.stringify({ ...this.proyecto0 }))
                  );
                });
            } else if (result.isDismissed) {
              this.goCurrentWeek();
            }
          });
        } else {
          this.goLastWeek();
          this.rowsBeginning = [];
          this.rows = [];
          this.message = this.$t("lOnlyLoading");
          this.activaSpinner();
          
          imputacionesActividadService
            .getIAPorSemana(
              this.fechaInicio,
              this.fechaFin,
              this.user.idCiaEmpleado,
              userLogged
            )
            .then((resultIA) => {
              this.desactivaSpinner();

              /*if(resultIA.data.length === undefined){
                this.rows.splice(0, 1);
                this.getIAsFestivosPendientes(this.fechaInicio, this.fechaFin);
                
              }*/
              if (resultIA.data.length === 0) {
                
                this.rows.push(
                  this.addDefaultDayTime(
                    { ...this.proyecto0 },
                    true,
                    true,
                    false
                  )
                );
                this.rowsBeginning.push(
                  JSON.parse(JSON.stringify({ ...this.proyecto0 }))
                );
                this.getIAsVacacionesPendientes(
                  this.fechaInicio,
                  this.fechaFin
                );
                
                this.getIAsPermisosPendientes(this.fechaInicio, this.fechaFin);
              } else {
                resultIA.data.imputacionesProyectos.forEach((ia) => {
                  let proyecto = { ...ia.proyecto };
                  proyecto.actividad = ia.actividad;

                  if (proyecto.idProyecto == 0) {
                    if (
                      ia.actividad.nombre === "Vacaciones"
                    ) {
                      proyecto.activities = this.activitiesNoFilter;
                    } else {
                      proyecto.activities = this.proyecto0.activities;
                    }
                  } else if (proyecto.idEstadoProyecto == 3) {
                    proyecto.activities = ["Actividad Comercial/Preventa"];
                  } else {
                    proyecto.activities = ["Desarrollo del Proyecto/Producto"];
                  }
                  proyecto.idImputacionProyecto = ia.idImputacionProyecto;
                  proyecto = this.addDefaultDayTime(
                    proyecto,
                    true,
                    true,
                    false
                  );

                  proyecto.dias[0].L.hora = ia.horas[6]
                    .toString()
                    .replace(".", ",");
                  proyecto.dias[0].M.hora = ia.horas[5]
                    .toString()
                    .replace(".", ",");
                  proyecto.dias[0].X.hora = ia.horas[4]
                    .toString()
                    .replace(".", ",");
                  proyecto.dias[0].J.hora = ia.horas[3]
                    .toString()
                    .replace(".", ",");
                  proyecto.dias[0].V.hora = ia.horas[2]
                    .toString()
                    .replace(".", ",");
                  proyecto.dias[0].S.hora = ia.horas[1]
                    .toString()
                    .replace(".", ",");
                  proyecto.dias[0].D.hora = ia.horas[0]
                    .toString()
                    .replace(".", ",");

                  proyecto.dias[0].sumaFila = this.sumaFila(
                    proyecto.dias[0],
                    false
                  );

                  if(ia.actividad.idTipoActividad == 2 || ia.actividad.idTipoActividad == 13){
                    ['L', 'M', 'X', 'J', 'V', 'S', 'D'].forEach(dia => {
                      proyecto.dias[0][dia].deshabilitado = true;
                    });
                    proyecto.desplegableDeshabilitado = true;
                  }

                  proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion;

                  proyecto = this.deshabilitarEdicion(proyecto);

                  this.rows.push({ ...proyecto });
                  this.rowsBeginning.push(
                    JSON.parse(JSON.stringify({ ...proyecto }))
                  );
                });
              }

              //añadido para el error de volver a la IA de la semana actual
              if (this.rows.length == 0) {
                this.rows.push(
                  this.addDefaultDayTime(
                    { ...this.proyecto0 },
                    true,
                    true,
                    false
                  )
                );
                this.rowsBeginning.push(
                  JSON.parse(JSON.stringify({ ...this.proyecto0 }))
                );
              }

              this.deleteEnabled = this.rows.length >= 2;

              this.idEstadoImputacion =
                resultIA.data.estadoImputacion.idEstadoImputacion;
              this.estadoIA = resultIA.data.estadoImputacion.nombre;

              if (!actual) this.proveIsValidated();
            })
            .catch(() => {
              this.rows = [];
              this.rows.push(
                this.addDefaultDayTime({ ...this.proyecto0 }, true, true, false)
              );
              this.rowsBeginning.push(
                JSON.parse(JSON.stringify({ ...this.proyecto0 }))
              );
            });
        }
      }
    },
    sumaFila(item, rechazada) {
      item.sumaFila =
        (parseFloat((item.L.hora + "").replace(",", ".")) || 0) +
        (parseFloat((item.M.hora + "").replace(",", ".")) || 0) +
        (parseFloat((item.X.hora + "").replace(",", ".")) || 0) +
        (parseFloat((item.J.hora + "").replace(",", ".")) || 0) +
        (parseFloat((item.V.hora + "").replace(",", ".")) || 0) +
        (parseFloat((item.S.hora + "").replace(",", ".")) || 0) +
        (parseFloat((item.D.hora + "").replace(",", ".")) || 0);
      item.sumaFila = +Number(item.sumaFila).toFixed(2) + "".replace(".", ",");
      this.$forceUpdate();
      if (parseInt(item.sumaFila) === 0) {
        if (rechazada) {
          this.saveButtonRechazada = true;
        } else {
          this.saveButton = true;
        }
      } else if (
        this.sumaColumnaL(this.rows) > 24 ||
        this.sumaColumnaM(this.rows) > 24 ||
        this.sumaColumnaX(this.rows) > 24 ||
        this.sumaColumnaJ(this.rows) > 24 ||
        this.sumaColumnaV(this.rows) > 24 ||
        this.sumaColumnaS(this.rows) > 24 ||
        this.sumaColumnaD(this.rows) > 24 ||
        !this.checkActivityNotNull()
      ) {
        if (rechazada) {
          this.saveButtonRechazada = true;
        } else {
          this.saveButton = true;
        }
      } else {
        if (rechazada) {
          this.saveButtonRechazada = false;
        } else {
          this.saveButton = false;
        }
      }

      return item.sumaFila;
    },
    checkActivityNotNull() {
      let aux = true;
      this.rows.forEach((row) => {
        if (row.actividad == null) {
          aux = false;
        }
      });
      return aux;
    },
    //Método que devuelve un objeto sin las actividades que contengan la palabra Permiso y la actividad Vacaciones
    filtrarActividades(data) {
      return data.filter(
        (proyecto) =>
          proyecto.nombre !== "Vacaciones"
      );
    },
    addDefaultDayTime(item, horasDefault, actual, rechazada) {
      if (item.idProyecto !== 0) {
        if (item.idEstadoProyecto == 3) {
          tipoActividadService
            .retrieveActivitiesProyectoEstado(true)
            .then((resultActivities) => {
              item.activities = resultActivities.data;
            });
        } else {
          tipoActividadService
            .retrieveActivitiesProyecto(true)
            .then((resultActivities) => {
              item.activities = resultActivities.data;
            });
        }
      }

      let diaSemanal = [];
      let fechas = [];
      let dias = {
        L: { hora: "", tipoJornada: "" },
        M: { hora: "", tipoJornada: "" },
        X: { hora: "", tipoJornada: "" },
        J: { hora: "", tipoJornada: "" },
        V: { hora: "", tipoJornada: "" },
        S: { hora: "", tipoJornada: "" },
        D: { hora: "", tipoJornada: "" },
      };
      if (actual) {
        fechas = this.fechasActual;
      } else {
        fechas = this.fechasAnterior;
      }
      this.calendario.data.forEach((element) => {
        let index = fechas.indexOf(element.fechaCalendario);
        if (index !== -1) {
          if (element.tipoJornada === null) {
            diaSemanal[index] = { hora: 8, tipoJornada: "Jornada Normal" };
          } else {
            diaSemanal[index] = {
              hora: element.tipoJornada.horas,
              tipoJornada: element.tipoJornada.nombre,
            };
          }
        }
      });

      for (let i = 0; i <= 6; i++) {
        if (diaSemanal[i] === undefined) {
          diaSemanal[i] = { hora: 8, tipoJornada: "Jornada Normal" };
        }
      }

      if (!horasDefault) {
        dias.L.hora = Number(diaSemanal[0].hora)
          .toString()
          .replace(".", ",");
        dias.M.hora = Number(diaSemanal[1].hora)
          .toString()
          .replace(".", ",");
        dias.X.hora = Number(diaSemanal[2].hora)
          .toString()
          .replace(".", ",");
        dias.J.hora = Number(diaSemanal[3].hora)
          .toString()
          .replace(".", ",");
        dias.V.hora = Number(diaSemanal[4].hora)
          .toString()
          .replace(".", ",");
        dias.S.hora = Number(diaSemanal[5].hora)
          .toString()
          .replace(".", ",");
        dias.D.hora = Number(diaSemanal[6].hora)
          .toString()
          .replace(".", ",");

        dias.L.tipoJornada = diaSemanal[0].tipoJornada;
        dias.M.tipoJornada = diaSemanal[1].tipoJornada;
        dias.X.tipoJornada = diaSemanal[2].tipoJornada;
        dias.J.tipoJornada = diaSemanal[3].tipoJornada;
        dias.V.tipoJornada = diaSemanal[4].tipoJornada;
        dias.S.tipoJornada = diaSemanal[5].tipoJornada;
        dias.D.tipoJornada = diaSemanal[6].tipoJornada;
      } else {
        dias.L.hora = 0;
        dias.M.hora = 0;
        dias.X.hora = 0;
        dias.J.hora = 0;
        dias.V.hora = 0;
        dias.S.hora = 0;
        dias.D.hora = 0;

        dias.L.tipoJornada =
          diaSemanal[0].tipoJornada !== undefined
            ? diaSemanal[0].tipoJornada
            : "Jornada Normal";
        dias.M.tipoJornada =
          diaSemanal[1].tipoJornada !== undefined
            ? diaSemanal[1].tipoJornada
            : "Jornada Normal";
        dias.X.tipoJornada =
          diaSemanal[2].tipoJornada !== undefined
            ? diaSemanal[2].tipoJornada
            : "Jornada Normal";
        dias.J.tipoJornada =
          diaSemanal[3].tipoJornada !== undefined
            ? diaSemanal[3].tipoJornada
            : "Jornada Normal";
        dias.V.tipoJornada =
          diaSemanal[4].tipoJornada !== undefined
            ? diaSemanal[4].tipoJornada
            : "Jornada Normal";
        dias.S.tipoJornada =
          diaSemanal[5].tipoJornada !== undefined
            ? diaSemanal[5].tipoJornada
            : "Jornada Normal";
        dias.D.tipoJornada =
          diaSemanal[6].tipoJornada !== undefined
            ? diaSemanal[6].tipoJornada
            : "Jornada Normal";
      }

      item.dias = dias;
      dias.sumaFila = this.sumaFila(item.dias, rechazada);
      item.dias = dias;
      item.dias = [item.dias];

      return item;
    },
    /**
     * Modificación: Al añadir un nuevo registro quitamos las actividades vacaciones y permisos para que no puedan se seleccionadas
     */
    addRow() {
      this.rows.push(
        this.addDefaultDayTime({ ...this.proyecto0 }, true, true, false)
      );
      this.deleteEnabled = true;
    },
    addRowRechazada() {
      this.rowsRechazada.push(
        this.addDefaultDayTime({ ...this.proyecto0 }, true, true, true)
      );
      this.deleteEnabledRechazada = true;
    },
    checkNotZero() {
      let aux = true;
      let sumaFila = 0;
      this.rowsAux.forEach((item) => {
        sumaFila =
          (parseFloat((item.L + "").replace(",", ".")) || 0) +
          (parseFloat((item.M + "").replace(",", ".")) || 0) +
          (parseFloat((item.X + "").replace(",", ".")) || 0) +
          (parseFloat((item.J + "").replace(",", ".")) || 0) +
          (parseFloat((item.V + "").replace(",", ".")) || 0) +
          (parseFloat((item.S + "").replace(",", ".")) || 0) +
          (parseFloat((item.D + "").replace(",", ".")) || 0);
        if (sumaFila === 0) {
          aux = false;
        }
      });
      return aux;
    },

    proveIsValidated() {
      if (this.idEstadoImputacion !== null) {
       // this.saveButton = this.idEstadoImputacion === ESTADO_VALIDADA;
      }
    },
    removeRow() {
      if (this.rowsToDelete.length !== 0) {
        // TODO
        // Revisar este barrido (¿?)
        this.gestionAvisos(
          "error",
          this.$t("tDeleteImputation"),
          this.$t("lDeleteImputation"),
          true,
          true
        );

        this.$refs.modalDialog.popUpPromise().then((result) => {
          let deletedRows = 0;
          this.rowsToDelete.forEach((i) => {
            let { actividad } = this.rows[i];

            if(!actividad){
              actividad = {
                idTipoActividad: 0 
                //El idTipoActividad 0 no existe, aquí se usa para dar un valor, evitar el null 
                //y que así se pueda eliminar una línea recién creada antes de guardar.
              };
            }

            if (
              actividad.nombre == "Vacaciones" 
            ) {
              this.gestionAvisos(
                "error",
                "",
                this.$t("lErrorDeleteIAHolidaysPermission"),
                false,
                false
              );
              return;
            }
            //En el caso de que la IA contenga más de una imputación
            if (result.isConfirmed && this.rows.length > 1) {
              this.gestionAvisos(
                "success",
                "",
                this.$t("lInformDeleteActivity"),
                false,
                false
              );

              this.rows.splice(parseInt(i) - deletedRows, 1);
              deletedRows++;
              //Si se cumple alguna condición se deshabilitará el botón
              this.saveButton =
                this.sumaColumnaL(this.rows) > 24 ||
                this.sumaColumnaM(this.rows) > 24 ||
                this.sumaColumnaX(this.rows) > 24 ||
                this.sumaColumnaJ(this.rows) > 24 ||
                this.sumaColumnaV(this.rows) > 24 ||
                this.sumaColumnaS(this.rows) > 24 ||
                this.sumaColumnaD(this.rows) > 24 ||
                !this.checkActivityNotNull() ||
                !this.checkNotZero();

              //En el caso de que se haya borrado una IA de la semana anterior se comprobará si está validada
              //para así no permitir volver a enviar el IA
              if (!this.currentWeek) {
                this.proveIsValidated();
              }

              //En el caso de que la IA contenga una imputación
            } else if (result.isConfirmed && this.rows.length === 1) {
              this.gestionAvisos(
                "success",
                "",
                this.$t("lInformDeleteActivity"),
                false,
                false
              );

              this.rows.splice(parseInt(i) - deletedRows, 1);
              deletedRows++;
              this.deleteEnabled = false;
              //En el caso de que se haya eliminado la única fila de imputación existente se deshabilitará el botón
              this.saveButton = true;

              this.rows.push(this.proyecto0);
            } else if (result.isDismissed) {
              this.gestionAvisos(
                "error",
                "",
                this.$t("lInformCancelDeleteActivity"),
                false,
                false
              );
            }
          });
          // Empty rowsToDelete
          this.rowsToDelete = [];
          this.$refs.tablaImputaciones.rowsToDelete = [];

          if (!this.currentWeek) {
            this.proveIsValidated();
          }
        });
      }
    },
    removeRowRechazada() {
      if (this.rowsToDeleteRechazada.length !== 0) {
        // TODO
        // Revisar este barrido (¿?)
        this.gestionAvisos(
          "error",
          this.$t("tDeleteImputation"),
          this.$t("lDeleteImputation"),
          true,
          true
        );
        this.$refs.modalDialog.popUpPromise().then((result) => {
          let deletedRows = 0;
          this.isPersistent = false;
          this.rowsToDeleteRechazada.forEach((i) => {
            if (result.isConfirmed && this.rowsRechazada.length > 1) {
              this.titleAviso = "";
              this.stringAviso = this.$t("lInformDeleteActivity");
              this.buttonYesOrNo = false;
              this.icon = "success";
              this.$refs.modalDialog.popUp();

              this.rowsRechazada.splice(parseInt(i) - deletedRows, 1);
              deletedRows++;
              this.saveButtonRechazada = false;
            } else if (result.isConfirmed && this.rowsRechazada.length === 1) {
              this.titleAviso = "";
              this.stringAviso = this.$t("lInformDeleteActivity");
              this.buttonYesOrNo = false;
              this.icon = "success";
              this.$refs.modalDialog.popUp();

              this.rowsRechazada.splice(parseInt(i) - deletedRows, 1);
              deletedRows++;
              this.deleteEnabledRechazada = false;
              this.saveButtonRechazada = true;
              this.rowsRechazada.push(this.proyecto0);
            } else if (result.isDismissed) {
              this.titleAviso = "";
              this.stringAviso = this.$t("lInformCancelDeleteActivity");
              this.buttonYesOrNo = false;
              this.icon = "error";
              this.$refs.modalDialog.popUp();
            }
          });
          // Empty rowsToDelete
          this.rowsToDeleteRechazada = [];
          this.$refs.tablaImputaciones.rowsToDeleteRechazada = [];
        });
      }
    },

    addTextColor(item) {
      if (item.idEstado === 4) {
        item.textClass = "inputActivity red--text";
      } else if (item.idEstado === 3) {
        item.textClass = "inputActivity green--text";
      }
      return item;
    },
    sumaColumnaL(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.dias[0].L.toString().replace(",", ".")) || 0;
      });
      return +suma.toFixed(2);
    },
    sumaColumnaM(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.dias[0].M.toString().replace(",", ".")) || 0;
      });
      return +suma.toFixed(2);
    },
    sumaColumnaX(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.dias[0].X.toString().replace(",", ".")) || 0;
      });
      return +suma.toFixed(2);
    },
    sumaColumnaJ(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.dias[0].J.toString().replace(",", ".")) || 0;
      });
      return +suma.toFixed(2);
    },
    sumaColumnaV(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.dias[0].V.toString().replace(",", ".")) || 0;
      });
      return +suma.toFixed(2);
    },
    sumaColumnaS(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.dias[0].S.toString().replace(",", ".")) || 0;
      });
      return +suma.toFixed(2);
    },
    sumaColumnaD(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.dias[0].D.toString().replace(",", ".")) || 0;
      });
      return +suma.toFixed(2);
    },
    sumaColumnaT(items) {
      let suma = 0;
      items.forEach((item) => {
        suma +=
          parseFloat(item.dias[0].sumaFila.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
    compruebaSiExistenDiasFestivosYFuture() {
      //Verificacion dias festivos
      this.calendario.data.forEach((element) => {
        let index = this.fechasActual.indexOf(element.fechaCalendario);
        if (index !== -1) {
          if (element.idTipoDia !== null) {
            if (element.idTipoDia === 1) {
              this.diasFuture.push({
                dia: element.fechaCalendario,
                idTipoDia: element.idTipoDia,
              });
            } else {
              this.diasFestivos.push({
                dia: element.fechaCalendario,
                idTipoDia: element.idTipoDia,
              });
            }
          }
        }
      });
    },
    compruebaSiExistenJornadasReducidas() {
      this.calendario.data.forEach((element) => {
        let index = this.fechasActual.indexOf(element.fechaCalendario);
        if (index !== -1) {
          if (element.tipoJornada.nombre === "Jornada Especial") {
            this.horasSemanales -= 0.5;
          }
        }
      });
    },

    creaImputacionFestiva(fechaFestiva) {
      // Función auxiliar para crear un objeto día
      const crearObjetoDia = (
        hora = 0,
        tipoJornada = "Jornada Normal",
        deshabilitado = false
      ) => ({
        hora: Number(hora)
          .toString()
          .replace(".", ","),
        tipoJornada: tipoJornada,
        deshabilitado: deshabilitado,
      });

      // Función auxiliar para crear un objeto de días de la semana
      const crearDiasSemanal = (diaSemanal) => {
        return {
          L: crearObjetoDia(
            diaSemanal[0]?.hora,
            diaSemanal[0]?.tipoJornada,
            diaSemanal[0]?.deshabilitado
          ),
          M: crearObjetoDia(
            diaSemanal[1]?.hora,
            diaSemanal[1]?.tipoJornada,
            diaSemanal[1]?.deshabilitado
          ),
          X: crearObjetoDia(
            diaSemanal[2]?.hora,
            diaSemanal[2]?.tipoJornada,
            diaSemanal[2]?.deshabilitado
          ),
          J: crearObjetoDia(
            diaSemanal[3]?.hora,
            diaSemanal[3]?.tipoJornada,
            diaSemanal[3]?.deshabilitado
          ),
          V: crearObjetoDia(
            diaSemanal[4]?.hora,
            diaSemanal[4]?.tipoJornada,
            diaSemanal[4]?.deshabilitado
          ),
          S: crearObjetoDia(
            diaSemanal[5]?.hora,
            diaSemanal[5]?.tipoJornada,
            diaSemanal[5]?.deshabilitado
          ),
          D: crearObjetoDia(
            diaSemanal[6]?.hora,
            diaSemanal[6]?.tipoJornada,
            diaSemanal[6]?.deshabilitado
          ),
        };
      };

      // Mapa para almacenar combinaciones únicas de idTipoDia e idActividad, de esta manera se agrupan las imputaciones que correspondan a una misma actividad
      let actividadesMap = new Map();

      // Itera sobre las fechas actuales
      this.fechasActual.forEach((fechaDia, index) => {
        // Itera sobre las fechas festivas
        fechaFestiva.forEach((fecha) => {
          let foundFestivo = this.calendario.data.find(
            (element) =>
              element.fechaCalendario === fecha.dia && fechaDia === fecha.dia
          );

          let idTipoDia = fecha.idTipoDia;

          // Crea clave única para el Map usando idTipoDia e idActividad
          let key = `${idTipoDia}-${idActividad}`;
          if (!actividadesMap.has(key)) {
            // Inicializa un array de 7 días para cada clave única
            actividadesMap.set(key, new Array(7).fill(undefined));
          }
          //Crea un nuevo registro con 7 dias por cada combinacion de idTipoDia y Actividad, para que las imputaciones que sean de una misma actividad estén en la misma fila
          let diaSemanal = actividadesMap.get(key);

          if (foundFestivo !== undefined) {
            // Si la fecha es festiva y tiene idTipoDia, actualizar el día semanal correspondiente
            if (fecha.dia === fechaDia && idTipoDia !== undefined) {
              diaSemanal[index] = {
                hora: foundFestivo.tipoJornada.horas,
                tipoJornada: foundFestivo.tipoDia.nombre,
                deshabilitado: false,
              };
            }
          } else {
            // Buscar si la fecha actual tiene algún tipo de jornada asociada
            let found = this.calendario.data.find(
              (element) =>
                element.fechaCalendario === fechaDia && fechaDia !== fecha.dia
            );

            if (found !== undefined) {
              // Si se encuentra una jornada, actualiza el día semanal correspondiente
              if (found.tipoJornada !== null) {
                if (diaSemanal[index] === undefined) {
                  diaSemanal[index] = {
                    hora: 0,
                    tipoJornada: found.tipoJornada.nombre,
                    deshabilitado: false,
                  };
                }
              }
            }
          }
        });
      });

      // Itera sobre el mapa de actividades para completar datos faltantes y crear imputaciones
      actividadesMap.forEach((diaSemanal, key) => {
        //Extraemos los datos de idTipoDia y idActividad para cada fila de la imputación
        let [idTipoDia, idActividad] = key.split("-").map(Number);

        // Completa los días faltantes con valores predeterminados
        for (let i = 0; i <= 6; i++) {
          if (diaSemanal[i] === undefined) {
            diaSemanal[i] = {
              hora: 0,
              tipoJornada: "Jornada Normal",
              deshabilitado: true,
            };
          }
        }

        // Crear objeto días de la semana
        let dias = crearDiasSemanal(diaSemanal);
        let imputacion = this.addDefaultDayTime(
          { ...this.proyecto0 },
          true,
          true,
          false
        );

        // Asignar actividad a la imputación según idTipoDia
        if (idTipoDia === 1) {
          this.proyecto0.activities.forEach((activity) => {
            if (activity.idTipoActividad === 13) {
              imputacion.actividad = activity;
            }
          });
        } else if (idTipoDia === 2) {
          this.proyecto0.activities.forEach((activity) => {
            if (activity.idTipoActividad === 2) {
              imputacion.actividad = activity;
            }
          });
        }

        // Calcula la suma de horas para la fila y agregar imputación a rows
        dias.sumaFila = this.sumaFila(dias, false);
        imputacion.dias = [dias];
        this.rows.push(imputacion);
      });
    },
    resetDiasFestivos() {
      this.diasFestivos = [];
      this.diasFuture = [];
    },
    cargaDiasFestivos(proyecto) {
      if (proyecto.actividad.idTipoActividad === 2) {
        if (proyecto.dias[0].L.hora !== 0) {
          proyecto.dias[0].L.tipoJornada = FESTIVO;
        }
        if (proyecto.dias[0].M.hora !== 0) {
          proyecto.dias[0].M.tipoJornada = FESTIVO;
        }
        if (proyecto.dias[0].X.hora !== 0) {
          proyecto.dias[0].X.tipoJornada = FESTIVO;
        }
        if (proyecto.dias[0].J.hora !== 0) {
          proyecto.dias[0].J.tipoJornada = FESTIVO;
        }
        if (proyecto.dias[0].V.hora !== 0) {
          proyecto.dias[0].V.tipoJornada = FESTIVO;
        }
      }
      if (proyecto.actividad.idTipoActividad === 13) {
        if (proyecto.dias[0].L.hora !== 0) {
          proyecto.dias[0].L.tipoJornada = FUTURE;
        }
        if (proyecto.dias[0].M.hora !== 0) {
          proyecto.dias[0].M.tipoJornada = FUTURE;
        }
        if (proyecto.dias[0].X.hora !== 0) {
          proyecto.dias[0].X.tipoJornada = FUTURE;
        }
        if (proyecto.dias[0].J.hora !== 0) {
          proyecto.dias[0].J.tipoJornada = FUTURE;
        }
        if (proyecto.dias[0].V.hora !== 0) {
          proyecto.dias[0].V.tipoJornada = FUTURE;
        }
      }

      return proyecto;
    },

    /**Metodo para deshabilitar la edición de una actividad */
    deshabilitarEdicion(proyecto) {
      /**  Verifica si la actividad es vacaciones o algún permiso */
      if (
        proyecto.actividad.nombre === "Vacaciones"
      ) {
        const dias = ["L", "M", "X", "J", "V", "S", "D"];
        dias.forEach((dia) => {
          proyecto.dias[0][dia].deshabilitado = true;
        });
        proyecto.desplegableDeshabilitado = true;
      }
      return proyecto;
    },

    getEstado() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService
        .getIAPorSemana(this.fechas[0], this.fechas[6], this.user.idCiaEmpleado,userLogged)
        .then((resultIA) => {
          this.estadoIA = resultIA.data.estadoImputacion.nombre;
        });
    },
    getIASemanaActual() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      //IA de la semana actual
      imputacionesActividadService
        .getIAPorSemana(this.fechas[0], this.fechas[6], this.user.idCiaEmpleado,userLogged)
        .then((resultIA) => {
          this.desactivaSpinner();
          
          setTimeout(() => {
            this.getIAsVacacionesPendientes();
          }, 50);
          
          this.getIAsFestivosPendientes(this.fechas[0], this.fechas[6]);

          
          if (
            resultIA.data.length === 0 ||
            resultIA.data.imputacionesProyectos.length === 0
          ) {
            
            
            if (this.diasFuture.length !== 0) {
              this.creaImputacionFestiva(this.diasFuture);
            }
            if (this.diasFuture.length !== 0) {
              this.creaImputacionFestiva(this.diasFestivos);
            }
            this.compruebaSiExistenDiasFestivosYFuture();
            this.compruebaSiExistenJornadasReducidas();
            this.getIAsPermisosPendientes();
            this.rowsBeginning = this.rows;
            this.saveButton = true;
          } else {
            this.estadoIA = resultIA.data.estadoImputacion.nombre;
            resultIA.data.imputacionesProyectos.forEach((ia) => {
              let proyecto = { ...ia.proyecto };
              if (proyecto.idProyecto == 0) {
                if (
                  ia.actividad.nombre === "Vacaciones" || ia.actividad.idTipoActividad == 2 || ia.actividad.idTipoActividad == 13
                ) {
                  proyecto.activities = this.proyecto0.activities;
                } else {
                  proyecto.activities = this.proyecto0.activities;
                }
              } else if (proyecto.idEstadoProyecto == 3) {
                proyecto.activities = ["Actividad Comercial/Preventa"];
              } else {
                proyecto.activities = ["Desarrollo del Proyecto/Producto"];
              }
              

              if(ia.actividad.idTipoActividad != 2 && ia.actividad.idTipoActividad != 13){
                proyecto = this.addDefaultDayTime(proyecto, true, true, false);
                this.resetDiasFestivos();
                proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion;
                proyecto.actividad = ia.actividad;

                proyecto.dias[0].L.hora = ia.horas[6]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].M.hora = ia.horas[5]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].X.hora = ia.horas[4]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].J.hora = ia.horas[3]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].V.hora = ia.horas[2]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].S.hora = ia.horas[1]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].D.hora = ia.horas[0]
                  .toString()
                  .replace(".", ",");
                proyecto.dias[0].sumaFila = this.sumaFila(
                  proyecto.dias[0],
                  false
                );

              

                // Hacemos un bucle para recorrer los días de la semana y deshabilitar
                // aquellos dias cuyos fechas sean menor a la fechaAltaCia del empleado

                for (let i = 0; i < this.fechasActual.length; i++) {
                  if (this.fechasActual[i] < this.empleado.fechaAltaCia) {
                    if (i == 0) {
                      proyecto.dias[0].L.deshabilitado = true;
                      continue;
                    }
                    if (i == 1) {
                      proyecto.dias[0].M.deshabilitado = true;
                      continue;
                    }
                    if (i == 2) {
                      proyecto.dias[0].X.deshabilitado = true;
                      continue;
                    }
                    if (i == 3) {
                      proyecto.dias[0].J.deshabilitado = true;
                      continue;
                    }
                    if (i == 4) {
                      proyecto.dias[0].V.deshabilitado = true;
                      continue;
                    }
                    if (i == 5) {
                      proyecto.dias[0].S.deshabilitado = true;
                      continue;
                    }
                    if (i == 6) {
                      proyecto.dias[0].D.deshabilitado = true;
                      continue;
                    }
                  }
                }

                // Hacemos un bucle para recorrer los días de la semana y deshabilitar
                // aquellos dias cuyos fechas sean mayores a la fechaBajaCia del empleado

                for (let i = 0; i < this.fechasActual.length; i++) {
                  if (this.fechasActual[i] > this.empleado.fechaBajaCia) {
                    if (i == 0) {
                      proyecto.dias[0].L.deshabilitado = true;
                      continue;
                    }
                    if (i == 1) {
                      proyecto.dias[0].M.deshabilitado = true;
                      continue;
                    }
                    if (i == 2) {
                      proyecto.dias[0].X.deshabilitado = true;
                      continue;
                    }
                    if (i == 3) {
                      proyecto.dias[0].J.deshabilitado = true;
                      continue;
                    }
                    if (i == 4) {
                      proyecto.dias[0].V.deshabilitado = true;
                      continue;
                    }
                    if (i == 5) {
                      proyecto.dias[0].S.deshabilitado = true;
                      continue;
                    }
                    if (i == 6) {
                      proyecto.dias[0].D.deshabilitado = true;
                      continue;
                    }
                  }
                }

                proyecto = this.cargaDiasFestivos(proyecto);
                // Bloquea aquellos registros que pertenezcan a vacaciones o permisos

                proyecto = this.deshabilitarEdicion(proyecto);

                this.rows.push(JSON.parse(JSON.stringify({ ...proyecto })));
                this.rowsBeginning.push(
                  JSON.parse(JSON.stringify({ ...proyecto }))
                );

                if (this.rows.length >= 2) {
                  this.deleteEnabled = true;
                }
              }

              
              this.$forceUpdate();
            });
          }

          this.desactivaSpinner();
        })
        .catch(() => {
          this.desactivaSpinner();
          this.rows.push(
            this.addDefaultDayTime({ ...this.proyecto0 }, true, true, false)
          );
          this.rowsBeginning.push(
            JSON.parse(JSON.stringify({ ...this.proyecto0 }))
          );
          this.rowsRechazada.push(
            this.addDefaultDayTime({ ...this.proyecto0 }, true, false, true)
          );
          this.rowsRechazadaBeginning = JSON.parse(
            JSON.stringify({ ...this.proyecto0 })
          );
          this.saveButton = true;
        });
    },
    getIAsRechazadas() {
      //IA rechazada en el caso de que exista
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService
        .getIARechazada(
          this.fechasAnterior[0],
          this.fechasAnterior[6],
          this.user.idCiaEmpleado,
          userLogged
        )
        .then((resultRechazada) => {
          if (resultRechazada.data.length === 0) {
            this.rowsRechazada.push(
              this.addDefaultDayTime({ ...this.proyecto0 }, true, true, true)
            );
            this.rowsRechazadaBeginning.push(
              JSON.parse(JSON.stringify({ ...this.proyecto0 }))
            );
          } else {
            this.estadoIARechazada =
              resultRechazada.data.estadoImputacion.nombre;
            this.iaRechazada = true;
            resultRechazada.data.imputacionesProyectos.forEach((ia) => {
              let proyecto = { ...ia.proyecto };
              proyecto.actividad = ia.actividad;

              if (proyecto.idProyecto == 0) {
                if (
                  ia.actividad.nombre === "Vacaciones"
                ) {
                  proyecto.activities = this.activitiesNoFilter;
                } else {
                  proyecto.activities = this.proyecto0.activities;
                }
              } else if (proyecto.idEstadoProyecto == 3) {
                proyecto.activities = ["Actividad Comercial/Preventa"];
              } else {
                proyecto.activities = ["Desarrollo del Proyecto/Producto"];
              }
              proyecto.idImputacionProyecto = ia.idImputacionProyecto;
              proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion;
              proyecto = this.addTextColor(
                this.addDefaultDayTime(proyecto, true, true, true)
              );

              proyecto.dias[0].L.hora = ia.horas[6]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].M.hora = ia.horas[5]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].X.hora = ia.horas[4]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].J.hora = ia.horas[3]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].V.hora = ia.horas[2]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].S.hora = ia.horas[1]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].D.hora = ia.horas[0]
                .toString()
                .replace(".", ",");
              proyecto.dias[0].sumaFila = this.sumaFila(proyecto.dias[0], true);

              this.rowsRechazada.push(
                JSON.parse(JSON.stringify({ ...proyecto }))
              );
              this.rowsRechazadaBeginning.push(
                JSON.parse(JSON.stringify({ ...proyecto }))
              );
              if (this.rowsRechazada.length >= 2) {
                this.deleteEnabledRechazada = true;
              }
              this.$forceUpdate();
            });
          }
        });
    },
    cargarFechas() {
      Date.prototype.GetDaysOfWeek = function(actual) {
        let fechas = [];
        if (actual) {
          fechas[0] = new Date(
            this.setDate(
              this.getDate() - this.getDay() + (this.getDay() === 0 ? -6 : 1)
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[1] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                1
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[2] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                2
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[3] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                3
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[4] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                4
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[5] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                5
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[6] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                6
            )
          )
            .toISOString()
            .substring(0, 10);
        } else {
          fechas[0] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) -
                7
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[1] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                1
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[2] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                2
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[3] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                3
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[4] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                4
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[5] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                5
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[6] = new Date(
            this.setDate(
              this.getDate() -
                this.getDay() +
                (this.getDay() === 0 ? -6 : 1) +
                6
            )
          )
            .toISOString()
            .substring(0, 10);
        }
        return fechas;
      };

      let fecha = new Date();
      this.fechas = fecha.GetDaysOfWeek(true);
      this.fechasActual = fecha.GetDaysOfWeek(true);
      this.fechasAnterior = fecha.GetDaysOfWeek(false);
    },
    cargarInformacionNecesariaParaLasIAs() {
      //Información proyecto 0
      let today = new Date();
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.retrieveProjectInfo(0,userLogged).then((result) => {
        this.proyecto0 = result.data.proyecto;
        this.proyecto0.idEstado = 2;
        this.proyecto0.actividad = null;
        tipoActividadService
          .retrieveActivitiesProyecto0(true)
          .then((resultActivities) => {
            this.proyecto0.activities = this.filtrarActividades(
              resultActivities.data
            );
            //En activitiesNoFilter se almacenaran todas las actividades del proyecto 0 que se utilizara para cargar los registros por permiso y vacaciones
            this.activitiesNoFilter = resultActivities.data;
            //Calendario en base a la oficina del usuario
            calendarioService
              .getCalendarByOfficeAndYear(
                this.user.oficina.idOficina,
                today.getFullYear()
              )
              .then((resultCalendario) => {
                this.calendario = resultCalendario;
                this.proyecto0 = this.addDefaultDayTime(
                  { ...this.proyecto0 },
                  true,
                  true,
                  false
                );
                this.resetDiasFestivos();
                this.getIASemanaActual();
                this.getIAsRechazadas();
              });
          });
      });
    },
  },

  created() {
    this.obtenerHorasSemanales();

    this.message = this.$t("lOnlyLoading");
    this.activaSpinner();

    this.cargarFechas();

    this.estadoIA = PENDIENTE;
    this.user = JSON.parse(this.$store.getters.user);

    this.cargarInformacionNecesariaParaLasIAs();

  },
  
};
</script>

<style scoped>
.input-number >>> input {
  text-align: center;
}
</style>
