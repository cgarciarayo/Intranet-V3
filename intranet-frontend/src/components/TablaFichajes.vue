<template>
  <div id="tabla-mis-fichajes">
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
      :persistent="isPersistent">
    </dialog-avisos>

    <load-spinner :dialog-load-spinner="dialogLoadSpinner" :message="message"></load-spinner>

    <v-data-table
      class="form"
      :headers="headers"
      :items="idRows"
      :items-per-page="idRows.length"
      hide-default-footer
      :class="isDark ? 'headerTablaDark' : 'headerTablaLight'"
      id="tabla-principal"
      :key="componenteKey"
    >
    
      <!-- Columna Fichaje -->
      <template v-slot:[`item.fichaje`]="{ item }">
        <div class="px-4 d-flex align-center">
          <span>{{ item.fichaje }}</span>
        
          <v-tooltip
            v-if="(item.fichaje || '').toLowerCase() === 'descanso'"
            bottom
            content-class="custom-tooltip"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-icon
                class="ml-2"
                v-bind="attrs"
                v-on="on"
                :color="isDark ? 'white' : '#1B1B1B'"
                small
              >
                mdi-information
              </v-icon>
            </template>

            <span>Descansos que no se pueden gestionar con el registro de conexión de la Intranet, por ejemplo si te encuentras en cliente sin acceso a internet y te tomas 1 hora para comer</span>
          </v-tooltip>
        </div>
      </template>

      <template v-slot:[`item.dias`]="{ item }">
        <div >
          <v-data-table
            id="inner-week-table"
            :headers="subheaders"
            :items="item.dias"
            hide-default-footer
            hide-default-header
          >
            <!-- LUNES -->
            <template v-slot:[`item.L`]="{ item: inner }">
              <td class="td-width" :class="dayCellClass(inner.L)">
                <v-text-field
                  :class="{ 'disabled-today': isTodayKey('L') }"
                  v-model="inner.L.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="00:00"
                  maxlength="5"
                  inputmode="numeric"
                  autocomplete="off"
                  :readonly="isTodayKey('L')"
                  :disabled="isTodayKey('L')"
                  @keydown="onTimeKeydown($event, inner.L, 'L')"
                  @paste="onTimePaste($event, inner.L, 'L')"
                  @input="onDirectInput()"
                />
              </td>
            </template>

            <!-- MARTES -->
            <template v-slot:[`item.M`]="{ item: inner }">
              <td class="td-width" :class="dayCellClass(inner.M)">
                <v-text-field
                  :class="{ 'disabled-today': isTodayKey('M') }"
                  v-model="inner.M.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="00:00"
                  maxlength="5"
                  inputmode="numeric"
                  autocomplete="off"
                  :readonly="isTodayKey('M')"
                  :disabled="isTodayKey('M')"
                  @keydown="onTimeKeydown($event, inner.M, 'M')"
                  @paste="onTimePaste($event, inner.M, 'M')"
                  @input="onDirectInput()"
                />
              </td>
            </template>

            <!-- MIÉRCOLES -->
            <template v-slot:[`item.X`]="{ item: inner }">
              <td class="td-width" :class="dayCellClass(inner.X)">
                <v-text-field
                  :class="{ 'disabled-today': isTodayKey('X') }"
                  v-model="inner.X.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="00:00"
                  maxlength="5"
                  inputmode="numeric"
                  autocomplete="off"
                  :readonly="isTodayKey('X')"
                  :disabled="isTodayKey('X')"
                  @keydown="onTimeKeydown($event, inner.X, 'X')"
                  @paste="onTimePaste($event, inner.X, 'X')"
                  @input="onDirectInput()"
                />
              </td>
            </template>

            <!-- JUEVES -->
            <template v-slot:[`item.J`]="{ item: inner }">
              <td class="td-width" :class="dayCellClass(inner.J)">
                <v-text-field
                  :class="{ 'disabled-today': isTodayKey('J') }"
                  v-model="inner.J.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="00:00"
                  maxlength="5"
                  inputmode="numeric"
                  autocomplete="off"
                  :readonly="isTodayKey('J')"
                  :disabled="isTodayKey('J')"
                  @keydown="onTimeKeydown($event, inner.J, 'J')"
                  @paste="onTimePaste($event, inner.J, 'J')"
                  @input="onDirectInput()"
                />
              </td>
            </template>

            <!-- VIERNES -->
            <template v-slot:[`item.V`]="{ item: inner }">
              <td class="td-width" :class="dayCellClass(inner.V)">
                <v-text-field
                  :class="{ 'disabled-today': isTodayKey('V') }"
                  v-model="inner.V.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="00:00"
                  maxlength="5"
                  inputmode="numeric"
                  autocomplete="off"
                  :readonly="isTodayKey('V')"
                  :disabled="isTodayKey('V')"
                  @keydown="onTimeKeydown($event, inner.V, 'V')"
                  @paste="onTimePaste($event, inner.V, 'V')"
                  @input="onDirectInput()"
                />
              </td>
            </template>

            <!-- SÁBADO -->
            <template v-slot:[`item.S`]="{ item: inner }">
              <td class="td-width" :class="dayCellClass(inner.S)">
                <v-text-field
                  :class="{ 'disabled-today': isTodayKey('S') }"
                  v-model="inner.S.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="00:00"
                  maxlength="5"
                  inputmode="numeric"
                  autocomplete="off"
                  :readonly="isTodayKey('S')"
                  :disabled="isTodayKey('S')"
                  @keydown="onTimeKeydown($event, inner.S, 'S')"
                  @paste="onTimePaste($event, inner.S, 'S')"
                  @input="onDirectInput()"
                />
              </td>
            </template>

            <!-- DOMINGO -->
            <template v-slot:[`item.D`]="{ item: inner }">
              <td class="td-width" :class="dayCellClass(inner.D)">
                <v-text-field
                  :class="{ 'disabled-today': isTodayKey('D') }"
                  v-model="inner.D.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="00:00"
                  maxlength="5"
                  inputmode="numeric"
                  autocomplete="off"
                  :readonly="isTodayKey('D')"
                  :disabled="isTodayKey('D')"
                  @keydown="onTimeKeydown($event, inner.D, 'D')"
                  @paste="onTimePaste($event, inner.D, 'D')"
                  @input="onDirectInput()"
                />
              </td>
            </template>
          </v-data-table>
        </div>
      </template>

      <!-- Header con título + periodo -->
      <template v-slot:[`header.dias`]="{ header }">
        <span>{{ header.text }}</span>
        <span style="color: #026FC1; padding-left: 10px">{{ getPeriodo() }}</span>
      </template>

      <!-- Nombres de días -->
      <template v-slot:body.prepend>
        <tr class="fila-dias-semana">
          <td class="fichaje-header-empty"></td>
          <td class="dias-header-cell">
            <div class="dias-grid">
              <div v-for="day in dayHeaderKeys" :key="day" class="dia-header">
                {{ $t('hDays.' + day) }}
              </div>
            </div>
          </td>
        </tr>
      </template>

      <!-- Totales + observaciones -->
      <template v-slot:[`body.append`]>
        <!-- <tr>
          <td style="border: none; height: 20px;"></td>
        </tr> -->

        <tr :style="{ backgroundColor: totalBackground + '!important' }">
          <td :class="isDark ? 'td-dark-total' : 'td-light-total'">
            <span class="font-weight-bold ml-3">{{ $t('lActivityTotal') }}</span>
          </td>

          <td class="font-weight-bold">
            <v-data-table
              id="total-day-table"
              :class="isDark ? 'td-dark-total' : 'td-light-total'"
              :headers="subheaders"
              :items="totales"
              hide-default-footer
              hide-default-header
            >
              <template v-slot:[`item.L`]="{ item }">
                <v-text-field :value="formatHorasMinutos(item.L)" :class="{ 'text-red': totalHours(item.L) > 24 }"
                  readonly dense solo flat background-color="transparent"></v-text-field>
              </template>
              <template v-slot:[`item.M`]="{ item }">
                <v-text-field :value="formatHorasMinutos(item.M)" :class="{ 'text-red': totalHours(item.M) > 24 }"
                  readonly dense solo flat background-color="transparent"></v-text-field>
              </template>
              <template v-slot:[`item.X`]="{ item }">
                <v-text-field :value="formatHorasMinutos(item.X)" :class="{ 'text-red': totalHours(item.X) > 24 }"
                  readonly dense solo flat background-color="transparent"></v-text-field>
              </template>
              <template v-slot:[`item.J`]="{ item }">
                <v-text-field :value="formatHorasMinutos(item.J)" :class="{ 'text-red': totalHours(item.J) > 24 }"
                  readonly dense solo flat background-color="transparent"></v-text-field>
              </template>
              <template v-slot:[`item.V`]="{ item }">
                <v-text-field :value="formatHorasMinutos(item.V)" :class="{ 'text-red': totalHours(item.V) > 24 }"
                  readonly dense solo flat background-color="transparent"></v-text-field>
              </template>
              <template v-slot:[`item.S`]="{ item }">
                <v-text-field :value="formatHorasMinutos(item.S)" :class="{ 'text-red': totalHours(item.S) > 24 }"
                  readonly dense solo flat background-color="transparent"></v-text-field>
              </template>
              <template v-slot:[`item.D`]="{ item }">
                <v-text-field :value="formatHorasMinutos(item.D)" :class="{ 'text-red': totalHours(item.D) > 24 }"
                  readonly dense solo flat background-color="transparent"></v-text-field>
              </template>
            </v-data-table>
          </td>
        </tr>

        <tr class="no-hover">
          <td :colspan="headers.length" class="td-observaciones">
            <div class="mensaje-justificacion">
              {{ $t('tRequestJustificationTimeTrackingMessage') }}
            </div>
          </td>
        </tr>

        <tr>
          <td :colspan="headers.length" class="td-observaciones">
            <v-textarea
              class="text-field-class"
              v-model="observaciones"
              @input="$emit('update-observaciones', observaciones)"
              outlined
              validate-on-blur
              label="Justificación"
              auto-grow
              rows="2"
              solo
              flat
              background-color="transparent"
              placeholder="Justificación"
              hide-details
            />
          </td>
        </tr>
      </template>
    </v-data-table>
  </div>
