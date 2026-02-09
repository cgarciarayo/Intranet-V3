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
        <div class="px-4">
          {{ item.fichaje }}
        </div>
      </template>

      <template v-slot:[`item.dias`]="{ item }">
        <div>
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
                <!-- ✅ SI ES DESCANSO: numérico (minutos) -->
                <v-text-field
                  v-if="isDescansoRow(item)"
                  v-model="inner.L.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="0"
                  inputmode="numeric"
                  type="number"
                  min="0"
                  step="1"
                  autocomplete="off"
                  @input="onDescansoInput(inner.L)"
                />

                <!-- ✅ SI NO: comportamiento actual hh:mm -->
                <v-text-field
                  v-else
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
                <!-- ✅ SI ES DESCANSO: numérico (minutos) -->
                <v-text-field
                  v-if="isDescansoRow(item)"
                  v-model="inner.M.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="0"
                  inputmode="numeric"
                  type="number"
                  min="0"
                  step="1"
                  autocomplete="off"
                  @input="onDescansoInput(inner.M)"
                />

                <!-- ✅ SI NO: comportamiento actual hh:mm -->
                <v-text-field
                  v-else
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
                <!-- ✅ SI ES DESCANSO: numérico (minutos) -->
                <v-text-field
                  v-if="isDescansoRow(item)"
                  v-model="inner.X.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="0"
                  inputmode="numeric"
                  type="number"
                  min="0"
                  step="1"
                  autocomplete="off"
                  @input="onDescansoInput(inner.X)"
                />

                <!-- ✅ SI NO: comportamiento actual hh:mm -->
                <v-text-field
                  v-else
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
                <!-- ✅ SI ES DESCANSO: numérico (minutos) -->
                <v-text-field
                  v-if="isDescansoRow(item)"
                  v-model="inner.J.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="0"
                  inputmode="numeric"
                  type="number"
                  min="0"
                  step="1"
                  autocomplete="off"
                  @input="onDescansoInput(inner.J)"
                />

                <!-- ✅ SI NO: comportamiento actual hh:mm -->
                <v-text-field
                  v-else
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
                <!-- ✅ SI ES DESCANSO: numérico (minutos) -->
                <v-text-field
                  v-if="isDescansoRow(item)"
                  v-model="inner.V.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="0"
                  inputmode="numeric"
                  type="number"
                  min="0"
                  step="1"
                  autocomplete="off"
                  @input="onDescansoInput(inner.V)"
                />

                <!-- ✅ SI NO: comportamiento actual hh:mm -->
                <v-text-field
                  v-else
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
                <!-- ✅ SI ES DESCANSO: numérico (minutos) -->
                <v-text-field
                  v-if="isDescansoRow(item)"
                  v-model="inner.S.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="0"
                  inputmode="numeric"
                  type="number"
                  min="0"
                  step="1"
                  autocomplete="off"
                  @input="onDescansoInput(inner.S)"
                />

                <!-- ✅ SI NO: comportamiento actual hh:mm -->
                <v-text-field
                  v-else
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
                <!-- ✅ SI ES DESCANSO: numérico (minutos) -->
                <v-text-field
                  v-if="isDescansoRow(item)"
                  v-model="inner.D.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  placeholder="0"
                  inputmode="numeric"
                  type="number"
                  min="0"
                  step="1"
                  autocomplete="off"
                  @input="onDescansoInput(inner.D)"
                />

                <!-- ✅ SI NO: comportamiento actual hh:mm -->
                <v-text-field
                  v-else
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
        <tr>
          <td style="border: none; height: 20px;"></td>
        </tr>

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
    onDescansoInput(cell) {
      // admite "", o números >= 0
      let v = (cell.hora ?? "").toString();

      // quita todo lo que no sea dígito
      v = v.replace(/[^\d]/g, "");

      // evita valores absurdos (opcional): máximo 600 minutos
      // if (v !== "" && Number(v) > 600) v = "600";

      cell.hora = v;

      this.recalcTotalsFromFront();
      this.validateAllAndEmit();
    },
    isDescansoRow(row) {
      return (row?.fichaje || "").toLowerCase() === "descanso";
    },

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

      const totals = { L:'0', M:'0', X:'0', J:'0', V:'0', S:'0', D:'0' };

      diasKeys.forEach(k => {
        const inMin  = this.parseTimeToMinutes(entrada[k]?.hora);
        const outMin = this.parseTimeToMinutes(salida[k]?.hora);

        // Descanso en minutos (numérico)
        const breakStr = (descanso[k]?.hora || "").toString().trim();
        const breakMin = breakStr === "" ? 0 : Math.max(0, Number(breakStr) || 0);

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

      if (allowed.includes(k)) {
        if (k === "Backspace" || k === "Delete") {
          e.preventDefault();
          const digits = this.getDigits(cell.hora);
          const newDigits = digits.slice(0, -1);
          cell.hora = this.formatDigitsToTime(newDigits);
          this.validateAllAndEmit();
        }
        return;
      }

      if (!/^\d$/.test(k)) {
        e.preventDefault();
        return;
      }

      e.preventDefault();

      const digits = this.getDigits(cell.hora);

      const max = this.maxDigitsAllowed(digits, k);
      if (digits.length >= max) return;

      const newDigits = digits + k;
      cell.hora = this.formatDigitsToTime(newDigits);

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

      const entrada = this.rows?.[0]?.dias?.[0] || {};
      const salida  = this.rows?.[1]?.dias?.[0] || {};

      // const todayIso = new Date().toISOString().slice(0,10); // YYYY-MM-DD

      const pad = (n) => String(n).padStart(2,'0');
      const d = new Date();
      const todayIso = `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}`;

      diasKeys.forEach((diaKey, idx) => {
        const fechaIso = this.fechasActual?.[idx];
        if (!fechaIso) return;

        const fechaTxt = this.formatFechaDDMMYYYY(fechaIso);

        const hEntrada = (entrada[diaKey]?.hora || "").trim();
        const hSalida  = (salida[diaKey]?.hora  || "").trim();

        const isPast = fechaIso < todayIso;
        const isToday = fechaIso === todayIso;

        // día pasado => o ambas o ninguna
        if (isPast) {
          const oneFilled = (!!hEntrada && !hSalida) || (!hEntrada && !!hSalida);
          if (oneFilled) {
            errors.push(`En días anteriores (${fechaTxt}) es obligatorio informar Entrada y Salida`);
          }
        }

        // día futuro => no permitir fichar
        // const isFuture = fechaIso > todayIso;
        // if (isFuture && (hEntrada || hSalida)) {
        //   errors.push(`No se permite fichar en días futuros (${fechaTxt})`);
        // }

        // día futuro => solo ent + sal
        // const isFuture = fechaIso > todayIso;
        // if (isFuture) {
        //   const oneFilled = (!!hEntrada && !hSalida) || (!hEntrada && !!hSalida);
        //   if (oneFilled) {
        //     errors.push(`En días futuros (${fechaTxt}) debes informar Entrada y Salida`);
        //   }
        // }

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
      });


      const incompleteInfo = this.getFirstIncompleteCell();
      const hasIncomplete = !!incompleteInfo;
      const incompleteTooltip = hasIncomplete ? this.buildIncompleteTooltip() : "";

      this.$emit("validation-errors", { hasErrors: errors.length > 0, errors, hasIncomplete, incompleteTooltip});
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
