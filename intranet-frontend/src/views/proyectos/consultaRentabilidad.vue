<template>
  <div>
    <div class="mt-5 ml-5">
      <h1>{{ this.pageTitle }}</h1>
    </div>

    <div>
      <v-card v-if="this.pageTitle === 'Consulta Rentabilidad Administración'" class="ma-5" title elevation="4">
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
                  type="month"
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
                    :rules="[rules.val.required, rules.val.notAfterCurrentDate]"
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
                  type="month"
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
        <v-row class="mx-2">
          <!-- Text-field para buscar Unidad de Ejecución -->
          <v-col>
            <v-autocomplete
                v-model="selectedUnidadesEjecucion"
                :items="unidadesEjecucion"
                :item-text="item => item.nombre"
                item-value="idUnidadEjecucion"
                :label="$t('lEU')"
                :rules="[rules.val.required]"
                multiple
            >
            </v-autocomplete>
          </v-col>
          <!-- Text-field para buscar Proyecto -->
          <v-col>
            <v-text-field
                :value="selectedProyectoId.join(', ')"
                :label="$t('tGestionProyectosProyecto')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogProyectoSelector = true"
            >
            </v-text-field>
            <proyecto-selector
                :dialog-proyecto-selector.sync="dialogProyectoSelector"
                :proyecto-selected.sync="selectedProyecto"
                @cancel="dialogProyectoSelector=false"
                @save="saveProyectoSelector"
                class="elevation-2"
            />
          </v-col>
          <!-- Text-field para buscar RT -->
          <v-col>
            <v-autocomplete
                v-model="selectedResponsableTecnico"
                :items="responsableTecnico"
                :item-text="item => item.idCiaEmpleado+' - '+item.nombre+' '+item.primerApellido+' '+item.segundoApellido"
                item-value="idProyecto"
                :label="$t('lRoleFilter1')"
                :rules="[rules.val.required]"
                multiple
            >
            </v-autocomplete>
          </v-col>
          <!-- Text-field para buscar RC -->
          <v-col>
            <v-autocomplete
                v-model="selectedResponsableComercial"
                :items="responsableComercial"
                :item-text="item => item.idCiaEmpleado+' - '+item.nombre+' '+item.primerApellido+' '+item.segundoApellido"
                item-value="idProyecto"
                :label="$t('lRoleFilter2')"
                multiple
                :rules="[rules.val.required]"
            >

            </v-autocomplete>
          </v-col>
          <!-- Text-field para buscar Cliente -->
          <v-col>
            <v-text-field
                :value="selectedClienteId"
                :label="$t('lClient')"
                type="text"
                :rules="[rules.val.required]"
                readonly
                append-icon="search"
                @click="dialogListaClientes = true"
            >
            </v-text-field>
            <cliente-selector
                :dialog-lista-clientes.sync="dialogListaClientes"
                :client-selected.sync="selectedCliente"
                @cancel="dialogListaClientes = false;"
                @save="saveClienteSelector"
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
                @click="searchConsultaAdmin"
            >
<!--                :disabled="selectedIds.length === 0 || !validFechas"-->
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
      <v-card class="mx-5 mt-10" tile elevation="4" >
        <v-data-table
            class="tabla"
            :headers="headersProyecto"
            :items="itemsProyecto"
            sort-by="proyecto.idProyecto"
            :footer-props="footerProps"
        >
        </v-data-table>
      </v-card>
    </div>

    <div>
      <v-card v-if="this.pageTitle === 'Consulta Rentabilidad Director'" class="ma-5" title elevation="4">
        <v-row class="mx-2">
          <!-- Text-field para buscar -->
          <v-col >
            <label></label>
            <v-text-field
                v-model="search"
                :label="$t('bSearch')"
                append-icon="mdi-magnify"
                single-line
            ></v-text-field>
            <v-data-table
                :search="search"
            >
            </v-data-table>