</template>

<script>
import dialogAvisos from "@/components/Avisos/Dialog";
import loadSpinner from "@/components/LoadSpinner";

export default {
  name: "TablaMisFichajes",
  components: {
    dialogAvisos,
    loadSpinner,
  },
  props: {
    isDirty: { type: Boolean, default: false },
    justificacion: { type: String, default: "" },
    headers: { type: Array, required: true },
    rows: { type: Array, required: true },
    rowsBeginning: { type: Array, default: () => [] },
    periodoInicial: { type: String },
    periodoFinal: { type: String },
    proyectoOriginal: { type: Object },
    user: { type: Object },
    calendario: { type: Object },
    fechasActual: { type: Array },
    fechasAnterior: { type: Array },
    updateRows: { type: Boolean },
    idEstadoImputacion: { type: Number, default: null },
    horasSemanales: { type: Number, default: null },
    totalesSemana: {
      type: Object,
      default: () => ({
        L: "0",
        M: "0",
        X: "0",
        J: "0",
        V: "0",
        S: "0",
        D: "0",
      }),
    },
  },
  data() {
    return {
      rowsBeginningLocal: [],
      baselineRequiredByDate: {},
      baselineWeekKey: '',
      dayHeaderKeys: ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"],

      // Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      labelTextArea: "",
      flagTextArea: false,
      textAreaValidation: "",
      isPersistent: false,
      buttonAccpetOrReject: false,

      // LoadSpinner
      dialogLoadSpinner: false,
      message: "",
      disableDay: false,

      componenteKey: 0,

      // rowsBeginning: null,

      subheaders: [
        { text: "", value: "data-table-select" },
        { text: this.$t("hDays.Monday"), value: "L", sortable: false, width: "1%", align: "center" },
        { text: this.$t("hDays.Tuesday"), value: "M", sortable: false, width: "%", align: "center" },
        { text: this.$t("hDays.Wednesday"), value: "X", sortable: false, width: "%", align: "center" },
        { text: this.$t("hDays.Thursday"), value: "J", sortable: false, width: "%", align: "center" },
        { text: this.$t("hDays.Friday"), value: "V", sortable: false, width: "%", align: "center" },
        { text: this.$t("hDays.Saturday"), value: "S", sortable: false, width: "%", align: "center" },
        { text: this.$t("hDays.Sunday"), value: "D", sortable: false, width: "%", align: "center" },
      ],

      observaciones: "",
    };
  },
  computed: {
    idRows() {
      const src = Array.isArray(this.rows) ? this.rows : [];
      return src.map((item, i) => ({ ...item, subId: i }));
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    totales() {
      return [this.totalesSemana];
    },
    totalBackground() {
      return !this.isDark ? "#F3F7FBFF" : "#F3F7FB07";
    },
  },

  watch: {
    rowsBeginning: {
      deep: true,
      immediate: true,
      handler(val) {
        this.rowsBeginningLocal = JSON.parse(JSON.stringify(val || []));
        this.baselineWeekKey = this.getWeekKey();
        this.buildBaselineRequiredDays();
      }
    },
    rows: {
      deep: true,
      handler() {
        const wk = this.getWeekKey();
        if (wk && wk !== this.baselineWeekKey) {
          this.baselineWeekKey = wk;
          this.buildBaselineRequiredDays();
        }

        this.recalcTotalsFromFront();
        this.validateAllAndEmit();
      },
    },

    updateRows() {
      this.$emit("update-rows", this.idRows);
    },
  },

  mounted() {
  this.baselineWeekKey = this.getWeekKey();
  this.buildBaselineRequiredDays();
  this.recalcTotalsFromFront();
  this.validateAllAndEmit();
},


  // created() {
  //   this.rowsBeginning = JSON.parse(JSON.stringify(this.rows || []));
  // },

  methods: {

    getTodayIsoLocal() {
      const pad = (n) => String(n).padStart(2, "0");
      const d = new Date();
      return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
    },

    getFechaIsoByDayKey(dayKey) {
      const map = { L: 0, M: 1, X: 2, J: 3, V: 4, S: 5, D: 6 };
      const idx = map[dayKey];
      return this.fechasActual?.[idx] || null;
    },

    isTodayKey(dayKey) {
      const fechaIso = this.getFechaIsoByDayKey(dayKey);
      return !!fechaIso && fechaIso === this.getTodayIsoLocal();
    },

    buildIncompleteTooltip() {
      const first = this.getFirstIncompleteCell();
      if (!first) return "";

      const fechaTxt = this.formatFechaDDMMYYYY(first.fechaIso);
      return `Termine de rellenar el fichaje de ${first.tipo} del día ${fechaTxt}`;
    },


    getFirstIncompleteCell() {
      const diasKeys = ["L","M","X","J","V","S","D"];

      const entrada = this.rows?.[0]?.dias?.[0] || {};
      const salida  = this.rows?.[1]?.dias?.[0] || {};

      for (let idx = 0; idx < diasKeys.length; idx++) {
        const k = diasKeys[idx];
        const fechaIso = this.fechasActual?.[idx];
        if (!fechaIso) continue;

        const hE = (entrada[k]?.hora || "").trim();
        if (this.isIncompleteTime(hE)) {
          return { tipo: "entrada", fechaIso };
        }

        const hS = (salida[k]?.hora || "").trim();
        if (this.isIncompleteTime(hS)) {
          return { tipo: "salida", fechaIso };
        }
      }
      return null;
    },

    isIncompleteTime(value) {
      const v = (value || "").toString().trim();
      if (!v) return false;
      if (/^\d{1,2}:$/.test(v)) return true;
      if (/^\d{1,2}:\d$/.test(v)) return true;
      return false;
    },

    getWeekKey() {
      return (this.fechasActual || []).join('|');
    },

    isEmptyOrPartial(value) {
      const v = (value || '').toString().trim();
      if (!v) return true;
      if (/^\d{1,2}:$/.test(v)) return true;
      return false;
    },

    buildBaselineRequiredDays() {
      const diasKeys = ['L','M','X','J','V','S','D'];

      const baseEntrada = this.rowsBeginningLocal?.[0]?.dias?.[0] || {};
      const baseSalida  = this.rowsBeginningLocal?.[1]?.dias?.[0] || {};

      const required = {};
      diasKeys.forEach((k, idx) => {
        const fechaIso = this.fechasActual?.[idx];
        if (!fechaIso) return;

        const hE = (baseEntrada[k]?.hora || '').trim();
        const hS = (baseSalida[k]?.hora || '').trim();

        if (hE || hS) required[fechaIso] = true;
      });

      this.baselineRequiredByDate = required;
    },

    parseTimeToMinutes(hhmm) {
      if (!hhmm) return null;
      const m = String(hhmm).trim().match(/^(\d{1,2}):(\d{2})$/);
      if (!m) return null;
      const hh = Number(m[1]);
      const mm = Number(m[2]);
      if (Number.isNaN(hh) || Number.isNaN(mm)) return null;
      if (hh < 0 || hh > 23) return null;
      if (mm < 0 || mm > 59) return null;
      return hh * 60 + mm;
    },

    minutesToHoursDecimal(minutes) {
      const hours = minutes / 60;
      return hours.toFixed(2).replace('.', ',');
    },

    recalcTotalsFromFront() {
      const diasKeys = ['L','M','X','J','V','S','D'];
      const entrada = this.rows?.[0]?.dias?.[0] || {};
      const salida  = this.rows?.[1]?.dias?.[0] || {};
      const descanso = this.rows?.[2]?.dias?.[0] || {}; // 👈 NUEVO

      const pad = (n) => String(n).padStart(2,'0');
      const d = new Date();
      const todayIso = `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}`;

      const totals = { L:'0', M:'0', X:'0', J:'0', V:'0', S:'0', D:'0' };

      diasKeys.forEach((k, idx) => {
        const fechaIso = this.fechasActual?.[idx];

        // ✅ NO recalcular hoy: lo aporta el menú con pausas
        if (fechaIso === todayIso) {
          totals[k] = this.totalesSemana?.[k] ?? '0';
          return;
        }

        const inMin  = this.parseTimeToMinutes(entrada[k]?.hora);
        const outMin = this.parseTimeToMinutes(salida[k]?.hora);
        const breakMin = this.parseTimeToMinutes(descanso[k]?.hora) || 0;

        if (inMin == null || outMin == null || outMin <= inMin) {
          totals[k] = '0';
          return;
        }

        const worked = (outMin - inMin) - breakMin;
        if (worked <= 0) {
          totals[k] = '0';
          return;
        }

        totals[k] = this.minutesToHoursDecimal(worked);
      });

      this.$emit('update-totales-semana', totals);
    },

    dayCellClass(dayObj) {
      return {
        diaFuture: dayObj.tipoJornada === "Dia Future",
        diaFestivo: dayObj.tipoJornada === "Dia Festivo",
        jornadaIntensivaClass: dayObj.tipoJornada === "Jornada Especial" && !this.isDark,
        jornadaIntensivaClassDark: dayObj.tipoJornada === "Jornada Especial" && this.isDark,
        jornadaReducidaClass: dayObj.tipoJornada === "Jornada Reducida" && !this.isDark,
        jornadaReducidaClassDark: dayObj.tipoJornada === "Jornada Reducida" && this.isDark,
      };
    },

    onDirectInput() {
      this.recalcTotalsFromFront();
      this.validateAllAndEmit();
    },

    onTimeKeydown(e, cell, dayKey) {
      // Bloquear edición en "hoy" (según tu regla actual)
      if (this.isTodayKey(dayKey)) {
        e.preventDefault();
        return;
      }

      const k = e.key;
      if (e.ctrlKey || e.metaKey || e.altKey) return;

      const allowed = [
        "Backspace",
        "Delete",
        "Tab",
        "Enter",
        "ArrowLeft",
        "ArrowRight",
        "ArrowUp",
        "ArrowDown",
        "Home",
        "End",
      ];

      const v = (cell.hora || "").toString();

      // Navegación / borrado
      if (allowed.includes(k)) {
        if (k === "Backspace" || k === "Delete") {
          e.preventDefault();
          cell.hora = v.length ? v.slice(0, -1) : "";
          this.validateAllAndEmit();
        }
        return;
      }

      // ":" manual -> pasar a minutos si hay 1 o 2 dígitos de hora
      if (k === ":") {
        e.preventDefault();
        if (v.includes(":")) return;

        const hDigits = this.getDigits(v).slice(0, 2);
        if (hDigits.length === 1 || hDigits.length === 2) {
          cell.hora = `${hDigits}:`;
          this.validateAllAndEmit();
        }
        return;
      }

      // Solo dígitos
      if (!/^\d$/.test(k)) {
        e.preventDefault();
        return;
      }

      e.preventDefault();

      // Si ya hay ":" -> estamos editando MINUTOS (máx 2 dígitos)
      if (v.includes(":")) {
        const [hRaw, mRaw = ""] = v.split(":");
        const h = this.getDigits(hRaw).slice(0, 2);
        let m = this.getDigits(mRaw).slice(0, 2);

        if (m.length >= 2) return;

        m = (m + k).slice(0, 2);
        cell.hora = `${h}:${m}`;
        this.validateAllAndEmit();
        return;
      }

      // Si NO hay ":" -> estamos editando HORAS
      const hDigits = this.getDigits(v).slice(0, 2);

      // Regla: primer dígito >= 3 -> "H:" directo (y pasamos a minutos)
      if (hDigits.length === 0 && Number(k) >= 3) {
        cell.hora = `${k}:`;
        this.validateAllAndEmit();
        return;
      }

      // Horas máx 2 dígitos
      if (hDigits.length >= 2) return;

      const newH = (hDigits + k).slice(0, 2);

      // Regla: cuando ya hay 2 dígitos de hora -> añadir ":" automáticamente
      if (newH.length === 2) {
        cell.hora = `${newH}:`;
      } else {
        cell.hora = newH; // 1 dígito, sin ":"
      }

      this.validateAllAndEmit();
    },


    onTimePaste(e, cell, dayKey) {
      if (this.isTodayKey(dayKey)) {
        e.preventDefault();
        return;
      }

      e.preventDefault();
      const text = (e.clipboardData || window.clipboardData).getData("text") || "";
      const pastedDigits = (text.match(/\d/g) || []).join("");
      if (!pastedDigits) return;

      let digits = this.getDigits(cell.hora);
      for (const d of pastedDigits) {
        const max = this.maxDigitsAllowed(digits, d);
        if (digits.length >= max) break;
        digits += d;
      }
      cell.hora = this.formatDigitsToTime(digits);

      this.validateAllAndEmit();
    },


    getDigits(value) {
      return (value || "").toString().replace(/\D/g, "");
    },

    maxDigitsAllowed(existingDigits, nextDigit) {
      const first = existingDigits.length === 0 ? Number(nextDigit) : Number(existingDigits[0]);
      if (first > 2) return 3;
      return 4;
    },

    formatDigitsToTime(digits) {
      if (!digits) return "";

      const first = Number(digits[0]);

      if (first > 2) {
        const h = digits[0];
        const m = digits.slice(1, 3);
        if (digits.length === 1) return `${h}:`;
        return `${h}:${m}`;
      }

      if (digits.length === 1) return digits;
      const h = digits.slice(0, 2);
      const m = digits.slice(2, 4);
      if (digits.length === 2) return `${h}:`;
      return `${h}:${m}`;
    },
    formatFechaDDMMYYYY(iso) {
      if (!iso) return "";
      const [y, m, d] = iso.split("-");
      return `${d}-${m}-${y}`;
    },

    isValidTimeComplete(value) {
      if (value == null) return false;
      const v = String(value).trim();
      if (!v) return false;

      const m = v.match(/^(\d{1,2}):(\d{2})$/);
      if (!m) return false;

      const hh = Number(m[1]);
      const mm = Number(m[2]);

      return Number.isInteger(hh) && Number.isInteger(mm) && hh >= 0 && hh <= 23 && mm >= 0 && mm <= 59;
    },

    toMinutes(value) {
      const m = String(value).trim().match(/^(\d{1,2}):(\d{2})$/);
      if (!m) return null;
      const hh = Number(m[1]);
      const mm = Number(m[2]);
      if (hh < 0 || hh > 23 || mm < 0 || mm > 59) return null;
      return hh * 60 + mm;
    },

    validateAllAndEmit() {
      const errors = [];
      const diasKeys = ["L", "M", "X", "J", "V", "S", "D"];

      const entrada  = this.rows?.[0]?.dias?.[0] || {};
      const salida   = this.rows?.[1]?.dias?.[0] || {};
      const descanso = this.rows?.[2]?.dias?.[0] || {};

      const pad = (n) => String(n).padStart(2, "0");
      const d = new Date();
      const todayIso = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;

      diasKeys.forEach((diaKey, idx) => {
        const fechaIso = this.fechasActual?.[idx];
        if (!fechaIso) return;

        const fechaTxt = this.formatFechaDDMMYYYY(fechaIso);

        const hEntrada  = (entrada[diaKey]?.hora || "").trim();
        const hSalida   = (salida[diaKey]?.hora || "").trim();
        const hDescanso = (descanso[diaKey]?.hora || "").trim();

        const isPast = fechaIso < todayIso;

        // =========================
        // Reglas Entrada/Salida
        // =========================

        // día pasado => o ambas o ninguna
        if (isPast) {
          const oneFilled = (!!hEntrada && !hSalida) || (!hEntrada && !!hSalida);
          if (oneFilled) {
            errors.push(`En días anteriores (${fechaTxt}) es obligatorio informar Entrada y Salida`);
          }
        }

        const entradaCompleta = /^(\d{1,2}):(\d{2})$/.test(hEntrada);
        const salidaCompleta  = /^(\d{1,2}):(\d{2})$/.test(hSalida);

        if (entradaCompleta && !this.isValidTimeComplete(hEntrada)) {
          errors.push(`Hora incorrecta en el fichaje de entrada del día ${fechaTxt}`);
        }

        if (salidaCompleta && !this.isValidTimeComplete(hSalida)) {
          errors.push(`Hora incorrecta en el fichaje de salida del día ${fechaTxt}`);
        }

        if (this.isValidTimeComplete(hEntrada) && this.isValidTimeComplete(hSalida)) {
          const eMin = this.toMinutes(hEntrada);
          const sMin = this.toMinutes(hSalida);

          if (eMin != null && sMin != null && sMin <= eMin) {
            errors.push(`El fichaje de salida debe ser posterior al de entrada en el ${fechaTxt}`);
          }
        }

        // =========================
        // Reglas Descanso
        // =========================

        let descansoValido = false;

        if (hDescanso) {
          const descansoCompleto = /^(\d{1,2}):(\d{2})$/.test(hDescanso);

          if (!descansoCompleto) {
            errors.push(`Tiempo de descanso no válido en el día ${fechaTxt}, debe tener formato hh:mm`);
          } else {
            const [hh, mm] = hDescanso.split(":").map(Number);

            if (hh < 0 || mm < 0 || mm > 59) {
              errors.push(`Tiempo de descanso no válido en el día ${fechaTxt}, las horas deben estar entre 0-23 y los minutos entre 0-59`);
            } else if (hh > 24 || (hh === 24 && mm > 0)) {
              errors.push(`Tiempo de descanso no válido, introduzca un valor inferior a 24h`);
            } else {
              descansoValido = true;
            }
          }
        }

        // Si informas descanso, obligas a tener Entrada y Salida completas
        if (hDescanso && (!this.isValidTimeComplete(hEntrada) || !this.isValidTimeComplete(hSalida))) {
          errors.push(`Si informas descanso (${fechaTxt}), debes informar Entrada y Salida completas`);
        }

        // Descanso no puede ser >= (Salida - Entrada)
        if (
          descansoValido &&
          this.isValidTimeComplete(hEntrada) &&
          this.isValidTimeComplete(hSalida)
        ) {
          const eMin = this.toMinutes(hEntrada);
          const sMin = this.toMinutes(hSalida);
          const dMin = this.toMinutes(hDescanso);

          if (eMin != null && sMin != null && dMin != null && sMin > eMin) {
            const jornadaMin = sMin - eMin;
            if (dMin >= jornadaMin) {
              errors.push(`El descanso no puede ser mayor o igual que el tiempo entre Entrada y Salida (${fechaTxt})`);
            }
          }
        }
      });

      const incompleteInfo = this.getFirstIncompleteCell();
      const hasIncomplete = !!incompleteInfo;
      const incompleteTooltip = hasIncomplete ? this.buildIncompleteTooltip() : "";

      this.$emit("validation-errors", {
        hasErrors: errors.length > 0,
        errors,
        hasIncomplete,
        incompleteTooltip,
      });

      return errors;
    },

    resetObservaciones() {
      this.observaciones = "";
      this.$emit("update-observaciones", "");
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
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp();
      }
    },

    getPeriodo() {
      if (this.periodoFinal != null && this.periodoInicial != null) {
        return (
          "(" +
          this.periodoInicial.split("-").reverse().join(".") +
          " - " +
          this.periodoFinal.split("-").reverse().join(".") +
          ")"
        );
      }
    },

    totalHours(value) {
      if (value === null || value === undefined || value === "") return 0;
      const normalized = String(value).replace(",", ".");
      const num = parseFloat(normalized);
      return isNaN(num) ? 0 : num;
    },

    formatHorasMinutos(value) {
      if (value === null || value === undefined || value === "") return "0h 00m";
      const normalized = String(value).replace(",", ".");
      const num = parseFloat(normalized);
      if (isNaN(num)) return "0h 00m";

      const horas = Math.floor(num);
      const minutos = Math.round((num - horas) * 60);
      const minutosStr = minutos.toString().padStart(2, "0");
      return `${horas}h ${minutosStr}m`;
    },
  },
};
</script>

