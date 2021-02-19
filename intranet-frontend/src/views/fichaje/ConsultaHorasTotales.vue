<template>
  <div>
    <div>
      <div class="mt-5 pl-5" v-if=this.pageTitle>
        <h1>{{this.pageTitle}}</h1>
      </div>
      <v-form ref="form" lazy-validation v-model="validFechas">
        <v-card class="ma-5 card-consultas" tile elevation="4">
          <v-row>
            <!-- Poner fecha de inicio -->
            <v-col
                cols="6"
                md="2">
              <v-dialog
                  ref="dialogMesInicio"
                  v-model="modalInit"
                  :return-value.sync="fechaInicio"
                  persistent
                  width="290px"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaInicio"
                      :rules="[rules.val.required, rules.val.notAfterCurrentDate, rules.val.notAfterOtherDate(fechaInicio + '-01', fechaFin + '-01')]"
                      append-icon="mdi-calendar-month"
                      :label="$t('lStartDate')"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-if="modalInit"
                    v-model="fechaInicio"
                    full-width
                    type="month"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalInit = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.dialogMesInicio.save(fechaInicio)">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-dialog>
            </v-col>

            <!-- Fecha final -->
            <v-col
                cols="6"
                md="2">
              <v-dialog
                  ref="dialogMesFin"
                  v-model="modalFin"
                  :return-value.sync="fechaFin"
                  persistent
                  width="290px"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaFin"
                      :rules="[rules.val.required]"
                      append-icon="mdi-calendar-month-outline"
                      :label="$t('lEndDate')"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-if="modalFin"
                    v-model="fechaFin"
                    full-width
                    type="month"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalFin = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.dialogMesFin.save(fechaFin)">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-dialog>
            </v-col>

            <!-- Text-field to search an employee -->
            <v-col
                cols="12"
                md="4"
            >
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('tSelectEmployee')"
                  type="text"
                  :rules="[rules.val.required]"
                  readonly
                  append-icon="mdi-briefcase-search"
                  @click="dialogEmpleadoSelector = true"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                  :empleadoSelected.sync="selectedEmpleados"
                  :singleSelection="false"
                  @cancel="dialogEmpleadoSelector = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              />
            </v-col>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <!-- Botones de buscar y exportar-->
            <v-col
                cols="6"
                md="1">
              <v-btn
                  @click="searchHorasTotales"
                  color="primary"
                  class="btns-fichajes"
                  :disabled="selectedIds.length === 0 || !validFechas"
              >{{$t('bSearch')}}</v-btn>
            </v-col>
            <v-col
                cols="6"
                md="1">
              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn
                      :loading="loadingExcel"

                      @click="exportHorasTotales"
                      v-bind="attrs"
                      v-on="on"
                      color="success"
                      class="btns-fichajes"
                      :disabled="selectedIds.length === 0 || !validFechas"
                  ><v-icon>mdi-microsoft-excel</v-icon></v-btn>
                </template>
                <span>{{$t('ttExcelExport')}}</span>
              </v-tooltip>
            </v-col>
          </v-row>
        </v-card>
      </v-form>
    </div>

    <v-card v-model="employeesSelected" style="margin: 20px;">
      <!-- V-Tabs para mostrar las horas -->
      <v-tabs v-if="employeesSelected" v-model="tab">
        <v-tab
            v-for="emp in selectedEmpleados"
            :key="emp.idCiaEmpleado">
          {{emp.idCiaEmpleado}} - {{emp.nombre + ' ' + emp.primerApellido + ' ' + emp.segundoApellido}}
        </v-tab>
      </v-tabs>
      <v-tabs-items v-model="tab">
        <v-tab-item
            v-for="item in empleadosFichajesMap"
            :key="item.tab"
        >
          <v-simple-table
          class="overflow-x-auto">
            <template v-slot:default>
              <thead>
                <tr>
                  <th>{{$t('lTotalTime')}}</th>
                  <th v-for="horaTotal in item" :key="horaTotal.tiempoTotal">
                    <span>{{new Date(Date.parse(horaTotal.acFichajesHorasTotalesPK.fechaJornada)).toLocaleDateString()}}</span>
                  </th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>{{horasTotales}}</td>
                  <td v-for="horaTotal in item" :key="horaTotal.tiempoTotal">
                    {{secondsToHms(horaTotal.tiempoTotal)}}
                  </td>
                </tr>
                <tr>
                  <td></td>
                  <td v-for="horaTotal in item" :key="horaTotal.tiempoTotal">
                    {{horaTotal.estado}}
                  </td>
                </tr>
              </tbody>
            </template>
          </v-simple-table>
        </v-tab-item>
      </v-tabs-items>
    </v-card>
  </div>
