<template>
  <div>
    <template>
      <div class="ml-4 mt-5">
        <v-row>
          <v-col cols="auto" v-if="this.iaRechazada"><h3>Imputación Actividad Rechazada</h3></v-col>
          <v-col cols="auto" v-if="!this.iaRechazada"><h3>Imputación Actividad</h3></v-col>
        </v-row>
        <v-row>
          <v-col cols="auto"><h3>Período: </h3></v-col>
          <v-col cols="auto" class="pl-0"><label>{{ (this.fechas[0]).split('-')[2] + " " +
          this.monthNames[parseInt((this.fechas[0]).split('-')[1],10)-1] + " - " +
          (this.fechas[6]).split('-')[2] + " " +
          this.monthNames[parseInt((this.fechas[6]).split('-')[1],10)-1]}}</label>
          </v-col>
          <div class="row">
            <v-col cols="auto" class="ml-4"><h3>Estado: </h3></v-col>
            <v-col cols="auto" class="pl-0 pr-5"><label width="87">{{ this.selectedIA.estadoImputacion.nombre }}</label></v-col>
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
      <v-data-table class="form"
                      :headers="headersSemanal"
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
      <v-spacer></v-spacer>
      <v-row v-if="this.iaRechazada">
        <v-col cols="auto" class="ml-4 green--text font-weight-bold">Imputación validada</v-col>
        <v-col cols="auto" class="ml-4 red--text font-weight-bold">Imputación rechazada</v-col>
        <v-col cols="auto" class="ml-4 font-weight-bold">Imputación completada</v-col>
      </v-row>
      <v-row v-if="this.iaRechazada">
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
            @click="saveIA()">{{this.$t('bSend')}}</v-btn>
      </v-card-title>
    </template>
    <proyectoSelector
        :dialogProyectoSelector.sync="dialogProyectoSelector"
        :proyectoSelected.sync="proyectoSelected"
        :singleSelection="true"
        @cancel="dialogProyectoSelector = false;"
        @save="saveProyectoSelector"
        class="elevation-2"
    />
  </div>