<!--            <v-text-field-->
<!--                :value="selectedIds.join(', ')"-->
<!--                :label="$t('bSearch')"-->
<!--                type="text"-->
<!--                :rules="[rules.val.required]"-->
<!--                readonly-->
<!--                append-icon="search"-->
<!--                @click="dialogEmpleadoSelector = true"-->
<!--            >-->
<!--            </v-text-field>-->
          </v-col>
          <v-col cols="3">
            <v-select
                :items="roles"
                :label="$t('lRoles')"
                item-value="id"
                item-text="nombre"
            ></v-select>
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
      <v-card v-if="this.pageTitle === 'Consulta Rentabilidad Responsable Comercial'" class="ma-5" title elevation="4">
        <v-row class="mx-2">
          <!-- Text-field para buscar -->
          <v-col cols="6">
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
      <v-card v-if="this.pageTitle === 'Consulta Rentabilidad Responsable Técnico'" class="ma-5" title elevation="4">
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
      <v-card v-if="this.pageTitle === 'Distribución Menusal de Ingresos'" class="ma-5" title elevation="4">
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
              <!--              <empleado-selector-->
              <!--                  :dialogEmpleadoSelector.sync="dialogUnidadEjecucion"-->
              <!--                  :empleadoSelected.sync="selectedUE"-->
              <!--                  :singleSelection="false"-->
              <!--                  @cancel="dialogUnidadEjecucion = false;"-->
              <!--                  @save="saveEmpleadoSelector"-->
              <!--                  class="elevation-2"-->
              <!--              />-->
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
              <!--              <empleado-selector-->
              <!--                  :dialogEmpleadoSelector.sync="dialogRC"-->
              <!--                  :empleadoSelected.sync="selectedRC"-->
              <!--                  :singleSelection="false"-->
              <!--                  @cancel="dialogRC = false;"-->
              <!--                  @save="saveEmpleadoSelector"-->
              <!--                  class="elevation-2"-->
              <!--              />-->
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
              <!--              <empleado-selector-->
              <!--                  :dialogEmpleadoSelector.sync="dialogCliente"-->
              <!--                  :empleadoSelected.sync="selectedCliente"-->
              <!--                  :singleSelection="false"-->
              <!--                  @cancel="dialogCliente = false;"-->
              <!--                  @save="saveEmpleadoSelector"-->
              <!--                  class="elevation-2"-->
              <!--              />-->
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
      <v-card v-if="this.pageTitle === 'Calidad'" class="ma-5" title elevation="4">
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
              <!--              <empleado-selector-->
              <!--                  :dialogEmpleadoSelector.sync="dialogRC"-->
              <!--                  :empleadoSelected.sync="selectedRC"-->
              <!--                  :singleSelection="false"-->
              <!--                  @cancel="dialogRC = false;"-->
              <!--                  @save="saveEmpleadoSelector"-->
              <!--                  class="elevation-2"-->
              <!--              />-->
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
              <!--              <empleado-selector-->
              <!--                  :dialogEmpleadoSelector.sync="dialogRT"-->
              <!--                  :empleadoSelected.sync="selectedRT"-->
              <!--                  :singleSelection="false"-->
              <!--                  @cancel="dialogRT = false;"-->
              <!--                  @save="saveEmpleadoSelector"-->
              <!--                  class="elevation-2"-->
              <!--              />-->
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
import validations from '@/mixins/validations'
import {consultasFichajes} from "@/services/fichaje/consultasFichajes.service"
import {gestionarErrores} from "@/mixins/gestionAvisos"
import {empleadosService} from "@/services/mantenimiento/empleados.service"
import {ProyectoService} from '@/services/proyectos/proyecto.service'
// import rentabilidad from "@/components/Proyectos/Rentabilidad"
import proyectoSelector from "@/components/ProyectoSelector"
import clienteSelector from "@/components/ClientsSelector"
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service"
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";

