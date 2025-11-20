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
                  @click="saveFichaje()"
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
                  @click="exportFichajes()"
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
                @click="exportFichajes()"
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
      />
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
  },

  watch: {
    rows: {
      deep: true,
      handler(newRows) {
        const sinCambios = this.rowsEqualsFichajes(newRows, this.rowsBeginning);
        // Si no hay cambios => botón deshabilitado
        // Si hay cambios   => botón habilitado
        this.saveButton = sinCambios;
      }
    }
  },

  methods: {
    /**
     * Función que actualiza las fechas y carga los fichajes de la semana pasada
     */
    cargarFichajesSemana() {
      console.log("[cargarFichajesSemana] INICIO");

      // Aseguramos usuario y fechas
      this.user = JSON.parse(this.$store.getters.user);
      this.idCiaEmpleado = this.user.idCiaEmpleado;

      console.log("[cargarFichajesSemana] user:", this.user);
      console.log("[cargarFichajesSemana] fechasActual:", this.fechasActual);

      const idCiaEmpleado = this.idCiaEmpleado;
      const fechaInicio = this.fechasActual[0]; // 'YYYY-MM-DD'
      const fechaFin = this.fechasActual[6];    // 'YYYY-MM-DD'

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

          // Estructura base: Entrada / Salida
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
            // fila = [fecha, tipoFichaje, hora] (según el List<Object[]> del back)
            const fecha = fila[0];           // 'YYYY-MM-DD'
            const tipoFichaje = fila[1];     // 0 = Entrada, 1 = Salida
            let hora = fila[2];              // Puede venir 'HH:mm' o 'YYYY-MM-DD HH:mm:ss'

            // Si por lo que sea viene con fecha, recortamos:
            if (hora && hora.length > 5) {
              // asumiendo formato 'YYYY-MM-DD HH:mm:ss'
              hora = hora.substring(11, 16); // 'HH:mm'
            }

            console.log("[cargarFichajesSemana] procesando:", fecha, tipoFichaje, hora);

            const indiceDia = this.fechasActual.indexOf(fecha);
            if (indiceDia === -1) {
              console.warn("[cargarFichajesSemana] Fecha fuera de la semana:", fecha);
              return;
            }

            const diaKey = diasKeys[indiceDia];
            const rowIndex = tipoFichaje === 0 ? 0 : 1; // 0 -> Entrada, 1 -> Salida

            nuevasRows[rowIndex].dias[0][diaKey].hora = hora;
          });

          console.log("[cargarFichajesSemana] nuevasRows calculadas:", nuevasRows);

          this.rows = nuevasRows;
          this.rowsBeginning = JSON.parse(JSON.stringify(nuevasRows));

          console.log("[cargarFichajesSemana] this.rows final:", this.rows);

          ///////////////
          this.rows = nuevasRows;
          this.rowsBeginning = JSON.parse(JSON.stringify(nuevasRows));
          this.saveButton = true; // botón deshabilitado tras cargar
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

        // Observación
        const obs1 = r1.observacion || "";
        const obs2 = r2.observacion || "";
        if (obs1 !== obs2) {
          return false;
        }

        // Horas por día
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
        const fechaInicio = this.fechasActual[0]; // 'YYYY-MM-DD'
        const fechaFin    = this.fechasActual[6]; // 'YYYY-MM-DD'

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

        // Descargar el Excel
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
        // 1️⃣ Extraer valores editados de la tabla (Entrada / Salida)
        const entrada = this.rows[0].dias[0]; // fila Entrada
        const salida  = this.rows[1].dias[0]; // fila Salida

        // 2️⃣ Preparar payload por día
        const payload = [];
        const diasKeys = ["L", "M", "X", "J", "V", "S", "D"];

        diasKeys.forEach((key, index) => {
          const fecha = this.fechasActual[index]; // 'YYYY-MM-DD'

          payload.push({
            idCiaEmpleado: this.idCiaEmpleado,
            fecha: fecha,
            entrada: entrada[key].hora || null,   // 'HH:mm' o null
            salida:  salida[key].hora || null,    // 'HH:mm' o null
            observacionEntrada: this.rows[0].observacion || "",
            observacionSalida:  this.rows[1].observacion || ""
          });
        });

        console.log("[saveFichaje] payload enviado:", payload);

        // 3️⃣ Llamada al backend
        const response = await consultasFichajes.saveFichaje(payload);
        console.log("[saveFichaje] respuesta:", response);

        // 4️⃣ Foto nueva de inicio (estado “sin cambios”)
        this.rowsBeginning = JSON.parse(JSON.stringify(this.rows));

        // 5️⃣ Deshabilitar botón Guardar (ya no hay cambios pendientes)
        this.saveButton = true;

        // 6️⃣ Aviso OK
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
                    if(proyecto.actividad.idTipoActividad === 2){
                      proyecto.dias[0].L.deshabilitado = true;
                      proyecto.dias[0].M.deshabilitado = true;
                      proyecto.dias[0].X.deshabilitado = true;
                      proyecto.dias[0].J.deshabilitado = true;
                      proyecto.dias[0].V.deshabilitado = true;
                      proyecto.dias[0].S.deshabilitado = true;
                      proyecto.dias[0].D.deshabilitado = true;
                    }
                    // Deshabilitar seleccionable de Actividades para Festivos y días FutureSpace
                    proyecto.desplegableDeshabilitado = true;

                    let fInicio = fechaInicio === this.fechasAnterior[0]
                    let fFin = fechaFin === this.fechasAnterior[6]


                    if(!fInicio && !fFin){
                      // Detectar festivo, pero NO añadir fila
                      // Puedes marcar el día como festivo en los datos, pero no modificar rows
                    } else {
                      // Añadir festivo a las filas de la tabla IAs rechazadas
                      this.rowsRechazada.push(JSON.parse(JSON.stringify(proyecto)));
                      this.rowsRechazadaBeginning.push(JSON.parse(JSON.stringify(proyecto)));

                      if (this.rowsRechazada.length >= 2) {
                        this.deleteEnabled = true;
                    }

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

    /**
 * Método encargado de recuperar los periodos de vacaciones solicitados por un empleado y convertirlos en una fila de 
 * imputación semanal.
 * @param fechaInicio Fecha en el que se inicializa el periodo a imputar.
 * @param fechaFin Fecha en el que finaliza el periodo a imputar.
 */
    getIAsVacacionesPendientes(fechaInicio = this.fechas[0], fechaFin = this.fechas[6]) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;

      imputacionesActividadService.getIAVacacionesPorSemana(fechaInicio, fechaFin, this.user.idCiaEmpleado, userLogged)
        .then((resultIA) => {
          if(resultIA.data.length !== 0){
            let vacacionesFila = null; // Objeto contendrá todos los días de vacaciones (sueltos y periodos)
            
            resultIA.data.forEach((ia) => {
              let proyecto = { ...ia.imputacionesProyectos[0].proyecto };
              let contadorDias = 0;
              
              for (let i = 0; i < 7; i++) {
                if (ia.imputacionesProyectos[0].horas[i] != 0) {
                  contadorDias++;
                }
              }
  
              if (!vacacionesFila) {
                // Inicializar fila de vacaciones si no existe
                vacacionesFila = this.addDefaultDayTime(proyecto, true, false);
                vacacionesFila.activities = this.activitiesNoFilter;
                vacacionesFila.idEstado = ia.imputacionesProyectos[0].estadoImputacion.idEstadoImputacion;
                vacacionesFila.actividad = ia.imputacionesProyectos[0].actividad;
              }
  
              // Sumar las horas al objeto único "vacacionesFila"
              vacacionesFila.dias[0].L.hora = (
                parseFloat(vacacionesFila.dias[0].L.hora) +
                parseFloat(ia.imputacionesProyectos[0].horas[6] || 0)).toString().replace(".", ",");
  
              vacacionesFila.dias[0].M.hora = (
                parseFloat(vacacionesFila.dias[0].M.hora) +
                parseFloat(ia.imputacionesProyectos[0].horas[5] || 0)).toString().replace(".", ",");
   
              vacacionesFila.dias[0].X.hora = (
                parseFloat(vacacionesFila.dias[0].X.hora) +
                parseFloat(ia.imputacionesProyectos[0].horas[4] || 0)).toString().replace(".", ",");
  
              vacacionesFila.dias[0].J.hora = (
                parseFloat(vacacionesFila.dias[0].J.hora) +
                parseFloat(ia.imputacionesProyectos[0].horas[3] || 0)).toString().replace(".", ",");
  
              vacacionesFila.dias[0].V.hora = (
                parseFloat(vacacionesFila.dias[0].V.hora) +
                parseFloat(ia.imputacionesProyectos[0].horas[2] || 0)).toString().replace(".", ",");
             
              vacacionesFila.dias[0].S.hora = (
                parseFloat(vacacionesFila.dias[0].S.hora) +
                parseFloat(ia.imputacionesProyectos[0].horas[1] || 0)).toString().replace(".", ",");
          
              vacacionesFila.dias[0].D.hora = (
                parseFloat(vacacionesFila.dias[0].D.hora) +
                parseFloat(ia.imputacionesProyectos[0].horas[0] || 0)).toString().replace(".", ",");
  
              // Actualizar suma total de horas de la fila
              vacacionesFila.dias[0].sumaFila = this.sumaFila(vacacionesFila.dias[0], false);
            });
  
            
            // Deshabilitar cada día de la fila
            ["L", "M", "X", "J", "V", "S", "D"].forEach((dia) => {
              vacacionesFila.dias[0][dia].deshabilitado = true;
            });
            // Deshabilitar el desplegable
            vacacionesFila.desplegableDeshabilitado = true;
            let fInicio = fechaInicio === this.fechasAnterior[0]
            let fFin = fechaFin === this.fechasAnterior[6]
            const yaExisteFilaVacaciones = (lista) =>
              lista.some(row => {
                return (
                  row.actividad?.nombre === vacacionesFila.actividad?.nombre 
                );
              });
            const yaExisteProyectosImputados = (lista) =>
            lista.some(row =>
            row.proyecto?.idProyecto !== 0 &&
            row.proyecto?.idProyecto !== vacacionesFila.proyecto?.idProyecto
            );
            if (!yaExisteFilaVacaciones(this.rows) && !yaExisteProyectosImputados(this.rows)) {
              if(!fInicio && !fFin && vacacionesFila){
                // Detectar vacaciones, pero NO añadir fila
                // Puedes marcar el día como vacaciones en los datos, pero no modificar rows
              } else if(fInicio && fFin && !this.currentWeek) {
                // Detectar vacaciones en semana anterior, pero NO añadir fila
              } else {
                // Detectar vacaciones rechazadas, pero NO añadir fila

                if (this.rowsRechazada.length >= 2) {
                  this.deleteEnabled = true;
                }
                
              }
            }  
              this.$forceUpdate();

          }
        })
        .catch((error) => {
          //this.rows.push(this.addDefaultDayTime({ ...this.proyecto0 }, true, false));
          //this.rowsBeginning.push(JSON.parse(JSON.stringify({ ...this.proyecto0 })));
          this.rowsRechazada.push(this.addDefaultDayTime({ ...this.proyecto0 }, true, true));
          this.rowsRechazadaBeginning = JSON.parse(JSON.stringify({ ...this.proyecto0 }));
          this.saveButton = true;
        });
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
    changeWeekIA(actual) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (actual) {
        this.$router.go(0);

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
                          } else if(ia.actividad.idTipoActividad == 20){
                            proyecto.activities=["Actividad Comercial/Preventa"]

                          } else if(ia.actividad.idTipoActividad == 21){
                            proyecto.activities=["Desarrollo del Proyecto/Producto"]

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
                this.compruebaSiExistenJornadasEspeciales(this.fechasAnterior);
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
                      } else if(ia.actividad.idTipoActividad == 20){
                        proyecto.activities=["Actividad Comercial/Preventa"]

                      } else if(ia.actividad.idTipoActividad == 21){
                        proyecto.activities=["Desarrollo del Proyecto/Producto"]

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
                    this.getIAsVacacionesPendientes(this.fechaInicio, this.fechaFin);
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
                this.compruebaSiExistenJornadasEspeciales(this.fechasAnterior);
            } else if (result.isDismissed) {
              this.goCurrentWeek();
            }
          });
        } else {
          this.goLastWeek();
          this.compruebaSiExistenJornadasEspeciales(this.fechasAnterior);
          this.rowsBeginning = [];
          this.rows = [];
          this.message = this.$t("lOnlyLoading");
          this.activaSpinner();
          setTimeout(() => {
            this.getIAsVacacionesPendientes(this.fechaInicio, this.fechaFin); 
          }, 400)
          imputacionesActividadService
            .getIAPorSemana(
              this.fechaInicio,
              this.fechaFin,
              this.user.idCiaEmpleado,
              userLogged
            )
            .then((resultIA) => {
              this.desactivaSpinner();

              if (resultIA.data.imputacionesProyectos.length === 0) {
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

                this.getIAsFestivosPendientes(this.fechaInicio, this.fechaFin)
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
                  }  else if(ia.actividad.idTipoActividad == 20){
                      proyecto.activities=["Actividad Comercial/Preventa"]

                  } else if(ia.actividad.idTipoActividad == 21){
                    proyecto.activities=["Desarrollo del Proyecto/Producto"]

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
                    const diasSemana = ["L", "M", "X", "J", "V", "S", "D"];
                    if(ia.actividad.idTipoActividad == 2){
                      diasSemana.forEach((dia, index) => {
                        proyecto.dias[0][dia].deshabilitado = true;
  
                      });
                    }
                    proyecto.desplegableDeshabilitado = true;
                  }

                  if(ia.actividad.idTipoActividad != 2 && ia.actividad.idTipoActividad != 13){
                    proyecto.idEstado = ia.estadoImputacion.idEstadoImputacion;

                  }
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

                    if(resultIA.data.estadoImputacion != null){
                      this.idEstadoImputacion =
                      resultIA.data.estadoImputacion.idEstadoImputacion;
                      this.estadoIA = resultIA.data.estadoImputacion.nombre;
                    }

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

    proveIsValidated() {
      if (this.idEstadoImputacion !== null) {
       // this.saveButton = this.idEstadoImputacion === ESTADO_VALIDADA;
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
    compruebaSiExistenJornadasEspeciales(fechasIA) {
      this.horasSemanales = this.empleado.horasSemanales;
      this.mostrarAvisoJornadaEspecial=false;
      this.calendario.data.forEach((element) => {
        if (fechasIA.includes(element.fechaCalendario) && element.tipoJornada.nombre === "Jornada Especial") {
            if(this.empleado.horasSemanales == 40){
              this.horasSemanales -= 0.5;
            }
            this.mostrarAvisoJornadaEspecial=true;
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
      /**  Verifica si la actividad es vacaciones, dias Future Space o festivos y deshabilita el seleccionable de actividad */
      if (vacaciones ||  festivos || diasFuture) {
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
      this.compruebaSiExistenJornadasEspeciales(this.fechasActual);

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
              } else if(ia.actividad.idTipoActividad == 20){
                proyecto.activities=["Actividad Comercial/Preventa"]

              } else if(ia.actividad.idTipoActividad == 21){
                proyecto.activities=["Desarrollo del Proyecto/Producto"]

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
          setTimeout(() => {
            this.getIAsVacacionesPendientes( this.fechasAnterior[0], this.fechasAnterior[6]);
          }, 500);
          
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
              } else if(ia.actividad.idTipoActividad == 20){
                proyecto.activities=["Actividad Comercial/Preventa"]

              } else if(ia.actividad.idTipoActividad == 21){
                proyecto.activities=["Desarrollo del Proyecto/Producto"]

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

              // Deshabilitar edición para los festivos
              // Deshabilitar seleccionable de Actividades para Festivos y días FutureSpace
              this.deshabilitarEdicion(proyecto);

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
    this.message = this.$t("lOnlyLoading");

    // 1) Cargamos las fechas de semana actual / anterior
    this.cargarFechas();

    // 2) Usuario e idCiaEmpleado
    this.user = JSON.parse(this.$store.getters.user);
    this.idCiaEmpleado = this.user.idCiaEmpleado;

    // 3) Rango de fechas de la semana actual
    this.fechaInicio = this.fechasActual[0];
    this.fechaFin = this.fechasActual[6];

    // 4) (opcional) seguir usando tus horas semanales del empleado
    // this.obtenerHorasSemanales();

    console.log("[MisFichajes] Usuario:", this.user);
    console.log("[MisFichajes] idCiaEmpleado:", this.idCiaEmpleado);
    console.log("[MisFichajes] Semana actual:", this.fechaInicio, "→", this.fechaFin);

    // 5) Cargar fichajes de la semana actual
    this.cargarFichajesSemana();

    // 6) Cargar horas totales de la semana actual
    this.cargarHorasTotalesSemana();
  },
  
};
</script>

<style scoped>
.input-number >>> input {
  text-align: center;
}
</style>
