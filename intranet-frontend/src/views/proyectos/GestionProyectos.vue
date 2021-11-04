<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{ this.pageTitle }}</h1>
    </div>
    <div class="ma-5">
      <v-card tile elevation="4">
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-checkbox
              v-model="filterActive"
              hide-details
              :label="$t('lSeeActive')"
              @change="toggleFilterCheckbox"
          ></v-checkbox>
          <v-spacer></v-spacer>
          <v-autocomplete v-if="filterOptions !== undefined && filterOptions.length !== 0"
                          :items="filterOptions"
                          item-value="value"
                          v-model.number="selectedFilterOption"
                          :item-text="item => item.label"
                          :label="$t('lFilterOptions')"
                          :disabled="filterOptions === undefined || filterOptions.length === 0"
                          hide-details="auto"
          ></v-autocomplete>
          <v-text-field v-if="selectedFilterOption === 3"
                        v-model="unidadesEjecucionElegidas"
                        class="mr-6 ml-6"
                        append-icon="mdi-magnify"
                        :label="$t('lRoleFilterByEU')"
                        single-line
                        hide-details
                        @click="assignEUFromList()"
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-btn
              right
              hide-details
              color="primary"
              @click="addItem()"
          >{{ $t('bAdd') }}
          </v-btn>
        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
            :headers="headers"
            :items="elements"
            :loading-text="$t('lLoading')"
            :footer-props="footerProps"
            :options.sync="options"
            :server-items-length="options.totalItems"
            no-results-text='No hay resultados para la busqueda'
        >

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

export default {
  name: 'gestionProyectos',
  data() {
    return {
      options: {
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
      headers: [
        {
          text: this.$t('lCode'),
          value: 'proyecto.idProyecto',
          align: 'center',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lName'),
          value: 'proyecto.nombre',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '10%'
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
      // this.$router.addRoutes(
      //     [{
      //       path: idProyectoEdit,
      //     }]);
      this.$router.push('/intranet/gestionProyectos/proyecto/' + idProyectoEdit);
      console.log(this.$router.currentRoute.fullPath)
      // this.$router.push({name: 'proyecto', params: { idProyecto: idProyectoEdit}});
    },
    getProjects() {
      this.elements = []
      this.sorting()
      gestionProyectosService.retrieveProjects(this.filterActive, this.search, this.options, this.selectedFilterOption, this.unidadesEjecucionElegidas, this.idsCliente)
          .then((response) => {
            this.elements = response.data.content
            // Paginacion
            this.options.totalItems = response.data.totalElements
          })
          .catch((error) => {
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

    },
    getFilterOptions() {
      rolesService.getFilterOptionsForRoles()
          .then((response) => {
            this.filterOptions = this.transformFilterOptions(response.data);

          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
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
    toggleFilterCheckbox() {
      this.getProjects()
    },
    validate() {
      return this.$refs.form.validate()
    },
    showErrorMessage() {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    sorting() {
      if (this.options.sortBy.length === 1 && this.options.sortDesc.length === 1) {
        this.options.sorting = this.options.sortBy[0] + ',' + (this.options.sortDesc[0] ? 'desc' : 'asc')
      } else {
        this.options.sorting = 'proyecto.id' + ',' + 'asc'
      }
    }
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    }
  },
  watch: {
    options: {
      handler() {
        this.getProjects()
      },
      deep: true,
    },
    search: {
      handler() {
        this.getProjects()
      }
    },
    selectedFilterOption: {
      handler() {
        this.getProjects()
      }
    }
  },
  mounted() {
    this.getEU()
    this.getFilterOptions()
    this.getListEUByEmployee()
  }
}
</script>
