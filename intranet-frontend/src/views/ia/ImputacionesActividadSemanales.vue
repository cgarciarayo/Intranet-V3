<template>
  <div>
    <div class="mt-5 ml-5" v-if=this.pageTitle>
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <v-card class="ma-5" elevation="4">
      <v-card-title class="pb-0" v-for="(user,i) in user" :key="i">
        {{ user.idCiaEmpleado }} - {{ user.nombre }} {{ user.primerApellido }} {{ user.segundoApellido }}
      </v-card-title>
      <div v-if="this.iaRechazada">
        <div class="ml-4 mt-5">
          <v-row>
            <v-col cols="auto"><h3>Imputación Actividad Rechazada</h3></v-col>
          </v-row>
          <v-row>
            <v-col cols="auto"><h3>Período: </h3></v-col>
            <v-col cols="auto" class="pl-0">
              <label class="pt-2">{{ (this.fechasAnterior[0]).split('-')[2] + " " +
            this.monthNames[parseInt((this.fechasAnterior[0]).split('-')[1],10)-1] + " - " +
            (this.fechasAnterior[6]).split('-')[2] + " " +
            this.monthNames[parseInt((this.fechasAnterior[6]).split('-')[1],10)-1]}}
              </label>
            </v-col>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <div class="row myDiv">
              <v-col cols="auto" class="ml-4">
                <label>{{this.$t('lDayFuture')}}</label>
                <v-icon color="blue">mdi-palette-swatch</v-icon>
              </v-col>
              <v-col cols="auto">
                <label>{{this.$t('lDayFestive')}}</label>
                <v-icon color="red">mdi-palette-swatch</v-icon>
              </v-col>
            </div>
            <div class="row myDiv">
              <v-col cols="auto" class="ml-4">
                <label>{{this.$t('lWorkingScheduleReduced')}}</label>
                <v-icon color="yellow">mdi-palette-swatch</v-icon>
              </v-col>
              <v-col cols="auto">
                <label>{{this.$t('lWorkingScheduleIntensive')}}</label>
                <v-icon color="green">mdi-palette-swatch</v-icon>
              </v-col>
            </div>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
          </v-row>
        </div>
        <template>
          <v-data-table class="form"
                        :headers="headers"
                        :items="rowsRechazada"
                        hide-default-footer
          >
            <template v-slot:[`item.idProyecto`]="{ item }">
              <v-text-field v-model="item.idProyecto" @focus="setIdProyectoInput(item.idProyecto)" @blur="setProjectTextFieldRechazada(item)" class="input-number" hide-details dense value="0" align="center">
                <template v-slot:append-outer>
                  <v-icon color="primary" @click="openProyectoSelectorRechazada(item)">
                    mdi-magnify
                  </v-icon>
                </template>
              </v-text-field>
            </template>

            <template v-slot:[`item.nombre`]="{ item }">
              <div :class="item.textClass">
                {{item.nombre}}
              </div>
            </template>

            <template v-slot:[`item.actividad`]="{ item }">
              <v-select dense hide-details
                        v-model="item.actividad"
                        :items="item.activities"
                        item-text="nombre"
                        return-object
                        label="Selecciona la Actividad"
                        autowidth
              ></v-select>
            </template>

            <template v-slot:[`item.L`]="{ item }">
              <v-text-field @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.L)" @blur="valueOr0(item)" v-model="item.L" :class="item.lClass" min="0" hide-details dense value="0" align="center">
              </v-text-field>
            </template>
            <template v-slot:[`item.M`]="{ item }">
              <v-text-field @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.M)" @blur="valueOr0(item)" v-model="item.M" :class="item.mClass" min="0" hide-details dense value="0" align="center">
              </v-text-field>
            </template>
            <template v-slot:[`item.X`]="{ item }">
              <v-text-field @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.X)" @blur="valueOr0(item)" v-model="item.X" :class="item.xClass" min="0" hide-details dense value="0" align="center">
              </v-text-field>
            </template>
            <template v-slot:[`item.J`]="{ item }">
              <v-text-field @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.J)" @blur="valueOr0(item)" v-model="item.J" :class="item.jClass" min="0" hide-details dense value="0" align="center">
              </v-text-field>
            </template>
            <template v-slot:[`item.V`]="{ item }">
              <v-text-field @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.V)" @blur="valueOr0(item)" v-model="item.V" :class="item.vClass" min="0" hide-details dense value="0" align="center">
              </v-text-field>
            </template>
            <template v-slot:[`item.S`]="{ item }">
              <v-text-field @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.S)" @blur="valueOr0(item)" v-model="item.S" :class="item.sClass" min="0" hide-details dense value="0" align="center">
              </v-text-field>
            </template>
            <template v-slot:[`item.D`]="{ item }">
              <v-text-field @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.D)" @blur="valueOr0(item)" v-model="item.D" :class="item.dClass" min="0" hide-details dense value="0" align="center">
              </v-text-field>
            </template>

            <template v-slot:[`item.actions`]="{ item }">
              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon color="primary" v-bind="attrs" v-on="on" @click="addRowRechazada(item)">mdi-plus</v-icon>
                </template>
                <span>Añadir Fila</span>
              </v-tooltip>
              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon color="error" v-bind="attrs" v-on="on" @click="removeRowRechazada(item)" v-show="deleteEnabledRechazada">mdi-delete-outline</v-icon>
                </template>
                <span>Eliminar Fila</span>
              </v-tooltip>
            </template>
            <template v-slot:[`item.total`]="{ item }">
              <v-chip id="sumTotal2" color="primary" dark>{{item.sumaFila}}</v-chip>
            </template>
            <template v-slot:body.append="{headers, items}">
              <tr style="text-align: center">
                <td v-for="(header,i) in headers" :key="i">

                  <div v-if="header.value == 'L'">
                    <v-chip id="sumTotalL" color="primary" dark>{{sumaColumnaL(items)}}</v-chip>
                  </div>

                  <div v-if="header.value == 'M'">
                    <v-chip id="sumTotalM" color="primary" dark>{{sumaColumnaM(items)}}</v-chip>
                  </div>

                  <div v-if="header.value == 'X'">
                    <v-chip id="sumTotalX" color="primary" dark>{{sumaColumnaX(items)}}</v-chip>
                  </div>

                  <div v-if="header.value == 'J'">
                    <v-chip id="sumTotalJ" color="primary" dark>{{sumaColumnaJ(items)}}</v-chip>
                  </div>

                  <div v-if="header.value == 'V'">
                    <v-chip id="sumTotalV" color="primary" dark>{{sumaColumnaV(items)}}</v-chip>
                  </div>

                  <div v-if="header.value == 'S'">
                    <v-chip id="sumTotalS" color="primary" dark>{{sumaColumnaS(items)}}</v-chip>
                  </div>

                  <div v-if="header.value == 'D'">
                    <v-chip id="sumTotalD" color="primary" dark>{{sumaColumnaD(items)}}</v-chip>
                  </div>

                  <div v-if="header.value == 'total'">
                    <v-chip id="sumTotalT" color="error" dark>{{sumaColumnaT(items)}}</v-chip>
                  </div>

                  <div v-else>
                    <!-- empty table cells for columns that don't need a sum -->
                  </div>

                </td>
              </tr>
            </template>

          </v-data-table>
          <v-spacer></v-spacer>
          <v-row>
            <v-col cols="auto" class="ml-4 green--text font-weight-bold">Imputación validada</v-col>
            <v-col cols="auto" class="ml-4 red--text font-weight-bold">Imputación rechazada</v-col>
            <v-col cols="auto" class="ml-4 font-weight-bold">Imputación completada</v-col>
          </v-row>
          <v-row>
            <v-col cols="auto" class="ml-4"><span class="font-weight-bold">*NOTA: </span>Las imputaciones validadas, completadas o
              rechazadas en las cuales se realicen cambios pasarán a estado modificado y tendrán que volver a ser
              validadas. Se le enviará un correo al responsable para notificarle que tiene imputaciones pendientes
              de validar.</v-col>
            <v-col cols="auto" class=""></v-col>
          </v-row>
          <v-card-title>
            <v-spacer></v-spacer>
            <v-btn
                right
                color="primary"
                @click="saveIARechazada(item)">{{this.$t('bSend')}}</v-btn>
          </v-card-title>
        </template>
      </div>
      <div class="ml-4 mt-5">
        <v-row>
          <v-col cols="auto"><h3>Imputación Actividad</h3></v-col>
        </v-row>
        <v-row>
          <v-col cols="auto"><h3>Período: </h3></v-col>
          <v-col cols="auto" class="pl-0">
            <div class="pt-1">
              <label>{{ (this.fechasActual[0]).split('-')[2] + " " +
              this.monthNames[parseInt((this.fechasActual[0]).split('-')[1],10)-1] + " - " +
              (this.fechasActual[6]).split('-')[2] + " " +
              this.monthNames[parseInt((this.fechasActual[6]).split('-')[1],10)-1]}}
              </label>
            </div>

          </v-col>
          <div class="row">
            <v-col cols="auto" class="ml-4"><h3>Estado: </h3></v-col>
            <v-col cols="auto" class="pl-0 pr-5">
              <div class="pt-1">
                <label width="87">{{ estadoIA }}</label>
              </div>

            </v-col>
          </div>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <div class="row myDiv">
            <v-col cols="auto" class="ml-4">
              <label>{{this.$t('lDayFuture')}}</label>
              <v-icon color="blue">mdi-palette-swatch</v-icon>
            </v-col>
            <v-col cols="auto">
              <label>{{this.$t('lDayFestive')}}</label>
              <v-icon color="red">mdi-palette-swatch</v-icon>
            </v-col>
          </div>
          <div class="row myDiv">
            <v-col cols="auto" class="ml-4">
              <label>{{this.$t('lWorkingScheduleReduced')}}</label>
              <v-icon color="yellow">mdi-palette-swatch</v-icon>
            </v-col>
            <v-col cols="auto">
              <label>{{this.$t('lWorkingScheduleIntensive')}}</label>
              <v-icon color="green">mdi-palette-swatch</v-icon>
            </v-col>
          </div>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-row>
      </div>
      <template>
        <v-data-table class="form"
                      :headers="headers"
                      :items="rows"
                      hide-default-footer
        >
          <template v-slot:[`item.idProyecto`]="{ item }">
            <v-text-field outlined v-model="item.idProyecto" @focus="setIdProyectoInput(item.idProyecto)" @blur="setProjectTextField(item)" class="input-number" hide-details dense value="0" align="center">
              <template v-slot:append-outer>
                <v-icon color="primary" @click="openProyectoSelector(item)">
                  mdi-magnify
                </v-icon>
              </template>
            </v-text-field>
          </template>

          <template v-slot:[`item.nombre`]="{ item }">
            <div :class="item.textClass">
              {{item.nombre}}
            </div>
          </template>

          <template v-slot:[`item.actividad`]="{ item }">
            <v-select
                      outlined
                      dense hide-details
                      v-model="item.actividad"
                      :items="item.activities"
                      item-text="nombre"
                      return-object
                      label="Selecciona la Actividad"
                      autowidth
            ></v-select>
          </template>

          <template v-slot:[`item.L`]="{ item }">
            <v-text-field outlined
                          class="text-field-class" @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.L)" @blur="valueOr0(item)" v-model="item.L" :class="item.lClass" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.M`]="{ item }">
            <v-text-field outlined
                          class="text-field-class" @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.M)" @blur="valueOr0(item)" v-model="item.M" :class="item.mClass" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.X`]="{ item }">
            <v-text-field outlined
                          class="text-field-class" @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.X)" @blur="valueOr0(item)" v-model="item.X" :class="item.xClass" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.J`]="{ item }">
            <v-text-field outlined
                          class="text-field-class" @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.J)" @blur="valueOr0(item)" v-model="item.J" :class="item.jClass" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.V`]="{ item }">
            <v-text-field outlined
                          class="text-field-class" @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.V)" @blur="valueOr0(item)" v-model="item.V" :class="item.vClass" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.S`]="{ item }">
            <v-text-field outlined
                          class="text-field-class" @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.S)" @blur="valueOr0(item)" v-model="item.S" :class="item.sClass" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.D`]="{ item }">
            <v-text-field outlined
                          class="text-field-class" @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.D)" @blur="valueOr0(item)" v-model="item.D" :class="item.dClass" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>

          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon color="primary" v-bind="attrs" v-on="on" @click="addRow(item)">mdi-plus</v-icon>
              </template>
              <span>Añadir Fila</span>
            </v-tooltip>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon color="error" v-bind="attrs" v-on="on" @click="removeRow(item)"  v-show="deleteEnabled">mdi-delete-outline</v-icon>
              </template>
              <span>Eliminar Fila</span>
            </v-tooltip>
          </template>

          <template v-slot:[`item.total`]="{ item }">
            <v-chip id="sumTotal"  color="primary" dark>{{ item.sumaFila }}</v-chip>
          </template>

          <template v-slot:body.append="{headers, items}">
            <tr style="text-align: center">
              <td v-for="(header,i) in headers" :key="i">

                <div v-if="header.value == 'L'">
                  <v-chip color="primary" dark>{{sumaColumnaL(items)}}</v-chip>
                </div>

                <div v-if="header.value == 'M'">
                  <v-chip color="primary" dark>{{sumaColumnaM(items)}}</v-chip>
                </div>

                <div v-if="header.value == 'X'">
                  <v-chip color="primary" dark>{{sumaColumnaX(items)}}</v-chip>
                </div>

                <div v-if="header.value == 'J'">
                  <v-chip color="primary" dark>{{sumaColumnaJ(items)}}</v-chip>
                </div>

                <div v-if="header.value == 'V'">
                  <v-chip color="primary" dark>{{sumaColumnaV(items)}}</v-chip>
                </div>

                <div v-if="header.value == 'S'">
                  <v-chip color="primary" dark>{{sumaColumnaS(items)}}</v-chip>
                </div>

                <div v-if="header.value == 'D'">
                  <v-chip color="primary" dark>{{sumaColumnaD(items)}}</v-chip>
                </div>

                <div v-if="header.value == 'total'">
                  <v-chip color="error" dark>{{sumaColumnaT(items)}}</v-chip>
                </div>

                <div v-else>
                  <!-- empty table cells for columns that don't need a sum -->
                </div>

              </td>
            </tr>
          </template>

        </v-data-table>
      </template>

      <ProyectoSelector
          :dialogProyectoSelector.sync="dialogProyectoSelector"
          :proyectoSelected.sync="proyectoSelected"
          :singleSelection="true"
          @cancel="dialogProyectoSelector = false;"
          @save="saveProyectoSelector"
          class="elevation-2"
      />

      <ProyectoSelector
          :dialogProyectoSelector.sync="dialogProyectoSelectorRechazada"
          :proyectoSelected.sync="proyectoSelected"
          :proyectos.sync="proyectos"
          :singleSelection="true"
          @cancel="dialogProyectoSelectorRechazada = false;"
          @save="saveProyectoSelectorRechazada"
          class="elevation-2"
      />

      <v-card-title>
        <v-spacer></v-spacer>
        <v-btn
          right
          color="primary"
          class="ml-4"
          v-if="pastWeekButton"
          @click="pastWeekIA(false)">{{this.$t('bPreviousWeek')}}
        </v-btn>
        <v-btn
            right
            color="primary"
            class="ml-4"
            v-if="currentWeekButton"
            @click="pastWeekIA(true)">{{this.$t('bCurrentWeek')}}
        </v-btn>
        <v-btn
            right
            color="primary"
            class="ml-4"
            @click="saveIA(item)">{{this.$t('bSave')}}
        </v-btn>
      </v-card-title>
    </v-card>
  </div>