<style>
.text-red input {
  color: red !important;
}

.v-text-field.v-input--dense:not(.v-text-field--outlined) input {
  padding: 0px 0 2px;
}

.v-text-field input {
  flex: 1 1 auto;
  line-height: 20px;
  padding-top: 15px;
  max-width: 100%;
  min-width: 0;
  width: 100%;
}

.warnColor input {
  color: #dd5555 !important;
}

.shaded-backgroung-light {
  background-color: rgb(240, 240, 240);
}

.shaded-background-dark {
  background-color: #f4f6fa25;
}

#tabla-principal .v-data-table__wrapper table th,
#tabla-principal .v-data-table__wrapper table td {
  padding-left: 0 !important;
  padding-right: 0 !important;
}

.period-label {
  margin-left: 8px;
  color: #026FC1;
  font-weight: 500;
}

.fila-dias-semana td {
  border-bottom: none;
  height: 32px;
}

.fichaje-header-empty {
  width: 10%;
}

.dias-header-cell {
  width: 90%;
}

.dias-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
}

.dia-header {
  text-align: center;
  font-size: 0.78rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  opacity: 0.9;
}

.td-width {
  width: calc(100% / 7);
}

.disabled-today input {
  opacity: 0.6;
  cursor: not-allowed !important;
}
</style>
