<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{ this.pageTitle }}</h1>
    </div>
    <div class="ma-5">
      <v-card tile elevation="4">
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-autocomplete v-if="filterOptions !== undefined && filterOptions.length !== 0"
                          :items="filterOptions"
                          item-value="value"
                          v-model.number="selectedFilterOption"
                          :item-text="item => item.label"
                          :label="$t('lFilterOptions')"
                          :disabled="filterOptions === undefined || filterOptions.length === 0"
                          hide-details="auto"
                          @change="getProjects"
          ></v-autocomplete>
          <v-checkbox
              v-model="filterActive"
              hide-details
              :label="$t('lSeeActive')"
              @change="toggleFilterCheckbox"
          ></v-checkbox>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-btn
              right
              hide-details
              color="primary"
              @click="addItem()"
          >{{ $t('bAdd') }}
          </v-btn>
        </v-card-title>
        <v-card-title>
          <v-text-field v-if="selectedFilterOption === 3"
                        v-model="unidadesEjecucionElegidas"
                        append-icon="mdi-magnify"
                        :label="$t('lRoleFilterByEU')"
                        single-line
                        hide-details
                        @click="assignEUFromList()"
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
            :headers="headers"
            :items="elements"
            :loading-text="$t('lLoading')"
            :no-data-text="$t('tNoDataAvailable')"
            :footer-props="footerProps"
            :options.sync="optionsTable"
            :server-items-length="optionsTable.totalItems"
            @update:page="this.getProjects"
            @update:items-per-page="this.getProjects"
            @update:sort-by="this.getProjects"
            @update:sort-desc="this.getProjects">

          <!--  Filtros      -->
          <template v-slot:body.prepend v-if="filterMultiStatus">
            <tr>
<!--              Filtro por nombre-->
              <td :width="headers[0].width" style="white-space: nowrap; overflow: hidden;">
                <v-text-field v-model="searchVariableByCode" type="text" clearable
                              :hint="'Filtrar por '+headers[0].text ">
                  <template v-slot:label>
                    <v-icon style="vertical-align: middle">mdi-magnify</v-icon>
                  </template>
                </v-text-field>
              </td>
<!--              Filtro por código-->
              <td :width="headers[1].width" style="white-space: nowrap; overflow: hidden;">
                <v-text-field v-model="searchVariableByName" type="text" clearable
                              :hint="'Filtrar por '+headers[1].text">
                  <template v-slot:label>
                    <v-icon style="vertical-align: middle">mdi-magnify</v-icon>
                  </template>
                </v-text-field>
              </td>
<!--              Filtro por código padre vacío-->
              <td :width="headers[2].width">
                <v-spacer></v-spacer>
              </td>
<!--              Filtro por fecha de inicio (va por rango)-->
              <td :width="headers[3].width" style="white-space: nowrap; overflow: hidden;">

                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarStartDateStartActive"
                    ref="menuStartDateStart"
                    :close-on-content-click="false"
                    transition="scale-transition"
                    :return-value.sync="filterStartDateStart"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterStartDateStartFormatted" readonly clearable
                                  :hint="'Filtrar por '+headers[3].text  + ' ' + $t('lFrom') "
                                  v-bind="attrs" v-on="on" @click:clear="filterStartDateStart=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarStartDateStartActive"
                      v-model="filterStartDateStart"
                      :max="filterStartDateEnd"
                      no-title
                      width="300"
                      locale="es-ES"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarStartDateStartActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuStartDateStart.save(filterStartDateStart)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>

                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarStartDateEndActive"
                    ref="menuStartDateEnd"
                    :close-on-content-click="false"
                    :return-value.sync="filterStartDateEnd"
                    transition="scale-transition"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterStartDateEndFormatted" readonly clearable
                                  :hint="'Filtrar por '+headers[3].text  + ' ' + $t('lTo') "
                                  v-bind="attrs" v-on="on" @click:clear="filterStartDateEnd=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarStartDateEndActive"
                      v-model="filterStartDateEnd"
                      :min="filterStartDateStart"
                      width="300"
                      locale="es-ES"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarStartDateEndActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuStartDateEnd.save(filterStartDateEnd)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>

              </td>
