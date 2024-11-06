<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <load-spinner
        :dialogLoadSpinner="dialogLoadSpinner"
        :message="message"
    />
    <v-dialog
        v-model="dialogEmpleadoSelector"
        persistent
        max-width="70%"
        hide-overlay
        transition="dialog-bottom-transition"
        @click:outside="cancel">
      <v-card color="background3" class="pa-10">
        <v-row class="pb-4" v-if="pageTitleFinal">
          <h2 class="ml-3">{{ this.pageTitleFinal }}</h2>
        </v-row>
        <!-- filtro de búsqueda y el botón de alta -->
        <v-row>
          <v-col cols="12">
            <v-text-field
                outlined
                class="text-field-class"
                v-model="search"
                @input="updateFilter"
                append-icon="mdi-magnify"
                :label="$t('lFilterCiaCode')"
                single-line
                hide-details
            ></v-text-field>
          </v-col>
        </v-row>
        <v-row>
          <v-checkbox v-model="filterActive" @change="toggleFilterCheckbox(filterActive)" class="ml-3" hide-details
                      :label="$t('lSeeActive')"></v-checkbox>
        </v-row>

        <componente-tabla-selecable-pagination
            ref="componenteTablaSelecable"
            :selection="singleSelection"
            :item-key="itemKey"
            :total-items="optionsTable.totalItems"
            :total-pages="optionsTable.totalPages"
            :elements="flagAllEmployees ? allElements : elements"
            :headers="headers"
            :key="componenteKey"
            :flag-all-employees="true"
            @getAllElements="getAllElements"
            @updateData="retrieveEmpleados"
            @saveObjects="saveEmpleados">
        </componente-tabla-selecable-pagination>

        <v-row class="mt-4 justificacion-botonera">
            <v-btn
                class="ml-3 mr-4"
                color="primary"
                @click="save"
            >
              {{ $t('bSave') }}
            </v-btn>
            <v-btn
                class="mr-2"
                :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                @click="cancel"
            >
              {{ $t('bCancel') }}
            </v-btn>
        </v-row>
      </v-card>
    </v-dialog>
  </div>
</template>
<script>
import {empleadosService} from '@/services/mantenimiento/empleados.service.js'
import dialogAvisos from "@/components/Avisos/Dialog";
import componenteTablaSelecablePagination from '../ComponenteTablaSelecablePagination.vue';
import loadSpinner from "@/components/LoadSpinner";

const GESTION_PROYECTOS = 'proyectos';
const PL_EMPLEADOS_EQUIPO = 'PLEmpleadosEquipo';

const CONSULTA_IAS = 'consultaIAs';
const CONSULTA_PL = 'responsableTécnico';

const GET_RT = 'getResponsablesTecnicos';
const GET_RC = 'getResponsablesComerciales';
const GET_MANAGERS = 'getManagers';
const SOLICITUD_SOBREESFUERZO = 'solicitudSobreesfuerzo'


