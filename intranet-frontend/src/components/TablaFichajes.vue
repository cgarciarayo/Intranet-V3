<template>
  <div id="tabla-imputacion-IAs">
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
                'jornadaIntensivaClass': item.L.tipoJornada === 'Jornada Intensiva' && !isDark,
                'jornadaIntensivaClassDark': item.L.tipoJornada === 'Jornada Intensiva' && isDark,
                'jornadaReducidaClass': item.L.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.L.tipoJornada === 'Jornada Reducida' && isDark
              }">
                <v-subheader style="text-align:center">{{ $t('hDays.Monday') }}</v-subheader>
                <v-text-field v-model="item.L.hora" dense solo flat background-color="transparent" style="text-align:center" @input="checkTimeTrackingNotNull" placeholder="00:00"/>
              </td>
            </template>
            <!-- MARTES -->
            <template v-slot:[`item.M`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.M.tipoJornada === 'Dia Future' && item.idEstado !== 4,
                'diaFestivo': item.M.tipoJornada === 'Dia Festivo' && item.idEstado !== 4,
                'jornadaIntensivaClass': item.M.tipoJornada === 'Jornada Intensiva' && !isDark && item.idEstado !== 4,
                'jornadaIntensivaClassDark': item.M.tipoJornada === 'Jornada Intensiva' && isDark && item.idEstado !== 4,
                'jornadaReducidaClass': item.M.tipoJornada === 'Jornada Reducida' && !isDark && item.idEstado !== 4,
                'jornadaReducidaClassDark': item.M.tipoJornada === 'Jornada Reducida' && isDark && item.idEstado !== 4
              }">
                <v-subheader style="text-align:center">{{ $t('hDays.Tuesday') }}</v-subheader>
                <v-text-field v-model="item.M.hora" dense solo flat background-color="transparent" style="text-align:center" @input="checkTimeTrackingNotNull" placeholder="00:00"/>
              </td>
            </template>
            <!-- MIÉRCOLES -->
            <template v-slot:[`item.X`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.X.tipoJornada === 'Dia Future',
                'diaFestivo': item.X.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.X.tipoJornada === 'Jornada Intensiva' && !isDark,
                'jornadaIntensivaClassDark': item.X.tipoJornada === 'Jornada Intensiva' && isDark,
                'jornadaReducidaClass': item.X.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.X.tipoJornada === 'Jornada Reducida' && isDark,
              }">
                <v-subheader style="text-align:center">{{ $t('hDays.Wednesday') }}</v-subheader>
                <v-text-field v-model="item.X.hora" dense solo flat background-color="transparent" style="text-align:center" @input="checkTimeTrackingNotNull" placeholder="00:00"/>
              </td>
            </template>
            <!-- JUEVES -->
            <template v-slot:[`item.J`]="{ item }">
              <td class="td-width" :class="{
                'diaFuture': item.J.tipoJornada === 'Dia Future',
                'diaFestivo': item.J.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.J.tipoJornada === 'Jornada Intensiva' && !isDark,
                'jornadaIntensivaClassDark': item.J.tipoJornada === 'Jornada Intensiva' && isDark,
                'jornadaReducidaClass': item.J.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.J.tipoJornada === 'Jornada Reducida' && isDark,
              }">
                <v-subheader style="text-align:center">{{ $t('hDays.Thursday') }}</v-subheader>
                <v-text-field v-model="item.J.hora" dense solo flat background-color="transparent" style="text-align:center" @input="checkTimeTrackingNotNull" placeholder="00:00"/>
              </td>
            </template>
            <!-- VIERNES -->
            <template v-slot:[`item.V`]="{ item }">
              <td class="td-width" :class="{
                'iaRechazada': item.idEstado === 4,
                'diaFuture': item.V.tipoJornada === 'Dia Future',
                'diaFestivo': item.V.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.V.tipoJornada === 'Jornada Intensiva' && !isDark,
                'jornadaIntensivaClassDark': item.V.tipoJornada === 'Jornada Intensiva' && isDark,
                'jornadaReducidaClass': item.V.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.V.tipoJornada === 'Jornada Reducida' && isDark,
              }">
                <v-subheader style="text-align:center">{{ $t('hDays.Friday') }}</v-subheader>
                <v-text-field v-model="item.V.hora" dense solo flat background-color="transparent" style="text-align:center" @input="checkTimeTrackingNotNull" placeholder="00:00"/>
              </td>
            </template>
            <!-- SÁBADO -->
            <template v-slot:[`item.S`]="{ item }">
              <td :class="{
                'td-dark td-width text-center': isDark,
                'td-light td-width text-center': !isDark,
                'iaRechazada': item.idEstado === 4
              }">
                <div :class="isDark ? 'pa-0 shaded-background-dark' : 'pa-0 shaded-backgroung-light'">
                  <v-subheader>{{ $t('hDays.Saturday') }}</v-subheader>
                  <v-text-field v-model="item.S.hora" dense solo flat background-color="transparent" style="text-align:center" @input="checkTimeTrackingNotNull" placeholder="-"/>
                </div>
              </td>
            </template>
            <!-- DOMINGO -->
            <template v-slot:[`item.D`]="{ item }">
              <td :class="{
                'td-dark td-width text-center': isDark,
                'td-light td-width text-center': !isDark,
                'iaRechazada': item.idEstado === 4
              }">
                <div :class="isDark ? 'pa-0 shaded-background-dark' : 'pa-0 shaded-backgroung-light'">
                  <v-subheader>{{ $t('hDays.Sunday') }}</v-subheader>
                  <v-text-field v-model="item.D.hora" dense solo flat background-color="transparent" style="text-align:center" @input="checkTimeTrackingNotNull" placeholder="-"/>
                </div>
              </td>
            </template>
          </v-data-table>
        </div>
      </template>

      <!-- Header con titulos Fichaje + Días de la semana (periodo) -->
      <template v-slot:[`header.dias`]="{ header }">
        <v-row>
          <span> {{ header.text }} </span><span style="color: #026FC1; padding-left: 10px">{{ getPeriodo() }}</span>
        </v-row>
      </template>

      <!-- Columna Observaciones -->
      <!-- <template v-slot:[`item.observacion`]="{ item }">
        <div class="px-2 py-3">
          <v-text-field
            v-model="item.observacion"
            dense
            solo
            flat
            class="observacion-input"
            background-color="transparent"
            placeholder="Añadir observación..."
            hide-details
            style="width: 100%; max-width: 100% !important;"
          />
        </div>
      </template> -->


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
                <v-text-field v-model="item.L" :class="{ 'text-red': parseFloat(item.L.replace(',', '.')) > 24 }"
                   readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.M`]="{ item }">
                <v-text-field v-model="item.M" :class="{ 'text-red': parseFloat(item.M.replace(',', '.')) > 24 }"
                 readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.X`]="{ item }">
                <v-text-field v-model="item.X" :class="{ 'text-red': parseFloat(item.X.replace(',', '.')) > 24 }"
                readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.J`]="{ item }">
                <v-text-field v-model="item.J" :class="{ 'text-red': parseFloat(item.J.replace(',', '.')) > 24 }"
                readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.V`]="{ item }">
                <v-text-field v-model="item.V" :class="{ 'text-red': parseFloat(item.V.replace(',', '.')) > 24 }"
                readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.S`]="{ item }">
                <v-text-field v-model="item.S" :class="{ 'text-red': parseFloat(item.S.replace(',', '.')) > 24 }"
                readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.D`]="{ item }">
                <v-text-field v-model="item.D" :class="{ 'text-red': parseFloat(item.D.replace(',', '.')) > 24 }"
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
              outlined
              validate-on-blur
              label="Justificación"
              auto-grow
              rows="3"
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
  },
  data() {
    return {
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
      horasContrato: '',
      imputaciones: [],
      infoHelp: false, //Modal para v-dialog con la información,
      actividadDesarrollo: null,
      diasAuxiliar: [],
    }
  },
  computed: {
    validaImputacionesProyectos() {
      let proyectosSeleccionados = []
      this.rows.forEach((pr) => {
        proyectosSeleccionados.push(pr.idProyecto)
      })

      const duplicates = proyectosSeleccionados.filter((item, index) => index !== proyectosSeleccionados.indexOf(item));
      if (duplicates.length === 0) {
        return true
      } else if (duplicates.length === 1) {
        return duplicates[0] === 0;
      } else {
        return false
      }
    },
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
      return [{
        L: this.sumaColumnaL(this.idRows) || 0,
        M: this.sumaColumnaM(this.idRows) || 0,
        X: this.sumaColumnaX(this.idRows) || 0,
        J: this.sumaColumnaJ(this.idRows) || 0,
        V: this.sumaColumnaV(this.idRows) || 0,
        S: this.sumaColumnaS(this.idRows) || 0,
        D: this.sumaColumnaD(this.idRows) || 0,
      }]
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
          const valor = dias[dia].hora;
          if (!/^([01]?\d|2[0-4]):[0-5]\d$/.test(valor)) {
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
    sumaColumnaL(items) {

      let suma = 0
      items.forEach(item => {
        if (item.dias[0].L.hora === null) {
          item.dias[0].L.hora = 0
        }
        suma += parseFloat("" + item.dias[0].L.hora.toString().replace(",", ".")) || 0
        if (suma > 24) {
          //item.dias[0].L.hora = 0
          this.gestionAvisos('error', "Error", "La suma de horas de un día no puede superar las 24 horas", false, false)
        }
      })

      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    sumaColumnaM(items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].M.hora === null) {
          item.dias[0].M.hora = 0
        }
        suma += parseFloat(item.dias[0].M.hora.toString().replace(",", ".")) || 0
        if (suma > 24) {
          //item.dias[0].M.hora = 0
          this.gestionAvisos('error', "Error", "La suma de horas de un día no puede superar las 24 horas", false, false)
        }
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    sumaColumnaX(items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].X.hora === null) {
          item.dias[0].X.hora = 0
        }
        suma += parseFloat(item.dias[0].X.hora.toString().replace(",", ".")) || 0
        if (suma > 24) {
          //item.dias[0].X.hora = 0
          this.gestionAvisos('error', "Error", "La suma de horas de un día no puede superar las 24 horas", false, false)
        }
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    sumaColumnaJ(items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].J.hora === null) {
          item.dias[0].J.hora = 0
        }
        suma += parseFloat(item.dias[0].J.hora.toString().replace(",", ".")) || 0
        if (suma > 24) {
          //item.dias[0].J.hora = 0
          this.gestionAvisos('error', "Error", "La suma de horas de un día no puede superar las 24 horas", false, false)
        }
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    sumaColumnaV(items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].V.hora === null) {
          item.dias[0].V.hora = 0
        }
        suma += parseFloat(item.dias[0].V.hora.toString().replace(",", ".")) || 0
        if (suma > 24) {
          //item.dias[0].V.hora = 0
          this.gestionAvisos('error', "Error", "La suma de horas de un día no puede superar las 24 horas", false, false)
        }
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    sumaColumnaS(items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].S.hora === null) {
          item.dias[0].S.hora = 0
        }
        suma += parseFloat(item.dias[0].S.hora.toString().replace(",", ".")) || 0
        if (suma > 24) {
          //item.dias[0].S.hora = 0
          this.gestionAvisos('error', "Error", "La suma de horas de un día no puede superar las 24 horas", false, false)
        }
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    sumaColumnaD(items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].D.hora === null) {
          item.dias[0].D.hora = 0
        }
        suma += parseFloat(item.dias[0].D.hora.toString().replace(",", ".")) || 0
        if (suma > 24) {
          item.dias[0].D.hora = 0
          this.gestionAvisos('error', "Error", "La suma de horas de un día no puede superar las 24 horas", false, false)
        }
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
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
</style>