<!--              Filtro por fecha fin (va por rango)-->
              <td :width="headers[4].width" style="white-space: nowrap; overflow: hidden;">
                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarEndDateStartActive"
                    ref="menuEndDateStart"
                    :close-on-content-click="false"
                    :return-value.sync="filterEndDateStart"
                    transition="scale-transition"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterEndDateStartFormatted" readonly clearable
                                  :hint="'Filtrar por '+headers[4].text  + ' ' + $t('lFrom') "
                                  v-bind="attrs" v-on="on" @click:clear="filterEndDateStart=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarEndDateStartActive"
                      v-model="filterEndDateStart"
                      :max="filterEndDateEnd"
                      no-title
                      width="300"
                      locale="es-ES"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarEndDateStartActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuEndDateStart.save(filterEndDateStart)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>

                <v-menu
                    class="px-4 ma-4"
                    v-model="calendarEndDateEndActive"
                    ref="menuEndDateEnd"
                    :close-on-content-click="false"
                    :return-value.sync="filterEndDateEnd"
                    transition="scale-transition"
                    offset-y
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field :value="filterEndDateEndFormatted" readonly clearable
                                  :hint="'Filtrar por '+headers[4].text  + ' ' + $t('lTo') "
                                  v-bind="attrs" v-on="on" @click:clear="filterEndDateEnd=''">
                      <template v-slot:label>
                        <v-icon style="vertical-align: middle">mdi-calendar</v-icon>
                      </template>
                    </v-text-field>
                  </template>
                  <v-date-picker
                      v-if="calendarEndDateEndActive"
                      v-model="filterEndDateEnd"
                      :min="filterEndDateStart"
                      width="300"
                      locale="es-ES"
                  >
                    <v-spacer></v-spacer>
                    <v-btn text color="primary" @click="calendarEndDateEndActive = false">{{ $t('bCancel') }}</v-btn>
                    <v-btn text color="primary" @click="$refs.menuEndDateEnd.save(filterEndDateEnd)">{{ $t('bSave') }}</v-btn>
                  </v-date-picker>
                </v-menu>
              </td>
              <!--Filtro por fecha de garantía vacío-->
              <td :width="headers[5].width">
                <v-spacer></v-spacer>
              </td>
              <td :width="headers[6].width" style="white-space: nowrap; overflow: hidden;">
                <v-autocomplete v-model="estadosSelected" type="text" clearable
                                :items="estadosProyecto"
                                multiple
                                item-text="nombre"
                                item-value="idEstadoProyecto">
                  <template v-slot:label>
                    <v-icon style="vertical-align: middle">mdi-magnify</v-icon>
                  </template>
                </v-autocomplete>
              </td>
<!--          Filtro por clientes-->
              <td :width="headers[7].width" style="white-space: nowrap; overflow: hidden;">
                <v-text-field
                    v-model="clientesSelectedFilter"
                    @click="dialogListaClientes=true"
                    readonly

                    :hint="'Filtrar por '+headers[7].text"
                >
                  <template v-slot:label>
                    <v-icon style="vertical-align: middle">mdi-magnify</v-icon>
                  </template>
                </v-text-field>
                <clientsSelector
                    :dialogListaClientes.sync="dialogListaClientes"
                    :clientSelected.sync="clientesSelectedModal"
                    :singleSelect="false"
                    @cancel="dialogListaClientes = false"
                    @save="saveClienteSelector"
                    class="elevation-2"
                />
              </td>