</template>

<script>
import ProyectoSelector from "@/components/ProyectoSelector";
import {
  gestionarAvisos,
  mostrarSolicitudConfirmarOperacion,
  mostrarSolicitudConfirmarOperacionDeny
} from "@/mixins/gestionAvisos";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {proyectoService} from "@/services/proyectos/proyecto.service";
import {tipoActividadService} from "@/services/mantenimiento/tipoActividades.service";
import {calendarioService} from "@/services/mantenimiento/calendario.service";
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service";

export default {
  name: 'imputacionActividadSemanal',
  beforeRouteLeave (to, from, next) {
    if (!this.rowsEquals(this.rows, this.rowsBeginning)) {
      mostrarSolicitudConfirmarOperacionDeny('question',this.$t('tSaveChanges'),this.$t('lSaveChanges'),
          this.$t('bCancel').toUpperCase(),this.$t('bYes').toUpperCase(),this.$t('bNo').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.saveIA()
          next()
        } else if (result.isDenied) {
          next()
        } else if (result.isDismissed) {
          next(false)
        }
      })
    }
    else {
      next()
    }
  },
  components: {ProyectoSelector},
  data () {
    return {
      estadoIA: '',
      headers: [
        { text: 'Cod. Proyecto', value: 'idProyecto', sortable: false, align: 'Left', width: '10%' },
        { text: '', value: 'nombre', sortable: false, filterable: false, width: '25%' },
        { text: 'Actividad', value: 'actividad', align: 'left', sortable: false, width: '20%' },
        { text: 'L', value: 'L', sortable: false, width: '%', align: 'center' },
        { text: 'M', value: 'M', sortable: false, width: '%', align: 'center' },
        { text: 'X', value: 'X', sortable: false, width: '%', align: 'center' },
        { text: 'J', value: 'J', sortable: false, width: '%', align: 'center' },
        { text: 'V', value: 'V', sortable: false, width: '%', align: 'center' },
        { text: 'S', value: 'S', sortable: false, width: '%', align: 'center' },
        { text: 'D', value: 'D', sortable: false, width: '%', align: 'center' },
        { text: 'Total', value: 'total', sortable: false, width: '2%', align: 'center' },
        { text: '', value: 'actions', sortable: false, width: '6%', align: 'center' }
      ],
      rows: [],
      rowsBeginning: [],
      rowsRechazada: [],
      rowsRechazadaBeginning: [],
      user: [],
      dialogProyectoSelector: false,
      dialogProyectoSelectorRechazada: false,
      proyectoSelected: null,
      iaRechazada: false,
      deleteEnabled: false,
      deleteEnabledRechazada: false,
      idProyectoInput: 0,
      proyectos: [],
      proyecto0: {},
      calendario: null,
      fechas: [],
      fechasAnterior: [],
      fechasActual: [],
      pastWeekButton: new Date().getDay() === 1 || new Date().getDay() === 2,
      currentWeekButton: false,
      currentWeek: true,
      lTotal: 0,
      mTotal: 0,
      xTotal: 0,
      jTotal: 0,
      vTotal: 0,
      sTotal: 0,
      dTotal: 0,
      tTotal: 0,
      imputacionActividad: {},
      imputaciones: [],
      monthNames: ["enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
      ]
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
    isEnabled () {
      return this.rows.length > 1
    }
  },
  methods: {
    rowsEquals (rows, rows2) {
      let equals = true
      if (Object.keys(rows).length !== Object.keys(rows2).length) {
        equals = false
      }
      let i = 0
      rows.forEach(row => {
        if ((row.actividad !== null && rows2[i].actividad !== null && row.actividad.idTipoActividad !== rows2[i].actividad.idTipoActividad) ||
            row.L !== rows2[i].L ||
            row.M !== rows2[i].M ||
            row.X !== rows2[i].X ||
            row.J !== rows2[i].J ||
            row.V !== rows2[i].V ||
            row.S !== rows2[i].S ||
            row.D !== rows2[i].D) {
          equals = false
        }
        i++
      })
      return equals
    },
    setRowsList(rechazada) {
      if (rechazada) {
        this.filas = this.rowsRechazada
      }
      else {
        this.filas = this.rows
      }
      this.imputacionActividad.idCiaEmpleado = this.user[0].idCiaEmpleado
      if (this.currentWeek) {
        this.imputacionActividad.fechaInicio = this.fechas[0]
        this.imputacionActividad.fechaFin = this.fechas[6]
      }
      else {
        this.imputacionActividad.fechaInicio = this.fechasAnterior[0]
        this.imputacionActividad.fechaFin = this.fechasAnterior[0]
      }
      this.imputacionActividad.idEstado = 2
      if (this.sumaColumnaL(this.filas) === 0 || this.sumaColumnaM(this.filas) === 0 ||
          this.sumaColumnaX(this.filas) === 0 || this.sumaColumnaJ(this.filas) === 0 ||
          this.sumaColumnaV(this.filas) === 0 || this.sumaColumnaS(this.filas) === 0 ||
          this.sumaColumnaD(this.filas) === 0) {
        this.imputacionActividad.idEstado = 1
      }
      this.imputacionActividad.imputaciones = []
      let imputacion = {}
      let horas = []
      this.filas.forEach(row => {
        imputacion = {}
        imputacion.idProyecto = row.idProyecto
        imputacion.idTipoActividad = row.actividad.idTipoActividad
        if (row.idEstado != 3 && rechazada) {
          row.idEstado = 5
        }
        imputacion.idEstado = row.idEstado
        imputacion.idImputacionProyecto = row.idImputacionProyecto
        horas = []
        horas.push(parseFloat(row.L.toString().replace(",",".")),
            parseFloat(row.M.toString().replace(",",".")),
            parseFloat(row.X.toString().replace(",",".")),
            parseFloat(row.J.toString().replace(",",".")),
            parseFloat(row.V.toString().replace(",",".")),
            parseFloat(row.S.toString().replace(",",".")),
            parseFloat(row.D.toString().replace(",",".")))
        imputacion.horas = horas
        this.imputacionActividad.imputaciones.push(imputacion)
      })
    },
    saveIA() {
      this.setRowsList(false)
      imputacionesActividadService.saveIA(this.imputacionActividad).then(result => {
        gestionarAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'))
        this.rowsBeginning = []
        this.rows.forEach(row => {
          this.rowsBeginning.push(row)
        })
      }).catch(error => {
        gestionarAvisos('error',this.$t('e1104'),this.$t('e1105'))
        console.log(error)
      })
    },
    saveIARechazada() {
      mostrarSolicitudConfirmarOperacion('warning',this.$t('tSendIA'),this.$t('lSendIA'),
          this.$t('bCancel').toUpperCase(),this.$t('bSend').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.setRowsList(true)
          imputacionesActividadService.saveIA(this.fechasAnterior[0], this.fechasAnterior[6], this.user[0].idCiaEmpleado, 5,
              this.request).then(result => {
            gestionarAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'))
            this.iaRechazada = false
          }).catch(error => {
            gestionarAvisos('error',this.$t('e1104'),this.$t('e1105'))
            console.log(error)
          })
        } else if (result.isDismissed) {
          console.log("Dismissed")
        }
      })
    },
    pastWeekIA(actual) {
      this.rows = []
      if (actual) {
        var fechaInicio = this.fechas[0]
        var fechaFin = this.fechas[6]
        this.fechasActual = this.fechas
        this.pastWeekButton = true
        this.currentWeekButton = false
        this.currentWeek = true
      }
      else {
        var fechaInicio = this.fechasAnterior[0]
        var fechaFin = this.fechasAnterior[6]
        this.fechasActual = this.fechasAnterior
        this.pastWeekButton = false
        this.currentWeekButton = true
        this.currentWeek = false
      }
      imputacionesActividadService.getIAPorSemana(fechaInicio,fechaFin,this.user[0].idCiaEmpleado).then((resultIA) => {
        if (resultIA.data.len === 0) {
          this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, true))
          this.rowsBeginning.push({...this.proyecto0})
        }
        else {
          resultIA.data.forEach(ia => {
            let proyecto = {...ia[0].imputacionProyecto.proyecto}
            proyecto.actividad = ia[0].imputacionProyecto.tipoActividad
            if (proyecto.idProyecto == 0) {
              proyecto.activities = this.proyecto0.activities
            } else {
              proyecto.activities = [this.proyecto0.activities[2]]
            }
            proyecto.idImputacionProyecto = ia[0].idImputacionProyecto
            proyecto = this.addDefaultDayTime(proyecto, true, true)
            proyecto.L = ia[6].horasImputadas.toString().replace(".", ",")
            proyecto.M = ia[5].horasImputadas.toString().replace(".", ",")
            proyecto.X = ia[4].horasImputadas.toString().replace(".", ",")
            proyecto.J = ia[3].horasImputadas.toString().replace(".", ",")
            proyecto.V = ia[2].horasImputadas.toString().replace(".", ",")
            proyecto.S = ia[1].horasImputadas.toString().replace(".", ",")
            proyecto.D = ia[0].horasImputadas.toString().replace(".", ",")
            proyecto.sumaFila = this.sumaFila(proyecto)
            proyecto.idEstado = ia[0].imputacionProyecto.idEstadoImputacion
            this.rows.push({...proyecto})
          })
        }
        if (this.rows.length >= 2) {
          this.deleteEnabled = true
        }
        else {
          this.deleteEnabled = false
        }
      }).catch((error) => {
        console.log(error)
        this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, true))
        this.rowsBeginning.push({...this.proyecto0})
      })
    },
    setIdProyectoInput(id) {
      this.idProyectoInput = id
    },
    setProjectTextField(item) {
      proyectoService.retrieveProjectInfo(item.idProyecto).then((result) => {
        if (result.data) {
          let date = new Date()
          let dateString = date.getFullYear() + "-" + date.getMonth()+1 + "-" + date.getDate()
          if ((result.data.proyecto.fechaGarantia === null && result.data.proyecto.fechaFin >= dateString) ||
              result.data.proyecto.fechaGarantia >= dateString) {
            proyectoService.retrieveProjectInfo(result.data.proyecto.idProyecto).then((result) => {
              result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo
              result.data.proyecto.actividad = this.proyecto0.activities[2]
              result.data.proyecto.activities = [this.proyecto0.activities[2]]
              if (result.data.proyecto.idCiaRT === this.user[0].idCiaEmpleado) {
                result.data.proyecto.idEstado = 3
                this.rows.splice(this.rows.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, true, true))
              } else if (result.data.proyecto.equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
              {
                result.data.proyecto.idEstado = 2
                this.rows.splice(this.rows.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, true, true))
              }
              else {
                gestionarAvisos('error', this.$t('e1101'), this.$t('e1102'))
                item.idProyecto = this.idProyectoInput
              }
              this.dialogProyectoSelector = false
            })
          }
          else {
            gestionarAvisos('error',this.$t('e1101'),this.$t('e1103'))
            item.idProyecto = this.idProyectoInput
          }
        }
      }, (reason) => {
        console.log(reason)
        gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('El proyecto con el código ' + item.idProyecto + ' no existe o no se encuentra activo'))
        item.idProyecto = this.idProyectoInput
      })
    },
    setProjectTextFieldRechazada(item) {
      proyectoService.retrieveProjectInfo(item.idProyecto).then((result) => {
        if (result.data) {
          let date = new Date()
          let dateString = date.getFullYear() + "-" + date.getMonth()+1 + "-" + date.getDate()
          if ((result.data.proyecto.fechaGarantia === null && result.data.proyecto.fechaFin >= dateString) ||
              result.data.proyecto.fechaGarantia >= dateString) {
            proyectoService.retrieveProjectInfo(result.data.proyecto.idProyecto).then((result) => {
              result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo
              result.data.proyecto.actividad = this.proyecto0.activities[2]
              result.data.proyecto.activities = [this.proyecto0.activities[2]]
              if (result.data.proyecto.idCiaRT === this.user[0].idCiaEmpleado) {
                result.data.proyecto.idEstado = 3
                this.rowsRechazada.splice(this.rowsRechazada.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, true, false))
              } else if (result.data.proyecto.equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
              {
                result.data.proyecto.idEstado = 2
                this.rowsRechazada.splice(this.rowsRechazada.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, true, false))
              }
              else {
                gestionarAvisos('error', this.$t('e1101'), this.$t('e1102'))
                item.idProyecto = this.idProyectoInput
              }
              this.dialogProyectoSelectorRechazada = false
            })
          }
          else {
            gestionarAvisos('error',this.$t('e1101'),this.$t('e1103'))
            item.idProyecto = this.idProyectoInput
          }
        }
      }, (reason) => {
        console.log(reason)
        gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('El proyecto con el código ' + item.idProyecto + ' no existe o no se encuentra activo'))
        item.idProyecto = this.idProyectoInput
      })
    },
    errorProyectoNotFound(item) {
      gestionarAvisos('error',this.$t('tErrorAlert'),this.$t('El proyecto con el código ' + item.idProyecto + ' no existe o no se encuentra activo'))
      item.idProyecto = this.idProyectoInput
    },
    openProyectoSelector(item) {
      this.proyectoSelected = item
      this.dialogProyectoSelector = true
    },
    openProyectoSelectorRechazada(item) {
      this.proyectoSelected = item
      this.dialogProyectoSelectorRechazada = true
    },
    addDefaultDayTime(item, horasDefault, actual) {
      let horas = []
      let colores = []
      let fechas = []
      if (actual) {
        fechas = this.fechasActual
      }
      else {
        fechas = this.fechasAnterior
      }
      this.calendario.data.forEach(element => {
        let index = fechas.indexOf(element.fechaCalendario)
        if (index != -1) {
          if (element.tipoJornada.nombre == 'Jornada Reducida') {
            colores[index] = "input-number rounded yellow"
          }
          else if (element.tipoJornada.nombre == 'Jornada Intensiva') {
            colores[index] = "input-number rounded green"
          }
          else {
            colores[index] = "input-number rounded"
          }
          if (element.idTipoDia === null) {
            horas[index] = 0
          }
          else if (element.idTipoDia === 1) {
            colores[index] = "input-number rounded blue"
            horas[index] = element.tipoJornada.horas
          }
          else if (element.idTipoDia === 2) {
            colores[index] = "input-number rounded red"
            horas[index] = element.tipoJornada.horas
          }
        }
      })
      if (!horasDefault) {
        item.L = Number(horas[0]).toString().replace(".",",")
        item.M = Number(horas[1]).toString().replace(".",",")
        item.X = Number(horas[2]).toString().replace(".",",")
        item.J = Number(horas[3]).toString().replace(".",",")
        item.V = Number(horas[4]).toString().replace(".",",")
        item.S = Number(horas[5]).toString().replace(".",",")
        item.D = Number(horas[6]).toString().replace(".",",")
      }
      else {
        item.L = 0
        item.M = 0
        item.X = 0
        item.J = 0
        item.V = 0
        item.S = 0
        item.D = 0
      }
      item.lClass=colores[0] || "input-number rounded"
      item.mClass=colores[1] || "input-number rounded"
      item.xClass=colores[2] || "input-number rounded"
      item.jClass=colores[3] || "input-number rounded"
      item.vClass=colores[4] || "input-number rounded"
      item.sClass=colores[5] || "input-number rounded grey"
      item.dClass=colores[6] || "input-number rounded grey"
      this.sumaFila(item)
      return item
    },
    addTextColor(item) {
      if (item.idEstado === 4) {
        item.textClass = "text-red"
      }
      else if (item.idEstado === 3) {
        item.textClass = "text-green"
      }
      return item
    },
    saveProyectoSelector(item) {
      this.dialogProyectoSelector = false
      let date = new Date()
      let dateString = date.getFullYear() + "-" + date.getMonth()+1 + "-" + date.getDate()
      if ((item[0].hasOwnProperty('fechaGarantia') && item[0].fechaFin >= dateString) || item[0].fechaGarantia >= dateString) {
        proyectoService.retrieveProjectInfo(item[0].idProyecto).then((result) => {
          item[0].equiposTrabajo = result.data.equiposTrabajo
          item[0].actividad = this.proyecto0.activities[2]
          item[0].activities = [this.proyecto0.activities[2]]
          if (result.data.proyecto.idCiaRT === this.user[0].idCiaEmpleado) {
            item[0].idEstado = 3
            this.rows.splice(this.rows.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0],true, true))
          } else if (item[0].equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
          {
            item[0].idEstado = 2
            this.rows.splice(this.rows.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0], true, true))
          }
          else {
            gestionarAvisos('error', this.$t('e1101'), this.$t('e1102'))
          }
        })
      }
      else {
        gestionarAvisos('error',this.$t('e1101'),this.$t('e1103'))
      }
    },
    saveProyectoSelectorRechazada(item) {
      this.dialogProyectoSelectorRechazada = false
      let date = new Date()
      let dateString = date.getFullYear() + "-" + date.getMonth()+1 + "-" + date.getDate()
      if ((item[0].fechaGarantia === null && item[0].fechaFin >= dateString) || item[0].fechaGarantia >= dateString) {
        proyectoService.retrieveProjectInfo(item[0].idProyecto).then((result) => {
          item[0].equiposTrabajo = result.data.equiposTrabajo
          item[0].actividad = this.proyecto0.activities[2]
          item[0].activities = [this.proyecto0.activities[2]]
          if (result.data.proyecto.idCiaRT === this.user[0].idCiaEmpleado) {
            item[0].idEstado = 3
            this.rowsRechazada.splice(this.rowsRechazada.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0], true, false))
          } else if (item[0].equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
          {
            item[0].idEstado = 5
            this.rowsRechazada.splice(this.rowsRechazada.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0], true, false))
          }
          else {
            gestionarAvisos('error', this.$t('e1101'), this.$t('e1102'))
          }
        })
      }
      else {
        gestionarAvisos('error',this.$t('e1101'),this.$t('e1103'))
      }
    },
    addRow (item) {
      this.rows.splice(this.rows.indexOf(item)+1,0,this.addDefaultDayTime({...this.proyecto0}, true, true))
      this.deleteEnabled = true
    },
    removeRow (item) {
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteImputation'),this.$t('lDeleteImputation'),
          this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase()).then((result) => {
        if (result.isConfirmed && this.rows.length > 2) {
          this.rows.splice(this.rows.indexOf(item), 1)
        } else if (result.isConfirmed && this.rows.length === 2) {
          this.rows.splice(this.rows.indexOf(item), 1)
          this.deleteEnabled = false
        } else if (result.isDismissed) {
          console.log("Dismissed")
        }
      })
    },
    addRowRechazada (item) {
      this.rowsRechazada.splice(this.rowsRechazada.indexOf(item)+1,0,this.addDefaultDayTime({...this.proyecto0}, true, false))
      this.deleteEnabledRechazada = true
    },
    removeRowRechazada (item) {
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteImputation'),this.$t('lDeleteImputation'),
          this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase()).then((result) => {
        if (result.isConfirmed && this.rowsRechazada.length > 2) {
          this.rowsRechazada.splice(this.rowsRechazada.indexOf(item), 1)
        } else if (result.isConfirmed && this.rowsRechazada.length === 2) {
          this.rowsRechazada.splice(this.rowsRechazada.indexOf(item), 1)
          this.deleteEnabledRechazada = false
        } else if (result.isDismissed) {
          console.log("Dismissed")
        }
      })
    },
    valueOr0 (item) {
      item.L = item.L || 0
      if (item.L > 24) item.L=24
      item.M = item.M || 0
      if (item.M > 24) item.M=24
      item.X = item.X || 0
      if (item.X > 24) item.X=24
      item.J = item.J || 0
      if (item.J > 24) item.J=24
      item.V = item.V || 0
      if (item.V > 24) item.V=24
      item.S = item.S || 0
      if (item.S > 24) item.S=24
      item.D = item.D || 0
      if (item.D > 24) item.D=24
      this.sumaFila(item)
      this.$forceUpdate()
    },
    onlyForCurrency ($event,item) {
      let keyCode = ($event.keyCode ? $event.keyCode : $event.which);

      if ((keyCode < 48 || keyCode > 57) && (keyCode !== 44 || item.indexOf(',') != -1)) { // 46 is dot
        $event.preventDefault();
      }

      if(item!=null && item.indexOf(",")>-1 && (item.split(',')[1].length > 1)){
        $event.preventDefault();
      }

      if(item > 24) {
        $event.preventDefault();
      }
    },
    sumaFila (item) {
      item.sumaFila = (parseFloat(item.L.toString().replace(",",".")) || 0) + (parseFloat(item.M.toString().replace(",",".")) || 0) + (parseFloat(item.X.toString().replace(",",".")) || 0) + (parseFloat(item.J.toString().replace(",",".")) || 0) + (parseFloat(item.V.toString().replace(",",".")) || 0) + (parseFloat(item.S.toString().replace(",",".")) || 0) + (parseFloat(item.D.toString().replace(",",".")) || 0)
      item.sumaFila = (+Number(item.sumaFila).toFixed(2)).toString().replace(".",",")
      this.$forceUpdate();
      return item.sumaFila
    },
    sumaColumnaL (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.L.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaM (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.M.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaX (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.X.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaJ (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.J.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaV (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.V.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaS (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.S.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaD (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.D.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaT (items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.sumaFila.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    }
  },
  mounted() {
    Date.prototype.GetDaysOfWeek = function(actual) {
      let fechas = []
      if (actual) {
        fechas[0] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) )).toISOString().substring(0,10)
        fechas[1] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 1)).toISOString().substring(0,10)
        fechas[2] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 2)).toISOString().substring(0,10)
        fechas[3] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 3)).toISOString().substring(0,10)
        fechas[4] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 4)).toISOString().substring(0,10)
        fechas[5] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 5)).toISOString().substring(0,10)
        fechas[6] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 6)).toISOString().substring(0,10)
      }
      else {
        fechas[0] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) - 7)).toISOString().substring(0, 10)
        fechas[1] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 1)).toISOString().substring(0, 10)
        fechas[2] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 2)).toISOString().substring(0, 10)
        fechas[3] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 3)).toISOString().substring(0, 10)
        fechas[4] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 4)).toISOString().substring(0, 10)
        fechas[5] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 5)).toISOString().substring(0, 10)
        fechas[6] = new Date(this.setDate(this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 6)).toISOString().substring(0, 10)
      }
      return fechas
    }
    let fecha = new Date()
    this.fechas = fecha.GetDaysOfWeek(true)
    this.fechasActual = fecha.GetDaysOfWeek(true)
    this.fechasAnterior = fecha.GetDaysOfWeek(false)
    this.estadoIA = "Pendiente"
    empleadosService.getUserLoggedIn().then((user) => {
      this.user.push(user.data)
      proyectoService.retrieveProjectInfo(0).then((result) => {
        this.proyecto0 = result.data.proyecto
        this.proyecto0.idEstado = 2
        this.proyecto0.actividad = null
        tipoActividadService.retrieveActivities(true).then((resultActivities) => {
          result.data.proyecto.activities = resultActivities.data
          calendarioService.getCalendarByOfficeAndYear(user.data.idOficina, fecha.getFullYear()).then((resultCalendario) => {
            this.calendario = resultCalendario
            this.proyecto0 = this.addDefaultDayTime(this.proyecto0, true, true)
            imputacionesActividadService.getIAPorSemana(this.fechas[0],this.fechas[6],user.data.idCiaEmpleado).then((resultIA) => {
              if (resultIA.data.len === 0) {
                this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, true))
                this.rowsBeginning.push({...this.proyecto0})
              }
              this.estadoIA = resultIA.data[0][0].imputacionProyecto.periodoImputacion.estadoImputacion.nombre
              resultIA.data.forEach(ia => {
                let proyecto = {...ia[0].imputacionProyecto.proyecto}
                proyecto.actividad = ia[0].imputacionProyecto.tipoActividad
                if (proyecto.idProyecto === 0){
                  proyecto.activities = resultActivities.data
                }
                else {
                  proyecto.activities = [resultActivities.data[2]]
                }
                proyecto.idImputacionProyecto = ia[0].idImputacionProyecto
                proyecto = this.addDefaultDayTime(proyecto, true, true)
                proyecto.L = ia[6].horasImputadas.toString().replace(".",",")
                proyecto.M = ia[5].horasImputadas.toString().replace(".",",")
                proyecto.X = ia[4].horasImputadas.toString().replace(".",",")
                proyecto.J = ia[3].horasImputadas.toString().replace(".",",")
                proyecto.V = ia[2].horasImputadas.toString().replace(".",",")
                proyecto.S = ia[1].horasImputadas.toString().replace(".",",")
                proyecto.D = ia[0].horasImputadas.toString().replace(".",",")
                proyecto.sumaFila = this.sumaFila(proyecto)
                proyecto.idEstado = ia[0].imputacionProyecto.idEstadoImputacion
                this.rows.push({...proyecto})
                this.rowsBeginning.push({...proyecto})
                if (this.rows.length >= 2) {
                  this.deleteEnabled = true;
                }
                this.$forceUpdate()
              })
              imputacionesActividadService.getIARechazada(this.fechasAnterior[0], this.fechasAnterior[6], user.data.idCiaEmpleado).then(resultRechazada => {
                if (resultRechazada.data.len === 0) {
                  this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, true))
                  this.rowsRechazadaBeginning.push({...this.proyecto0})
                }
                else {
                  resultRechazada.data.forEach(ia => {
                    let proyecto = {...ia[0].imputacionProyecto.proyecto}
                    proyecto.actividad = ia[0].imputacionProyecto.tipoActividad
                    if (proyecto.idProyecto === 0) {
                      proyecto.activities = resultActivities.data
                    } else {
                      proyecto.activities = [resultActivities.data[2]]
                    }
                    proyecto.idImputacionProyecto = ia[0].idImputacionProyecto
                    proyecto.idEstado = ia[0].imputacionProyecto.idEstadoImputacion
                    proyecto = this.addTextColor(this.addDefaultDayTime(proyecto, true, false))
                    proyecto.L = ia[6].horasImputadas.toString().replace(".", ",")
                    proyecto.M = ia[5].horasImputadas.toString().replace(".", ",")
                    proyecto.X = ia[4].horasImputadas.toString().replace(".", ",")
                    proyecto.J = ia[3].horasImputadas.toString().replace(".", ",")
                    proyecto.V = ia[2].horasImputadas.toString().replace(".", ",")
                    proyecto.S = ia[1].horasImputadas.toString().replace(".", ",")
                    proyecto.D = ia[0].horasImputadas.toString().replace(".", ",")
                    proyecto.sumaFila = this.sumaFila(proyecto)
                    this.rowsRechazada.push({...proyecto})
                    this.rowsRechazadaBeginning.push({...proyecto})
                    if (this.rowsRechazada.length >= 2) {
                      this.deleteEnabledRechazada = true
                    }
                    this.iaRechazada = true
                    this.$forceUpdate()
                  })
                }
              })
            }).catch((error) => {
              console.log(error)
              this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true, true))
              this.rowsBeginning.push({...this.proyecto0})
              this.rowsRechazada.push(this.addDefaultDayTime({...this.proyecto0}, true, false))
              this.rowsRechazadaBeginning.push({...this.proyecto0})
            })
          })
        })
      })
    })
  },
}
</script>

<style scoped>
.input-number >>> input {
  text-align: center;
}
.myDiv {
  flex: 0 0 auto;
}
.text-red{
  color: red !important;
}
.text-green{
  color: green !important;
}
</style>
