<template>
  <div>
    <div class="mt-5 ml-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <v-card class="ma-5" elevation="4" tile>
      <v-form id="productivity-report-form">
        <div class="mx-4 pt-4">
          <v-row>
            <div style="outline-style: auto; color: #7f7f7f" class="row mx-3">
              <v-col >
                <v-text-field
                    label="Fecha Inicio"
                    v-model="fechaInicio"
                    :max="fechaFin"
                    type="month"
                    @change="toggleActiveFilters"
                    :rules="[rules.required]"
                >
                </v-text-field>
              </v-col>
              <v-col>
                <v-text-field
                    label="Fecha Fin"
                    v-model="fechaFin"
                    :min="fechaInicio"
                    type="month"
                    @change="toggleActiveFilters"
                    :rules="[rules.required]"
                >
                </v-text-field>
              </v-col>
            </div>
            <v-col>
              <v-checkbox
                  v-model="showActivity"
                  label="Con Actividad"
                  :disabled="!activeFilters">
              </v-checkbox>
            </v-col>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
          </v-row>
          <v-row class="mt-5">
            <v-col>
                <v-text-field
                    label="Empleados"
                    v-model="employeesIdsCiaSelected"
                    :disabled="!activeFilters"
                    append-icon="mdi-magnify"
                    @click:append="assignIdsFromTextField(1)"
                >
                </v-text-field>
            </v-col>
            <v-col>
              <v-text-field
                  label="Proyectos"
                  v-model="projectsIdsSelected"
                  append-icon="mdi-magnify"
                  disabled
                  placeholder="DESACTIVADO - filtro pendiente de refactor"
              >
              </v-text-field>
            </v-col>
            <v-col>
              <v-text-field
                  label="Unidades de Ejecución"
                  v-model="executionUnitsIdsSelected"
                  append-icon="mdi-magnify"
                  @click:append="assignIdsFromTextField(3)"
                  :disabled="!activeFilters"
              ></v-text-field>
            </v-col>
            <v-col>
              <v-text-field
                  label="Actividades"
                  v-model="activitiesIdsSelected"
                  append-icon="mdi-magnify"
                  @click:append="assignIdsFromTextField(4)"
                  :disabled="!showActivity"
              >
              </v-text-field>
            </v-col>
          </v-row>
        </div>
      </v-form>


      <v-dialog
          v-model="employeesFilterDialog"
          persistent
          max-width="1000px"
          hide-overlay>
        <div>
          <v-card>
            <div class="mt-5 pl-5" v-if=this.pageTitle>
              <h1>{{this.pageTitle}}</h1>
            </div>
            <!-- Card con el filtro de búsqueda y el botón de alta -->
            <v-card-title>
              <v-text-field
                  v-model="employeesSearch"
                  class="mr-6"
                  append-icon="mdi-magnify"
                  :label="$t('lFilter')"
                  single-line
                  hide-details
              ></v-text-field>
              <v-spacer></v-spacer>
              <v-spacer></v-spacer>
            </v-card-title>
            <!-- Tabla -->
            <v-data-table
                v-model="employeesSelected"
                :headers="employeesHeaders"
                :items="employees"
                item-key="idCiaEmpleado"
                :search="employeesSearch"
                show-select
                sort-by="idCiaEmpleado"
                :footer-props="footerProps"
            >
              <!-- footer de la tabla-->
              <template v-slot:[`footer.page-text`]="props">
                {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
              </template>
            </v-data-table>
            <v-card-actions>
              <v-spacer></v-spacer>
              <v-btn
                  color="secondary"
                  @click="employeesFilterDialog = false"
              >
                {{ $t('bCancel') }}
              </v-btn>
              <v-btn
                  color="primary"
                  @click="assignIdsFromFilter(1)"
              >
                asignar
              </v-btn>
              <v-spacer></v-spacer>
            </v-card-actions>
          </v-card>
        </div>
      </v-dialog>

      <v-dialog v-model="executionUnitsFilterDialog" persistent max-width="900px">
        <v-card tile>
          <v-card-title>
            <span class="headline">{{$t('tAssignEU')}}</span></v-card-title>
          <v-card-text>
            <v-container>
              <v-row justify="space-between">
                <v-col
                    cols="12"
                    md="6"
                >
                  <v-text-field
                      v-model="executionUnitsSearch"
                      class="mr-6"
                      append-icon="mdi-magnify"
                      :label="$t('lFilterEUCode')"
                      single-line
                      hide-details
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row justify="space-between">
                <v-col
                    cols="12"
                    md="12"
                >
                  <v-data-table
                      v-model="executionUnitsSelected"
                      fixed-header
                      disable-pagination
                      :headers="executionUnitsHeaders"
                      height="400px"
                      :hide-default-footer="true"
                      :items="executionUnits"
                      item-key="idUnidadEjecucion"
                      :search="executionUnitsSearch"
                      :loading="this.executionUnits.length === 0"
                      :loading-text="$t('lLoading')"
                      show-select
                      :single-select=false
                      sort-by="idUnidadEjecucion"
                  ></v-data-table>
                </v-col>
              </v-row>
            </v-container>
          </v-card-text>

          <v-card-actions>
            <v-spacer></v-spacer>
            <v-btn color="secondary" @click="executionUnitsFilterDialog = false;">{{ $t('bCancel') }}</v-btn>
            <v-btn color="primary" @click="assignIdsFromFilter(3)">Asignar</v-btn>
            <v-spacer></v-spacer>
          </v-card-actions>
        </v-card>
      </v-dialog>

      <v-dialog v-model="activitiesFilterDialog" persistent max-width="900px">
        <v-card tile>
          <v-card-title>
            <span class="headline">{{$t('tAssignEU')}}</span></v-card-title>
          <v-card-text>
            <v-container>
              <v-row justify="space-between">
                <v-col
                    cols="12"
                    md="6"
                >
                  <v-text-field
                      v-model="activitiesSearch"
                      class="mr-6"
                      append-icon="mdi-magnify"
                      :label="$t('lFilterEUCode')"
                      single-line
                      hide-details
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row justify="space-between">
                <v-col
                    cols="12"
                    md="12"
                >
                  <v-data-table
                      v-model="activitiesSelected"
                      fixed-header
                      disable-pagination
                      :headers="activitiesHeaders"
                      height="400px"
                      :hide-default-footer="true"
                      :items="activities"
                      item-key="idTipoActividad"
                      :search="activitiesSearch"
                      :loading="this.activities.length === 0"
                      :loading-text="$t('lLoading')"
                      show-select
                      :single-select=false
                      sort-by="idTipoActividad"
                  ></v-data-table>
                </v-col>
              </v-row>
            </v-container>
          </v-card-text>

          <v-card-actions>
            <v-spacer></v-spacer>
            <v-btn color="secondary" @click="activitiesFilterDialog = false;">{{ $t('bCancel') }}</v-btn>
            <v-btn color="primary" @click="assignIdsFromFilter(4)">Asignar</v-btn>
            <v-spacer></v-spacer>
          </v-card-actions>
        </v-card>
      </v-dialog>

      <v-card-actions>
        <v-row>
          <v-spacer></v-spacer>
          <v-col align="center">
            <div class="row">
              <div class="col">
                <v-btn min-width="122.73" type="reset" class="px-2" @click="resetForm()">Resetear</v-btn>
              </div>
              <div class="col">
                <v-btn  class="px-2" id="consult">Consultar</v-btn>
              </div>
              <div class="col">
                <v-btn :min-width="122.73">Exportar</v-btn>
              </div>
            </div>
          </v-col>
          <v-spacer></v-spacer>
        </v-row>
      </v-card-actions>


    </v-card>
  </div>
</template>

<script>
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { unidadesEjecucionService } from "@/services/mantenimiento/unidadEjecucion.service";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service";
import validations from '@/mixins/validations'

export default {
  name: 'informeProductividad',
  data () {
    return {
      activities: [],
      activitiesSearch: '',
      activitiesSelected: [],
      activitiesIdsSelected: [],
      activitiesFilterDialog: false,
      activeFilters: false,
      employees: [],
      employeesSearch: '',
      employeesSelected: [],
      employeesIdsCiaSelected: [],
      employeesFilterDialog: false,
      executionUnits:[],
      executionUnitsFilterDialog: false,
      executionUnitsSearch: '',
      executionUnitsSelected: [],
      executionUnitsIdsSelected: [],
      projects: [],
      projectsSelected: [],
      projectsIdsSelected: [],
      fechaInicio: '',
      fechaFin: '',
      rules: validations,
      showActivity: false,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      activitiesHeaders: [
        { text: this.$t('lCode'), value: 'idTipoActividad', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '80%' },
      ],
      employeesHeaders: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lSurname'), value: 'primerApellido', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lEmail'), value: 'email', align: 'start', sortable: true, filterable: true, width: 'auto' }
      ],
      executionUnitsHeaders: [
        { text: this.$t('lCode'), value: 'idUnidadEjecucion', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '80%' },
      ],
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewDocument') : this.$t('tEditDocument')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  methods: {
    assignIdsFromFilter(filter){
      switch (filter){
        case 1:
          this.employeesFilterDialog = false
          this.employeesIdsCiaSelected= []
          for (let employee of this.employeesSelected){
            this.employeesIdsCiaSelected.push(employee.idCiaEmpleado)
          }
          break
        case 2:
          break
        case 3:
          this.executionUnitsFilterDialog = false
          this.executionUnitsIdsSelected = []
          for (let executionUnit of this.executionUnitsSelected){
            this.executionUnitsIdsSelected.push(executionUnit.idUnidadEjecucion)
          }
          break
        case 4:
          this.activitiesFilterDialog = false
            this.activitiesIdsSelected = []
          for (let activity of this.activitiesSelected){
            this.activitiesIdsSelected.push(activity.idTipoActividad)
          }
          break
        default:
          console.log("invalid filter")
      }
    },
    assignIdsFromTextField(filter){

      let idsSelected
      let filtersData

      switch(filter){
        case 1:
          idsSelected = this.employeesIdsCiaSelected
          filtersData = this.employees
          this.employeesSelected = []
          this.employeesFilterDialog = true
          break
        case 2:
          idsSelected = this.projectsIdsSelected
          filtersData = this.projects
          break
        case 3:
          idsSelected = this.executionUnitsIdsSelected;
          filtersData = this.executionUnits
          this.executionUnitsSelected = []
          this.executionUnitsFilterDialog = true
          break
        case 4:
          idsSelected = this.activitiesIdsSelected;
          filtersData = this.activities
          this.activitiesSelected = []
          this.activitiesFilterDialog = true
          break
        default:
          idsSelected = []
          filtersData = []
          console.log("invalid filter")
      }

      let arrayIds = []

      if( typeof idsSelected === 'string' ) {
        arrayIds = idsSelected.split(',').map(Number);
      } else {
        arrayIds = idsSelected
      }

      for (let id of arrayIds){
        if(!Number.isNaN(id) && Number.isInteger(id)){

          let result
          switch (filter) {
            case 1:
              result = filtersData.find((filterData) => { return filterData.idCiaEmpleado === id })
              if(result !== undefined){
                this.employeesSelected.push(result)
              }
              break
            case 2:
              result = filtersData.find((filterData) => { return  filterData.idProyecto === id })
              if(result !== undefined){
                this.projectsSelected.push(result)
              }
              break
            case 3:
              result = filtersData.find((filterData) => { return filterData.idUnidadEjecucion === id })
              if(result !== undefined){
                this.executionUnitsSelected.push(result)
              }
              break
            case 4:
              result = filtersData.find((filterData) => { return filterData.idTipoActividad === id })
              if(result !== undefined){
                this.activitiesSelected.push(result)
              }
              break
            default:
              console.log("invalid filter")
          }
        }
      }
    },
    employeesFilter (fechaInicio, fechaFin) {

      empleadosService.getAllActiveEmployeesOnDateRange(fechaInicio, fechaFin)
        .then((response) => {
          console.log(response)
          this.employees = response.data
        })
        .catch((error) => {
          console.log(error)
        })
    },
    executionUnitsFilter(fechaInicio, fechaFin) {

      unidadesEjecucionService.getAllActiveExecutionUnitsOnDateRange(fechaInicio, fechaFin)
          .then((response) => {
            console.log(response)
            this.executionUnits = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    activitiesFilter(fechaInicio, fechaFin) {

      tipoActividadService.getAllActiveActivityTypesOnDateRange(fechaInicio, fechaFin)
          .then((response) => {
            console.log(response)
            this.activities = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    toggleActiveFilters () {

      if ( this.fechaInicio !== '' && this.fechaFin !== ''){

        let fecha1 = new Date(this.fechaInicio)
        let day1 = 1
        let month1 = fecha1.getMonth()+1
        let year1 = fecha1.getFullYear()

        let fechaInicioAux = String(year1+'-'+month1+'-'+day1)

        let fecha2 = new Date (this.fechaFin)
        let month2 = fecha2.getMonth()+1
        let year2 = fecha2.getFullYear()
        let day2 = (new Date(fecha2.getFullYear(), fecha2.getMonth()+1,0)).getDate()

        let fechaFinAux = String(year2+'-'+month2+'-'+day2)

        this.employeesFilter(fechaInicioAux,fechaFinAux)

        this.executionUnitsFilter(fechaInicioAux, fechaFinAux)

        this.activitiesFilter(fechaInicioAux,fechaFinAux)

        this.activeFilters = true

      } else {

        this.activeFilters = false
      }
    },
    resetForm () {
      document.getElementById("productivity-report-form").reset();

    }
  },
  watch: {
    showActivity: function (){
      if(this.showActivity === false) {
        this.activitiesIdsSelected = []
      }
    }
  }
}

</script>

<style scoped>

</style>