</template>
<script>
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {proyectoService} from "@/services/proyectos/proyecto.service";
import {gestionarAvisos, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import {tipoActividadService} from "@/services/mantenimiento/tipoActividades.service";
import {calendarioService} from "@/services/mantenimiento/calendario.service";
import proyectoSelector from "@/components/ProyectoSelector";

export default{
  components: {
    proyectoSelector
  },
  data(){
    return{
      name: 'ImputacionesActividad',

      headersSemanal: [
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
      dialogProyectoSelector: false,
      proyectoSelected: null,
      iaRechazada: false,
      deleteEnabled: false,
      idProyectoInput: 0,
      proyectos: [],
      proyecto0: {},
      calendario: null,
      fechas: [],
      lTotal: 0,
      mTotal: 0,
      xTotal: 0,
      jTotal: 0,
      vTotal: 0,
      sTotal: 0,
      dTotal: 0,
      tTotal: 0,
      monthNames: ["enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
      ],
      user:[],
      selectedIA: {}
    }
  },
  methods:{
    getUserLoggedIn(){
      empleadosService.getUserLoggedIn().then((user)=>{
        this.user.push(user.data)
      }).catch((error) => {
        console.log(error)
      })
    },
    addRow (item) {
      this.rows.splice(this.rows.indexOf(item)+1,0,this.addDefaultDayTime({...this.proyecto0}, true))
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
    setRowsList() {
      this.filas = this.rows
      this.idProyectoList = []
      this.tipoActividadList = []
      this.idEstadoList = []
      this.LList = []
      this.MList = []
      this.XList = []
      this.JList = []
      this.VList = []
      this.SList = []
      this.DList = []
      this.idImputacionProyectList = []
      this.filas.forEach(row => {
        this.idProyectoList.push(row.idProyecto)
        this.tipoActividadList.push(row.actividad.idTipoActividad)
        if (row.idEstado != 3 && this.periodoImputaciones.idEstadoImputacion === 4) {
          row.idEstado = 5
        }
        this.idEstadoList.push(row.idEstado)
        this.idImputacionProyectList.push(row.idImputacionProyecto)
        this.LList.push(parseFloat(row.L.toString().replace(",",".")))
        this.MList.push(parseFloat(row.M.toString().replace(",",".")))
        this.XList.push(parseFloat(row.X.toString().replace(",",".")))
        this.JList.push(parseFloat(row.J.toString().replace(",",".")))
        this.VList.push(parseFloat(row.V.toString().replace(",",".")))
        this.SList.push(parseFloat(row.S.toString().replace(",",".")))
        this.DList.push(parseFloat(row.D.toString().replace(",",".")))
      })
      this.request = []
      this.request.push(this.idProyectoList)
      this.request.push(this.tipoActividadList)
      this.request.push(this.idEstadoList)
      this.request.push(this.idImputacionProyectList)
      this.request.push(this.LList)
      this.request.push(this.MList)
      this.request.push(this.XList)
      this.request.push(this.JList)
      this.request.push(this.VList)
      this.request.push(this.SList)
      this.request.push(this.DList)
    },
    saveIA() {
      mostrarSolicitudConfirmarOperacion('warning',this.$t('tSendIA'),this.$t('lSendIA'),
          this.$t('bCancel').toUpperCase(),this.$t('bSend').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.setRowsList()
          let idEstado = 2
          if (this.iaRechazada) {
            idEstado = 5
          }
          imputacionesActividadService.saveIA(this.fechas[0], this.fechas[6], this.user[0].idCiaEmpleado, idEstado,
              this.request).then(result => {
            console.log(result)
            gestionarAvisos('success',this.$t('tSaveIA'),this.$t('lSaveIA'))
            this.$router.push('iasPasadas')
          }).catch(error => {
            gestionarAvisos('error',this.$t('e1104'),this.$t('e1105'))
            console.log(error)
          })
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
                this.rows.splice(this.rows.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, true))
              } else if (result.data.proyecto.equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
              {
                result.data.proyecto.idEstado = 2
                this.rows.splice(this.rows.indexOf(item), 1, this.addDefaultDayTime(result.data.proyecto, true))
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
    errorProyectoNotFound(item) {
      gestionarAvisos('error',this.$t('tErrorAlert'),this.$t('El proyecto con el código ' + item.idProyecto + ' no existe o no se encuentra activo'))
      item.idProyecto = this.idProyectoInput
    },
    openProyectoSelector(item) {
      this.proyectoSelected = item
      this.dialogProyectoSelector = true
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
            this.rows.splice(this.rows.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0],true))
          } else if (item[0].equiposTrabajo.some(elem => {return JSON.stringify(elem) === JSON.stringify(this.user[0])}))
          {
            item[0].idEstado = 2
            this.rows.splice(this.rows.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item[0], true))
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
    addTextColor(item) {
      if (item.idEstado === 4) {
        item.textClass = "text-red"
      }
      else if (item.idEstado === 3) {
        item.textClass = "text-green"
      }
      return item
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
    },
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title;
    }
  },
  watch: {
    selectedIA: function(periodoImputaciones) {
      console.log(periodoImputaciones)
      this.periodoImputaciones = periodoImputaciones
      this.iaRechazada = periodoImputaciones.idEstadoImputacion === 4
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
      let fecha = new Date(periodoImputaciones.fechaInicio)
      this.fechas = fecha.GetDaysOfWeek(true)
      this.estadoIA = "Pendiente"
      this.rows = []
      proyectoService.retrieveProjectInfo(0).then((result) => {
        this.proyecto0 = result.data.proyecto
        this.proyecto0.idEstado = 2
        this.proyecto0.actividad = null
        console.log("proyecto0")
        tipoActividadService.retrieveActivities(true).then((resultActivities) => {
          result.data.proyecto.activities = resultActivities.data
          console.log("activities")
          calendarioService.getCalendarByOfficeAndYear(this.user[0].idOficina, fecha.getFullYear()).then((resultCalendario) => {
            this.calendario = resultCalendario
            this.proyecto0 = this.addDefaultDayTime(this.proyecto0)
            console.log("calendario")
            imputacionesActividadService.getIAPorSemana(periodoImputaciones.fechaInicio, periodoImputaciones.fechaFin, this.user[0].idCiaEmpleado).then(resultIA => {
              console.log(resultIA.data)
              if (resultIA.data.length === 0) {
                this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true))
                this.deleteEnabled = false
              }
              else {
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
                  proyecto.idEstado = ia[0].imputacionProyecto.idEstadoImputacion
                  if (periodoImputaciones.idEstadoImputacion === 4) {
                    proyecto = this.addTextColor(this.addDefaultDayTime(proyecto, true))
                  }
                  else {
                    proyecto = this.addDefaultDayTime(proyecto, true)
                  }
                  proyecto.L = ia[6].horasImputadas.toString().replace(".",",")
                  proyecto.M = ia[5].horasImputadas.toString().replace(".",",")
                  proyecto.X = ia[4].horasImputadas.toString().replace(".",",")
                  proyecto.J = ia[3].horasImputadas.toString().replace(".",",")
                  proyecto.V = ia[2].horasImputadas.toString().replace(".",",")
                  proyecto.S = ia[1].horasImputadas.toString().replace(".",",")
                  proyecto.D = ia[0].horasImputadas.toString().replace(".",",")
                  proyecto.sumaFila = this.sumaFila(proyecto)
                  this.rows.push({...proyecto})
                  if (this.rows.length >= 2) {
                    this.deleteEnabled = true;
                  }
                  this.$forceUpdate()
                })
              }
            }).catch((error) => {
              console.log(error + "1")
              this.rows.push(this.addDefaultDayTime({...this.proyecto0}, true))
            })
          }).catch(error => {
            console.log(error + "2")
          })
        }).catch(error => {
          console.log(error + "3")
        })
      }).catch(error => {
        console.log(error + "4")
      })
    }
  },
  mounted() {
    this.getUserLoggedIn()
    this.selectedIA = this.$route.params
    console.log(this.selectedIA)
  }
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