export default {
  name: 'consultaRentabilidad',
  components: {
    proyectoSelector,
    clienteSelector,
  },
  data() {
    return {
      // Rules of validation
      rules: {
        val: validations
      },

      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Validation variable
      validFechas: false,

      filterActive: false,

      // Modals of time
      modalFechaIni: false,
      modalFechaFin: false,

      buscar: false,
      element: [],
      idRol: null,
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

      //Dialogs
      dialogProyectoSelector: false,
      dialogListaClientes: false,

      //Selected Data in the dialogs
      selectedProyecto: null,
      selectedCliente: null,

      //Selected data in form
      selectedIds: [],
      selectedUnidadesEjecucion: [],
      selectedResponsableComercial: [],
      selectedResponsableTecnico: [],
      selectedProyectoId: [],
      selectedClienteId: [],

      //Data from back-end
      unidadesEjecucion: [],
      responsableComercial: [],
      responsableTecnico: [],

      //Map of the relations between the clocks of an employee and its id
      empleadosFichajesMap: null,

      // Boolean to model the v-card
      employeesSelected: false,

      // String for searching
      search: '',

      // Model of the excel loading
      loadingExcel: false,

      headersProyecto: [
        { text: this.$t('lCode'), value: 'proyecto.idProyecto', align: 'left', sortable: true, filterable: true, width: '8%'  },
        { text: this.$t('lName'), value: 'proyecto.nombre', align: 'left', sortable: true, filterable: true, width: '9%' },
        { text: this.$t('lEU'), value: 'proyecto.UE', align: 'left', sortable: true, filterable: true, width: '10%'},
        { text: this.$t('lStartDate'), value: 'proyecto.fechaInicio', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lEndDate'), value: 'proyecto.fechaFin', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lCodeFather'), value: 'proyecto.proyectoPadre.idProyecto', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lClient'), value: 'proyecto.cliente.nombre', align: 'left', sortable: true, filterable: true, width: '8%' },
        { text: this.$t('lOfferValue'), value: 'proyecto.offerValue', align: 'left', sortable: true, filterable: true, width: '9%' },
        { text: this.$t('lCostEffectivenessMinimumTarget'), value: 'proyecto.rentMinObj', align: 'left', sortable: true, filterable: true, width: '9%' },
        { text: this.$t('lCostEffectivenessActual'), value: 'proyecto.rentActual', align: 'left', sortable: true, filterable: true, width: '11%' },
        { text: this.$t('lCostEffectivenessInitial'), value: 'proyecto.rentInicial', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lState'), value: 'proyecto.estadoProyecto.nombre', align: 'left', sortable: false, filterable: true, width: '3%' },
        { text: this.$t('lActions'), value: 'actions', align: 'left', sortable: false, filterable: false, width: '5%' }
      ],
      itemsProyecto: [],

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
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

    searchConsultaAdmin() {
      this.buscar = true
    },

    saveProyectoSelector(proyectos){
      this.selectedProyectoId = []
      this.selectedProyecto = proyectos
      for (let pr of proyectos) {
        this.selectedProyectoId.push(pr.proyecto.idProyecto)
      }
      console.log(this.selectedProyecto)
      this.dialogProyectoSelector = false
    },

    saveClienteSelector(clientes){
      this.selectedClienteId = []
      this.selectedCliente = clientes
      this.selectedClienteId = clientes.nombre
      this.dialogListaClientes = false
    },

    getEU() {
      this.unidadesEjecucion = []
      let filteredActive = true;
      unidadesEjecucionService.getEU(filteredActive)
          .then((response) => {
            console.log('Respuesta de getEU')
            console.log(response)
            this.unidadesEjecucion = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    getResponsableComercial() {
      let idRolRC = 7
      empleadosService.getEmployeesByIdRol(idRolRC)
          .then((response) => {
            this.responsableComercial = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    getResponsableTecnico() {
      let idRolRT = 5
      empleadosService.getEmployeesByIdRol(idRolRT)
          .then((response) => {
            this.responsableTecnico = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },

    fetchRentabilidadProyectos() {
      consultasRentabilidadService.getRentabilidadProyectos(Date.parse(this.fechaInicio + '-01'), Date.parse(this.fechaFin + '-01'))
          .then((response) => {
            this.element = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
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
  },
  mounted() {
    this.getEU()
    this.getResponsableComercial()
    this.getResponsableTecnico()
  },
  created() {
    this.fetchRentabilidadProyectos()
  }
}
</script>
<style>

</style>