<!--              Filtro por equipo vacío -->
              <td :width="headers[8].width">
                <v-spacer></v-spacer>
              </td>
              <!--Filtro por oferta vacío -->
              <td :width="headers[9].width">
                <v-spacer></v-spacer>
              </td>
              <!--Filtro por pedido vacío -->
              <td :width="headers[10].width">
                <v-spacer></v-spacer>
              </td>
              <!-- Columna de acciones con un boton para buscar -->
              <td :width="headers[11].width" style="text-align: center">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon
                          color="primary"
                          class="mr-2"
                          v-bind="attrs"
                          v-on="on"
                          @click="clickSearchButton"
                      >
                        mdi-magnify
                      </v-icon>
                    </template>
                    <span>{{ $t('ttSearch') }}</span>
                  </v-tooltip>
              </td>
            </tr>
          </template>

          <!--  Formatos de fechas       -->
          <template v-slot:[`item.proyecto.fechaInicio`]="{ item }">
            <span v-if="item.proyecto.fechaInicio != null">{{
                item.proyecto.fechaInicio.split('-').reverse().join('/')
              }}</span>
          </template>
          <template v-slot:[`item.proyecto.fechaFin`]="{ item }">
            <span v-if="item.proyecto.fechaFin != null">{{
                item.proyecto.fechaFin.split('-').reverse().join('/')
              }}</span>
          </template>
          <template v-slot:[`item.proyecto.fechaGarantia`]="{ item }">
            <span v-if="item.proyecto.fechaGarantia != null">{{
                item.proyecto.fechaGarantia.split('-').reverse().join('/')
              }}</span>
          </template>
          <!-- Icono de equipo de trabajo-->
          <template v-slot:[`item.tieneEquipoTrabajo`]="{ item }">
            <span>
               <v-icon color="blue" v-if="item.tieneEquipoTrabajo === true">mdi-account-group</v-icon>
            </span>
          </template>
          <!--  Icono de oferta       -->
          <template v-slot:[`item.tieneOferta`]="{ item }">
            <span>
               <v-icon color="blue" v-if="item.tieneOferta === true">mdi-file-word</v-icon>
            </span>
          </template>
          <!-- Icono de Pedido         -->
          <template v-slot:[`item.tienePedido`]="{ item }">
            <span>
               <v-icon color="blue" v-if="item.tienePedido === true">mdi-file-excel</v-icon>
            </span>
          </template>
          <!-- Accion edición -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    :color="item.fechaBaja? 'secondary':'primary'"
                    :disabled="!!item.fechaBaja"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('tEditProyect') }}</span>
            </v-tooltip>
          </template>
          <template v-slot:[`footer.page-text`]="props">
            {{ props.pageStart }}-{{ props.pageStop }} {{ $t('lFooterOf') }} {{ props.itemsLength }}
          </template>
        </v-data-table>
        <!-- Dialog de recuperación de Unidades de Ejecucion deseadas -->
        <v-dialog v-model="dialogEUSelector" persistent max-width="900px">
          <v-card tile>
            <v-card-title>
              <span class="headline">{{ $t('tAssignEU') }}</span></v-card-title>
            <v-card-text>
              <v-container>
                <v-row justify="space-between">
                  <v-col
                      cols="12"
                      md="6"
                  >
                    <v-text-field
                        v-model="assignEUSearch"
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
                        :headers="assignHeaders"
                        :items="elementsEU"
                        :search="assignEUSearch"
                        :loading="this.elementsEU.length === 0"
                        :loading-text="$t('lLoading')"
                        sort-by="idUnidadEjecucion"
                        show-select
                        :single-select=false
                        item-key="idUnidadEjecucion"
                        fixed-header
                        height="400px"
                        :hide-default-footer="true"
                        v-model="selectedEU"
                        disable-pagination
                    ></v-data-table>
                  </v-col>
                </v-row>
              </v-container>
            </v-card-text>

            <v-card-actions>
              <v-spacer></v-spacer>
              <v-btn color="secondary" @click="dialogEUSelector = false;">{{ $t('bCancel') }}</v-btn>
              <v-btn color="primary" @click="assignIdEU()">{{ $t('bSave') }}</v-btn>
              <v-spacer></v-spacer>
            </v-card-actions>
          </v-card>
        </v-dialog>
      </v-card>
    </div>
  </div>
</template>

<script>
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
import {unidadesEjecucionService} from '@/services/mantenimiento/unidadEjecucion.service'
import {rolesService} from '@/services/mantenimiento/roles.service'
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";
import {estadosProyectoService} from "@/services/mantenimiento/estadosProyecto.service";
import ClientsSelector from "@/components/ClientsSelector";

