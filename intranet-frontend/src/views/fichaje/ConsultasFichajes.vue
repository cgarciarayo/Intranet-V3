<template>
  <div>
    <div>
      <div class="mt-5 pl-5" v-if=this.pageTitle>
        <h1>{{this.pageTitle}}</h1>
      </div>
      <v-form ref="form" lazy-validation v-model="validFechas">
      <v-card class="ma-5 card-consultas" tile elevation="4">
        <v-card-title>
          <v-row>
            <!-- Poner fecha de inicio -->
            <v-col
            cols="6"
            md="2">
              <v-menu
                  class="px-4 ma-4"
                  ref="menuMesInicio"
                  v-model="modalInit"
                  :close-on-content-click="false"
                  :return-value.sync="fechaInicio"
                  transition="scale-transition"
                  offset-y
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaInicio"
                      :rules="[rules.val.required]"
                      append-icon="mdi-calendar-month"
                      :label="$t('lInitialMonth')"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-if="modalInit"
                    v-model="fechaInicio"
                    :max="fechaFin"
                    width="300"
                    type="month"
                    locale="es-ES"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalInit = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.menuMesInicio.save(fechaInicio)">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Fecha final -->
            <v-col
                cols="6"
                md="2">
              <v-menu
                  ref="menuMesFin"
                  v-model="modalFin"
                  :close-on-content-click="false"
                  :return-value.sync="fechaFin"
                  transition="scale-transition"
                  offset-y
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaFin"
                      :rules="[rules.val.required]"
                      append-icon="mdi-calendar-month-outline"
                      :label="$t('lFinalMonth')"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-if="modalFin"
                    v-model="fechaFin"
                    :min="fechaInicio"
                    width="300"
                    type="month"
                    locale="es-ES"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalFin = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.menuMesFin.save(fechaFin)">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Text-field to search an employee -->
            <v-col
              cols="12"
              md="4"
              >
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('tSelectEmployee')"
                  :rules="rules.maxlength10Inclusive"
                  type="text"

                  readonly
                  append-icon="mdi-magnify"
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
          </v-row>
          <!-- Botones de buscar y exportar-->
          <v-btn
              class="px-3 ma-3"
              right
              @click="searchFichajes"
              color="primary"
              :disabled="!selectedEmpleados || selectedEmpleados.length>10 || !fechaFin || !fechaInicio"
          >{{$t('bSearch')}}</v-btn>
          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                  class="px-3 ma-3"
                  right
                  :loading="loadingExcel"
                  @click="exportFichajes"
                  v-bind="attrs"
                  v-on="on"
                  color="primary"
                  :disabled="!fechaFin || !fechaInicio"
              >{{$t('bExport')}}</v-btn>
            </template>
            <span>{{$t('ttExcelExport')}}</span>
          </v-tooltip>
        </v-card-title>

      </v-card>
      </v-form>
    </div>

    <v-card v-model="employeesSelected" style="margin: 20px;">

      <v-tabs v-if="employeesSelected" v-model="tab">
        <v-tab
          v-for="emp in selectedEmpleadosTab"
          :key="emp.idCiaEmpleado">
          {{emp.idCiaEmpleado}} - {{emp.nombre + ' ' + emp.primerApellido + ' ' + emp.segundoApellido}}
          <v-divider></v-divider>
          <!--botón para eliminar el empleado de la selección-->
          <v-btn
              icon
              small
              plain
              @click="removeEmpleado(emp)"
          >
            <v-icon>mdi-close</v-icon>
          </v-btn>
        </v-tab>
      </v-tabs>
      <v-tabs-items v-model="tab">
        <v-tab-item
        v-for="item in empleadosFichajesMap"
        :key="item.tab"
        >
          <v-card tile elevation="4">
            <v-card-title>
              <v-text-field
                  v-model="search"
                  class="mr-6"
                  append-icon="mdi-magnify"
                  :label="$t('lFilterSigning')"
                  single-line
                  hide-details
              ></v-text-field>
            </v-card-title>

          <!-- Tabla que mostrara las horas-->
          <v-data-table
          :headers="headers"
          :items="item"
          :search="search"
          :footer-props="footerProps">

            <!-- Template of the date-->
            <template v-slot:[`item.horaFichaje`]="{item}">
              {{
                new Date(Date.parse(item.horaFichaje)).toLocaleDateString()
              }}
            </template>
            <!-- Template of the footer-->
            <template v-slot:[`footer.page-text`]="props">
              {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
            </template>
          </v-data-table>
          </v-card>
        </v-tab-item>
      </v-tabs-items>
    </v-card>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import empleadoSelector from "@/components/EmpleadoSelector";
import {consultasFichajes} from '@/services/fichaje/consultasFichajes.service'
import {gestionarErrores} from "@/mixins/gestionAvisos";
import {empleadosService} from '@/services/mantenimiento/empleados.service.js'
export default {
  name: "ConsultasFichajes",
  components: {
    empleadoSelector
  },
  data(){
    return {

      // Pagination
      pageOptions: {
        page:1,
        itemsPerPage:10,
        totalItems:0,
        sortBy:['idCliente'],
        sortDesc:[false],
        sorting: 'idCliente' + ',' + 'asc'

      },
      empleados : [],

      list: [],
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

      //Employees to be shown in the tabs
      selectedEmpleadosTab: null,

      //Employees selected in the component of selecting employees
      selectedEmpleados: null,


      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules:{
        val: validations,
        maxlength10Inclusive: [val => (val.length <= 59) || 'Máximo 10 empleados',]
      },

      //Map of the relations between the clocks of an employee and its id
      empleadosFichajesMap: [],

      // Boolean to model the v-card
      employeesSelected: false,

      // Object to model tabs
      tab: null,

      //Headers of the data table
      headers: [
        {text: this.$t('lType'), value: 'acTipoFichaje.nombre', align: 'start'},
        {text: this.$t('lSigningDate'), value: 'horaFichaje', sortable: true, filterable:false},
        {text: this.$t('lProcedence'), value: 'acTipoProcedencia.nombre'},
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
    }
  },
  methods: {
    searchFichajes(){
      this.empleadosFichajesMap = []

      if(this.selectedIds.length===0){
        empleadosService.getAllEmployees(true, 'empleadoSelector')
            .then((response) => {
              for (let emp of response.data){
                this.empleados.push(emp)
              }
            })
            .catch((error) => {
              console.log(error)
            })
        this.saveEmpleadoSelector(this.empleados)
      }

      if(this.$refs.form.validate()) {
        consultasFichajes.getAllFichajesByIdList(this.selectedIds.toString(),this.fechaInicio + '-01',this.fechaFin + '-01')
            .then((response) => {
              this.empleadosFichajesMap = response.data
              this.selectedEmpleadosTab=this.selectedEmpleados
              this.employeesSelected = true
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      }
    },

    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleadosTab = null
      this.empleadosFichajesMap = null
      this.selectedEmpleados = empleados
      for(let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
        console.log(this.selectedIds)
      }
      this.dialogEmpleadoSelector = false
    },

    exportFichajes(){
      this.empleadosFichajesMap = []
      debugger
      if(this.$refs.form.validate()) {
        consultasFichajes.getAllFichajesByIdList(this.selectedIds.toString(),this.fechaInicio + '-01',this.fechaFin + '-01')
            .then((response) => {
              this.empleadosFichajesMap = response.data
              this.employeesSelected = true
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })

        this.loadingExcel = true

        consultasFichajes.exportFichajesEmpleados(this.empleadosFichajesMap)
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
    removeEmpleado(empleado){
      let i = this.selectedIds.indexOf( empleado.idCiaEmpleado )
      let j = this.selectedEmpleados.indexOf( empleado );

      if ( i !== -1 ) {
        this.selectedIds.splice( i, 1 );
        this.searchFichajes();
      }
      if ( j !== -1 ) {
        this.selectedEmpleados.splice( j, 1 );
      }

    },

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

.v-menu__content{
  max-width: 30%;
}
</style>