export default {
  components: {
    dialogAvisos,
    componenteTablaSelecablePagination,
    loadSpinner
  },
  name: 'empleadoSelector',
  props: {
    flagAllEmployees: {type: Boolean},
    flagPLMngDir: {type: Boolean},
    dialogEmpleadoSelector: {
      type: Boolean,
      default: false
    },
    empleadoSelected: null,

    pageTitle: {
      type: String,
      default: null
    },
    // Multi-selection enable
    singleSelection: {
      type: Boolean,
      default: false
    },
    employeeAsigned2Manager: {
      type: Boolean,
      default: false
    },
    flagSelectorRT: {
      type: Boolean,
      default: false,
    },
    flagSelectorRC: {
      type: Boolean,
      default: false
    },
    flagManagers: {
      type: Boolean,
      default: false
    },
  },
  data() {
    return {
      componenteKey: 0,
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      userTextFilter: '',
      dialogLoadSpinner: false,
      message: '',
      optionsTable: {
        page: 1,
        itemsPerPage: 5,
        totalItems: 0,
        totalPages: 0,
        sortBy: ['empleado.idCiaEmpleado'],
        sortDesc: [true],
        sorting: 'idCiaEmpleado' + ',' + 'asc'
      },

      optionsTableAllElements: {
        page: 0,
        itemsPerPage: 5,
        totalItems: 0,
        totalPages: 0,
        sortBy: ['empleado.idCiaEmpleado'],
        sortDesc: [true],
        sorting: 'idCiaEmpleado' + ',' + 'asc'
      },
      selectedAllElements: [],
      usserLoggedIn: {},
      idCiaUsserLoggedIn: null,
      elements: [],
      allElements: [],
      esAdmin: false,
      esRT: false,
      esManager: false,
      esValidador: false,
      esRC: false,
      rolesEmployee: {},
      search: '',
      itemKey: 'idCiaEmpleado',
      loadingData: false,
      selectedEmpleado: [{}],
      afterSelectionEmpleado: [{}],
      headers: [
        {
          text: this.$t('lCode'),
          value: 'idCiaEmpleado',
          align: 'left',
          sortable: true,
          filterable: true,
          width: 'auto',
          class: 'headerTableColor'
        },
        {
          text: this.$t('lName'),
          value: 'nombreCompletoEmpleado',
          align: 'left',
          sortable: true,
          filterable: true,
          width: 'auto',
          class: 'headerTableColor'
        },
        /*{
          text: this.$t('lManager'),
          value: 'nombreCompletoManager',
          align: 'left',
          sortable: true,
          filterable: true,
          width: 'auto',
          class: 'headerTableColor'
        }*/
      ],

      filterActive: true,
      vistaOrigen: "",
      idCiaEmpleado: null,
    }
  },
  watch: {
    //Actualización de variables al cerrar el dialog
    dialogEmpleadoSelector(newValue) {
      if (!newValue) {
        this.$refs.componenteTablaSelecable.selectedObject = []
        this.$refs.componenteTablaSelecable.pageOptions.page = 1
        this.$refs.componenteTablaSelecable.pageOptions.itemsPerPage = 5
        this.filterActive = true
      }
    },
    //En el caso en el que cambie la ruta, se resetean los parámetros
    '$route.params.originView': {
      handler: function (search) {
        if (this.vistaSelector !== search) {
          this.vistaSelector = search
          this.search = ''
          this.elements = []
        }
      },
      deep: true,
      immediate: true
    }
  },
  methods: {
    forceRerender() {
        this.componenteKey += 1;
      },
    activaSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp()
      }
    },
    updateFilter() {
      clearTimeout(this.timer)
      this.timer = setTimeout(() => {
        this.retrieveEmpleados()
        if (this.$refs.componenteTablaSelecable.allElementsSelected) {
          this.getAllElements()
        }

      }, 500)
    },

    /***************************************************************************
     * Modificación: se añade al objeto "pageOptions" una nueva variable para  *
     * poder diferenciar el caso de pulsar el desplegable de cuantos registros *
     * se quieren mostrar por página, del de cambiar de página en los números  *
     * que se muestran abajo. No ha hecho falta refresar el formulario.        *
     ***************************************************************************/

    retrieveEmpleados: function (pageOptions) {
      this.elements = []
      this.loadingData = true
      if (pageOptions !== undefined) {
        if(pageOptions.numPag == true) //Cambiar de página.
        {
          this.optionsTable.page = pageOptions.page
          this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
        }
        else if (pageOptions.numPag == false) //Desplegable para items por página.
        {
          this.optionsTable.page = pageOptions.page
          this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
        }
        else
        {
          this.optionsTable.page = 1
          this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
        }
        //this.forceRerender();

      } else {
        this.optionsTable.page = 1
        this.optionsTable.itemsPerPage = 5
      }

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      if (this.$route.name !== GESTION_PROYECTOS) {
        if (this.flagManagers) {
          this.originView = GET_MANAGERS
        } else if (this.$route.params.originView === CONSULTA_PL) {
          this.originView = this.$route.params.originView
        }else if(this.$route.name === PL_EMPLEADOS_EQUIPO){
          this.flagPLMngDir = true
        } else {
          if (this.$route.params.originView === undefined) {
            this.originView = this.$route.name
          } else {
            this.originView = this.$route.params.originView
          }
        }
      } else {
        if (this.flagSelectorRT) {
          this.originView = GET_RT
        } else if (this.flagSelectorRC) {
          this.originView = GET_RC
        }
      }

     if(this.filterActive===null){
      this.filterActive=false
     }

     let userLogged1 = JSON.parse(this.$store.getters.user).idCiaEmpleado
      let params = {
        pageOptions: optionsAux,
        userTextFilter: this.search,
        filterActive: this.filterActive,
        originView: this.originView,
        idCiaEmpleado: this.idCiaEmpleado,
        userLogged: userLogged1
      }
      this.userTextFilter = this.search;
      if (this.flagAllEmployees){
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        empleadosService.getAllEmployees(this.filterActive, this.userTextFilter, optionsAux, userLogged)
        .then((response) => {
          this.desactivarSpinner()
          this.allElements = response.data.content
          this.optionsTable.totalItems = response.data.totalElements
          this.optionsTable.totalPages = response.data.totalPages
          for(let empleado of this.allElements){
          if (empleado.manager.nombre){
            empleado.manNombre = empleado.manager.nombre;
            empleado.manPrimerApellido = empleado.manager.primerApellido;
          }
        }
        })

        .catch((error) => {
          this.desactivarSpinner()
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
        })
      }else if(this.flagPLMngDir){
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        empleadosService.getEmployeesPlsMngsDirs(this.filterActive, this.userTextFilter, optionsAux, userLogged)
        .then((response) => {
          if (response.data.content.length != 0) {
            this.elements = response.data.content
            this.optionsTable.totalPages = response.data.totalPages
            this.optionsTable.totalItems = response.data.totalElements
          }
          this.loadingData = true
        })
        .catch((error) => {
          this.loadingData=false
        })
      }
      else{
        empleadosService.getSelectorEmpleados(params)
        .then((response) => {
          if (response.data.content.length != 0) {
            this.elements = response.data.content
            this.optionsTable.totalPages = response.data.totalPages
            this.optionsTable.totalItems = response.data.totalElements
          }
          this.loadingData = true
        })
        .catch((error) => {
          this.loadingData=false
        })
      }
    },

    getAllElements: function () {
      this.message = 'Cargando empleados...'
      this.activaSpinner()

      this.$refs.componenteTablaSelecable.selectedObject = []
      this.optionsTableAllElements.itemsPerPage = this.optionsTable.totalItems

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTableAllElements))
      optionsAux.page = optionsAux.page - 1


      let params = {
        pageOptions: optionsAux,
        userTextFilter: this.search,
        filterActive: this.filterActive,
        originView: this.originView,
        idCiaEmpleado: this.idCiaEmpleado
      }

      empleadosService.getSelectorEmpleados(params)
          .then((response) => {
            if (response.data.content.length !== 0) {
              this.$refs.componenteTablaSelecable.selectedObject = response.data.content
            } 
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    cancel() {
      this.search = ''
      this.$emit('cancel')
      this.selectedEmpleado = this.afterSelectionEmpleado;
      this.retrieveEmpleados();
    },
    /**Almacena los elementos traídos desde el hijo */
    saveEmpleados(empleados) {
      if (this.$refs.componenteTablaSelecable.allElementsSelected) {
        this.selectedEmpleado = this.$refs.componenteTablaSelecable.selectedObject
      } else {
        this.selectedEmpleado = empleados
      }
    },
    save() {
      this.search = ''
      if (this.singleSelection) {
        this.$emit('save', this.selectedEmpleado)
        this.afterSelectionEmpleado = this.selectedEmpleado
      } else {
        let realSelectedEmpleado = this.selectedEmpleado
        realSelectedEmpleado = realSelectedEmpleado.filter((empleado) => {
          return typeof empleado['idCiaEmpleado'] !== 'undefined'
        })

        this.$emit('save', realSelectedEmpleado)
        this.afterSelectionEmpleado = this.selectedEmpleado
      }
      this.retrieveEmpleados();
    },
    toggleFilterCheckbox(filterActive) {
      this.retrieveEmpleados(this.optionsTable)
    },
    reset() {
      this.retrieveEmpleados()
    }
  },

  computed: {
    pageTitleFinal() {
      if (this.pageTitle == null) {
        return this.$t('tSelectEmployee')
      } else {
        return this.pageTitle
      }
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.retrieveEmpleados()
  }
}
</script>
