<template>
  <div >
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
        :persistent="isPersistent">
    </dialog-avisos>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"/>
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         @datosParaBuscar="buscarInformacion"
                         :flag-search-with-pagination-name="true"
                         :flag-filter-active="true"
                         :filter-active-function="getEU"
                         :add-function="addItem">
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :directores="directores"
                        :directorPlaceholder="directorPlaceholder"
                        :itemPorDefecto="defaultUE"
                        :flagNombre="true"
                        :flagUE="true"
                        @guardarDatos="saveItemConfirm"
                        :productManagers="productManagers"
                        :pmPlaceholder="pmPlaceholder"
                        :titulo="itemDialogTitle"
                        :key="componentKey">
    </componente-dialogo>
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="filteredElements"
                                   :call-edit="editItem"
                                   :call-delete="deleteItem"
                                   :call-active-item="activateItem"
                                   :total-pages="optionsTable.totalPages"
                                   :total-items="optionsTable.totalItems"
                                   @updateData="getEU"
                                   :optionsTable="optionsTable"
    ></ComponenteTablaPaginacionBack>
  </div>
</template>

<script>
import {unidadesEjecucionService} from '@/services/mantenimiento/unidadEjecucion.service'
import {empleadosService} from '@/services/mantenimiento/empleados.service'
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '@/components/ComponenteDialogo.vue';

