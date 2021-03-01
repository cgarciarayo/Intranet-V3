<template>
  <div>
    <div class="mt-5 ml-5">
      <h1>{{ this.pageTitle }}</h1>
    </div>

    <div>
      <v-card class="ma-5" title elevation="4" v-if="this.pageTitle === 'Consulta Rentabilidad Administración'">
        <v-form>
          <v-row class="mx-2">
            <!-- Poner fecha de inicio -->
            <v-col cols="2">
              <v-menu
                  ref="menuMesInicio"
                  v-model="modalFechaIni"
                  :close-on-content-click="false"
                  :return-value.sync="fechaInicio"
                  transition="scale-transition"
                  offset-y>
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaInicio"
                      :rules="[rules.val.required, rules.val.notAfterCurrentDate,
                                      rules.val.notAfterOtherDate(fechaInicio + '-01', fechaFin + '-01')]"
                      append-icon="mdi-calendar-month"
                      :label="$t('lInitialMonth')"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-if="modalFechaIni"
                    v-model="fechaInicio"
                    locale="es-ES"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalFechaIni = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.menuMesInicio.save(fechaInicio)">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>
            <!-- Fecha final -->
            <v-col cols="2">
              <v-menu
                  ref="menuMesFin"
                  v-model="modalFechaFin"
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
                    v-if="modalFechaFin"
                    v-model="fechaFin"
                    locale="es-ES"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalFechaFin = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.menuMesFin.save(fechaFin)">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>
          </v-row>
        </v-form>

        <v-row class="mx-2">
          <!-- Text-field para buscar Unidad de Ejecución -->
          <v-col>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('UE')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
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
          <!-- Text-field para buscar Proyecto -->
          <v-col>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('pro')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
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
          <!-- Text-field para buscar RT -->
          <v-col>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('RT')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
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
          <!-- Text-field para buscar RC -->
          <v-col>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('RC')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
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
          <!-- Text-field para buscar Cliente -->
          <v-col>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('cliente')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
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
        <v-card-actions>
          <!-- Botones de ver activos, buscar y exportar-->
          <v-checkbox
              v-model="filterActive"
              :label="$t('lSeeActive')"
              @change="toggleFilterCheckbox">
          </v-checkbox>
          <v-col class="text-right">
            <v-btn
                color="primary"
            >
              {{ $t('lSeeActives2') }}
            </v-btn>
            <v-btn
                color="primary"
                class="ma-4 btns-fichajes"
                @click="searchFichajes"
                :disabled="selectedIds.length === 0 || !validFechas"
            >
              {{ $t('bSearch') }}
            </v-btn>
            <v-btn
                color="primary"
                class="btns-fichajes"
                :loading="loadingExcel"
                @click="exportFichajes"
                :disabled="selectedIds.length === 0 || !validFechas"
            >
              {{ $t('bExport') }}
            </v-btn>
          </v-col>
        </v-card-actions>
      </v-card>
    </div>

  </div>
</template>

<script>
import {ProyectoService} from '@/services/proyectos/proyecto.service'
import validations from '@/mixins/validations'
import rentabilidad from "@/components/Proyectos/Rentabilidad";
import {consultasFichajes} from "@/services/fichaje/consultasFichajes.service";
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name: 'consultaRentabilidad',
  data() {
    return {
      // Validation variable
      validFechas: false,

      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      filterActive: false,
      // Modals of time
      modalFechaIni: false,
      modalFechaFin: false,

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,

      //Employees to be shown in the tabs
      selectedEmpleadosTab: null,

      //Employees selected in the component of selecting employees
      selectedEmpleados: null,


      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules: {
        val: validations
      },

      //Map of the relations between the clocks of an employee and its id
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
    }
  },
  methods: {
    searchFichajes() {
      if (this.$refs.form.validate()) {
        consultasFichajes.getAllFichajesByIdList(this.selectedIds, Date.parse(this.fechaInicio + '-01'), Date.parse(this.fechaFin + '-01'))
            .then((response) => {
              this.empleadosFichajesMap = response.data
              console.log(this.empleadosFichajesMap)
              this.selectedEmpleadosTab = this.selectedEmpleados
              this.employeesSelected = true
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      }
    },

    saveEmpleadoSelector(empleados) {
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for (let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      //console.log(this.selectedEmpleados)
      this.dialogEmpleadoSelector = false
      //debugger
    },

    exportFichajes() {
      if (this.$refs.form.validate()) {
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
    toggleFilterCheckbox() {

    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
  }
}
</script>
<style>

</style>