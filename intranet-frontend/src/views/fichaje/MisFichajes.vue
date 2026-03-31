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
              style="background-color:#4287f580; border-radius: 3px; padding-right:19px; margin-right:5px"
            ></span>
            <label>{{ this.$t("lDayFuture") }}</label>
          </v-col>
          <v-col cols="auto" class="ml-4">
            <span
              style="background-color:#fa5a7d80; border-radius: 3px; padding-right:19px; margin-right:5px"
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
                <!-- IMPORTANTE: el span es el activador, no el v-btn -->
                <span v-bind="attrs" v-on="on">
                  <v-btn
                    color="secondary"
                    tile
                    fab
                    small
                    elevation="0"
                    class="mx-2 btn-reporte-ias"
                    @click="guardarMisFichajes()"
                    :disabled="saveButton || hasValidationErrors || hasJustificationError || hasIncompleteTime"
                  >
                    <v-icon>mdi-content-save-outline</v-icon>
                  </v-btn>
                </span>
              </template>

              <div v-if="hasAnyTooltipErrors" style="max-width: 380px">
                <div class="font-weight-bold mb-2">Errores en los fichajes:</div>
                <ul class="ma-0 pa-0" style="list-style: none">
                  <li v-for="(err, i) in tooltipErrors" :key="i">• {{ err }}</li>
                </ul>
              </div>

              <span v-else>
                {{ $t("bSave") }}
              </span>
            </v-tooltip>


            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                  color="secondary"
                  tile fab small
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
                  tile fab small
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
                  tile fab small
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


          </v-col>
        </v-row>
      </v-card-text>

      <TablaFichajes
            class="mt-10"
            :rows="rows"
            :rows-beginning="rowsBeginning"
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
            @update-totales-semana="totalesSemana = $event"
            @validation-errors="onValidationErrors"
            :is-dirty="isDirty"
            :justificacion="observaciones"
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
          <v-card-actions class="pa-4">
            <v-btn block color="primary" class="rounded-lg" @click="confirmarMes">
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
import LoadSpinner from "../../components/LoadSpinner.vue";
import DialogAvisos from "@/components/Avisos/Dialog";
import TablaFichajes from "../../components/TablaFichajes.vue";
import { consultasFichajes } from "@/services/fichaje/consultasFichajes.service";
import { consultasHorasTotales} from "@/services/fichaje/consultasHorasTotales.service";
import { calendarioService } from "@/services/mantenimiento/calendario.service";
import { EventBus } from "@/eventBus";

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
      hasIncompleteTime: false,
      incompleteTooltip: "",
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
        }, 
        {
          fichaje: "Descanso",
          dias: [{
            // ⚠️ aquí seguimos usando la propiedad "hora" para no reescribir medio componente,
            // pero su contenido serán MINUTOS (solo números).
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
      hasValidationErrors: false,
      validationErrors: [],
    };
  },

  computed: {
    requiresJustification() {
      if (this.cargandoSemana) return false;

      const diasKeys = ["L", "M", "X", "J", "V", "S", "D"];

      const curIn   = this.rows?.[0]?.dias?.[0] || {};
      const curOut  = this.rows?.[1]?.dias?.[0] || {};
      const curRest = this.rows?.[2]?.dias?.[0] || {};

      const baseIn   = this.rowsBeginning?.[0]?.dias?.[0] || {};
      const baseOut  = this.rowsBeginning?.[1]?.dias?.[0] || {};
      const baseRest = this.rowsBeginning?.[2]?.dias?.[0] || {};

      for (const k of diasKeys) {
        const beforeIn   = (baseIn[k]?.hora   || "").trim();
        const beforeOut  = (baseOut[k]?.hora  || "").trim();
        const beforeRest = (baseRest[k]?.hora || "").trim();

        // Si antes NO había nada guardado ese día -> alta nueva -> NO exige justificación
        const hadBefore = !!(beforeIn || beforeOut || beforeRest);
        if (!hadBefore) continue;

        const nowIn   = (curIn[k]?.hora   || "").trim();
        const nowOut  = (curOut[k]?.hora  || "").trim();
        const nowRest = (curRest[k]?.hora || "").trim();

        // Si cambia cualquier cosa (incluido descanso) en un día que ya tenía algo, exige justificación
        if (nowIn !== beforeIn || nowOut !== beforeOut || nowRest !== beforeRest) return true;
      }

      return false;
    },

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
    isDirty() {
      if (this.cargandoSemana) return false;
      return !this.rowsEqualsFichajes(this.rows, this.rowsBeginning);
    },

    hasJustificationError() {
      if (!this.isDirty) return false;
      if (!this.requiresJustification) return false; // <- clave
      const just = (this.observaciones || "").trim();
      return just.length === 0;
    },

    tooltipErrors() {
      const errs = [];
      if (this.hasIncompleteTime && this.incompleteTooltip) {
        errs.push(this.incompleteTooltip);
      }
      if (this.hasJustificationError) {
        errs.push("Para modificar fichajes ya existentes es obligatorio indicar una justificación");
      }
      if (this.hasValidationErrors && Array.isArray(this.validationErrors)) {
        errs.push(...this.validationErrors);
      }
      return [...new Set(errs)];
    },

    hasAnyTooltipErrors() {
      return this.tooltipErrors.length > 0;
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
    onLiveTotalFromMenu({ fechaIso, activeSeconds }) {
      if (!fechaIso) return;

      const idx = (this.fechasActual || []).indexOf(fechaIso);
      if (idx === -1) return;

      const diasKeys = ["L", "M", "X", "J", "V", "S", "D"];
      const dayKey = diasKeys[idx];
      if (!dayKey) return;

      const totalMinutes = Math.floor(activeSeconds / 60);
      const horas = Math.floor(totalMinutes / 60);
      const minutos = totalMinutes % 60;

      const valueDecimal = (horas + minutos / 60)
        .toFixed(2)
        .replace(".", ",");

      this.totalesSemana = {
        ...this.totalesSemana,
        [dayKey]: valueDecimal,
      };
    },

    normalizaHoraVisualSinCero(hora) {
      if (!hora) return "";
      hora = String(hora).trim();
      if (/^0[1-9]:\d{2}$/.test(hora)) return hora.substring(1);
      return hora;
    },

    isValidHHmm(value) {
      if (!value) return false;
      const v = String(value).trim();
      const m = v.match(/^(\d{1,2}):(\d{2})$/);
      if (!m) return false;
      const hh = Number(m[1]);
      const mm = Number(m[2]);
      return Number.isInteger(hh) && Number.isInteger(mm) && hh >= 0 && hh <= 23 && mm >= 0 && mm <= 59;
    },

    hhmmToSeconds(value) {
      if (value == null) return null;
      const v = String(value).trim();
      if (!v) return null;

      const m = v.match(/^(\d{1,2}):(\d{2})$/);
      if (!m) return null;

      const h = Number(m[1]);
      const min = Number(m[2]);

      if (!Number.isInteger(h) || !Number.isInteger(min)) return null;
      if (h < 0 || h > 23 || min < 0 || min > 59) return null;

      return (h * 3600) + (min * 60);
    },

    getTodayIsoLocal() {
      const pad = (n) => String(n).padStart(2, "0");
      const d = new Date();
      return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
    },

    async onFichajeChangedFromMenu(payload) {
      try {
        const fechaIso = payload?.fechaIso || this.getTodayIsoLocal();

        // Si hoy no está en la semana que se está visualizando, no tocamos nada
        const idx = (this.fechasActual || []).indexOf(fechaIso);
        if (idx === -1) return;

        await this.refrescarSoloDia(fechaIso);

        // Opcional pero recomendable para coherencia de totales:
        // (no afecta a ediciones manuales de otras celdas)
        await this.cargarHorasTotalesSemana();

      } catch (e) {
        console.error("[MisFichajes] Error procesando fichaje:changed:", e);
      }
    },

    async refrescarSoloDia(fechaIso) {
      const idCiaEmpleado = this.idCiaEmpleado || this.user?.idCiaEmpleado;
      if (!idCiaEmpleado) return;

      // Pedimos al backend solo ese día (el backend ya te da primer/último)
      const resp = await consultasFichajes.getFichajesSemana(idCiaEmpleado, fechaIso, fechaIso);
      const fichajes = resp?.data || [];

      // Mapas locales
      const diasKeys = ["L", "M", "X", "J", "V", "S", "D"];
      const dayKey = diasKeys[(this.fechasActual || []).indexOf(fechaIso)];
      if (!dayKey) return;

      // Inicializamos lo que vamos a poner en la celda de hoy
      let horaEntrada = "";
      let horaSalida = "";

      fichajes.forEach((fila) => {
        const rawFecha = fila[0];
        const tipoFichaje = fila[1]; // 0 entrada, 1 salida
        let hora = fila[2];

        // Normalizamos la fecha a YYYY-MM-DD
        let fecha;
        if (typeof rawFecha === "string") fecha = rawFecha.substring(0, 10);
        else fecha = new Date(rawFecha).toISOString().substring(0, 10);

        if (fecha !== fechaIso) return;

        hora = this.normalizaHoraVisual(hora);

        if (tipoFichaje === 0) horaEntrada = hora;
        if (tipoFichaje === 1) horaSalida = hora;
      });

      // Actualizamos SOLO el día actual en rows (manteniendo el resto intacto)
      if (this.rows?.[0]?.dias?.[0]?.[dayKey]) this.rows[0].dias[0][dayKey].hora = horaEntrada;
      if (this.rows?.[1]?.dias?.[0]?.[dayKey]) this.rows[1].dias[0][dayKey].hora = horaSalida;

      // Y también en rowsBeginning, para que no te quede "dirty" por un cambio de ON/OFF
      if (this.rowsBeginning?.[0]?.dias?.[0]?.[dayKey]) this.rowsBeginning[0].dias[0][dayKey].hora = horaEntrada;
      if (this.rowsBeginning?.[1]?.dias?.[0]?.[dayKey]) this.rowsBeginning[1].dias[0][dayKey].hora = horaSalida;

      // Si quieres forzar recalculo de estados/botón guardar:
      this.saveButton = this.rowsEqualsFichajes(this.rows, this.rowsBeginning);

      // Si quieres forzar repaint de la tabla (normalmente no hace falta):
      // this.$refs.tablaImputaciones?.componenteKey++;
    },

    onValidationErrors(payload) {
      this.hasValidationErrors = !!payload?.hasErrors;
      this.validationErrors = payload?.errors || [];

      this.hasIncompleteTime = !!payload?.hasIncomplete;
      this.incompleteTooltip = payload?.incompleteTooltip || "";
    },

    async cargarCalendario() {
      try {
        console.log('[cargarCalendario] INICIO');
        console.log('[cargarCalendario] idCiaEmpleado:', this.idCiaEmpleado);
        console.log('[cargarCalendario] fechaInicio:', this.fechaInicio);
        console.log('[cargarCalendario] fechaFin:', this.fechaFin);

        const response = await calendarioService.getCalendarsByEmployeeAndDates(
          this.idCiaEmpleado,
          this.fechaInicio,
          this.fechaFin
        );

        console.log('[cargarCalendario] response completa:', response);
        console.log('[cargarCalendario] response.data:', response.data);

        this.calendario = { data: response.data || [] };

        console.log('[cargarCalendario] this.calendario.data.length:', this.calendario.data.length);
        this.calendario.data.forEach((d, i) => {
          console.log(
            `[cargarCalendario] [${i}] fechaCalendario=${d.fechaCalendario}, tipoDia=${d.tipoDia?.nombre}, tipoJornada=${d.tipoJornada?.nombre}`
          );
        });

        this.rows = this.aplicarTipoJornadaAFilas(this.rows);
        this.rowsBeginning = JSON.parse(JSON.stringify(this.rows));

        console.log('[cargarCalendario] FIN OK');
      } catch (error) {
        console.error('[cargarCalendario] ERROR:', error);
      }
    },

    aplicarTipoJornadaAFilas(rows) {
      console.log('[aplicarTipoJornadaAFilas] calendario:', this.calendario);
      console.log('[aplicarTipoJornadaAFilas] fechasActual:', this.fechasActual);

      if (!Array.isArray(rows) || !this.fechasActual || !Array.isArray(this.fechasActual)) {
        console.warn('[aplicarTipoJornadaAFilas] rows/fechasActual inválidos, no se aplican tipos de jornada');
        return rows;
      }

      if (!this.calendario || !Array.isArray(this.calendario.data)) {
        console.warn('[aplicarTipoJornadaAFilas] calendario vacío o sin data, no se aplican tipos de jornada');
        return rows;
      }

      const diasKeys = ['L', 'M', 'X', 'J', 'V', 'S', 'D'];

      const normalizeISODate = (f) => {
        if (!f) return null;

        if (typeof f === 'string') {
          const s = f.trim();
          if (s.length >= 10) return s.substring(0, 10);
          return s;
        }

        try {
          return new Date(f).toISOString().substring(0, 10);
        } catch (e) {
          return null;
        }
      };

      const normalizeText = (s) => {
        return (s || '')
          .toString()
          .trim()
          .normalize('NFD')
          .replace(/[\u0300-\u036f]/g, '')
          .toLowerCase();
      };

      const mapFechaCalendario = {};
      this.calendario.data.forEach((element) => {
        const key = normalizeISODate(element?.fechaCalendario);
        if (key) mapFechaCalendario[key] = element;
      });

      rows.forEach((row) => {
        const dias = row?.dias?.[0];
        if (!dias) return;

        this.fechasActual.forEach((fechaRaw, index) => {
          const diaKey = diasKeys[index];
          if (!diaKey) return;

          if (!dias[diaKey]) {
            dias[diaKey] = { hora: '', tipoJornada: 'Jornada Normal' };
          } else {
            if (dias[diaKey].tipoJornada == null) dias[diaKey].tipoJornada = 'Jornada Normal';
            if (dias[diaKey].hora == null) dias[diaKey].hora = '';
          }

          const fechaKey = normalizeISODate(fechaRaw);
          const infoDia = fechaKey ? mapFechaCalendario[fechaKey] : null;

          let tipo = 'Jornada Normal';

          if (infoDia) {
            const nombreTipoDia = normalizeText(infoDia?.tipoDia?.nombre);
            const nombreTipoJornada = infoDia?.tipoJornada?.nombre || null;

            if (nombreTipoDia === 'dia future') {
              tipo = 'Dia Future';
            } else if (nombreTipoDia === 'dia festivo') {
              tipo = 'Dia Festivo';
            } else if (nombreTipoJornada) {
              tipo = nombreTipoJornada;
            }
          }

          dias[diaKey].tipoJornada = tipo;

          console.log(
            `[aplicarTipoJornadaAFilas] fechaRaw=${fechaRaw}, fechaKey=${fechaKey}, diaKey=${diaKey}, tipoJornada asignado=${tipo}`
          );
        });
      });

      return rows;
    },

    async guardarMisFichajes() {
      if (this.hasIncompleteTime) {
        const msg = this.incompleteTooltip
          || "Termine de rellenar el fichaje de entrada/salida del día seleccionado";
        this.gestionAvisos("warning", "Aviso", msg, false, false);
        return;
      }
      if (this.hasValidationErrors || this.hasJustificationError) {
        return;
      }

      try {
        this.activaSpinner();

        const dias = this.buildDiasSemanaDTO();
        console.log("[guardarMisFichajes] payload dias:", JSON.stringify(dias, null, 2));
        await consultasFichajes.saveFichaje(dias);

        this.observaciones = '';
        if (this.$refs.tablaImputaciones) {
          this.$refs.tablaImputaciones.resetObservaciones();
        }

        this.rowsBeginning = JSON.parse(JSON.stringify(this.rows));
        this.saveButton = true;

        await this.cargarHorasTotalesSemana();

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

    formateaHoraBackend(hora) {
      if (!hora) return null;

      if (typeof hora !== "string") {
        hora = String(hora);
      }

      hora = hora.trim();
      if (!hora) return null;

      const regex = /^(\d{1,2}):(\d{2})$/;
      const match = hora.match(regex);
      if (!match) {
        return hora;
      }

      const h = match[1].padStart(2, "0");
      const m = match[2];
      return `${h}:${m}`;
    },

    buildDiasSemanaDTO() {
      const result = [];
      const diasSemana = ["L", "M", "X", "J", "V", "S", "D"];

      const entrada  = this.rows[0]?.dias?.[0] || {};
      const salida   = this.rows[1]?.dias?.[0] || {};
      const descanso = this.rows[2]?.dias?.[0] || {}; // 👈 NUEVO

      diasSemana.forEach((dia, index) => {
        const fecha = this.fechasActual[index];

        const horaEntrada = this.formateaHoraBackend(entrada[dia]?.hora);
        const horaSalida  = this.formateaHoraBackend(salida[dia]?.hora);

        // En el hijo descanso es HH:mm (igual que entrada/salida)
        const descansoHHmm = this.formateaHoraBackend(descanso[dia]?.hora);
        const descansoSegundos = descansoHHmm ? this.hhmmToSeconds(descansoHHmm) : null;

        // Si no hay nada en el día (entrada/salida/descanso) => no mandamos nada
        const hasAny =
          (horaEntrada && horaEntrada !== "00:00") ||
          (horaSalida  && horaSalida  !== "00:00") ||
          (descansoHHmm && descansoHHmm !== "00:00");

        if (!hasAny) return;

        result.push({
          fecha,
          horaEntrada: horaEntrada && horaEntrada !== "00:00" ? horaEntrada : null,
          horaSalida:  horaSalida  && horaSalida  !== "00:00" ? horaSalida  : null,

          // 👇 ESTE ES EL CAMPO QUE DEBE ACABAR EN descanso_manual (segundos) en BBDD
          descansoManual: (descansoSegundos != null && descansoSegundos !== 0) ? descansoSegundos : null,

          observaciones: this.observaciones || null
        });
      });

      return result;
    },

    normalizaHoraVisual(hora) {
      if (!hora) return "";

      if (typeof hora !== "string") {
        hora = String(hora);
      }

      hora = hora.trim();
      if (hora.length === 5 && hora.startsWith("0") && hora[1] !== "0") {
        return hora.substring(1); // "08:01" -> "8:01"
      }

      return hora;
    },

    /**
     * Función que actualiza las fechas y carga los fichajes de la semana
     */
    async cargarFichajesSemana() {
      console.log("[cargarFichajesSemana] INICIO");

      this.cargandoSemana = true;

      this.user = JSON.parse(this.$store.getters.user);
      this.idCiaEmpleado = this.user.idCiaEmpleado;

      const idCiaEmpleado = this.idCiaEmpleado;
      const fechaInicio = this.fechasActual[0];
      const fechaFin = this.fechasActual[6];

      this.activaSpinner();

      try {
        // 1) Entradas/Salidas
        const respFichajes = await consultasFichajes.getFichajesSemana(idCiaEmpleado, fechaInicio, fechaFin);
        const fichajes = respFichajes?.data || [];

        // 2) Descansos manuales (segundos)
        const respDescansos = await consultasFichajes.getDescansosManualesSemana(idCiaEmpleado, fechaInicio, fechaFin);
        const descansos = respDescansos?.data || []; // esperado: [ [fecha, descansoSegundos], ... ]

        // Plantilla rows (Entrada/Salida/Descanso)
        const nuevasRows = [
          {
            fichaje: "Entrada",
            dias: [{ L:{hora:"",tipoJornada:""}, M:{hora:"",tipoJornada:""}, X:{hora:"",tipoJornada:""}, J:{hora:"",tipoJornada:""}, V:{hora:"",tipoJornada:""}, S:{hora:"",tipoJornada:""}, D:{hora:"",tipoJornada:""} }],
            observacion: "",
          },
          {
            fichaje: "Salida",
            dias: [{ L:{hora:"",tipoJornada:""}, M:{hora:"",tipoJornada:""}, X:{hora:"",tipoJornada:""}, J:{hora:"",tipoJornada:""}, V:{hora:"",tipoJornada:""}, S:{hora:"",tipoJornada:""}, D:{hora:"",tipoJornada:""} }],
            observacion: "",
          },
          {
            fichaje: "Descanso",
            dias: [{ L:{hora:"",tipoJornada:""}, M:{hora:"",tipoJornada:""}, X:{hora:"",tipoJornada:""}, J:{hora:"",tipoJornada:""}, V:{hora:"",tipoJornada:""}, S:{hora:"",tipoJornada:""}, D:{hora:"",tipoJornada:""} }],
            observacion: "",
          },
        ];

        const diasKeys = ["L", "M", "X", "J", "V", "S", "D"];

        // ====== Entradas/Salidas ======
        fichajes.forEach((fila) => {
          const rawFecha = fila[0];
          const tipoFichaje = fila[1]; // 0 entrada / 1 salida (según tu endpoint)
          let hora = fila[2];

          let fecha;
          if (typeof rawFecha === "string") fecha = rawFecha.substring(0, 10);
          else fecha = new Date(rawFecha).toISOString().substring(0, 10);

          const indiceDia = this.fechasActual.indexOf(fecha);
          if (indiceDia === -1) return;

          const diaKey = diasKeys[indiceDia];
          const rowIndex = tipoFichaje === 0 ? 0 : 1;

          hora = this.normalizaHoraVisual(hora);
          nuevasRows[rowIndex].dias[0][diaKey].hora = hora;
        });

        // ====== Descanso manual ======
        // descansos: [ [fecha, descansoSegundos], ... ]
        descansos.forEach((row) => {
          const rawFecha = row[0];
          const descansoSeg = row[1]; // Integer/Long segundos

          let fecha;
          if (typeof rawFecha === "string") fecha = rawFecha.substring(0, 10);
          else fecha = new Date(rawFecha).toISOString().substring(0, 10);

          const indiceDia = this.fechasActual.indexOf(fecha);
          if (indiceDia === -1) return;

          const diaKey = diasKeys[indiceDia];

          // Si backend devuelve null => dejamos vacío
          if (descansoSeg == null) {
            nuevasRows[2].dias[0][diaKey].hora = "";
            return;
          }

          // Lo pintamos como HH:mm en el input (coherente con tu buildDiasSemanaDTO que convierte HH:mm->segundos)
          const totalMin = Math.floor(Number(descansoSeg) / 60);
          const hNum = Math.floor(totalMin / 60);
          const mNum = totalMin % 60;

          // horas SIN padStart para 1..9, minutos SI con 2 dígitos
          const hh = String(hNum); 
          const mm = String(mNum).padStart(2, "0");

          nuevasRows[2].dias[0][diaKey].hora = this.normalizaHoraVisualSinCero(`${hh}:${mm}`);
        });

        // Aplicar jornadas + set rows/beginning
        const nuevasRowsConJornada = this.aplicarTipoJornadaAFilas(nuevasRows);

        this.rows = nuevasRowsConJornada;
        this.rowsBeginning = JSON.parse(JSON.stringify(nuevasRowsConJornada));
        this.saveButton = true;

      } catch (error) {
        console.error("[cargarFichajesSemana] ERROR:", error);
        this.gestionAvisos(
          "error",
          this.$t("tErrorAlert"),
          this.$t("e" + (error.response?.headers?.["errorKey"] || "")),
          false,
          false
        );
      } finally {
        this.desactivaSpinner();
        this.cargandoSemana = false;
        console.log("[cargarFichajesSemana] FIN");
      }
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
      if (!Array.isArray(rowsActual) || !Array.isArray(rowsInicial)) return true;

      // si difieren en filas, lo consideramos cambio (y no intentamos acceder a índices inexistentes)
      if (rowsActual.length !== rowsInicial.length) return false;

      const dias = ["L", "M", "X", "J", "V", "S", "D"];

      for (let i = 0; i < rowsActual.length; i++) {
        const r1 = rowsActual[i] || {};
        const r2 = rowsInicial[i] || {};

        const obs1 = r1.observacion || "";
        const obs2 = r2.observacion || "";
        if (obs1 !== obs2) return false;

        const d1 = r1?.dias?.[0] || {};
        const d2 = r2?.dias?.[0] || {};

        for (const d of dias) {
          const h1 = d1[d]?.hora ?? "";
          const h2 = d2[d]?.hora ?? "";
          if (h1 !== h2) return false;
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
    async goLastWeek() {
      this.fechaInicio = this.fechasAnterior[0];
      this.fechaFin = this.fechasAnterior[6];
      this.fechasActual = this.fechasAnterior;
      this.pastWeekButton = false; // Oculta bPreviousWeek
      this.currentWeekButton = true; // Muestra bCurrentWeek
      this.currentWeek = false;
      await this.cargarCalendario();
      this.cargarFichajesSemana();
      this.cargarHorasTotalesSemana();
    },
    /**
     * Función que actualiza las fechas y carga los fichajes de la semana actual
     */
    async goCurrentWeek() {
      this.fechaInicio = this.fechas[0];
      this.fechaFin = this.fechas[6];
      this.fechasActual = this.fechas;
      this.pastWeekButton = true; // Muestra bPreviousWeek
      this.currentWeekButton = false; // Oculta bCurrentWeek
      this.currentWeek = true;
      await this.cargarCalendario();
      this.cargarFichajesSemana();
      this.cargarHorasTotalesSemana();
    },
    cargarFechas() {
      Date.prototype.GetDaysOfWeek = function(actual) {
        const fechas = [];

        const fecha = new Date(this);
        fecha.setHours(12, 0, 0, 0);

        const mondayBase =
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1);
        const startDay = actual ? mondayBase : mondayBase - 7;

        for (let i = 0; i < 7; i++) {
          const d = new Date(fecha);
          d.setDate(startDay + i);
          fechas[i] = d.toISOString().substring(0, 10);
        }

        return fechas;
      };

      const hoy = new Date();

      this.fechas = hoy.GetDaysOfWeek(true);
      this.fechasActual = hoy.GetDaysOfWeek(true);

      this.fechasAnterior = hoy.GetDaysOfWeek(false);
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

      const ym = date.slice(0, 7);

      return ym >= this.earliestYYYYMM && ym <= this.currentYYYYMM;
    },
    onMonthInput(value) {
      console.info("[onMonthInput] Mes seleccionado:", value);
      this.selectedMonth = value;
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
        const ambito = "SOLO_USUARIO"
        const lastDayDate = new Date(yearNum, monthNum, 0);
        const lastDayStr  = String(lastDayDate.getDate()).padStart(2, "0");
        const lastDay     = `${year}-${monthStr}-${lastDayStr}`;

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
    EventBus.$on("fichaje:changed", this.onFichajeChangedFromMenu);
    EventBus.$on("fichaje:live-total", this.onLiveTotalFromMenu);

    this.message = this.$t('lOnlyLoading');

    this.cargarFechas();

    this.user = JSON.parse(this.$store.getters.user);
    this.idCiaEmpleado = this.user.idCiaEmpleado;

    this.fechaInicio = this.fechasActual[0];
    this.fechaFin = this.fechasActual[6];

    const now = new Date();
    const mm = String(now.getMonth() + 1).padStart(2, '0');
    const candidate = `${now.getFullYear()}-${mm}`;
    this.selectedMonth =
      candidate < this.earliestYYYYMM ? this.earliestYYYYMM : candidate;

    console.log('[MisFichajes] Usuario:', this.user);
    console.log('[MisFichajes] idCiaEmpleado:', this.idCiaEmpleado);
    console.log('[MisFichajes] Semana actual:', this.fechaInicio, '→', this.fechaFin);

    console.log(
      '[MisFichajes] Llamando a cargarCalendario con:',
      this.idCiaEmpleado,
      this.fechaInicio,
      this.fechaFin
    );

    this.cargarCalendario().then(() => {
      console.log('[MisFichajes] Calendario cargado, ahora cargarFichajesSemana + cargarHorasTotalesSemana');
      this.cargarFichajesSemana();
      this.cargarHorasTotalesSemana();
    }).catch((err) => {
      console.error('[MisFichajes] Error en cargarCalendario, aun así cargo fichajes:', err);
      this.cargarFichajesSemana();
      this.cargarHorasTotalesSemana();
    });
  },
  beforeDestroy() {
    EventBus.$off("fichaje:changed", this.onFichajeChangedFromMenu);
    EventBus.$off("fichaje:live-total", this.onLiveTotalFromMenu);
  },

};
</script>

<style scoped>
.input-number >>> input {
  text-align: center;
}
</style>
