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
      :single-select="false" item-key="subId" show-select :checkbox-color="'iconColor'" v-model="rowsToDelete"
      :class="isDark ? 'headerTablaDark' : 'headerTablaLight'" @input="deleteRows" id="tabla-principal"
      :key="componenteKey">

      <template v-slot:[`header.actividad`]="{ header }">
        <div class="d-flex flex-row justify-start help-button">
          <v-icon class="mr-2" @click="infoHelp = true" :color="isDark ? 'white' : '#1B1B1B'">mdi-help-circle</v-icon>
          <span>{{ header.text }}</span>
        </div>
      </template>
      <template v-slot:[`item.idProyecto`]="{ item }">
        <td :class="{ 'iaRechazada': item.idEstado === 4 }">
         
          <v-text-field v-model="item.idProyecto" id="proyectname-ias-texfield" color="primary"
            :disabled="true"
            solo flat background-color="transparent" value="0" min="0"
            class="text-field-class inputCode pl-0 mr-3"
            @focus="setIdProyectoInput(item.idProyecto); $event.target.select();">
            <template v-slot:append>
              <v-icon color="#026FC1" class="mt-2" @click="openProyectoSelector(item, rows.indexOf(item))"
                :disabled="item.desplegableDeshabilitado">
                mdi-pencil
              </v-icon>
            </template>
          </v-text-field>
        </td>
      </template>
      <template v-slot:[`item.nombre`]="{ item }">
        <td :class="{ 'iaRechazada': item.idEstado === 4 }">
          <tooltip-tabla :tooltipText="item.nombre" textMaxLength=25></tooltip-tabla>
        </td>
      </template>
      <template v-slot:[`item.actividad`]="{ item }">
        <td :class="{ 'iaRechazada': item.idEstado === 4 }">
          <v-select solo flat background-color="transparent" v-model="item.actividad" :items="item.activities"
            :item-disabled="activitiesDisabled" :disabled="item.desplegableDeshabilitado" item-text="nombre"
            @input="verificarImputacion(item)" return-object class="inputActivity desplegable"
            :label="$t('lSelectActivity')" autowidth :menu-props="{ bottom: true, offsetY: true }"
            :error="item.actividadNull" @change="item.actividadNull = false; checkActivityNotNull();"
            append-icon="mdi-triangle-small-down"
            @focus="setIdProyectoInput(item.idProyecto); $event.target.select();">
          </v-select>
        </td>
      </template>
      <template v-slot:[`item.dias`]="{ item }">
        <div :class="{ 'iaRechazada': item.idEstado === 4 }">

          <v-data-table id="inner-week-table" :headers="subheaders" :items="item.dias" hide-default-footer
            hide-default-header>

            <!-- LUNES -->
            <template v-slot:[`item.L`]="{ item }"> 
              <td class="td-width" :class="{
                'iaRechazada': item.idEstado === 4,
                'diaFuture': item.L.tipoJornada === 'Dia Future',
                'diaFestivo': item.L.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.L.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.L.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.L.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.L.tipoJornada === 'Jornada Reducida' && isDark
              }">
                <v-subheader>{{ $t('hDays.Monday') }}</v-subheader>
                <v-text-field placeholder="0" v-model="item.L.hora" min="0" dense solo flat background-color="transparent"
                  @input="valueOr0(item);sumaFila(item); checkActivityNotNull()" @keypress="onlyForCurrency($event, item.L.hora)"
                  @blur="checkMultipleOfHalf(item);sumaFila(item)"
                  :disabled="item.L.deshabilitado">

                </v-text-field>
              </td>
            </template>

            <!-- MARTES -->
            <template v-slot:[`item.M`]="{ item }">
              <td class="td-width" :class="{
                'iaRechazada': item.idEstado === 4,
                'diaFuture': item.M.tipoJornada === 'Dia Future' && item.idEstado !== 4,
                'diaFestivo': item.M.tipoJornada === 'Dia Festivo' && item.idEstado !== 4,
                'jornadaIntensivaClass': item.M.tipoJornada === 'Jornada Especial' && !isDark && item.idEstado !== 4,
                'jornadaIntensivaClassDark': item.M.tipoJornada === 'Jornada Especial' && isDark && item.idEstado !== 4,
                'jornadaReducidaClass': item.M.tipoJornada === 'Jornada Reducida' && !isDark && item.idEstado !== 4,
                'jornadaReducidaClassDark': item.M.tipoJornada === 'Jornada Reducida' && isDark && item.idEstado !== 4
              }">
                <v-subheader>{{ $t('hDays.Tuesday') }}</v-subheader>
                <v-text-field placeholder="0" @input="valueOr0(item);sumaFila(item); checkActivityNotNull()"
                  v-model="item.M.hora" :class="item.mClass" min="0" dense solo flat background-color="transparent"
                  @keypress="onlyForCurrency($event, item.M.hora)"
                  @blur="checkMultipleOfHalf(item);sumaFila(item)"
                  :disabled="item.M.deshabilitado">
                </v-text-field>
              </td>
            </template>

            <!-- MIÉRCOLES -->
            <template v-slot:[`item.X`]="{ item }">
              <td class="td-width" :class="{
                'iaRechazada': item.idEstado === 4,
                'diaFuture': item.X.tipoJornada === 'Dia Future',
                'diaFestivo': item.X.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.X.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.X.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.X.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.X.tipoJornada === 'Jornada Reducida' && isDark,
              }">
                <v-subheader>{{ $t('hDays.Wednesday') }}</v-subheader>
                <v-text-field placeholder="0" @input="valueOr0(item);sumaFila(item); checkActivityNotNull()"
                  @keypress="onlyForCurrency($event, item.X.hora)" v-model="item.X.hora"
                  :class="item.xClass" min="0" dense solo flat background-color="transparent" value="0"
                  @blur="checkMultipleOfHalf(item);sumaFila(item)"
                  :disabled="item.X.deshabilitado">
                </v-text-field>
              </td>
            </template>

            <!-- JUEVES -->
            <template v-slot:[`item.J`]="{ item }">
              <td class="td-width" :class="{
                  'iaRechazada': logClass(item, 'iaRechazada', item.idEstado === 4),
                  'diaFuture': logClass(item, 'diaFuture', item.J.tipoJornada === 'Dia Future'),
                  'diaFestivo': logClass(item, 'diaFestivo', item.J.tipoJornada === 'Dia Festivo'),
                  'jornadaIntensivaClass': logClass(item, 'jornadaIntensivaClass', item.J.tipoJornada === 'Jornada Especial' && !isDark),
                  'jornadaIntensivaClassDark': logClass(item, 'jornadaIntensivaClassDark', item.J.tipoJornada === 'Jornada Especial' && isDark),
                  'jornadaReducidaClass': logClass(item, 'jornadaReducidaClass', item.J.tipoJornada === 'Jornada Reducida' && !isDark),
                  'jornadaReducidaClassDark': logClass(item, 'jornadaReducidaClassDark', item.J.tipoJornada === 'Jornada Reducida' && isDark),
                }">
                <v-subheader>{{ $t('hDays.Thursday') }}</v-subheader>
                <v-text-field placeholder="0" @input="valueOr0(item);sumaFila(item); checkActivityNotNull()"
                  @keypress="onlyForCurrency($event, item.J.hora)" v-model="item.J.hora"
                  :class="item.jClass" min="0" dense solo flat background-color="transparent" value="0" align="center"
                  @blur="checkMultipleOfHalf(item);sumaFila(item)"
                  :disabled="item.J.deshabilitado">
                </v-text-field>
              </td>
            </template>

            <!-- VIERNES -->
            <template v-slot:[`item.V`]="{ item }">
              <td class="td-width" :class="{
                'iaRechazada': item.idEstado === 4,
                'diaFuture': item.V.tipoJornada === 'Dia Future',
                'diaFestivo': item.V.tipoJornada === 'Dia Festivo',
                'jornadaIntensivaClass': item.V.tipoJornada === 'Jornada Especial' && !isDark,
                'jornadaIntensivaClassDark': item.V.tipoJornada === 'Jornada Especial' && isDark,
                'jornadaReducidaClass': item.V.tipoJornada === 'Jornada Reducida' && !isDark,
                'jornadaReducidaClassDark': item.V.tipoJornada === 'Jornada Reducida' && isDark,
              }">
                <v-subheader>{{ $t('hDays.Friday') }}</v-subheader>
                <v-text-field placeholder="0" @input="valueOr0(item);sumaFila(item); checkActivityNotNull()"
                  @keypress="onlyForCurrency($event, item.V.hora)" v-model="item.V.hora"
                  :class="item.vClass" min="0" dense solo flat background-color="transparent" value="0" align="center"
                  @blur="checkMultipleOfHalf(item);sumaFila(item)"
                  :disabled="item.V.deshabilitado">
                </v-text-field>
              </td>
            </template>

            <!-- SÁBADO -->
            <template v-slot:[`item.S`]="{ item }">
              <td :class="{
                'iaRechazada': item.idEstado === 4,
                'td-dark td-width text-center': item.idEstado !== 4 & isDark,
                'td-light td-width text-center': item.idEstado !== 4 & !isDark,

              }">
                <div :class="isDark ? 'pa-0 shaded-background-dark' : 'pa-0 shaded-backgroung-light'">
                  <v-subheader>{{ $t('hDays.Saturday') }}</v-subheader>
                  <v-text-field placeholder="0" @input="valueOr0(item);sumaFila(item); checkActivityNotNull()"
                    @keypress="onlyForCurrency($event, item.S.hora)" v-model="item.S.hora"
                    :class="item.sClass" min="0" dense solo flat background-color="transparent" value="0"
                    @blur="checkMultipleOfHalf(item);sumaFila(item)"
                    :disabled="item.S.deshabilitado">
                  </v-text-field>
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
                  <v-text-field placeholder="0" @input="valueOr0(item);sumaFila(item); checkActivityNotNull()"
                    @keypress="onlyForCurrency($event, item.D.hora)" v-model="item.D.hora"
                    :class="item.dClass" background-color="transparent" min="0" dense solo flat value="0"
                    @blur="checkMultipleOfHalf(item);sumaFila(item)"
                    :disabled="item.D.deshabilitado">

                  </v-text-field>
                </div>
              </td>
            </template>
            <template v-slot:[`item.sumaFila`]="{ item }">
              <td class="td-width text-center">
                <v-subheader style="color: #026FC1; justify-content: center" class="text-uppercase">{{
                  $t('hTotal')
                }}
                </v-subheader>
                <v-text-field v-model="item.sumaFila" style="color: blue;" class="font-weight-bold" readonly dense solo flat
                  background-color="transparent">
                </v-text-field>
              </td>

            </template>

          </v-data-table>
        </div>
      </template>

      <template v-slot:[`header.dias`]="{ header }">
        <v-row>
          <span> {{ header.text }} </span><span style="color: #026FC1; padding-left: 10px">{{ getPeriodo() }}</span>
        </v-row>
      </template>
      <template v-slot:[`body.append`]>
        <tr>
          <td style="border: none; height: 20px;"></td>
        </tr>
        <tr :style="{ backgroundColor: totalBackground + '!important' }">
          <td :class="isDark ? 'td-dark-total' : 'td-light-total'"></td>
          <td :class="isDark ? 'td-dark-total' : 'td-light-total'"></td>
          <td :class="isDark ? 'td-dark-total' : 'td-light-total'"></td>
          <td :class="isDark ? 'td-dark-total' : 'td-light-total'">
            <span class="font-weight-bold ml-3">{{ $t('lActivityTotal') }}</span>
          </td>
          <td style="display: none"></td>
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
              <template v-slot:[`item.sumaFila`]="{ item }">
                <v-text-field v-model="item.sumaFila"
                  :class="{ 'text-red': parseFloat(item.sumaFila.replace(',', '.')) > horasSemanales }" readonly dense
                  solo flat background-color="transparent">
                </v-text-field>
              </template>

            </v-data-table>
          </td>
        </tr>
      </template>
    </v-data-table>
    <v-dialog v-model="this.infoHelp" width="50%" max-height="50%" @click:outside="infoHelp = false">
      <info-proyectos-imputacion-actividad></info-proyectos-imputacion-actividad>
    </v-dialog>
    <proyecto-selector ref="selectorProyectos" :dialog-proyecto-selector.sync="dialogProyectoSelector"
      :proyecto-selected.sync="proyectoSelected" @cancel="dialogProyectoSelector = false"  @save="saveProyectoSelector"
      :singleSelection="true" class="elevation-2" />
  </div>
