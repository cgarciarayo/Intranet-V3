<template>
  <div>
    <dialog-avisos ref="modalDialog" :string="stringAviso" :title="titleAviso" :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon" :flag-button-cancel-or-reject="buttonAccpetOrReject" :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation" :text-area-label="labelTextArea" :persistent="isPersistent">
    </dialog-avisos>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner" :message="message" />
    <v-dialog v-model="dialogProyectoSelector" persistent max-width="70%" hide-overlay
      transition="dialog-bottom-transition" @click:outside="cancel">
      <v-card color="background3" class="pa-10">
        <v-row class="pb-4" v-if="pageTitleFinal">
          <h2 class="ml-3">{{ this.pageTitleFinal }}</h2>
        </v-row>
        <!-- Card con el filtro de búsqueda y el botón de alta  -->
        <v-row>
          <v-col cols="12">
            <v-text-field outlined class="text-field-class" v-model="search" @input="updateFilter"
              append-icon="mdi-magnify" :label="$t('lFilterProjects')" single-line hide-details></v-text-field>
          </v-col>
        </v-row>
        <v-row>
          <v-checkbox v-model="filterActive" @change="toggleFilterCheckbox" class="ml-3" hide-details
            :label="$t('lSeeActive')"></v-checkbox>
        </v-row>
        <componente-tabla-selecable-pagination ref="componenteTableSelecable" :selection="singleSelection"
          :item-key="itemKey" :total-items="optionsTable.totalItems" :total-pages="optionsTable.totalPages"
          :elements="elements" :headers="headers" @getAllElements="getAllElements" @updateData="retrieveProyectos"
          @saveObjects="saveProyectos">
        </componente-tabla-selecable-pagination>

        <v-row class="mt-4 justificacion-botonera">
          <v-btn class="ml-3 mr-4" color="primary" @click="save">
            {{ $t('bSave') }}
          </v-btn>
          <v-btn :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }" @click="cancel">
            {{ $t('bCancel') }}
          </v-btn>
        </v-row>
      </v-card>
    </v-dialog>
  </div>
</template>
<script>
import { gestionProyectosService } from '@/services/proyectos/gestionProyectos.service'
import dialogAvisos from "@/components/Avisos/Dialog";
import componenteTablaSelecablePagination from '../ComponenteTablaSelecablePagination.vue';
import loadSpinner from "@/components/LoadSpinner";