export default {
  name: 'gestionProyectos',
  components:{
    ClientsSelector,
  },
  data() {
    return {
      optionsTable: {
        page: 1,
        itemsPerPage: 20,
        totalItems: 0,
        sortBy: ['proyecto.idProyecto'],
        sortDesc: [true],
        sorting: 'proyecto.idProyecto' + ',' + 'asc'
      },
      sortBy: 'proyecto.idProyecto',
      sortDesc: false,
      elements: [],
      filterActive: true,
      filterOptions: [],
      selectedFilterOption: 4,
      dialogEUSelector: false,
      selectedRole: '',
      search: '',
      elementsEU: [],
      selectedEU: [],
      unidadesEjecucionElegidas: [],
      idsCliente: [],
      assignEUSearch: '',
      editedItem: {
        proyecto: {
          idProyecto: -1
        }
      },
      //Para saber si se está esperando a recibir la lista de proyectos del servidor
      waitingForProjects: false,
      //Variables para los filtros de búsqueda
      filterMultiStatus: true,
      filterStartDateStart:'',
      filterStartDateEnd:'',
      filterEndDateStart:'',
      filterEndDateEnd:'',
      calendarStartDateStartActive:false,
      calendarStartDateEndActive:false,
      calendarEndDateStartActive:false,
      calendarEndDateEndActive:false,
      estadosProyecto: [],
      estadosSelected:[],
      clientesAll:[],
      clientesSelectedModal:[],
      clientesSelectedFilter:[],
      dialogListaClientes: false,
      searchVariableByCode: '',
      searchVariableByName: '',
      text: this.$t('views.titulo-columna'),
      value: "variableColumna",
      align: "left",
      width: '15%',
      headers: [
        {
          text: this.$t('lCode'),
          value: 'proyecto.idProyecto',
          align: 'center',
          sortable: true,
          filterable: true,
          width: '5%'
        },
        {
          text: this.$t('lName'),
          value: 'proyecto.nombre',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '15%'
        },
        {
          text: this.$t('lCodeFather'),
          value: 'proyecto.proyectoPadre.idProyecto',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lStartDate'),
          value: 'proyecto.fechaInicio',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lEndDate'),
          value: 'proyecto.fechaFin',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lWarrantyDate'),
          value: 'proyecto.fechaGarantia',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lState'),
          value: 'proyecto.estadoProyecto.nombre',
          align: 'start',
          sortable: false,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lClient'),
          value: 'proyecto.cliente.nombre',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lTeam'),
          value: 'tieneEquipoTrabajo',
          align: 'center',
          sortable: false,
          filterable: false,
          width: '5%'
        },
        {
          text: this.$t('lOffer'),
          value: 'tieneOferta',
          align: 'center',
          sortable: false,
          filterable: false,
          width: '5%'
        },
        {
          text: this.$t('lOrder'),
          value: 'tienePedido',
          align: 'center',
          sortable: false,
          filterable: false,
          width: '5%'
        },
        {
          text: this.$t('lActions'),
          value: 'actions',
          align: 'center',
          sortable: false,
          filterable: false,
          width: '5%'
        }
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20]
      },
      assignHeaders: [
        {
          text: this.$t('lCode'),
          value: 'idUnidadEjecucion',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '14%'
        },
        {text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '86%'},
      ],
      defaultProject: {
        idProyecto: -1
      }
    }
  },
  methods: {
    addItem() {
      this.$router.push('/intranet/gestionProyectos/proyecto/');
    },
    editItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      let idProyectoEdit = this.editedItem.proyecto.idProyecto.toString();
      this.$router.push('/intranet/gestionProyectos/proyecto/' + idProyectoEdit);
      console.log(this.$router.currentRoute.fullPath)
    },
    getProjects() {
      this.elements = []
      this.sorting()
      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page-1
      if (!this.waitingForProjects){
        this.waitingForProjects=true
        gestionProyectosService.retrieveProjects(this.filterActive, this.search, optionsAux, this.selectedFilterOption,
            this.unidadesEjecucionElegidas, this.searchVariableByCode, this.searchVariableByName,
            this.filterStartDateStart, this.filterStartDateEnd, this.filterEndDateStart, this.filterEndDateEnd,
            this.estadosSelected, this.clientesSelectedFilter)
            .then((response) => {
              this.waitingForProjects=false
              this.elements = response.data.content
              // Paginacion
              this.optionsTable.totalItems = response.data.totalElements
            })
            .catch((error) => {
              this.waitingForProjects=false
              if (this.selectedFilterOption === 2) {
                gestionarAvisos('warning', this.$t('tErrorAlert'),
                    this.$t('e1326'))
              } else if (this.selectedFilterOption === 1) {
                gestionarAvisos('warning', this.$t('tErrorAlert'),
                    this.$t('e1327'))
              }else {
                gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
              }
            })
      }
    },
    getFilterOptions() {
      rolesService.getFilterOptionsForRoles()
          .then((response) => {
            this.filterOptions = this.transformFilterOptions(response.data);

          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    transformFilterOptions(data) {
      let filterOptions = []
      for (let record of data) {
        var option = {}
        option.label = this.$t('lRoleFilter' + record)
        option.value = record
        filterOptions.push(option)
      }
      return filterOptions
    },
    getEU() {
      this.elements = []
      unidadesEjecucionService.getEU(false)
          .then((response) => {
            this.elementsEU = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    getListEUByEmployee() {
      this.elements = []
      unidadesEjecucionService.getListEUByEmployee()
          .then((response) => {
            this.unidadesEjecucionElegidas = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    assignIdEU() {
      this.dialogEUSelector = false;
      for (let executionUnit of this.selectedEU) {
        this.unidadesEjecucionElegidas.push(executionUnit.idUnidadEjecucion)
      }
      this.getProjects()
    },
    assignEUFromList() {
      this.dialogEUSelector = true
      this.selectedEU = []
      this.unidadesEjecucionElegidas = []
      let arrayEUIds;
      if (typeof this.unidadesEjecucionElegidas === 'string') {
        arrayEUIds = this.unidadesEjecucionElegidas.split(',').map(Number);
      } else {
        arrayEUIds = this.unidadesEjecucionElegidas
      }
      for (let idEU of arrayEUIds) {
        if (!Number.isNaN(idEU) && Number.isInteger(idEU)) {

          let result = this.elementsEU.find((elementEU) => {
            return elementEU.idUnidadEjecucion === idEU
          })
          if (result !== undefined) {
            this.selectedEU.push(result)
          }
        }
      }

    },
    getEstadosProyecto() {
      estadosProyectoService.getEstadosProyectoForActiveOrAllProjects(this.filterActive)
          .then((response) => {
            this.estadosProyecto = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    saveClienteSelector(clienteList) {
      this.dialogListaClientes = false
      this.clientesSelectedFilter = []

      for(let cliente of clienteList){
        this.clientesSelectedFilter.push(cliente.idCliente)
      }

    },
    toggleFilterCheckbox() {
      this.getProjects()
      this.getEstadosProyecto()
    },
    validate() {
      return this.$refs.form.validate()
    },

    clickSearchButton(){
      this.getProjects()
    },
    parseDate (date) {
      if (date==null || date ==='') return null

      return date.split('-').reverse().join('/')
    },
    sorting() {
      if (this.optionsTable.sortBy.length === 1 && this.optionsTable.sortDesc.length === 1) {
        this.optionsTable.sorting = this.optionsTable.sortBy[0] + ',' + (this.optionsTable.sortDesc[0] ? 'desc' : 'asc')
      } else {
        this.optionsTable.sorting = 'proyecto.id' + ',' + 'asc'
      }
    }
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    filterStartDateStartFormatted(){
      return this.parseDate(this.filterStartDateStart)
    },
    filterStartDateEndFormatted(){
      return this.parseDate(this.filterStartDateEnd)
    },
    filterEndDateStartFormatted(){
      return this.parseDate(this.filterEndDateStart)
    },
    filterEndDateEndFormatted(){
      return this.parseDate(this.filterEndDateEnd)
    },
  },
  mounted() {
    this.getEU()
    this.getFilterOptions()
    this.getListEUByEmployee()
    this.getEstadosProyecto()
    this.getProjects()
  }
}
</script>