</template>

<script>
import { proyectoService } from "@/services/proyectos/proyecto.service";
import proyectoSelector from "@/components/Selectores/ProyectoSelector";
import infoProyectosImputacionActividad from "@/components/InfoProyectosImputacionActividad";
import dialogAvisos from "@/components/Avisos/Dialog";
import TooltipTabla from '@/components/ui/TooltipTabla.vue'
import loadSpinner from "@/components/LoadSpinner";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service"
import { vacacionesService } from "@/services/vacaciones/vacaciones.service";
import { empleadosService } from "@/services/mantenimiento/empleados.service";



const ID_TIPO_ACTIVIDAD_DESARROLLO = 21
const ID_TIPO_ACTIVIDAD_COMERCIAL = 20
const VACACIONES_ID = 1
const FIESTAS_OFICIALES_ID = 2
const DIAS_FUTURE_ID = 13
const ID_ESTADO_PROYECTO_PROPUESTA = 3

export default {
  name: "TablaImputacionIas",
  components: {
    proyectoSelector,
    infoProyectosImputacionActividad,
    dialogAvisos,
    TooltipTabla,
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
        { text: this.$t('hTotal'), value: 'sumaFila', sortable: false, width: '%', align: 'center' },
      ],
      rowsToDelete: [],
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
        sumaFila: this.sumaColumnaT(this.idRows) || 0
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
    logClass(item, className, condition) {
      //console.log("FECHAS ACTUAL ", this.fechasActual)
      //console.log("FECHAS ANTERIOR ", this.fechasAnterior)
        if (condition) {
          //console.log(`Clase aplicada: ${className}`, item);
        } else {
          //console.log(`Clase NO aplicada: ${className}`, item);
        }
        return condition;
    },

    forceRerender() {
      this.componentKey += 1;  
    },
    activaSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivaSpinner() {
      this.dialogLoadSpinner = false
    },
    async verificarImputacion(item) {
      const proyectosSelected = this.proyectosSeleccionadosConActividad();
      const imputacionSeleccionada = this.imputacionSeleccionada(item);

      proyectosSelected.splice(this.rows.indexOf(item), 1);

      if (proyectosSelected.includes(imputacionSeleccionada)) {
        this.gestionAvisos('error', this.$t('lErrorIA'), this.$t('lErrorIAsameImputation'), false);
        item.actividad = null;
        item.actividadNull = true;
      } else {
        item.actividadNull = false;
      }
    },
  
    /**
     * Comprueba si estas imputando a un proyecto que está finalizado o con fecha de garantía. Evalua si estás
     * imputando en la semana actual (Mi IA), en la anterior o en un periodo cualquiera (como puede ser cuando imputas 
     * en IAs PAsadas)
     * @param {*} proyecto objeto que contiene toda la información sobre el proyecto que se va a imputar horas
     */
    verificarFechasCierreProyecto(proyecto) {
      //Fecha de hoy
      let currentDate = new Date()
      /* Fecha de finalización del proyecto y de garantía que servirán para luego poder imputar hasta el martes 
         siguiente a la fecha de cierre. */
      let fechaCierreInput = proyecto.fechaFin != null ? new Date(proyecto.fechaFin) : null;
      let fechaGarantiaInput = proyecto.fechaGarantia != null ? new Date(proyecto.fechaGarantia) : null;
      /* Fecha de finalización del proyecto y de garantía reales para compararlas con el periodo de IA pasada que 
         se que se quiera imputar */ 
      let fechaCierrePr = new Date(proyecto.fechaFin)
      let fechaGarantiaPr = new Date(proyecto.fechaGarantia)

      /* Fecha inicio y fin del perido o semana que se va a imputar */
      this.periodoInicial
      this.periodoFinal
      const startDate = new Date(this.periodoInicial); // Fecha de inicio
      const endDate = new Date(this.periodoFinal);   // Fecha de fin
      
      //Dejamos que se puedan introducir datos hasta el martes siguiente al cierre
      if (fechaCierreInput != null) {
        fechaCierreInput.setDate(fechaCierreInput.getDate() + (((2 + 7 - fechaCierreInput.getDay()) % 7) || 7));
      }
      if (fechaGarantiaInput != null) {
        fechaGarantiaInput.setDate(fechaGarantiaInput.getDate() + (((2 + 7 - fechaGarantiaInput.getDay()) % 7) || 7));
      }

      currentDate.setHours(0, 0, 0, 0) //Fecha actual, hora 00:00 del día actual
      const offset = currentDate.getTimezoneOffset() //Si se quisiese ajustar la hora, ajuste de timezone
      currentDate = new Date(currentDate.getTime() - (offset * 60 * 1000))

      /* Condiciones para evaluar las diferentes casuísticas que se pueden dar al realizar la imputación */ 
      //Mi IA: Comprueba que a día de hoy todavía no se ha cerrado el proyecto o no ha superado la fecha de garantía
      let condicion1 = currentDate <= fechaCierreInput && fechaCierreInput != null;
      let condicion2 = currentDate <= fechaGarantiaInput && fechaGarantiaInput != null;
      /* IAsPAsadas: Comprueba si estamos imputando en un periodo donde la fecha fin del proyecto o de garantía se
      encuentra dentro de este periodo o la fecha fin del periodo imputación es menor a la fecha fin o de garantía
      del proyecto */
      let condicion3 = fechaCierrePr != null && fechaCierrePr >= startDate && fechaCierrePr <= endDate;
      let condicion4 = fechaGarantiaPr != null && fechaGarantiaPr >= startDate && fechaGarantiaPr <= endDate;
      let condicion5 = fechaCierrePr >= endDate || fechaGarantiaPr >= endDate;
      
      if (condicion1 && condicion2) {
          return false
      } else if(condicion3 || condicion4 || condicion5) {
          return false
      } else {
          return true
      }
    },

  // Devuelve una lista de proyectos seleccionados con actividad
    proyectosSeleccionadosConActividad() {
      let proyectosSelected = []
      this.rows.forEach(pr => {

        if (pr.actividad !== null && pr.actividad !== undefined) {
          proyectosSelected.push(JSON.stringify(
            {
              idProyecto: pr.idProyecto,
              idTipoActividad: pr.actividad.idTipoActividad
            }
          ))
        }

      })
      return proyectosSelected
    },

     // Devuelve una cadena JSON con la imputación seleccionada
    imputacionSeleccionada(item) {

      if (item.actividad == undefined) {
        item['actividad'] = null
      }
      if (item.actividad === null) {
        return JSON.stringify({
          idProyecto: item.idProyecto,
          idTipoActividad: null
        })
      }
      else {
        return JSON.stringify({
          idProyecto: item.idProyecto,
          idTipoActividad: item.actividad.idTipoActividad
        })
      }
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

    //Verifica que en todos los registros la actividad y las horas no sean nulas y que estas  sumen correctamente
    checkActivityNotNull() {
      let isNotNull = true
      let sumaFila = 0

      //Se revisan las filas
      this.idRows.forEach(row => {
        sumaFila = (parseFloat((row.dias[0].L.hora + "").replace(",", ".")) || 0) + (parseFloat((row.dias[0].M.hora + "").replace(",", ".")) || 0) + (parseFloat((row.dias[0].X.hora + "").replace(",", ".")) || 0) + (parseFloat((row.dias[0].J.hora + "").replace(",", ".")) || 0) + (parseFloat((row.dias[0].V.hora + "").replace(",", ".")) || 0) + (parseFloat((row.dias[0].S.hora + "").replace(",", ".")) || 0) + (parseFloat((row.dias[0].D.hora + "").replace(",", ".")) || 0)
       
        //Si no hay actividad o la suma de la fila es 0 devuelve la variable a false
        if (row.actividad == null || sumaFila === 0) {
          isNotNull = false
        }
      })

      //Evaluando si la suma de las columnas no excede las 24 horas
      let sobrepasaLimite =
        this.sumaColumnaL(this.rows) > 24 || this.sumaColumnaM(this.rows) > 24 || 
        this.sumaColumnaX(this.rows) > 24 || this.sumaColumnaJ(this.rows) > 24 ||
        this.sumaColumnaV(this.rows) > 24 || this.sumaColumnaS(this.rows) > 24 || 
        this.sumaColumnaD(this.rows) > 24;

      //Si todos los registros son válidos y las sumas no exceden 24 horas
      if (isNotNull && !sobrepasaLimite) {
          this.$emit("save-button", false);

        } 
        // else {
        // this.$emit("save-button", false)
        // }
        
      return isNotNull
    },

    // Devuelve un período de fechas formateado
    getPeriodo() {
      if (this.periodoFinal != null && this.periodoInicial != null) {
        return '(' + this.periodoInicial.split('-').reverse().join('.') + ' - '
          + this.periodoFinal.split('-').reverse().join('.') + ')'
      }
    },
    // Asigna el ID del proyecto al campo de entrada
    setIdProyectoInput(id) {
      this.idProyectoInput = id

    },
    async verificaQueNoExistenImputacionesIguales(item) {
      // Verifica si existen imputaciones iguales para el proyecto seleccionado.
      let proyectosSelected = this.proyectosSeleccionadosConActividad();

      let imputacionSeleccionada = this.imputacionSeleccionada(item);

      // Borra el último proyecto que se ha introducido
      proyectosSelected.splice(this.rows.indexOf(item), 1);

      if (proyectosSelected.includes(imputacionSeleccionada)) {
        // Si se detecta un proyecto duplicado, muestra un mensaje de error y restablece el proyecto seleccionado
        this.gestionAvisos('error', this.$t('lErrorIA'), this.$t('lErrorIAsameImputation'), false);
        this.rows[this.rows.indexOf(item)].idProyecto = 0;
        this.rows[this.rows.indexOf(item)].nombre = this.proyectoOriginal.nombre;
        this.handleProjectZero(item);
      } else {
        try {
          // Recupera la información del proyecto desde el servicio
          let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
          const result = await proyectoService.retrieveProjectInfo(item.idProyecto,userLogged);
          if (result.data) {
            result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo;
            result.data.proyecto.activities = this.proyectoOriginal.activities;
            result.data.proyecto.actividad = item.actividad;
            result.data.proyecto.idEstado = 2;

            if (this.rows[this.rows.indexOf(item)] !== undefined) {
              this.diasAuxiliar = this.rows[this.rows.indexOf(item)].dias[0];
            }

            // Actualiza la fila con la información del proyecto recuperado
            this.rows.splice(
              this.rows.indexOf(item),
              1,
              this.addDefaultDayTime(result.data.proyecto, false, true)
            );
          } else {
            result.data.proyecto.idEstado = 2;
            item.idProyecto = this.idProyectoInput;
          }
        } catch (reason) {
          // Maneja errores en la recuperación de la información del proyecto
          this.gestionAvisos('error', this.$t('tErrorAlert'), `${this.$t('tErrorProject')} ${item.idProyecto} ${this.$t('tErrordoesNotExistOrNotFound')}`, false, false);
          item.idProyecto = this.idProyectoInput;
        } finally {
          // Actualiza las imputaciones con los proyectos seleccionados
          this.rows.forEach(pr => {
            this.imputaciones.push({ idProyecto: pr.idProyecto, actividad: pr.actividad });
          });
        }
      }
    },
    /** 
     * Modificación: he eliminado el método setProjectTextField por redundante. He refactorizado el método saveProyectoSelector para que 
     * sea más claro, dividiendo su lógica en métodos más pequeños.
     */
    /**
     * Método principal para guardar el proyecto seleccionado
     * @param {*} item 
     */
    async saveProyectoSelector(item) {
      try {
        this.message = this.$t('lUpdating');
        this.activaSpinner();
        this.dialogProyectoSelector = false;
        item.idProyecto = parseInt(item[0].idProyecto);

        if (item.idProyecto.toString() === "0") {
          this.handleProjectZero(item);
        } else {
          const proyectosSelected = this.proyectosSeleccionadosConActividad();
          const imputacionSeleccionada = this.createImputacionSeleccionada(item);

          proyectosSelected.splice(this.rows.indexOf(item), 1);

          if (proyectosSelected.includes(imputacionSeleccionada)) {
            this.gestionAvisos('error', this.$t('lErrorIA'), this.$t('lErrorIAsameImputation'), false);
            this.handleProjectZero(item);
          } else {
            const result = await this.retrieveProjectInfo(item);
            if (result) {
              if (this.verificarFechasCierreProyecto(result.data.proyecto)) {
                this.gestionAvisos('error',  this.$t('lErrorIA'),this.$t('e1112') , false, false);
                this.handleProjectZero(item);
              } else {
                await this.updateProjectData(result.data, item);
              }
            }
          }
        }
      } catch (error) {
        this.gestionAvisos('error', this.$t('tErrorAlert'), error.message, false, false);
      } finally {
        this.desactivaSpinner();
        this.forceRerender();
      }
    },
    /**
    * Método que maneja la lógica específica para el proyecto con ID 0
    * @param {*} item 
    */
    handleProjectZero(item) {
      item.idProyecto=0;
      this.rows[this.indexItemSelected].idProyecto = 0;
      this.rows[this.indexItemSelected].nombre = this.proyectoOriginal.nombre;
      this.rows[this.indexItemSelected].activities=this.proyectoOriginal.activities
      this.rows.splice(
        this.rows.indexOf(item),
        1,
        this.addDefaultDayTime({ ...this.proyectoOriginal }, true, true)
      );
    },
    /**
     * // Crea una representación JSON de la imputación seleccionada.
     * @param {*} item 
     */
    createImputacionSeleccionada(item) {
      return JSON.stringify({
        idProyecto: item.idProyecto,
        idTipoActividad: this.rows[this.indexItemSelected].actividad === null ?
          null : this.rows[this.indexItemSelected].actividad.idTipoActividad
      });
    },


    /**
     * Recupera la información del proyecto desde el servicio.
     * @param {*} item 
     */
    async retrieveProjectInfo(item) {
      try {
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        const result = await proyectoService.retrieveProjectInfo(item.idProyecto,userLogged);
        return result.data ? result : null;
      } catch (reason) {
        this.gestionAvisos('error', this.$t('tErrorAlert'), `${this.$t('tErrorProject')} ${item.idProyecto} ${this.$t('tErrordoesNotExistOrNotFound')}`, false, false);
        item.idProyecto = this.idProyectoInput;
        return null;
      }
    },
 
    /**
     * Actualiza los datos del proyecto con la información recuperada
     * @param {*} data 
     * @param {*} item 
     */
    async updateProjectData(data, item) {
      data.proyecto.equiposTrabajo = data.equiposTrabajo;

      if (this.rows[this.indexItemSelected].actividad !== null) {
        data.proyecto.actividad = this.rows[this.indexItemSelected].actividad;
      }
      data.proyecto.activities = this.proyectoOriginal.activities;
      data.proyecto.idEstado = 2;

      this.rows.splice(
        this.indexItemSelected,
        1,
        this.addDefaultDayTime(data.proyecto, true, true)
      );

      item.fechaFin = data.proyecto.fechaFin;
      item.fechaGarantia = data.proyecto.fechaGarantia;
    },

    openProyectoSelector(item, index) {
      this.indexItemSelected = index
      this.proyectoSelected = item
      this.dialogProyectoSelector = true
    },
    activitiesDisabled(item) {
      let disabled = false
      let actividadesSeleccionadasP0 = []
      let imputacionesProyecto0 = this.rows.filter(pr => pr.idProyecto === 0) //Selecciono las imputaciones al pr 0
      imputacionesProyecto0.forEach((i) => {
        actividadesSeleccionadasP0.push(i.actividad == null ? null : i.actividad.idTipoActividad)
      })
      actividadesSeleccionadasP0.forEach((actividad) => {
        if (actividad != null && this.idProyectoInput===0) {
          if (item.idTipoActividad === actividad) { //En el caso de que ya se haya seleccionado esa act, la dehabilito
            disabled = true
          }
        }
      })
      return disabled

    },

    sumaFila(item) {
      // Se suman las horas de las filas y se formatean
      item.sumaFila = (
        parseFloat((item.L.hora).toString().replace(",", ".")) + parseFloat((item.M.hora).toString().replace(",", ".")) +
        parseFloat((item.X.hora).toString().replace(",", ".")) + parseFloat((item.J.hora).toString().replace(",", ".")) +
        parseFloat((item.V.hora).toString().replace(",", ".")) + parseFloat((item.S.hora).toString().replace(",", ".")) +
        parseFloat((item.D.hora).toString().replace(",", "."))
      )

      item.sumaFila = (+Number(item.sumaFila).toFixed(2)).toString().replace(".", ",")

      //Se fuerza la actualización del componente
      this.$forceUpdate();

      // Si la suma de sumaFila es 0, se emite 'save-button' con true
      if (item.sumaFila === 0) {
        this.$emit("save-button", true)

      // Se evalua los totales que la suma de las columnas no sea superior a 24 horas y que checkActivityNotNull() no devuelva false
      } else if (parseFloat((this.totales[0].L).replace(",", ".")) > 24 || parseFloat((this.totales[0].M).replace(",", ".")) > 24 ||
        parseFloat((this.totales[0].X).replace(",", ".")) > 24 || parseFloat((this.totales[0].J).replace(",", ".")) > 24 ||
        parseFloat((this.totales[0].V).replace(",", ".")) > 24 || parseFloat((this.totales[0].S).replace(",", ".")) > 24 ||
        parseFloat((this.totales[0].D).replace(",", ".")) > 24 || !this.checkActivityNotNull()) {
        this.$emit("save-button", true)
      } else {
        // Si está todo correcto se verifica si el estado de la IA es VALIDADA, su es así, no se emite nada
        if (this.idEstadoImputacion === 3) {
          //this.$emit("save-button", true)
        } else {
          this.$emit("save-button", false)
        }
      }
      this.$emit("rows-beginning", this.idRows)

      return item.sumaFila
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
    sumaColumnaT(items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].sumaFila === null) {
          item.dias[0].sumaFila = 0
        }
        suma += parseFloat(item.dias[0].sumaFila.toString().replace(",", ".")) || 0

      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    //borra fila
    deleteRows() {
      const rowsToDeleteIndex = this.rowsToDelete.map(row => row.subId);
      this.$emit('delete-rows', rowsToDeleteIndex);
    },
    onlyForCurrency($event, item) {
      let keyCode = ($event.keyCode ? $event.keyCode : $event.which);
      if ((keyCode < 48 || keyCode > 57) && ((keyCode !== 44 && keyCode !== 46) || (item + "").indexOf(',') !== -1 || (item + "").indexOf('.') !== -1)) {
        $event.preventDefault();
      } else if (item != null && (((item + "").indexOf(",") > -1 && ((item + "").split(',')[1].length > 1)) ||
        ((item + "").indexOf(".") > -1 && ((item + "").split('.')[1].length > 1)))) {
        $event.preventDefault();
      } else if (!((item + "").includes(",") && (item + "").includes(".")) && (parseFloat(item + $event.key) >= 100)) {
        $event.preventDefault();
      } else if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 4)) {
        $event.preventDefault();
      }
    },

    valueOr0(item) {

      const diasSemana = ['L', 'M', 'X', 'J', 'V', 'S', 'D'];

      diasSemana.forEach(dia => {
        let valorDia = item[dia].hora || 0;
        valorDia = valorDia.toString();

        const numero = parseFloat(valorDia.replace(/[^0-9.-]/g, ''));
        const longitud = String(numero).length;

        if(valorDia === "." || valorDia === ","){
          valorDia = "0,";
        }
        else if (valorDia.includes(",,") || valorDia.includes("..") || valorDia.includes(",.") || valorDia.includes(".,"))
        {
          if (longitud === 1) {
            valorDia = String(Number(valorDia[0])) + ",";
          } else if (longitud === 2) {
            valorDia = String(valorDia).slice(0, 2) + ",";
          }
        }
        else if (parseFloat(valorDia) > 24) {
          valorDia = "24";
        }
        else if (valorDia === ",0" || valorDia === ".0"){
          valorDia = String(Number(valorDia[1])) + ",";
        }
        else {
          valorDia = Number(valorDia.replace(",", ".")).toString().replace(".", ",");
        }

        item[dia].hora = valorDia;
      });

      this.sumaFila(item)
      this.$forceUpdate()
    },
    totalColor(num) {
      return parseFloat(num.toString().replace(",", ".")) > 24.0
        ? 'warnColor'
        : ''
    },

    //Método para comprobar que el número introducido es múltiplo de 0,5
    checkMultipleOfHalf(item){
      let l = parseFloat(item.L.hora.replace(",", "."))
      let m = parseFloat(item.M.hora.replace(",", "."))
      let x = parseFloat(item.X.hora.replace(",", "."))
      let j = parseFloat(item.J.hora.replace(",", "."))
      let v = parseFloat(item.V.hora.replace(",", "."))
      let s = parseFloat(item.S.hora.replace(",", "."))
      let d = parseFloat(item.D.hora.replace(",", "."))
      if(l % 0.5 !== 0 && !isNaN(l)){
        item.L.hora = ((Math.round((l*2))/2).toFixed(1)).toString().replace(".", ",")
      }
      if(m % 0.5 !== 0 && !isNaN(m)){
        item.M.hora = ((Math.round((m*2))/2).toFixed(1)).toString().replace(".", ",")
      }
      if(x % 0.5 !== 0 && !isNaN(x)){
        item.X.hora = ((Math.round((x*2))/2).toFixed(1)).toString().replace(".", ",")
      }
      if(j % 0.5 !== 0 && !isNaN(j)){
        item.J.hora = ((Math.round((j*2))/2).toFixed(1)).toString().replace(".", ",")
      }
      if(v % 0.5 !== 0 && !isNaN(v)){
        item.V.hora = ((Math.round((v*2))/2).toFixed(1)).toString().replace(".", ",")
      }
      if(s % 0.5 !== 0 && !isNaN(s)){
        item.S.hora = ((Math.round((s*2))/2).toFixed(1)).toString().replace(".", ",")
      }
      if(d % 0.5 !== 0 && !isNaN(d)){
        item.D.hora = ((Math.round((d*2))/2).toFixed(1)).toString().replace(".", ",")
      }
    },
    	//Método que devuelve un objeto sin las actividades que contengan la palabra Permiso y la actividad Vacaciones
	    filtrarActividades(data) {
	      return data.filter(
	        (proyecto) =>
	          proyecto.nombre !== "Vacaciones"
	      );
	    },
    addDefaultDayTime(item, horasDefault, actual) {

      if (item.idProyecto == 0) {
        tipoActividadService.retrieveActivitiesProyecto0(true)
        .then((resultActivities) => {
            item.activities = this.filtrarActividades(resultActivities.data); //Quita la actividad de Vacaciones y Permisos para que no puedan seleccionarse
          });
      } else if (item.idEstadoProyecto == ID_ESTADO_PROYECTO_PROPUESTA) {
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
      let fechas = []
      let dias = {
        L: { hora: '', tipoJornada: '' },
        M: { hora: '', tipoJornada: '' },
        X: { hora: '', tipoJornada: '' },
        J: { hora: '', tipoJornada: '' },
        V: { hora: '', tipoJornada: '' },
        S: { hora: '', tipoJornada: '' },
        D: { hora: '', tipoJornada: '' }
      }
      if (actual) {
        fechas = this.fechasActual
      } else {
        fechas = this.fechasAnterior
      }
      this.calendario.data.forEach(element => {
        let index = fechas.indexOf(element.fechaCalendario)
        if (index !== -1) {
          if (element.tipoJornada === null) {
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
            diaSemanal[index] = { hora: element.tipoJornada.horas, tipoJornada: element.tipoJornada.nombre }
          }
        }
      })

      for (let i = 0; i <= 6; i++) {
        if (diaSemanal[i] === undefined) {
          diaSemanal[i] = { hora: 8, tipoJornada: 'Jornada Normal' }
        }
      }


      if (!horasDefault) {

        dias = this.diasAuxiliar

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
      dias.sumaFila = this.sumaFila(item.dias)
      item.dias = dias
      item.dias = [item.dias]


      return item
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

.jornadaReducidaClassDark{
    background-color: #150038;
}

td.jornadaIntensivaClassDark .v-subheader {
  background-color: #123142 ;
  border-radius: 0;
}

td.jornadaIntensivaClassDark .v-input {
  background-color: #123142 !important;
  border-radius: 0;
}

td.jornadaIntensivaClass .v-subheader {
  background-color: #E6FBFE ;
  border-radius: 0;
}

td.jornadaIntensivaClass .v-input {
  background-color: #E6FBFE !important;
  border-radius: 0;
}

td.diaFuture .v-subheader {
  background-color: #4287f580;
  border-radius: 0;
}

td.diaFuture .v-input {
  background-color: #4287f580 !important;
  border-radius: 0;
}

td.diaFestivo .v-subheader {
  background-color: #fa5a7d80;
  border-radius: 0;
}

td.diaFestivo .v-input {
  background-color: #fa5a7d80 !important;
  border-radius: 0;
}
</style>
