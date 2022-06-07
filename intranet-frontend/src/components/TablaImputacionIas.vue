<template>
  <div>
    <v-data-table class="form" :headers="headers" :items="rows" hide-default-footer :single-select="false" item-key="idProyecto" show-select
                  v-model="rowsToDelete" :class="{headerTablaDark: isDark, headerTablaLight: !isDark}"
                  @item-selected="deleteRows()">
      <template v-slot:[`item.idProyecto`]="{ item }">
        <v-text-field v-model="item.idProyecto"
                      solo  flat background-color="transparent" value="0" readonly color="blue"
                      class="text-field-class inputCode" append-icon="mdi-pencil" @click:append="openProyectoSelector(item)">
        </v-text-field>
      </template>
      <template v-slot:[`item.nombre`]="{ item }">
        <p class="inputActivity">{{item.nombre}}</p>
      </template>
      <template v-slot:[`item.actividad`]="{ item }">
        <v-select
            solo  flat background-color="transparent"
            v-model="item.actividad"
            :items="item.activities"
            :item-disabled="activitiesDisabled"
            item-text="nombre"
            return-object class="inputActivity"
            :label="$t('lActivity')"
            autowidth  :menu-props="{ bottom: true, offsetY: true }"
            :error="item.actividadNull"
            @change="item.actividadNull = false"
        ></v-select>
      </template>
      <template v-slot:[`item.dias`]="{ item }">
          <v-data-table :headers="subheaders" :items="item" hide-default-footer hide-default-header>
            <template v-slot:[`item.L`]="{ item }">
              <v-subheader>Lunes</v-subheader>
              <v-text-field  suffix="h" v-model="item.L" min="0" dense solo flat background-color="transparent" class="inputHours"
                             @input="sumaFila(item)" @blur="valueOr0(item)">
              </v-text-field>
            </template>
            <template v-slot:[`item.M`]="{ item }">
              <v-subheader>Martes</v-subheader>
              <v-text-field @input="sumaFila(item)" @blur="valueOr0(item)"
                            v-model="item.M" suffix="h" :class="item.mClass" min="0"  class="mx-5 inputHours"
                            dense solo flat background-color="transparent">
              </v-text-field>
            </template>
            <template v-slot:[`item.X`]="{ item }">
              <v-subheader>Miércoles</v-subheader>
              <v-text-field
                  @input="sumaFila(item)"
                  @focus="$event.target.select()"
                  @keypress="onlyForCurrency($event, item.X)"
                  @blur="valueOr0(item)"
                  v-model="item.X" suffix="h"
                  :class="item.xClass"
                  min="0" class="mx-5 inputHours"
                  dense solo flat background-color="transparent"
                  value="0"

              >
              </v-text-field>
            </template>
            <template v-slot:[`item.J`]="{ item }">
              <v-subheader>Jueves</v-subheader>
              <v-text-field
                  @input="sumaFila(item)"
                  @focus="$event.target.select()"
                  @keypress="onlyForCurrency($event, item.J)"
                  @blur="valueOr0(item)"
                  v-model="item.J" suffix="h"
                  :class="item.jClass"
                  min="0" class="mx-5 inputHours"
                  dense solo flat background-color="transparent"
                  value="0"
                  align="center"
              >
              </v-text-field>
            </template>
            <template v-slot:[`item.V`]="{ item }">
              <v-subheader>Viernes</v-subheader>
              <v-text-field
                  @input="sumaFila(item)"
                  @focus="$event.target.select()"
                  @keypress="onlyForCurrency($event, item.V)"
                  @blur="valueOr0(item)"
                  v-model="item.V" suffix="h"
                  :class="item.vClass"
                  min="0"  class="mx-5 inputHours"
                  dense solo flat background-color="transparent"
                  value="0"
                  align="center"
              >
              </v-text-field>
            </template>
            <template v-slot:[`item.S`]="{ item }">
              <v-subheader>Sábado</v-subheader>
              <v-text-field
                  @input="sumaFila(item)"
                  @focus="$event.target.select()"
                  @keypress="onlyForCurrency($event, item.S)"
                  @blur="valueOr0(item)"
                  v-model="item.S" suffix="h"
                  :class="item.sClass"
                  min="0"  class="mx-5 inputHours"
                  dense solo flat background-color="transparent"
                  value="0"
                  align="center"
              >
              </v-text-field>
            </template>
            <template v-slot:[`item.D`]="{ item }">
              <v-subheader>Domingo</v-subheader>
              <v-text-field
                  @input="sumaFila(item)"
                  @focus="$event.target.select()"
                  @keypress="onlyForCurrency($event, item.D)"
                  @blur="valueOr0(item)"
                  v-model="item.D" suffix="h"
                  :class="item.dClass" class="mx-5 inputHours"
                  min="0" dense solo flat background-color="transparent"
                  value="0">
              </v-text-field>
            </template>
            <template v-slot:[`item.total`]="{ item }">
              <v-subheader>TOTAL</v-subheader>
              <p v-if="item.sumaFila != 0">{{item.sumaFila}} h</p>
              <p v-else>--</p>
            </template>
          </v-data-table>
      </template>
      <template v-slot:[`header.dias`]="{header}">
        <v-row>
          <span> {{header.text}} </span><span style="color: #2874A6;padding-left: 5px"> ({{periodo[0].split('-').reverse().join('.')}}/{{periodo[6].split('-').reverse().join('.')}})</span>
        </v-row>

      </template>
    </v-data-table>
    <proyecto-selector
        :dialogProyectoSelector="dialogProyectoSelector"
        :proyectoSelected="proyectoSelected"
        :singleSelection="true"
        @cancel="dialogProyectoSelector = false;"
        @save="saveProyectoSelector"
        class="elevation-2"
        :dialog-proyecto-selector="dialogProyectoSelector"
    />
  </div>

