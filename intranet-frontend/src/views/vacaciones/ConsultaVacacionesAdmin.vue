<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <v-form ref="form" lazy-validation>
      <v-card class="ma-5 card-consultas" tile elevation="4">
        <v-card-title>
          <v-row>
            <!-- Fecha inicio -->
            <v-col
                cols="6"
                md="2">
              <v-menu
                  v-model="modalInit"
                  :close-on-content-click="false"
                  :nudge-right="40"
                  transition="scale-transition"
                  offset-y
                  min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaInicio"
                      :label="$t('lStartDate')"
                      append-icon="mdi-calendar"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-model="fechaInicio"
                    @input="modalInit = false"
                    :max="fechaFin"
                    locale="es-ES"
                ></v-date-picker>
              </v-menu>
            </v-col>
            <!-- Fecha final -->
            <v-col
                cols="6"
                md="2">
              <v-menu
                  v-model="modalFin"
                  :close-on-content-click="false"
                  :nudge-right="40"
                  :disabled="!fechaInicio"
                  transition="scale-transition"
                  offset-y
                  min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaFin"
                      :rules="[rules.val.required]"
                      :label="$t('lEndDate')"
                      :disabled="!fechaInicio"
                      append-icon="mdi-calendar"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-model="fechaFin"
                    @input="modalFin = false"
                    :min="fechaInicio"
                    locale="es-ES"
                ></v-date-picker>
              </v-menu>
            </v-col>
            <!-- Campo de texto para buscar empleados -->
            <v-col
                cols="6"
                md="4">
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('tSelectEmployee')"
                  type="text"

                  readonly
                  append-icon="mdi-magnify"
                  @click="openDialogEmpleados()"
              >
              </v-text-field>
              <!-- Dialog de seleccion de empleado-->
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                  :empleadoSelected.sync="selectedEmpleados"
                  :singleSelection="false"
                  @cancel="dialogEmpleadoSelector = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              />
            </v-col>
            <v-col>
              <template>
                <span>Busqueda por manager</span>
              </template>
            </v-col>
            <v-col>
              <template>
                <span>Busqueda por estado</span>
              </template>
            </v-col>
          </v-row>
          <!-- Botones de buscar y exportar-->
          <v-btn
              class="px-3 ma-3"
              right
              @click="searchVacations"
              color="primary"
              :disabled="selectedIds.length === 0 || selectedIds.length > 10 || !fechaFin || !fechaInicio"
          >{{$t('bSearch')}}</v-btn>

          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                  class="px-3 ma-3"
                  right
                  :loading="loadingExcel"
                  @click="confirmExport"
                  v-bind="attrs"
                  v-on="on"
                  color="primary"
                  :disabled="selectedIds.length >= 250 || !fechaFin || !fechaInicio"
              >{{$t('bExport')}}</v-btn>
            </template>
            <span>{{$t('ttExcelExport')}}</span>
          </v-tooltip>

        </v-card-title>
      </v-card>
    </v-form>
  </div>
</template>


<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import validations from "@/mixins/validations";
import {gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";

export default {
  name: "ConsultaVacacionesAdmin",

  components: {
    empleadoSelector
  },
  data() {
    return {
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Modals of time
      modalInit: false,
      modalFin: false,

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,

      //Employees selected
      selectedEmpleados: [],

      // Empleado seleccionado
      empleadoSeleccionado: null,

      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules: {
        val: validations
      },

      // Properties for the footer of the data table
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: '-1'}]
      },
      // Model of the excel loading
      loadingExcel: false,
    }
  },
  methods: {
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for(let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      this.dialogEmpleadoSelector = false
    },

    openDialogEmpleados(){
      this.dialogEmpleadoSelector = true
      this.empleadosFichajesMap = null
    },

    searchVacations(){
      console.log("search")
    },

    confirmExport(){
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportSigning'),this.$t('lExportSigning'),
            this.$t('bCancel').toUpperCase(),this.$t('bExport').toUpperCase()).then((result) => {
          if (result.isConfirmed) {
            this.exportHorasTotales()
          }
        })
      }else{
        this.exportHorasTotales()
      }

    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
  }
}
</script>

<style scoped>

</style>