export default {
  name: 'proyectoSelector',
  components: {
    dialogAvisos,
    loadSpinner,
    componenteTablaSelecablePagination
  },
  props: {
    dialogProyectoSelector: {
      type: Boolean,
      default: false
    },
    proyectoSelected: null,

    pageTitle: {
      type: String,
      default: null
    },
    proyectosList: {
      type: Array,
      default: null
    },
    // Multi-selection enable
    singleSelection: {
      type: Boolean,
      default: false
    },
    solicitudSobreesfuerzo: {
      type: Boolean,
      default: false
    },
    empleadoSeleccionadoSolicitudSobreesfuerzo: {
      type: Array,
      default: null
    },
  },
  data() {
    return {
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

      dialogLoadSpinner: false,
      message: '',

      usserLoggedIn: {},
      idCiaUsserLoggedIn: null,
      esRT: false,
      rolesEmployee: {},
      esAdmin: false,
      esRC: false,
      esDirector: false,
      esValidador: false,
      esManager: false,

      elements: [],
      proyectos: [{}],
      selectedProyecto: [],
      afterSelectionProyecto: [{}],
      emptySelection: [{}],
      search: '',
      itemKey: 'idProyecto',
      loadingData: false,

      optionsTable: {
        page: 1,
        itemsPerPage: 5,
        totalItems: 0,
        totalPages: 0,
        sortBy: ['proyecto.idProyecto'],
        sortDesc: [true],
        sorting: 'idProyecto' + ',' + 'asc'
      },

      optionsTableAllElements: {
        page: 0,
        itemsPerPage: 5,
        totalItems: 0,
        totalPages: 0,
        sortBy: ['proyecto.idProyecto'],
        sortDesc: [true],
        sorting: 'idProyecto' + ',' + 'asc'
      },

      headers: [
        {
          text: this.$t('lCode'),
          value: 'idProyecto',
          align: 'left',
          sortable: true,
          filterable: true,
          class: 'headerTableColor'
        },
        {
          text: this.$t('lName'),
          value: 'nombre',
          align: 'left',
          sortable: true,
          filterable: true,
          class: 'headerTableColor'
        },
        // { text: this.$t('lCodeFather'), value: 'proyectoPadre.idProyecto', align: 'left', sortable: true, filterable: true, width: '18%' },
        {
          text: this.$t('lStartDate'),
          value: 'fechaInicio',
          align: 'left',
          sortable: true,
          filterable: true,
          class: 'headerTableColor'
        },
        {
          text: this.$t('lEndDate'),
          value: 'fechaFin',
          align: 'left',
          sortable: true,
          filterable: true,
          class: 'headerTableColor'
        },
        {
          text: this.$t('lState'),
          value: 'estadoProyecto',
          align: 'left',
          sortable: true,
          filterable: true,
          class: 'headerTableColor'
        },
      ],

      filterActive: true,
      selectedAllElements: [],
    }
  },

  methods: {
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

      if (this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp()
      }

    },

    getAllElements() {

      this.message = 'Cargando proyectos...'
      this.activaSpinner()

      this.$refs.componenteTableSelecable.selectedObject = []
      this.optionsTableAllElements.itemsPerPage = this.optionsTable.totalItems

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTableAllElements))
      optionsAux.page = optionsAux.page - 1

      let params = {
        pageOptions: optionsAux,
        userTextFilter: this.search.toString(),
        filterActive: this.filterActive,
        originView: this.$route.name == 'consultaRentabilidad' ? this.$route.params.originView : this.$route.name
      }
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      gestionProyectosService.getSelectorProjects(params,userLogged)
        .then((response) => {

          if (response.data.content.length !== 0) {
            this.$refs.componenteTableSelecable.selectedObject = response.data.content
          } else {
            if (this.dialogProyectoSelector) {
              this.gestionAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoProjects"), false, false)
            }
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

    toggleFilterCheckbox() {
      this.optionsTable.page=1;
      this.retrieveProyectos(
        {
          //Mantiene el valor actualizado de la página y los elementos por página
          page: this.optionsTable.page,
          itemsPerPage: this.optionsTable.itemsPerPage // Mantener el valor actual
        })
    },
    updateFilter() {
      clearTimeout(this.timer)
      this.timer = setTimeout(() => {
          this.retrieveProyectos({
          //Mantiene el valor actualizado de la página y los elementos por página
          page: this.optionsTable.page,
          itemsPerPage: this.optionsTable.itemsPerPage // Mantener el valor actual
        })
        if (this.$refs.componenteTableSelecable.allElementsSelected) {
          this.getAllElements()
        }
      }, 500)
    },

    retrieveProyectos(pageOptions) {
      this.elements = []
      this.loadingData = true

      if (pageOptions === undefined) {
        pageOptions = {
           //Mantiene el valor actualizado de la página y los elementos por página
          page: 1,
          itemsPerPage: this.optionsTable.itemsPerPage, // Mantener el valor actual
          sortBy: this.optionsTable.sortBy,
          sortDesc: this.optionsTable.sortDesc,
          sorting: this.optionsTable.sorting
        };
      } else {
        this.optionsTable.page = pageOptions.page
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
      }
   
      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      let params = {}

      if (this.solicitudSobreesfuerzo) {
        params = {
          pageOptions: optionsAux,
          userTextFilter: this.search.toString(),
          filterActive: this.filterActive,
          originView: this.$route.name,
          idCiaEmpleadoSeleccionado: this.empleadoSeleccionadoSolicitudSobreesfuerzo[0].idCiaEmpleado !== undefined ?
            this.empleadoSeleccionadoSolicitudSobreesfuerzo[0].idCiaEmpleado : null
        }
      } else {
        params = {
          pageOptions: optionsAux,
          userTextFilter: this.search.toString(),
          filterActive: this.filterActive,
          originView: this.$route.name == 'consultaRentabilidad' ? this.$route.params.originView : this.$route.name,
          idCiaEmpleadoSeleccionado: null
        }
      }
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      gestionProyectosService.getSelectorProjects(params,userLogged)
        .then((response) => {
          if (response.data.content.length !== 0) {
            this.elements = response.data.content
            this.optionsTable.totalPages = response.data.totalPages
            this.optionsTable.totalItems = response.data.totalElements
          } else {
            if (this.dialogProyectoSelector) {
              this.gestionAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoProjects"), false, false)
            }
          }

          this.loadingData = false
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    cancel() {
      this.$emit('cancel'),
        this.search = '',
        this.retrieveProyectos(),
        this.selectedProyecto = this.proyectos
    },
    /**Almacena los elementos traídos desde el hijo */
    saveProyectos(proyectos) {

      if (this.$refs.componenteTableSelecable.allElementsSelected) {
        this.selectedProyecto = this.$refs.componenteTableSelecable.selectedObject
      } else {
        this.selectedProyecto = proyectos
      }

    },
    save() {
      this.search = '';
      switch (Object.prototype.toString.call(this.selectedProyecto)) {
        case '[object Array]':
          // Es un arreglo
          break;
        case '[object Object]':
          this.selectedProyecto = [this.selectedProyecto]
          break;
        default:
        // Es cualquier otro tipo incluyendo "Null", "Undefined",
        // "Arguments", "Boolean", "Date", "Error", "Function", "JSON", "Math",
        // "Number", "RegExp" y "String"
      }

      this.$emit('save', this.selectedProyecto)
      this.afterSelectionProyecto = this.selectedProyecto
      this.retrieveProyectos();
    },
  },

  computed: {
    pageTitleFinal() {
      if (this.pageTitle == null) {
        return this.$t('tSelectProject')
      } else {
        return this.pageTitle
      }
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  watch: {
    //Actualización de variables al cerrar el dialog
    dialogProyectoSelector(newValue) {
      if (!newValue) {
        this.$refs.componenteTableSelecable.selectedObject = []
        this.$refs.componenteTableSelecable.pageOptions.page = 1
        this.$refs.componenteTableSelecable.pageOptions.itemsPerPage = 5
        this.filterActive = true
      }
    },
    proyectoSelected: function () {
      if (this.singleSelection) {
        this.afterSelectionProyecto[0] = this.selectedProyecto[0] = this.proyectoSelected
      } else {
        this.afterSelectionProyecto = this.selectedProyecto = this.proyectoSelected
      }
    },
    proyectosList: function () {
      this.elements = this.proyectosList
    },

    empleadoSeleccionadoSolicitudSobreesfuerzo(newValue, oldValue) {
      if (newValue[0] !== undefined) {
        this.retrieveProyectos()
      }
    },

    //En el caso en el que cambie la ruta, se resetean los parámetros
    '$route.params.originView': {
      handler: function (search) {
        if (this.vistaSelector !== search) {
          this.vistaSelector = search
          this.search = ''
        }
      },
      deep: true,
      immediate: true
    }
  },
  mounted() {
    if (this.proyectosList != null)
      this.elements = this.proyectosList
    if (!this.solicitudSobreesfuerzo) {
      this.retrieveProyectos()
    }

  }
}
</script>
