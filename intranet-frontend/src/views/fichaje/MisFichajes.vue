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

    <!-- Primer card con titulo "Mis fichajes" y leyenda de días -->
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

    <!-- Segundo card: principal -->
    <v-card
      color="background3"
      class="rounded-xl card-consultas mt-5 mr-3 ml-3 px-3 mx-2 pa-5 pb-16 mb-10"
      elevation="0"
    >
      <!-- Titulo: idCiaEmpleado + Nombre completo -->
      <v-card-title>
        <h3 class="ml-2">
          {{ this.user.idCiaEmpleado }} - {{ this.user.nombre }}
          {{ this.user.primerApellido }} {{ this.user.segundoApellido }}
        </h3>
      </v-card-title>

      <v-card-text>
        <v-row>
          <v-col cols="12" sm="12" align="right">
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
                  @click="guardarMisFichajes()"
                  :disabled="saveButton"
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
                  @click="goLastWeek()"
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
                  @click="goCurrentWeek()"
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
                  @click="dialogMes = true"
                >
                  <v-icon>mdi-file-export-outline</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t("bExport") }}</span>
            </v-tooltip>

            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                  class="mx-2 btn-reporte-ias"
                  color="secondary"
                  tile
                  v-bind="attrs"
                  v-on="on"
                  @click="dialogMes = true"
                  style="height: 40px;"
                >
                  {{ $t("bExport") }}
                </v-btn>
              </template>
              <span>{{ this.$t("bExport") }}</span>
            </v-tooltip>

          </v-col>
        </v-row>
      </v-card-text>

      <TablaFichajes
            class="mt-10"
            :rows="rows"
            :headers="headers"
            :horas-semanales="horasSemanales" 
            :totales-semana="totalesSemana"
            :periodo-inicial="fechasActual[0]"
            :periodo-final="fechasActual[6]"
            :user="user"
            :calendario="calendario"
            :fechas-actual="fechasActual"
            :fechas-anterior="fechasAnterior"
            ref="tablaImputaciones"
            :id-estado-imputacion="idEstadoImputacion"
            @save-button="(disabled) => (this.saveButton = disabled)"
            @rows-beginning="(value) => (this.rows = value)"
            @update-rows="(value) => (this.rowsAux = value)"
            @update-observaciones="observaciones = $event"
      />

      <v-dialog v-model="dialogMes" max-width="420px">
        <v-card>
          <v-date-picker
            v-model="selectedMonth"
            type="month"
            locale="es-es"
            full-width
            reactive
            :allowed-dates="isMonthAllowed"
            @input="onMonthInput"
          />
          <v-card-actions class="justify-end">
            <v-btn color="primary" class="rounded-lg" @click="confirmarMes">
              {{ $t('bExport') || 'Exportar' }}
            </v-btn>
          </v-card-actions>
        </v-card>
      </v-dialog>

    </v-card>
    <v-row v-if="mostrarAvisoJornadaEspecial" class="pr-10 justify-end">
      <p class="mb-0 font-weight-bold">{{ $t("lWorkingScheduleSpecialDetail") }}</p>
    </v-row>
  </div>
</template>

<script>
import { proyectoService } from "@/services/proyectos/proyecto.service";
import { calendarioService } from "@/services/mantenimiento/calendario.service";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import LoadSpinner from "../../components/LoadSpinner.vue";
import DialogAvisos from "@/components/Avisos/Dialog";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service";
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import CalendarioSolicitudVacaciones from "../../components/Vacaciones/CalendarioSolicitudVacaciones.vue";
import TablaFichajes from "../../components/TablaFichajes.vue";
import { consultasFichajes } from "@/services/fichaje/consultasFichajes.service"; 
import { consultasHorasTotales} from "@/services/fichaje/consultasHorasTotales.service";

const ESTADO_VALIDADA = 3;
const PENDIENTE = "Pendiente";
const FESTIVO = "Dia Festivo";
const FUTURE = "Dia Future";