</template>

<script>
import {proyectoService} from "@/services/proyectos/proyecto.service";
import {gestionarAvisos} from "@/mixins/gestionAvisos";
import proyectoSelector from "@/components/ProyectoSelector";


export default {
  name: "TablaImputacionIas.vue",
  components:{proyectoSelector},
  props:{
    headers:{type:Object,required:true},
    rows:{type:Object,required:true},
    proyectos:{type:Object},
    periodo:{type:Object}
  },
  data() {
    return{
      proyectoSelected:'',
      imputationSelected:'',
      dayrows:[],
      item:[],
      weekrows:[],
      idProyectoInput:'',
      dialogProyectoSelector:false,
      deleteEnabled: false,
      subheaders: [
        { text: this.$t('hDays.Monday'), value: 'L', sortable: false, width: '1%', align: 'center' },
        { text: 'M', value: 'M', sortable: false, width: '%', align: 'center' },
        { text: 'X', value: 'X', sortable: false, width: '%', align: 'center' },
        { text: 'J', value: 'J', sortable: false, width: '%', align: 'center' },
        { text: 'V', value: 'V', sortable: false, width: '%', align: 'center' },
        { text: 'S', value: 'S', sortable: false, width: '%', align: 'center' },
        { text: 'D', value: 'D', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hTotal'), value: 'total', sortable: false, width: '%', align: 'center' },
      ],
      elements: [],
      rowsToDelete:[]
    }
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
  },
  methods: {
    //Selectores de proyectos
    setIdProyectoInput(id) {
      this.idProyectoInput = id
    },
    saveProyectoSelector(item) {
      this.dialogProyectoSelector = false
      proyectoService.retrieveProjectInfoIA(item.idProyecto).then((result) => {
        if (result.data.idProyecto === 0) {
          item.actividad = null
          item.activities = this.proyecto0.activities
        }
        else {
          item.actividad = this.proyecto0.activities[2]
          item.activities = [this.proyecto0.activities[2]]
        }
        if (result.data.idCiaRT === this.user.idCiaEmpleado) {
          item.idEstado = 3
        } else {
          item.idEstado = 2
        }
        this.rows.splice(this.rows.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(item, true, true))
      }).catch(error => {
        console.log(error)
        gestionarAvisos('error',this.$t('e1101'),this.$t('e1103'))
      })
    },
    setProjectTextField(item) {
      console.log(item.idProyecto)
      if (item.idProyecto.toString() === "0") {
        this.rows.splice(
            this.rows.indexOf(item),
            1,
            this.addDefaultDayTime({...this.proyecto0}, true, true)
        );
        return
      }
      proyectoService.retrieveProjectInfo(item.idProyecto).then(
          (result) => {
            if (result.data) {
              result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo;
              result.data.proyecto.actividad = this.proyecto0.activities[2];
              result.data.proyecto.activities = [this.proyecto0.activities[2]];
              if (result.data.proyecto.idCiaRT === this.user.idCiaEmpleado) {
                result.data.proyecto.idEstado = 3;
              } else {
                result.data.proyecto.idEstado = 2;
              }
              this.rows.splice(
                  this.rows.indexOf(item),
                  1,
                  this.addDefaultDayTime(result.data.proyecto, true, true)
              );
              this.dialogProyectoSelector = false;
            } else {
              result.data.proyecto.idEstado = 2
              item.idProyecto = this.idProyectoInput
            }
            this.dialogProyectoSelector = false
          }, (reason) => {
            console.log(reason)
            gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('tErrorProject') + item.idProyecto + this.$t('tErrordoesNotExistOrNotFound'))
            item.idProyecto = this.idProyectoInput
          })
    },
    openProyectoSelector(item) {
      this.proyectoSelected = item
      this.dialogProyectoSelector = true
    },
    activitiesDisabled(item) {
      return item.idTipoActividad === 1 || item.idTipoActividad === 2 || item.idTipoActividad === 13
    },

    //suma la fila
    sumaFila(item) {
      item.sumaFila = (parseFloat(item.L.toString().replace(",", ".")) || 0) + (parseFloat(item.M.toString().replace(",", ".")) || 0) + (parseFloat(item.X.toString().replace(",", ".")) || 0) + (parseFloat(item.J.toString().replace(",", ".")) || 0) + (parseFloat(item.V.toString().replace(",", ".")) || 0) + (parseFloat(item.S.toString().replace(",", ".")) || 0) + (parseFloat(item.D.toString().replace(",", ".")) || 0)
      item.sumaFila = (+Number(item.sumaFila).toFixed(2)).toString().replace(".", ",")
      console.log('prueba' +item.index + 'union' + this.rows.indexOf(item))
        this.rows[item.index].L=item.L
        this.rows[this.rows.indexOf(item)].M=item.M
        this.rows[this.rows.indexOf(item)].X=item.X
        this.rows[this.rows.indexOf(item)].J=item.J
        this.rows[this.rows.indexOf(item)].V=item.V
        this.rows[this.rows.indexOf(item)].S=item.S
        this.rows[this.rows.indexOf(item)].D=item.D

      this.$forceUpdate();
      return item.sumaFila
    },
    //borra fila
    deleteRows(){
      console.log('delete' +this.rowsToDelete)
      this.$emit('deleteRows',this.rowsToDelete)
    },
    onlyForCurrency($event, item) {
      let keyCode = ($event.keyCode ? $event.keyCode : $event.which);

      // 44 coma
      // 46 punto
      if ((keyCode < 48 || keyCode > 57) && ((keyCode !== 44 && keyCode !== 46) || item.indexOf(',') !== -1 || item.indexOf('.') !== -1)) {
        $event.preventDefault();
      }

      if (item != null && ((item.indexOf(",") > -1 && (item.split(',')[1].length > 1)) ||
          (item.indexOf(".") > -1 && (item.split('.')[1].length > 1)))) {
        $event.preventDefault();
      }

      if (parseFloat(item + $event.key) > 99) {
        $event.preventDefault();
      }
    },
    valueOr0(item) {
      item.L = item.L || 0
      if (item.L > 24) item.L = 24
      item.M = item.M || 0
      if (item.M > 24) item.M = 24
      item.X = item.X || 0
      if (item.X > 24) item.X = 24
      item.J = item.J || 0
      if (item.J > 24) item.J = 24
      item.V = item.V || 0
      if (item.V > 24) item.V = 24
      item.S = item.S || 0
      if (item.S > 24) item.S = 24
      item.D = item.D || 0
      if (item.D > 24) item.D = 24
      this.sumaFila(item)
      this.$forceUpdate()
    },

    colorL(items) {
      let suma = parseFloat(this.sumaColumnaL(items).toString().replace(",", "."))
      if (suma > 24) {
        return "error"
      } else {
        return "primary"
      }
    },
    sumaColumnaL(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.L.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    sumaColumnaM(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.M.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    colorM(items) {
      let suma = parseFloat(this.sumaColumnaM(items).toString().replace(",", "."))
      if (suma > 24) {
        return "error"
      } else {
        return "primary"
      }
    },
    sumaColumnaX(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.X.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    colorX(items) {
      let suma = parseFloat(this.sumaColumnaX(items).toString().replace(",", "."))
      if (suma > 24) {
        return "error"
      } else {
        return "primary"
      }
    },
    sumaColumnaJ(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.J.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    colorJ(items) {
      let suma = parseFloat(this.sumaColumnaJ(items).toString().replace(",", "."))
      if (suma > 24) {
        return "error"
      } else {
        return "primary"
      }
    },
    sumaColumnaV(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.V.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    colorV(items) {
      let suma = parseFloat(this.sumaColumnaV(items).toString().replace(",", "."))
      if (suma > 24) {
        return "error"
      } else {
        return "primary"
      }
    },
    sumaColumnaS(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.S.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    colorS(items) {
      let suma = parseFloat(this.sumaColumnaS(items).toString().replace(",", "."))
      if (suma > 24) {
        return "error"
      } else {
        return "primary"
      }
    },
    sumaColumnaD(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.D.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    colorD(items) {
      let suma = parseFloat(this.sumaColumnaD(items).toString().replace(",", "."))
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    sumaColumnaT(items) {
      let suma = 0
      items.forEach(item => {
        suma += parseFloat(item.sumaFila.toString().replace(",", ".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".", ",")
    },
    addDefaultDayTime(item, horasDefault, actual) {
      let horas = []
      let colores = []
      let fechas = []
      if (actual) {fechas = this.fechasActual}
      else {fechas = this.fechasAnterior}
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
      return item
    },
  },
  mounted() {
    let aux={L:0,M:0,X:0,J:0,V:0,S:0,D:0}
    for(let i in this.rows){
      console.log(i)
      aux.L =this.rows[i].L
      aux.M = this.rows[i].M
      aux.X = this.rows[i].X
      aux.J =this.rows[i].J
      aux.V = this.rows[i].V
      aux.S = this.rows[i].S
      aux.D = this.rows[i].D
      this.elements.push(aux)
      this.rows[i].dias=this.elements
      console.log(this.elements)
      this.elements=[]

    }
  }
}
</script>

<style scoped>
.inputHours{
  max-width: 35px!important;
}
.inputCode{
  max-width: 75px!important;
  padding-top: 20px!important;
}
.inputActivity{
  padding-top: 20px!important;
}

</style>