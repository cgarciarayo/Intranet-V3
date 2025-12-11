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
    <load-spinner :dialog-load-spinner="dialogLoadSpinner" :message="message">
    </load-spinner>

    <v-data-table class="form" :headers="headers" :items="idRows" :items-per-page="idRows.length" hide-default-footer
      :class="isDark ? 'headerTablaDark' : 'headerTablaLight'"  id="tabla-principal"
      :key="componenteKey">

      <!-- Columna Fichaje: solo muestra "Entrada" o "Salida" -->
      <template v-slot:[`item.fichaje`]="{ item }">
        <div class="px-4">
          {{ item.fichaje }}
        </div>
      </template>
      
      <template v-slot:[`item.dias`]="{ item }">
        <div>
          <v-data-table id="inner-week-table" :headers="subheaders" :items="item.dias" hide-default-footer hide-default-header>
            <!-- LUNES -->
            <template v-slot:[`item.L`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.L.tipoJornada === 'Dia Future',
                'diaFestivo': item.L.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.L.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.L.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.L.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.L.tipoJornada === 'Jornada Reducida' && isDark
              }">
                <v-text-field
                  v-model="item.L.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  @input="checkTimeTrackingNotNull"
                  placeholder="00:00"
                />
              </td>
            </template>
            <!-- MARTES -->
            <template v-slot:[`item.M`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.M.tipoJornada === 'Dia Future',
                'diaFestivo': item.M.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.M.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.M.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.M.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.M.tipoJornada === 'Jornada Reducida' && isDark
              }">
                <v-text-field
                  v-model="item.M.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  @input="checkTimeTrackingNotNull"
                  placeholder="00:00"
                />
              </td>
            </template>
            <!-- MIÉRCOLES -->
            <template v-slot:[`item.X`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.X.tipoJornada === 'Dia Future',
                'diaFestivo': item.X.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.X.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.X.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.X.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.X.tipoJornada === 'Jornada Reducida' && isDark
              }">
                <v-text-field
                  v-model="item.X.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  @input="checkTimeTrackingNotNull"
                  placeholder="00:00"
                />
              </td>
            </template>
            <!-- JUEVES -->
            <template v-slot:[`item.J`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.J.tipoJornada === 'Dia Future',
                'diaFestivo': item.J.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.J.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.J.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.J.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.J.tipoJornada === 'Jornada Reducida' && isDark
              }">
                <v-text-field
                  v-model="item.J.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  @input="checkTimeTrackingNotNull"
                  placeholder="00:00"
                />
              </td>
            </template>
            <!-- VIERNES -->
            <template v-slot:[`item.V`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.V.tipoJornada === 'Dia Future',
                'diaFestivo': item.V.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.V.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.V.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.V.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.V.tipoJornada === 'Jornada Reducida' && isDark
              }">
                <v-text-field
                  v-model="item.V.hora"
                  dense solo flat
                  background-color="transparent"
                  style="text-align:center"
                  @input="checkTimeTrackingNotNull"
                  placeholder="00:00"
                />
              </td>
            </template>
            <!-- SÁBADO -->
            <template v-slot:[`item.S`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.S.tipoJornada === 'Dia Future',
                'diaFestivo': item.S.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.S.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.S.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.S.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.S.tipoJornada === 'Jornada Reducida' && isDark
              }">
                <div :class="isDark ? 'pa-0 shaded-background-dark' : 'pa-0 shaded-backgroung-light'">
                  <v-text-field v-model="item.S.hora" dense solo flat background-color="transparent" style="text-align:center" @input="checkTimeTrackingNotNull" placeholder="-"/>
                </div>
              </td>
            </template>
            <!-- DOMINGO -->
            <template v-slot:[`item.D`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.D.tipoJornada === 'Dia Future',
                'diaFestivo': item.D.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.D.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.D.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.D.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.D.tipoJornada === 'Jornada Reducida' && isDark
              }">
                <div :class="isDark ? 'pa-0 shaded-background-dark' : 'pa-0 shaded-backgroung-light'">
                  <v-text-field v-model="item.D.hora" dense solo flat background-color="transparent" style="text-align:center" @input="checkTimeTrackingNotNull" placeholder="-"/>
                </div>
              </td>
            </template>
          </v-data-table>
        </div>
      </template>

      <!-- Header con título + periodo (sin nombres de días aquí) -->
      <template v-slot:[`header.dias`]="{ header }">
        <span>{{ header.text }}</span>
        <span style="color: #026FC1; padding-left: 10px">{{ getPeriodo() }}</span>
      </template>

      <!-- Fila extra antes de Entrada/Salida con los nombres de los días -->
      <template v-slot:body.prepend>
        <tr class="fila-dias-semana">
          <!-- Primera columna (Fichaje) vacía, solo para cuadrar -->
          <td class="fichaje-header-empty"></td>

          <!-- Segunda columna: los 7 días de la semana -->
          <td class="dias-header-cell">
            <div class="dias-grid">
              <div
                v-for="day in dayHeaderKeys"
                :key="day"
                class="dia-header"
              >
                {{ $t('hDays.' + day) }}
              </div>
            </div>
          </td>
        </tr>
      </template>


        <!-- Card inferior, con el total de los dias -->
      <template v-slot:[`body.append`]>
        <!-- Separador vertical -->
        <tr>
          <td style="border: none; height: 20px;"></td>
        </tr>
        <tr :style="{ backgroundColor: totalBackground + '!important' }">
          <td :class="isDark ? 'td-dark-total' : 'td-light-total'">
            <span class="font-weight-bold ml-3">{{ $t('lActivityTotal') }}</span>
          </td>

          <td class="font-weight-bold">
            <v-data-table id="total-day-table" :class="isDark ? 'td-dark-total' : 'td-light-total'" :headers="subheaders"
              :items="totales" hide-default-footer hide-default-header>
              <template v-slot:[`item.L`]="{ item }">
                <v-text-field
                  :value="formatHorasMinutos(item.L)"
                  :class="{ 'text-red': totalHours(item.L) > 24 }"
                  readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>

              <template v-slot:[`item.M`]="{ item }">
                <v-text-field
                  :value="formatHorasMinutos(item.M)"
                  :class="{ 'text-red': totalHours(item.M) > 24 }"
                  readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.X`]="{ item }">
                <v-text-field
                  :value="formatHorasMinutos(item.X)"
                  :class="{ 'text-red': totalHours(item.X) > 24 }"
                  readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.J`]="{ item }">
                <v-text-field
                  :value="formatHorasMinutos(item.J)"
                  :class="{ 'text-red': totalHours(item.J) > 24 }"
                  readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.V`]="{ item }">
                <v-text-field
                  :value="formatHorasMinutos(item.V)"
                  :class="{ 'text-red': totalHours(item.V) > 24 }"
                  readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.S`]="{ item }">
                <v-text-field
                  :value="formatHorasMinutos(item.S)"
                  :class="{ 'text-red': totalHours(item.S) > 24 }"
                  readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.D`]="{ item }">
                <v-text-field
                  :value="formatHorasMinutos(item.D)"
                  :class="{ 'text-red': totalHours(item.D) > 24 }"
                  readonly dense solo flat background-color="transparent">
                </v-text-field>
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
        
        <!-- Fila campo Observaciones debajo del total -->
        <tr>
          <!-- colspan grande para ocupar toda la tabla: ajusta si tu tabla tiene más columnas -->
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
import TooltipTabla from '@/components/ui/TooltipTabla.vue'
import loadSpinner from "@/components/LoadSpinner";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service"
import { vacacionesService } from "@/services/vacaciones/vacaciones.service";
import { empleadosService } from "@/services/mantenimiento/empleados.service";


export default {
  name: "TablaMisFichajes",
  components: {
    dialogAvisos,
    // TooltipTabla,
    loadSpinner
  },
  props: {
    headers: { type: Array, required: true },
    rows: { type: Array, required: true },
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
        L: '0',
        M: '0',
        X: '0',
        J: '0',
        V: '0',
        S: '0',
        D: '0',
      }),
    },
  },
  data() {
    return {
      dayHeaderKeys: ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'],
    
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
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      disableDay: false,

      componenteKey: 0,

      rowsBeginning: null,
      indexItemSelected: null,
      proyectoSelected: null,
      idProyectoInput: '',
      dialogProyectoSelector: false,
      subheaders: [
        { text: '', value: 'data-table-select' },
        { text: this.$t('hDays.Monday'), value: 'L', sortable: false, width: '1%', align: 'center' },
        { text: this.$t('hDays.Tuesday'), value: 'M', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Wednesday'), value: 'X', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Thursday'), value: 'J', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Friday'), value: 'V', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Saturday'), value: 'S', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Sunday'), value: 'D', sortable: false, width: '%', align: 'center' },
      ],
      idCiaEmpleado: 0,
      observaciones: '',
      horasContrato: '',
      imputaciones: [],
      infoHelp: false, 
      actividadDesarrollo: null,
      diasAuxiliar: [],
    }
  },
  computed: {
    
    idRows() {
      let newRows = []
      if (this.rows) {
        newRows = this.rows
        newRows.forEach((item, i) => {
          item.subId = i;
        })
      }
      return newRows
    },
    isDark() {
      return this.$vuetify.theme.dark
    },
    totales() {
      return [this.totalesSemana];
    },
    totalBackground() {
      return !this.isDark ? '#F3F7FBFF' : '#F3F7FB07'
    }
  },
  watch: {
    updateRows: () => {
      this.$emit(this.idRows)
    }
  },
  methods: {
    resetObservaciones() {
      this.observaciones = '';
      this.$emit('update-observaciones', '');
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
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp()
      }
    },
    // Verifica que los valores introducidos sean horas válidas entre 00:00 y 24:00
    checkTimeTrackingNotNull() {
      let isValid = true;

      this.idRows.forEach(row => {
        const dias = row.dias[0];
        const keys = ['L', 'M', 'X', 'J', 'V', 'S', 'D'];

        keys.forEach(dia => {
          let valor = dias[dia].hora || '';

          // Normalizar visualmente: quitar "0" inicial si la hora es "0X:YY"
          if (valor.length === 5 && valor.startsWith('0')) {
            valor = valor.substring(1);        // "08:01" -> "8:01"
            this.$set(dias[dia], 'hora', valor);
          }

          // Si hay valor, validar formato H:MM / HH:MM
          if (valor && !/^([01]?\d|2[0-4]):[0-5]\d$/.test(valor)) {
            isValid = false;
          }
        });
      });

      return isValid;
    },
    // Devuelve un período de fechas formateado
    getPeriodo() {
      if (this.periodoFinal != null && this.periodoInicial != null) {
        return '(' + this.periodoInicial.split('-').reverse().join('.') + ' - '
          + this.periodoFinal.split('-').reverse().join('.') + ')'
      }
    },
    totalHours(value) {
      if (value === null || value === undefined || value === "") return 0;

      // Aceptamos "8,5" o "8.5"
      const normalized = String(value).replace(',', '.');
      const num = parseFloat(normalized);

      return isNaN(num) ? 0 : num;   // ≈ horas en float
    },
    formatHorasMinutos(value) {
      if (value === null || value === undefined || value === "") return "0h 00m";

      // Aceptar "8,5", "8.5" o incluso un número
      const normalized = String(value).replace(',', '.');
      const num = parseFloat(normalized);
      if (isNaN(num)) return "0h 00m";

      const horas   = Math.floor(num);
      const minutos = Math.round((num - horas) * 60);

      const minutosStr = minutos.toString().padStart(2, "0");

      return `${horas}h ${minutosStr}m`;
    },

    created() {
      this.rowsBeginning = this.rows;
    },
  }
}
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

/* Quitamos padding horizontal de todas las celdas de esta tabla */
#tabla-principal .v-data-table__wrapper table th,
#tabla-principal .v-data-table__wrapper table td {
  padding-left: 0 !important;
  padding-right: 0 !important;
}

/* Contenedor del texto "Días de la semana (periodo)" */
.period-label {
  margin-left: 8px;
  color: #026FC1;
  font-weight: 500;
}

/* Fila extra de días de la semana encima de Entrada */
.fila-dias-semana td {
  border-bottom: none; 
  height: 32px;  
}

/* Primera celda (columna Fichaje) de esa fila: la dejamos vacía */
.fichaje-header-empty {
  width: 10%;   
}

/* Segunda celda: contenedor de los 7 días */
.dias-header-cell {
  width: 90%;
}

/* Rejilla de 7 columnas, una por día */
.dias-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
}

/* Cada día ocupa exactamente 1/7, centrado */
.dia-header {
  text-align: center;
  font-size: 0.78rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  opacity: 0.9;
}

/* Las celdas internas de la tabla de horas usan 1/7 del ancho también */
.td-width {
  width: calc(100% / 7);
}


</style>