export default {
  name: "imputacionActividadSemanal",

  /**
     * Método
     * @param 
     * @param 
     */
  beforeRouteLeave(to, from, next) {
    if (!this.rowsEqualsFichajes(this.rows, this.rowsBeginning)) {
      this.gestionAvisos(
        "question",
        this.$t("tSaveChanges"),
        this.$t("lSaveChanges"),
        false,
        true
      );
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          next();
        } else if (result.isDenied) {
          next();
        } else if (result.isDismissed) {
          next(false);
        }
      });
    } else {
      next();
    }
  },

  components: {
     DialogAvisos,
     LoadSpinner,
    //  CalendarioSolicitudVacaciones,
     TablaFichajes,
  },

  data() {
    return {
      dialogMes: false,
      selectedMonth: null,
      earliestYYYYMM: '2018-01', //BUSCAR DESDE CUANDO HAY DATOS
      observaciones: '',
      cargandoSemana: true,
      mostrarAvisoJornadaEspecial: false,
      semana: {
        dias: [
          {
            L: { hora: "0", deshabilitado: true },
            M: { hora: "0", deshabilitado: true },
            X: { hora: "0", deshabilitado: true },
            J: { hora: "0", deshabilitado: true },
            V: { hora: "0", deshabilitado: true },
            S: { hora: "0", deshabilitado: true },
            D: { hora: "0", deshabilitado: true },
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
          text: this.$t("lTimeTracking"),
          value: "fichaje",   
          sortable: false,
          width: "10%",
          align: "start",
          class: "headerTableColor",
        },
        {
          text: this.$t("lDaysOfWeek"),
          value: "dias",
          sortable: false,
          width: "70%",
          align: "start",
          class: "headerTableColor",
        },
        // {
        //   text: "Observaciones",
        //   value: "observacion",
        //   sortable: false,
        //   width: "20%",
        //   align: "start",
        //   class: "headerTableColor",
        // },
      ],
      rows: [
        {
          fichaje: "Entrada",
          dias: [{
            L: { hora: "", tipoJornada: "" },
            M: { hora: "", tipoJornada: "" },
            X: { hora: "", tipoJornada: "" },
            J: { hora: "", tipoJornada: "" },
            V: { hora: "", tipoJornada: "" },
            S: { hora: "", tipoJornada: "" },
            D: { hora: "", tipoJornada: "" }
          }],
          observacion: "",
        },
        {
          fichaje: "Salida",
          dias: [{
            L: { hora: "", tipoJornada: "" },
            M: { hora: "", tipoJornada: "" },
            X: { hora: "", tipoJornada: "" },
            J: { hora: "", tipoJornada: "" },
            V: { hora: "", tipoJornada: "" },
            S: { hora: "", tipoJornada: "" },
            D: { hora: "", tipoJornada: "" }
          }],
          observacion: "",
        }
      ],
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
      idCiaEmpleado: null,
      fechaInicio: '',
      fechaFin: '',
      pastWeekButton: true, // Visible en semana actual
      currentWeekButton: false, // Visible en semana anterior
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

      totalesSemana: {
        L: '0',
        M: '0',
        X: '0',
        J: '0',
        V: '0',
        S: '0',
        D: '0',
      },
    };
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    now() {
      return new Date();
    },
    currentYYYYMM() {
      const y = this.now.getFullYear();
      const m = String(this.now.getMonth() + 1).padStart(2, '0');
      return `${y}-${m}`;
    },
  },

  watch: {
    rows: {
      deep: true,
      handler(newRows) {
        if (this.cargandoSemana) return;
        const sinCambios = this.rowsEqualsFichajes(newRows, this.rowsBeginning);
        this.saveButton = sinCambios;
      }
    },
    selectedMonth(newVal, oldVal) {
      if (newVal !== oldVal) {
        console.info("[LOG] Mes seleccionado en modal:", newVal, "(antes:", oldVal, ")");
      }
    }
  },


  methods: {
    async guardarMisFichajes() {
      try {
        this.activaSpinner();

        const dias = this.buildDiasSemanaDTO();

        await consultasFichajes.saveFichaje(dias);

        this.observaciones = ''; 
        if (this.$refs.tablaImputaciones) { 
          this.$refs.tablaImputaciones.resetObservaciones();
        }

        this.desactivaSpinner();
        this.gestionAvisos("success", "Correcto", "Fichajes guardados correctamente", false, false);

      } catch (error) {
        this.desactivaSpinner();

        let msg = "Error inesperado guardando fichajes";
        if (error.response?.data?.message) {
          msg = error.response.data.message;
        }

        this.gestionAvisos("error", "Error", msg, false, false);
      }
    },

    buildDiasSemanaDTO() {
      const result = [];
      const diasSemana = ["L", "M", "X", "J", "V", "S", "D"];

      const entrada = this.rows[0]?.dias?.[0] || {};
      const salida  = this.rows[1]?.dias?.[0] || {};

      diasSemana.forEach((dia, index) => {
        const fecha = this.fechasActual[index];
        const horaEntrada = entrada[dia]?.hora || null;
        const horaSalida  = salida[dia]?.hora || null;

        if (
          (!horaEntrada || horaEntrada === "00:00") &&
          (!horaSalida  || horaSalida  === "00:00")
        ) {
          return;
        }

        result.push({
          fecha: fecha,
          horaEntrada: horaEntrada && horaEntrada !== "00:00" ? horaEntrada : null,
          horaSalida:  horaSalida  && horaSalida  !== "00:00" ? horaSalida  : null,
          observaciones: this.observaciones || null  
        });
      });

      return result;
    },

    /**
     * Función que actualiza las fechas y carga los fichajes de la semana pasada
     */
    cargarFichajesSemana() {
      console.log("[cargarFichajesSemana] INICIO");

      this.cargandoSemana = true;

      this.user = JSON.parse(this.$store.getters.user);
      this.idCiaEmpleado = this.user.idCiaEmpleado;

      console.log("[cargarFichajesSemana] user:", this.user);
      console.log("[cargarFichajesSemana] fechasActual:", this.fechasActual);

      const idCiaEmpleado = this.idCiaEmpleado;
      const fechaInicio = this.fechasActual[0];
      const fechaFin = this.fechasActual[6];

      console.log("[cargarFichajesSemana] idCiaEmpleado:", idCiaEmpleado);
      console.log("[cargarFichajesSemana] fechaInicio:", fechaInicio);
      console.log("[cargarFichajesSemana] fechaFin:", fechaFin);

      this.activaSpinner();

      consultasFichajes
        .getFichajesSemana(idCiaEmpleado, fechaInicio, fechaFin)
        .then((response) => {
          console.log("[cargarFichajesSemana] response completa:", response);
          const fichajes = response.data || [];
          console.log("[cargarFichajesSemana] fichajes (response.data):", fichajes);

          const nuevasRows = [
            {
              fichaje: "Entrada",
              dias: [
                {
                  L: { hora: "", tipoJornada: "" },
                  M: { hora: "", tipoJornada: "" },
                  X: { hora: "", tipoJornada: "" },
                  J: { hora: "", tipoJornada: "" },
                  V: { hora: "", tipoJornada: "" },
                  S: { hora: "", tipoJornada: "" },
                  D: { hora: "", tipoJornada: "" },
                },
              ],
              observacion: "",
            },
            {
              fichaje: "Salida",
              dias: [
                {
                  L: { hora: "", tipoJornada: "" },
                  M: { hora: "", tipoJornada: "" },
                  X: { hora: "", tipoJornada: "" },
                  J: { hora: "", tipoJornada: "" },
                  V: { hora: "", tipoJornada: "" },
                  S: { hora: "", tipoJornada: "" },
                  D: { hora: "", tipoJornada: "" },
                },
              ],
              observacion: "",
            },
          ];

          const diasKeys = ["L", "M", "X", "J", "V", "S", "D"];

          fichajes.forEach((fila) => {
            const rawFecha = fila[0];
            const tipoFichaje = fila[1];
            let hora = fila[2];        

            let fecha;
            if (typeof rawFecha === 'string') {
              fecha = rawFecha.substring(0, 10);
            } else {
              fecha = new Date(rawFecha).toISOString().substring(0, 10);
            }

            const indiceDia = this.fechasActual.indexOf(fecha);
            if (indiceDia === -1) {
              console.warn("[cargarFichajesSemana] Fecha fuera de la semana:", rawFecha, "→ normalizada:", fecha);
              return;
            }

            const diaKey = diasKeys[indiceDia];
            const rowIndex = tipoFichaje === 0 ? 0 : 1; 

            nuevasRows[rowIndex].dias[0][diaKey].hora = hora;
          });


          console.log("[cargarFichajesSemana] nuevasRows calculadas:", nuevasRows);

          this.rows = nuevasRows;
          this.rowsBeginning = JSON.parse(JSON.stringify(nuevasRows));

          this.saveButton = true;
        })
        .catch((error) => {
          console.error("[cargarFichajesSemana] ERROR:", error);
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + (error.response?.headers?.["errorKey"] || "")),
            false,
            false
          );
        })
        .finally(() => {
          this.desactivaSpinner();
          this.cargandoSemana = false;
          console.log("[cargarFichajesSemana] FIN");
        });
    },
      /**
     * Función que activa el spinner de carga
     */
    activaSpinner() {
      this.dialogLoadSpinner = true;
    },
      /**
     * Función que desactiva el spinner de carga
     */
    desactivaSpinner() {
      this.dialogLoadSpinner = false;
    },
    /**
     * Función que muestra los mensajes de avisos
     */
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;

      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    
    /**
     * Devuelve true si las filas de fichajes (Entrada/Salida) son iguales
     * Compara horas de cada día + observación.
     */
    rowsEqualsFichajes(rowsActual, rowsInicial) {
      if (!rowsActual || !rowsInicial) return true;
      if (rowsActual.length !== rowsInicial.length) return false;

      const dias = ["L", "M", "X", "J", "V", "S", "D"];

      for (let i = 0; i < rowsActual.length; i++) {
        const r1 = rowsActual[i];
        const r2 = rowsInicial[i];

        const obs1 = r1.observacion || "";
        const obs2 = r2.observacion || "";
        if (obs1 !== obs2) {
          return false;
        }

        for (const d of dias) {
          const h1 = r1.dias[0][d]?.hora ?? "";
          const h2 = r2.dias[0][d]?.hora ?? "";
          if (h1 !== h2) {
            return false;
          }
        }
      }

      return true; 
    },


    formateaTiempo(tiempoTotal) {
      const horas = tiempoTotal / 3600;
      return horas.toFixed(2).replace('.', ','); 
    },
 

    async cargarHorasTotalesSemana() {
      console.log("%c[cargarHorasTotalesSemana] INICIO", "color: green; font-weight: bold");
      console.log("[cargarHorasTotalesSemana] Parámetros:");
      console.log("   idCiaEmpleado:", this.idCiaEmpleado);
      console.log("   fechaInicio:", this.fechaInicio);
      console.log("   fechaFin:", this.fechaFin);

      try {
        const response = await consultasFichajes.getHorasTotalesSemana(
          this.idCiaEmpleado,
          this.fechaInicio,
          this.fechaFin
        );

        console.log("%c[cargarHorasTotalesSemana] RESPUESTA BACKEND:", "color: orange; font-weight: bold");
        console.log(response.data);

        const data = response.data || [];
        const plantilla = { L: '0', M: '0', X: '0', J: '0', V: '0', S: '0', D: '0' };

        const mapDiaSemana = { 1:'L',2:'M',3:'X',4:'J',5:'V',6:'S',0:'D' };

        data.forEach(row => {
          console.log("[cargarHorasTotalesSemana] Procesando fila:", row);
          const fecha       = new Date(row[0]);
          const tiempoTotal = row[1];

          const key = mapDiaSemana[fecha.getDay()];
          console.log("   Día convertido:", fecha.getDay(), "→", key);

          if (key) {
            plantilla[key] = this.formateaTiempo(tiempoTotal);
          }
        });

        console.log("%c[cargarHorasTotalesSemana] Resultado final:", "color: purple; font-weight: bold");
        console.log(plantilla);

        this.totalesSemana = plantilla;
      } catch (error) {
        console.error("%c[cargarHorasTotalesSemana] ERROR", "color: red; font-weight: bold", error);
        console.error("[cargarHorasTotalesSemana] status:", error.response?.status);
        console.error("[cargarHorasTotalesSemana] data:", error.response?.data);
        console.error("[cargarHorasTotalesSemana] headers:", error.response?.headers);
        console.error("[cargarHorasTotalesSemana] request:", error.config);
      } finally {
        console.log("%c[cargarHorasTotalesSemana] FIN", "color: green; font-weight: bold");
      }
    },


    async exportFichajes() {
      try {
        const idCiaEmpleado = this.user.idCiaEmpleado;
        const fechaInicio = this.fechasActual[0]; 
        const fechaFin    = this.fechasActual[6]; 

        const listaIds = [idCiaEmpleado];

        console.log('[exportFichajes] idCiaEmpleado:', idCiaEmpleado);
        console.log('[exportFichajes] fechaInicio:', fechaInicio);
        console.log('[exportFichajes] fechaFin:', fechaFin);
        console.log('[exportFichajes] listaIds:', listaIds);

        const response = await consultasFichajes.exportFichajesEmpleados(
          listaIds,
          fechaInicio,
          fechaFin
        );

        const blob = new Blob(
          [response.data],
          {
            type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
          }
        );

        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute(
          'download',
          `HorasTotales_${idCiaEmpleado}_${fechaInicio}_${fechaFin}.xlsx`
        );
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.URL.revokeObjectURL(url);

      } catch (error) {
        console.error('[exportFichajes] ERROR:', error);
        this.gestionAvisos(
          'error',
          this.$t('tErrorAlert'),
          this.$t('e' + (error.response?.headers?.['errorKey'] || '')),
          false,
          false
        );
      }
    },

    async saveFichaje() {
      console.log("[saveFichaje] INICIO");

      this.activaSpinner();

      try {
        const entrada = this.rows[0].dias[0]; 
        const salida  = this.rows[1].dias[0]; 
        const diasKeys = ["L", "M", "X", "J", "V", "S", "D"];

        const justificacion = (this.observaciones || '').trim();

        const payload = [];

        diasKeys.forEach((key, index) => {
          const fecha = this.fechasActual[index]; 

          payload.push({
            idCiaEmpleado: this.idCiaEmpleado,
            fecha: fecha,
            entrada: entrada[key].hora || null,
            salida:  salida[key].hora || null,

            observacionEntrada: justificacion,
            observacionSalida:  justificacion,
          });
        });

        console.log("[saveFichaje] payload enviado:", payload);

        const response = await consultasFichajes.saveFichaje(payload);
        console.log("[saveFichaje] respuesta:", response);

        this.rowsBeginning = JSON.parse(JSON.stringify(this.rows));
        this.saveButton = true;

        this.gestionAvisos(
          "success",
          "Fichajes guardados correctamente",
          "",
          false,
          false
        );

      } catch (error) {
        console.error("[saveFichaje] ERROR:", error);

        this.gestionAvisos(
          "error",
          this.$t("tErrorAlert"),
          this.$t("e" + (error.response?.headers?.["errorKey"] || "")),
          false,
          false
        );
      } finally {
        this.desactivaSpinner();
        console.log("[saveFichaje] FIN");
      }
    },
 

    /**
     * Función que actualiza las fechas y carga los fichajes de la semana pasada
     */
    goLastWeek() {
      this.fechaInicio = this.fechasAnterior[0];
      this.fechaFin = this.fechasAnterior[6];
      this.fechasActual = this.fechasAnterior;
      this.pastWeekButton = false; // Oculta bPreviousWeek
      this.currentWeekButton = true; // Muestra bCurrentWeek
      this.currentWeek = false;
      this.cargarFichajesSemana();
      this.cargarHorasTotalesSemana(); 
    },
    /**
     * Función que actualiza las fechas y carga los fichajes de la semana actual
     */
    goCurrentWeek() {
      this.fechaInicio = this.fechas[0];
      this.fechaFin = this.fechas[6];
      this.fechasActual = this.fechas;
      this.pastWeekButton = true; // Muestra bPreviousWeek
      this.currentWeekButton = false; // Oculta bCurrentWeek
      this.currentWeek = true;
      this.cargarFichajesSemana();
      this.cargarHorasTotalesSemana(); 
    },
    cargarFechas() {
      Date.prototype.GetDaysOfWeek = function(actual) {
        let fechas = [];
        if (actual) {

          const fecha = new Date(this);
          fecha.setHours(12,0,0,0);

          fechas[0] = new Date(
            fecha.setDate(
              fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1)
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[1] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                1
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[2] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                2
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[3] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                3
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[4] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                4
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[5] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                5
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[6] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                6
            )
          )
            .toISOString()
            .substring(0, 10);
        } else {
          fechas[0] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) -
                7
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[1] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                1
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[2] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                2
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[3] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                3
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[4] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                4
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[5] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
                5
            )
          )
            .toISOString()
            .substring(0, 10);
          fechas[6] = new Date(
            fecha.setDate(
              fecha.getDate() -
                fecha.getDay() +
                (fecha.getDay() === 0 ? -6 : 1) +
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

    openExportDialog() {
      // si no hay valores, inicializamos al mes/año actual
      if (!this.selectedYear || !this.selectedMonth) {
        const today = new Date();
        this.selectedYear = today.getFullYear();
        this.selectedMonth = today.getMonth() + 1;
      }
      this.exportDialog = true;
    },

    async confirmExportMes() {
      if (!this.selectedMonth || !this.selectedYear) {
        this.gestionAvisos(
          "warning",
          this.$t("tErrorAlert"),
          this.$t("lSelectMonthYear") || "Debe seleccionar mes y año",
          false,
          false
        );
        return;
      }

      try {
        this.activaSpinner();

        const month = this.selectedMonth;
        const year  = this.selectedYear;

        const monthStr = String(month).padStart(2, "0");
        const firstDay = `${year}-${monthStr}-01`;

        // último día del mes
        const lastDayDate = new Date(year, month, 0); // día 0 del mes siguiente
        const lastDayStr  = String(lastDayDate.getDate()).padStart(2, "0");
        const lastDay     = `${year}-${monthStr}-${lastDayStr}`;

        // listaIds vacío => todos los empleados
        const listaIds = [];

        const response = await consultasFichajes.exportFichajesEmpleados(
          listaIds,
          firstDay,
          lastDay
        );

        const blob = new Blob([response.data], {
          type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        });

        const url = window.URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = url;
        link.setAttribute(
          "download",
          `Fichajes_${year}_${monthStr}.xlsx`
        );
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.URL.revokeObjectURL(url);

        this.exportDialog = false;
      } catch (error) {
        console.error("[confirmExportMes] ERROR:", error);
        this.gestionAvisos(
          "error",
          this.$t("tErrorAlert"),
          this.$t("e" + (error.response?.headers?.["errorKey"] || "")),
          false,
          false
        );
      } finally {
        this.desactivaSpinner();
      }
    },

    isMonthAllowed(date) {
      if (!date) return false;

      // Normalizamos a 'YYYY-MM'
      const ym = date.slice(0, 7);

      // Solo permitimos entre earliestYYYYMM y currentYYYYMM (incluidos)
      return ym >= this.earliestYYYYMM && ym <= this.currentYYYYMM;
    },
    onMonthInput(value) {
      console.info("[onMonthInput] Mes seleccionado:", value);
      this.selectedMonth = value;
      // Si quisieras cerrar el modal automáticamente al seleccionar el mes:
      // this.dialogMes = false;
    },

    async confirmarMes() {
      if (!this.selectedMonth) {
        this.gestionAvisos(
          "warning",
          this.$t("tErrorAlert"),
          this.$t("lSelectMonthYear") || "Debe seleccionar un mes",
          false,
          false
        );
        return;
      }

      try {
        this.activaSpinner();

        const [year, monthStr] = this.selectedMonth.split("-");
        const yearNum  = Number(year);
        const monthNum = Number(monthStr); // 1–12

        const firstDay = `${year}-${monthStr}-01`;
        //Variable usada para indicar el uso de solo un usuario en la funcion en la que se usa
        const ambito = "SOLO_USUARIO"
        // último día del mes → día 0 del siguiente mes
        const lastDayDate = new Date(yearNum, monthNum, 0);
        const lastDayStr  = String(lastDayDate.getDate()).padStart(2, "0");
        const lastDay     = `${year}-${monthStr}-${lastDayStr}`;

        // Como es "Mis fichajes", filtramos por el empleado actual
        const listaIds = [this.user.idCiaEmpleado];

        console.log("[confirmarMes] Exportando fichajes de:", firstDay, "a", lastDay, "para", listaIds);

        const response = await consultasHorasTotales.exportInformeMesCompleto(
          firstDay, ambito
        );

        const blob = new Blob([response.data], {
          type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        });

        const url = window.URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = url;
        link.setAttribute(
          "download",
          `Fichajes_${this.user.idCiaEmpleado}_${year}_${monthStr}.xlsx`
        );
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.URL.revokeObjectURL(url);

        this.dialogMes = false;
      } catch (error) {
        console.error("[confirmarMes] ERROR:", error);
        this.gestionAvisos(
          "error",
          this.$t("tErrorAlert"),
          this.$t("e" + (error.response?.headers?.["errorKey"] || "")),
          false,
          false
        );
      } finally {
        this.desactivaSpinner();
      }
    },

  },

    created() {
    this.message = this.$t("lOnlyLoading");

    this.cargarFechas();

    this.user = JSON.parse(this.$store.getters.user);
    this.idCiaEmpleado = this.user.idCiaEmpleado;

    this.fechaInicio = this.fechasActual[0];
    this.fechaFin = this.fechasActual[6];

    // --- NUEVO: mes inicial del date-picker (como en ConsultaHorasTotales) ---
    const now = new Date();
    const mm = String(now.getMonth() + 1).padStart(2, '0');
    const candidate = `${now.getFullYear()}-${mm}`;
    this.selectedMonth = (candidate < this.earliestYYYYMM) ? this.earliestYYYYMM : candidate;
    // ------------------------------------------------------------------------

    console.log("[MisFichajes] Usuario:", this.user);
    console.log("[MisFichajes] idCiaEmpleado:", this.idCiaEmpleado);
    console.log("[MisFichajes] Semana actual:", this.fechaInicio, "→", this.fechaFin);

    this.cargarFichajesSemana();
    this.cargarHorasTotalesSemana();
  },

  
};
</script>

<style scoped>
.input-number >>> input {
  text-align: center;
}
</style>