</template>

<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import validations from "@/mixins/validations";
import {consultasHorasTotales} from "@/services/fichaje/consultasHorasTotales.service";
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name: "ConsultaHorasTotales",

  components: {
    empleadoSelector
  },
  data() {
    return {
      // Validation variable
      validFechas: false,

      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Modals of time
      modalInit: false,
      modalFin: false,

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,

      //Employees selected
      selectedEmpleados: null,

      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules: {
        val: validations
      },

      //Mapa que relaciona empleados on fichajes
      empleadosFichajesMap: null,

      // Boolean to model the v-card
      employeesSelected: false,

      // Objeto que modela las tabulaciones
      tab: null,

      //Headers of the data table
      headers: [
        {text: this.$t('lType'), value: 'acTipoFichaje.nombre', align: 'start'},
        {text: this.$t('lSigningDate'), value: 'horaFichaje', sortable: true},
        {text: this.$t('lOffice'), value: 'acTipoProcedencia.nombre'},
        {text: this.$t('lCard'), value: 'tarjeta'}
      ],

      // String for searching
      search: '',

      // Properties for the footer of the data table
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },

      // Model of the excel loading
      loadingExcel: false,

      horasTotales: 0
    }
  },
  methods: {
    /**
     * Metodo que envia una peticion al back para recoger los metodos de un empleado
     */
    searchHorasTotales(){
      if(this.$refs.form.validate()) {
        consultasHorasTotales.getAllHorasTotalesByIdList(this.selectedIds, Date.parse(this.fechaInicio + '-01'), Date.parse(this.fechaFin + '-01'))
            .then((response) => {
              this.empleadosFichajesMap = response.data
              console.log(this.empleadosFichajesMap)
              this.employeesSelected = true
              //TODO: Crear peticion de actividades gracia entre los dias especificados y pintar la lista de dias
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      }
    },
    /**
     * Metodo que es llamado cuando el selector de empleados devuelve una lista de empleados. Mete la lista en una variable, y sus ids en otra
     * @param empleados los empleados
     */
    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for(let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      console.log(this.selectedEmpleados)
      this.dialogEmpleadoSelector = false
      //debugger

    },

    /**
     * Metodo que envia el mapa de fichajes por empleados que se esta manejando en el front para enviarlo al back y que este devuelve la exportacion a excel
     */
    exportHorasTotales(){
      if(this.$refs.form.validate()) {
        this.loadingExcel = true
        consultasHorasTotales.exportHorasTotalesEmpleados(this.empleadosFichajesMap)
            .then((response) => {
              this.loadingExcel = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'FichajesPorEmpleado.xls');
              document.body.appendChild(link);
              link.click();
            }).catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          this.loadingExcel = false
        })
      }
    },
    /**
     * Metodo que convierte segundos a minutos y horas
     * @param d
     * @returns {string}
     */
    secondsToHms(d) {
      d = Number(d);
      this.horasTotales += d
      let h = Math.floor(d / 3600)
      let m = Math.floor(d % 3600 / 60)
      return h + ' : ' + m
}


  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
  }
}
</script>

<style scoped>
.btns-fichajes{
  margin-top: 16px;
}

.card-consultas{
  padding-right: 20px;
  padding-left: 20px;
}

/*Animation of loading excel*/
@-moz-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@-webkit-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@-o-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>