export default {
  components: {
    ComponenteCabecera,
    ComponenteTablaPaginacionBack,
    ComponenteDialogo,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      componentKey:0, //Variable utilizada para refrescar el formulario de dar de alta un nuevo unidad de ejecucion.
      itemsPage: 10,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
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

      filterActive: true,
      nuevo: false,
      elements: [],
      ancho: '500px',
      emptyPM: {
        idCiaPM: -1,
        nombre: '',
        primerApellido: '',
        segundoApellido: ''
      },
      directores: [],
      productManagers: [],
      search: '',
      dialogSave: false,

      //Objeto para la paginación
      optionsTable: {
        page: 1,
        itemsPerPage: 10,
        totalItems: 0,
        totalPages: 0,
      },

      editedIndex: -1,
      editedItem: {
        idUnidadEjecucion: -1,
        nombre: null,
        idCiaDirector: null,
        idCiaPM: null
      },
      defaultUE: {
        idUnidadEjecucion: -1,
        nombre: null,
        fechaBaja: null,
        idCiaDirector: null,
        idCiaPM: null
      },
      headers: [
        {
          text: this.$t('lName'),
          value: 'nombre',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          class: "headerTableColor"
        },
        {
          text: this.$t('lDirector'),
          value: 'empleadoDirector',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lProductManager'),
          value: 'empleadoPM',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: false,
          filterable: false,
          class: "headerTableColor"
        },
        {
          text: this.$t('lState'),
          value: 'estado',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          class: "headerTableColor"
        },
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%', class: "headerTableColor"}
      ]
    }
  },
  mounted() {
    this.getEU(undefined, true)
    this.getEmpleadosPM()
    this.getDirectores()
  },
  methods: {
    forceRerender() {
      this.componentKey += 1;  
    },
    buscarInformacion(userTextFilter) {
      this.userTextFilter = userTextFilter
      this.getEU()
    },
    activaSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivaSpinner() {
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
        this.$refs.modalDialog.popUp();
      }
    },
    filterSearchFunction(search) {
      this.search = search
    },
    addItem() {
      this.nuevo = true
      this.editItem(this.editedItem)
      this.forceRerender() 
    },
    editItem(item) {
      this.nuevo = false

      if (!this.nuevo) {
        this.editedIndex = this.elements.indexOf(item)
        this.editedItem = { ...item };
      }
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = { ...item };
      this.gestionAvisos('question', this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
          true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.deleteItemConfirm()
            } else if (result.isDismissed) {
              this.closeDelete()
            }
          })
    },
    activateItem(item) {
      this.gestionAvisos('question', this.$t('tActivateItem'), this.$t('lActivateItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activateUnidadEjecucion(item)
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
    },
    close() {
      if (this.dialogSave) {
        this.dialogSave = false; // Cierra el diálogo de guardado sin restablecer los valores
      } else {
        if (!this.nuevo) {
          this.editedIndex = -1;
          this.editedItem = {};
        }
        this.nuevo = false;
        this.dialogSave = false;
      }
    },
    closeDelete() {
      this.resetearEditedItem()
    },
    deleteItemConfirm() {
      this.deleteEU()
      this.closeDelete()
    },
    saveItemConfirm(editedItem) {
      this.saveEU(editedItem)
      this.close()
    },
    deleteEU() {
      this.message = this.$t('lDeleting')
      unidadesEjecucionService.deleteEU(this.editedItem.idUnidadEjecucion)
          .then(() => {
            this.getEU()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))

          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.data.errorKey), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })
    },
    activateUnidadEjecucion(item) {
      this.message = this.$t('lActivatingItem')
      unidadesEjecucionService.activateUnidadEjecucion(item)
          .then(() => {
            this.getEU()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.data.errorKey), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })
    },
    saveEU(editedItem) {
      this.editedItem = editedItem;
      this.message = this.$t('lSaving');
      const serviceMethod = this.editedIndex === -1 ? unidadesEjecucionService.addEU : unidadesEjecucionService.updateEU;

      serviceMethod(this.editedItem)
        .then(() => {
          this.getEU();
          this.resetearEditedItem();
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t(this.editedIndex === -1 ? 'lRegisterAlert' : 'lEditAlert'), false, false);
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false)
        })
        .finally(() => {
          this.desactivaSpinner();
        });
    },
    getEU(pageOptions, showSpinner = false) {
      //activamos el LoadSpinner
      if (showSpinner)
        this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.elements = []
      this.filterActive = this.$refs.componenteCabecera.filterActive

      /************************************************************************
       * Modificación: se ha creado una variable nueva "this.itemsPage"       *
       * con la que poder guardar el último valor de items/pag seleccionado,  *
       * así cada vez que borre, se pulse "Activas" o se haga una búsqueda,   *
       * cómo "pageOptions" es undefined, pues que se cargue el último valor. *
       ************************************************************************/

      if (pageOptions === undefined) {
        this.optionsTable.page = 1
        this.optionsTable.itemsPerPage = /*10*/this.itemsPage
      } else {
        this.optionsTable.page = pageOptions.page
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
        this.itemsPage = pageOptions.itemsPerPage
      }

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      unidadesEjecucionService.getUnidadesEjecicion(this.filterActive, this.userTextFilter, optionsAux)
        .then((response) => {
          this.elements = response.data.content
          this.optionsTable.totalItems = response.data.totalElements
          this.optionsTable.totalPages = response.data.totalPages
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.data.errorKey), false, false)
        })
        .finally(()=>{
          if (showSpinner)
            this.desactivaSpinner();
        })
    },
    getEmpleadosPM() {
      let idPuestoPM = 12
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      empleadosService.getEmployeesByIdPuesto(idPuestoPM,userLogged)
        .then((response) => {
          this.productManagers = response.data
          this.desactivaSpinner()
        })
        .catch((error) => {
          this.desactivaSpinner()
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.data.errorKey), false, false)
        })
    },
    getDirectores() {
      let idRolDirector = 4
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      empleadosService.getEmployeesByIdRol(idRolDirector,userLogged)
          .then((response) => {
            this.desactivaSpinner()
            this.directores = response.data
          })
          .catch((error) => {
            this.desactivaSpinner()
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.data.errorKey), false, false)
          })
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = { ...this.defaultPosition };
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1;
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewEU') : this.$t('tEditEU')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    directorPlaceholder() {
      if (this.editedItem.idCiaDirector && this.editedItem.empleadoDirector) {
        return this.editedItem.empleadoDirector.nombre + ' ' + this.editedItem.empleadoDirector.primerApellido + ' ' + this.editedItem.empleadoDirector.segundoApellido
      }
      return this.$t('lRequiredPlaceholder')
    },
    pmPlaceholder() {
      if (this.editedItem.idCiaPM && this.editedItem.empleadoPM) {
        return this.editedItem.empleadoPM.nombre + ' ' + this.editedItem.empleadoPM.primerApellido + ' ' + this.editedItem.empleadoPM.segundoApellido
      }
      return null
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    filteredElements() {
      if (!this.search) {
        return this.elements;
      }

      let searchTerm = this.search.normalize('NFD').replace(/[\u0300-\u036f]/g, "").toLowerCase();

      return this.elements.filter((element) => {
        let toSearch = element.nombre ? element.nombre.normalize('NFD').replace(/[\u0300-\u036f]/g, "").toLowerCase() : '';
        return searchTerm.split(' ').every(p => toSearch.includes(p));
      });
    }
  }
}
</script>

<style>
  tbody tr:nth-of-type(odd) {
    background-color: rgba(0, 0, 0, .03) !important;
  }

  .v-data-table > .v-data-table__wrapper > table > thead > tr > th {
    font-size: 18px !important;
  }

  :focus {
    outline: none;
  }
</style>
