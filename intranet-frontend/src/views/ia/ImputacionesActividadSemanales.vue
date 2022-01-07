<template>
  <div>
    <div class="mt-5 ml-5" v-if=this.pageTitle>
      <h1>{{ this.pageTitle }}</h1>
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
            <v-col cols="auto" class="pl-0"><label>{{ (this.fechas[0]).split('-')[2] + " " +
              this.monthNames[parseInt((this.fechas[0]).split('-')[1],10)] + " - " +
              (this.fechas[6]).split('-')[2] + " " +
              this.monthNames[parseInt((this.fechas[6]).split('-')[1],10)]}}</label>
            </v-col>
            <div class="row">
              <v-col cols="auto" class="ml-4"><h3>Estado: </h3></v-col>
              <v-col cols="auto" class="pl-0 pr-5"><label width="87">{{ estadoIA }}</label></v-col>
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

            <template v-slot:[`item.actividad`]="{ item }">
              <v-select dense hide-details
                        v-model="item.actividad"
                        :items="item.activities"
                        item-text="nombre"
                        label="Selecciona la Actividad"
                        autowidth
              ></v-select>
            </template>

            <template v-slot:[`item.L`]="{ item }">
              <v-text-field @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.L)" @blur="valueOr0(item)" v-model.number="item.L" :class="item.lClass" min="0" hide-details dense value="0" align="center">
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
              <v-text-field @input="sumaFila(item)" v-model="item.S" :class="item.sClass" min="0"  disabled hide-details dense value="0" align="center">
              </v-text-field>
            </template>
            <template v-slot:[`item.D`]="{ item }">
              <v-text-field @input="sumaFila(item)" v-model="item.D" :class="item.dClass" min="0"  disabled hide-details dense value="0" align="center">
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
          </v-data-table>
          <v-spacer></v-spacer>
          <v-row>
            <v-col cols="auto" class="ml-4 green--text font-weight-bold">Imputación validada</v-col>
            <v-col cols="auto" class="ml-4 red--text font-weight-bold">Imputación rechazada</v-col>
            <v-col cols="auto" class="ml-4 grey--text font-weight-bold">Imputación completada</v-col>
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
          <v-col cols="auto" class="pl-0"><label>{{ (this.fechas[0]).split('-')[2] + " " +
            this.monthNames[parseInt((this.fechas[0]).split('-')[1],10)] + " - " +
            (this.fechas[6]).split('-')[2] + " " +
            this.monthNames[parseInt((this.fechas[6]).split('-')[1],10)]}}</label>
          </v-col>
          <div class="row">
            <v-col cols="auto" class="ml-4"><h3>Estado: </h3></v-col>
            <v-col cols="auto" class="pl-0 pr-5"><label width="87">{{ estadoIA }}</label></v-col>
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
            <v-text-field v-model="item.idProyecto" @focus="setIdProyectoInput(item.idProyecto)" @blur="setProjectTextField(item)" class="input-number" hide-details dense value="0" align="center">
              <template v-slot:append-outer>
                <v-icon color="primary" @click="openProyectoSelector(item)">
                  mdi-magnify
                </v-icon>
              </template>
            </v-text-field>
          </template>

          <template v-slot:[`item.actividad`]="{ item }">
            <v-select dense hide-details
                      v-model="item.actividad"
                      :items="item.activities"
                      item-text="nombre"
                      label="Selecciona la Actividad"
                      autowidth
            ></v-select>
          </template>

          <template v-slot:[`item.L`]="{ item }">
            <v-text-field @input="sumaFila(item)" @keypress="onlyForCurrency($event,item.L)" @blur="valueOr0(item)" v-model.number="item.L" :class="item.lClass" min="0" hide-details dense value="0" align="center">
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
            <v-text-field @input="sumaFila(item)" v-model="item.S" :class="item.sClass" min="0"  disabled hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.D`]="{ item }">
            <v-text-field @input="sumaFila(item)" v-model="item.D" :class="item.dClass" min="0"  disabled hide-details dense value="0" align="center">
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
          @cancel="dialogProyectoSelector = false;"
          @save="saveProyectoSelectorRechazada"
          class="elevation-2"
      />

      <v-card-title>
        <v-spacer></v-spacer>
        <v-btn
          right
          color="primary"
          class="ml-4"
          v-if="new Date().getDay() === 1 || new Date().getDay() === 2"
          @click="saveIA(item)">{{this.$t('bPreviousWeek')}}</v-btn>
        <v-btn
            right
            color="primary"
            class="ml-4"
            @click="saveIA(item)">{{this.$t('bSave')}}</v-btn>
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
export default {
  name: 'imputacionActividadSemanal',
  beforeRouteLeave (to, from, next) {
    mostrarSolicitudConfirmarOperacionDeny('question',this.$t('tSaveChanges'),this.$t('lSaveChanges'),
        this.$t('bCancel').toUpperCase(),this.$t('bYes').toUpperCase(),this.$t('bNo').toUpperCase()).then((result) => {
      if (result.isConfirmed) {
        next()
      } else if (result.isDenied) {
        next()
      } else if (result.isDismissed) {
        next(false)
      }
    })
  },
  components: {ProyectoSelector},
  data () {
    return {
      activity: ['', 'Actividad 1', 'Actividad 2', 'Actividad 3'],
      days: ['L', 'M', 'X', 'J', 'V', 'S', 'D'],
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
      item: [{ idProyecto: 0, nombre: 'Future Space', estado: '', horasSemanales: 40, actividad: 'Actividad 1', L: 0, M: 0, X: 0, J: 0, V: 0, S: 0, D: 0 }],
      period: 'del 10 al 15 de noviembre',
      rows: [],
      rowsRechazada: [],
      user: [],
      dialogProyectoSelector: false,
      dialogProyectoSelectorRechazada: false,
      proyectoSelected: null,
      iaRechazada: true,
      deleteEnabled: false,
      deleteEnabledRechazada: false,
      idProyectoInput: 0,
      proyectos: [],
      proyecto0: {},
      calendario: null,
      fechas: [],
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
    saveIA() {
      gestionarAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'))
    },
    saveIARechazada() {
      mostrarSolicitudConfirmarOperacion('warning',this.$t('tSendIA'),this.$t('lSendIA'),
          this.$t('bCancel').toUpperCase(),this.$t('bSend').toUpperCase()).then((result) => {
        if (result.isConfirmed) {

        } else if (result.isDismissed) {
          console.log("Dismissed")
        }
      })
    },
    setIdProyectoInput(id) {
      this.idProyectoInput = id
    },
    setProjectTextField(item) {
      proyectoService.retrieveProjectInfo(item.idProyecto).then((result) => {
        if (result.data) {
          console.log(result.data)
          let date = new Date()
          let dateString = date.getFullYear() + "-" + date.getMonth()+1 + "-" + date.getDate()
          if ((result.data.proyecto.fechaGarantia === null && result.data.proyecto.fechaFin >= dateString) ||
              result.data.proyecto.fechaGarantia >= dateString) {
            proyectoService.retrieveProjectInfo(result.data.proyecto.idProyecto).then((result) => {
              result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo
              result.data.proyecto.actividad = this.proyecto0.activities[2]
              result.data.proyecto.activities = [this.proyecto0.activities[2]]
              if (result.data.proyecto.idCiaRT === this.user[0].idCiaEmpleado) {
                result.data.proyecto.validada = true
                this.rows.splice(this.rows.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, false))
              } else if (result.data.proyecto.equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
              {
                result.data.proyecto.validada = false
                this.rows.splice(this.rows.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, false))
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
          console.log(result.data)
          let date = new Date()
          let dateString = date.getFullYear() + "-" + date.getMonth()+1 + "-" + date.getDate()
          if ((result.data.proyecto.fechaGarantia === null && result.data.proyecto.fechaFin >= dateString) ||
              result.data.proyecto.fechaGarantia >= dateString) {
            proyectoService.retrieveProjectInfo(result.data.proyecto.idProyecto).then((result) => {
              result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo
              result.data.proyecto.actividad = this.proyecto0.activities[2]
              result.data.proyecto.activities = [this.proyecto0.activities[2]]
              if (result.data.proyecto.idCiaRT === this.user[0].idCiaEmpleado) {
                result.data.proyecto.validada = true
                this.rowsRechazada.splice(this.rowsRechazada.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, false))
              } else if (result.data.proyecto.equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
              {
                result.data.proyecto.validada = false
                this.rowsRechazada.splice(this.rowsRechazada.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, false))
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
    addDefaultDayTime(item, horasDefault) {
      let horas = []
      let colores = []
      this.calendario.data.forEach(element => {
        let index = this.fechas.indexOf(element.fechaCalendario)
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
      if (horasDefault) {
        item.L = horas[0]
        item.M = horas[1]
        item.X = horas[2]
        item.J = horas[3]
        item.V = horas[4]
      }
      else {
        item.L = 0
        item.M = 0
        item.X = 0
        item.J = 0
        item.V = 0
      }
      item.lClass=colores[0]
      item.mClass=colores[1]
      item.xClass=colores[2]
      item.jClass=colores[3]
      item.vClass=colores[4]
      item.sClass="input-number rounded"
      item.S = 0
      item.dClass="input-number rounded"
      item.D = 0
      this.sumaFila(item)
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
            item[0].validada = true
            this.rows.splice(this.rows.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0],false))
          } else if (item[0].equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
          {
            item[0].validada = false
            this.rows.splice(this.rows.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0], false))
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
            item[0].validada = true
            this.rowsRechazada.splice(this.rowsRechazada.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0], false))
          } else if (item[0].equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
          {
            item[0].validada = false
            this.rowsRechazada.splice(this.rowsRechazada.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0], false))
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
      this.rows.splice(this.rows.indexOf(item)+1,0,this.addDefaultDayTime({...this.proyecto0}, false))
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
      this.rowsRechazada.splice(this.rowsRechazada.indexOf(item)+1,0,this.addDefaultDayTime({...this.proyecto0}, false))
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
      this.sumaFila(item)
      this.$forceUpdate()
    },
    onlyForCurrency ($event,item) {
      // console.log($event.keyCode); //keyCodes value
      let keyCode = ($event.keyCode ? $event.keyCode : $event.which);

      // only allow number and one dot
      if ((keyCode < 48 || keyCode > 57) && (keyCode !== 46 || item.indexOf('.') != -1)) { // 46 is dot
        $event.preventDefault();
      }

      // restrict to 2 decimal places
      if(item!=null && item.indexOf(".")>-1 && (item.split('.')[1].length > 1)){
        $event.preventDefault();
      }

      if(item > 24) {
        $event.preventDefault();
      }
    },
    sumaFila (item) {
      let total = (parseFloat(item.L) || 0) + (parseFloat(item.M) || 0) + (parseFloat(item.X) || 0) + (parseFloat(item.J) || 0) + (parseFloat(item.V) || 0) + (parseFloat(item.S) || 0) + (parseFloat(item.D) || 0)
      this.isCompleted(total, item.horasSemanales)
      item.sumaFila = total
      this.$forceUpdate();
    },
    isCompleted (total, horasSemanales) {
      if (horasSemanales <= total) {
        this.estadoIA = 'Completado'
      } else {
        this.estadoIA = 'Pendiente'
      }
    }
  },
  mounted() {
    Date.prototype.GetDaysOfWeek = function() {
      let fechas = []
      fechas[0] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) )).toISOString().substring(0,10)
      fechas[1] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 1)).toISOString().substring(0,10)
      fechas[2] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 2)).toISOString().substring(0,10)
      fechas[3] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 3)).toISOString().substring(0,10)
      fechas[4] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 4)).toISOString().substring(0,10)
      fechas[5] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 4)).toISOString().substring(0,10)
      fechas[6] = new Date(this.setDate(this.getDate() - this.getDay()+ (this.getDay() == 0 ? -6:1) + 4)).toISOString().substring(0,10)
      return fechas
    }
    let fecha = new Date()
    empleadosService.getUserLoggedIn().then((user) => {
      this.user.push(user.data)
      proyectoService.retrieveProjectInfo(0).then((result) => {
        tipoActividadService.retrieveActivities(true).then((resultActivities) => {
          calendarioService.getCalendarByOfficeAndYear(user.data.idOficina, fecha.getFullYear()).then((resultCalendario) => {
            result.data.proyecto.activities = resultActivities.data
            this.calendario = resultCalendario
            this.proyecto0 = result.data.proyecto
            this.fechas = fecha.GetDaysOfWeek()
            this.rows.push(this.addDefaultDayTime({...result.data.proyecto}, true))
            this.rowsRechazada.push(this.addDefaultDayTime({...result.data.proyecto}, true))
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

</style>
