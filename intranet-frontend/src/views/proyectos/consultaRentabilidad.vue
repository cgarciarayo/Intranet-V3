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
                  offset-y
              >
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
            <!-- Checkbox Activos -->
            <v-col>
              <v-checkbox
                  v-model="filterActive"
                  :label="$t('lSeeActives2')"
                  @change="toggleFilterCheckbox">
              </v-checkbox>
            </v-col>
          </v-row>
        </v-form>
        <v-row class="mx-2">
          <!-- Text-field para buscar Unidad de Ejecución -->
          <v-col>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('lRoleFilter3')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogUnidadEjecucion = true"
            >
            </v-text-field>
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogUnidadEjecucion"
                :empleadoSelected.sync="selectedUE"
                :singleSelection="false"
                @cancel="dialogUnidadEjecucion = false;"
                @save="saveEmpleadoSelector"
                class="elevation-2"
            />
          </v-col>
          <!-- Text-field para buscar Proyecto -->
          <v-col>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('tGestionProyectosProyecto')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogProyecto = true"
            >
            </v-text-field>
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogProyecto"
                :empleadoSelected.sync="selectedProyecto"
                :singleSelection="false"
                @cancel="dialogProyecto = false;"
                @save="saveEmpleadoSelector"
                class="elevation-2"
            />
          </v-col>
          <!-- Text-field para buscar RT -->
          <v-col>
            <v-text-field
                :value="selectedIdRT"
                :label="$t('lRoleFilter1')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogEmpleadoSelector = true"
            >
            </v-text-field>
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                :empleadoSelected.sync="selectedRT"
                :singleSelection="true"
                :selectRT="true"
                :idRol="5"
                @cancel="dialogEmpleadoSelector = false;"
                @save="saveRtSelector"
                class="elevation-2"
            />
          </v-col>
          <!-- Text-field para buscar RC -->
          <v-col>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('lRoleFilter2')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogRC = true"
            >
            </v-text-field>
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogRC"
                :empleadoSelected.sync="selectedRC"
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
                :label="$t('lClient')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogCliente = true"
            >
            </v-text-field>
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogCliente"
                :empleadoSelected.sync="selectedCliente"
                :singleSelection="false"
                @cancel="dialogCliente = false;"
                @save="saveEmpleadoSelector"
                class="elevation-2"
            />
          </v-col>
        </v-row>
        <hr class="mx-5" style="opacity: 0.5">
        <v-card-actions>
          <!-- Botones de buscar y exportar-->
          <v-col class="text-right">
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

    <div>
      <v-card class="ma-5" title elevation="4" v-if="this.pageTitle === 'Consulta Rentabilidad Director'">

        <v-row class="mx-2">
          <!-- Text-field para buscar -->
          <v-col cols="6">
            <label></label>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('bSearch')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogEmpleadoSelector = true"
            >
            </v-text-field>
          </v-col>
          <!-- Checkbox Activos -->
          <v-col>
            <v-checkbox
                v-model="filterActive"
                :label="$t('lSeeActives2')"
                @change="toggleFilterCheckbox">
            </v-checkbox>
          </v-col>
          <v-spacer></v-spacer>
          <v-col cols="3" class="mr-5">
            <v-select
                :items="roles"
                :label="$t('lRoles')"
                item-value="id"
                item-text="nombre"
                outlined
            ></v-select>
          </v-col>
        </v-row>
        <hr class="mx-5" style="opacity: 0.5">
        <v-card-actions>
          <!-- Botones de ver activos, buscar y exportar-->
          <v-col class="text-right">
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

    <div>
      <v-card class="ma-5" title elevation="4" v-if="this.pageTitle === 'Consulta Rentabilidad Responsable Comercial'">
        <v-row class="mx-2">
          <!-- Text-field para buscar -->
          <v-col cols="6">
            <label></label>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('bSearch')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogEmpleadoSelector = true"
            >
            </v-text-field>
          </v-col>
          <!-- Checkbox Activos -->
          <v-col>
            <v-checkbox
                v-model="filterActive"
                :label="$t('lSeeActives2')"
                @change="toggleFilterCheckbox">
            </v-checkbox>
          </v-col>
          <v-spacer></v-spacer>
          <v-card-actions>
            <!-- Botones de ver activos, buscar y exportar-->
            <v-btn
                color="primary"
                class="btns-fichajes"
                :loading="loadingExcel"
                @click="exportFichajes"
                :disabled="selectedIds.length === 0 || !validFechas"
            >
              {{ $t('bExport') }}
            </v-btn>
          </v-card-actions>
        </v-row>
      </v-card>
    </div>

    <div>
      <v-card class="ma-5" title elevation="4" v-if="this.pageTitle === 'Consulta Rentabilidad Responsable Técnico'">
        <v-row class="mx-2">
          <!-- Text-field para buscar -->
          <v-col cols="6">
            <label></label>
            <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('bSearch')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogEmpleadoSelector = true"
            >
            </v-text-field>
          </v-col>
          <!-- Checkbox Activos -->
          <v-col>
            <v-checkbox
                v-model="filterActive"
                :label="$t('lSeeActives2')"
                @change="toggleFilterCheckbox">
            </v-checkbox>
          </v-col>
          <v-spacer></v-spacer>
          <v-card-actions>
            <!-- Botones de ver activos, buscar y exportar-->
            <v-btn
                color="primary"
                class="btns-fichajes"
                :loading="loadingExcel"
                @click="exportFichajes"
                :disabled="selectedIds.length === 0 || !validFechas"
            >
              {{ $t('bExport') }}
            </v-btn>
          </v-card-actions>
        </v-row>
      </v-card>
    </div>

    <div>
      <v-card class="ma-5" title elevation="4" v-if="this.pageTitle === 'Distribución Menusal de Ingresos'">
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
            <!-- Text-field para buscar Unidad de Ejecución -->
            <v-col>
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('lRoleFilter3')"
                  type="text"
                  :rules="[rules.val.required]"
                  readonly
                  append-icon="search"
                  @click="dialogUnidadEjecucion = true"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogUnidadEjecucion"
                  :empleadoSelected.sync="selectedUE"
                  :singleSelection="false"
                  @cancel="dialogUnidadEjecucion = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              />
            </v-col>
            <!-- Text-field para buscar Proyecto -->
            <v-col>
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('lRoleFilter2')"
                  type="text"
                  :rules="[rules.val.required]"
                  readonly
                  append-icon="search"
                  @click="dialogRC = true"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogRC"
                  :empleadoSelected.sync="selectedRC"
                  :singleSelection="false"
                  @cancel="dialogRC = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              />
            </v-col>
            <!-- Text-field para buscar Cliente -->
            <v-col>
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('lClient')"
                  type="text"
                  :rules="[rules.val.required]"
                  readonly
                  append-icon="search"
                  @click="dialogCliente = true"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogCliente"
                  :empleadoSelected.sync="selectedCliente"
                  :singleSelection="false"
                  @cancel="dialogCliente = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              />
            </v-col>
            <!-- Checkbox Activos -->
            <v-col>
              <v-checkbox
                  v-model="filterActive"
                  :label="$t('lSeeActives2')"
                  @change="toggleFilterCheckbox"
              >
              </v-checkbox>
            </v-col>
          </v-row>
        </v-form>
        <hr class="mx-5" style="opacity: 0.5">
        <v-card-actions>
          <!-- Botones de buscar y exportar-->
          <v-col class="text-right">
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

    <div>
      <v-card class="ma-5" title elevation="4" v-if="this.pageTitle === 'Calidad'">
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
            <!-- Text-field para buscar Proyecto -->
            <v-col>
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('lRoleFilter2')"
                  type="text"
                  :rules="[rules.val.required]"
                  readonly
                  append-icon="search"
                  @click="dialogRC = true"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogRC"
                  :empleadoSelected.sync="selectedRC"
                  :singleSelection="false"
                  @cancel="dialogRC = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              />
            </v-col>
            <!-- Text-field para buscar RT -->
            <v-col>
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('lRoleFilter1')"
                  type="text"
                  :rules="[rules.val.required]"
                  readonly
                  append-icon="search"
                  @click="dialogRT = true"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogRT"
                  :empleadoSelected.sync="selectedRT"
                  :singleSelection="false"
                  @cancel="dialogRT = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              />
            </v-col>
            <!-- Checkbox Activos -->
            <v-col cols="2">
              <v-checkbox
                  v-model="filterActive"
                  :label="$t('lSeeActives2')"
                  @change="toggleFilterCheckbox">
              </v-checkbox>
            </v-col>
          </v-row>
        </v-form>
        <hr class="mx-5" style="opacity: 0.5">
        <v-card-actions>
          <!-- Botones de buscar y exportar-->
          <v-col class="text-right">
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
import empleadoSelector from "@/components/EmpleadoSelector";
import clienteSelector from "@/components/ClientsSelector"
import empleadosService from "@/services/mantenimiento/empleados.service"

export default {
  name: 'consultaRentabilidad',
  components: {
    empleadoSelector,
    // clienteSelector,
  },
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

      roles: [
        {
          id: 1,
          nombre: this.$t('lRoleFilter5'),
        },
        {
          id: 2,
          nombre: this.$t('lRoleFilter3'),
        },
        {
          id: 3,
          nombre: this.$t('lRoleFilter4'),
        }
      ],

      dialogEmpleadoSelector: false,

      //Dialog UE
      dialogUnidadEjecucion: false,

      // Dialog of proyecto
      dialogProyecto: false,

      // Dialog of responsabel técnico
      dialogRT: false,

      // Dialog of resoponsablke comercial
      dialogRC: false,

      // Dialog of cliente
      dialogCliente: false,

      //Employees to be shown in the tabs
      selectedEmpleadosTab: null,

      //Employees selected in the component of selecting employees
      empleadoSelected: null,
      selectedUE: null,
      selectedProyecto: null,
      selectedRT: null,
      selectedRC: null,
      selectedCliente: null,


      // Ids of selected employees
      selectedIds: [],
      selectedIdRT: [],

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
              this.selectedEmpleadosTab = this.empleadoSelected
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
      this.empleadoSelected = empleados.idCiaEmpleado
      for (let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      console.log(this.empleadoSelected)
      this.dialogEmpleadoSelector = false
    },

    saveRtSelector(empleados) {
      this.selectedIdRT = empleados.idCiaEmpleado
      console.log(this.selectedIdRT)
      this.dialogEmpleadoSelector = false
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