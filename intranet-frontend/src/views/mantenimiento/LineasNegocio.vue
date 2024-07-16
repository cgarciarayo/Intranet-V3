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
                         flag-filter-active
                         :filter-active-function="getLineasNegocio"
                         :add-function="addItem"
    >
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultUE"
                        :flagLN="true"
                        :unidades-ejecucion="unidadesEjecucion"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :key = "componentKey"
                        >
    </componente-dialogo>
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="elements"
                                   :call-edit="editItem"
                                   :call-delete="deleteItem"
                                   :call-active-item="activateItem"
                                   :total-pages="optionsTable.totalPages"
                                   :total-items="optionsTable.totalItems"
                                   @updateData="actualizarTablaLineasNegocio"
    ></ComponenteTablaPaginacionBack>
  </div>
</template>

<script>
import {lineasNegocioService} from '@/services/mantenimiento/lineasNegocio.service'
import {empleadosService} from '@/services/mantenimiento/empleados.service'
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';
import { unidadesEjecucionService } from '@/services/mantenimiento/unidadEjecucion.service'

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
      componentKey: 0,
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
        idLineasNegocio: -1,
        nombre: null,
        idCiaDirector: null,
        idCiaPM: null
      },
      defaultUE: {
        idLineasNegocio: -1,
        nombre: null,
        fechaBaja: null,
        idCiaDirector: null,
        idCiaPM: null
      },
      unidadesEjecucion: [],
     /* headers: [
        {
          text: this.$t('lBL'),
          value: 'lineaNegocio',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          class: "headerTableColor"
        },
        {
          text: this.$t('lEU'),
          value: 'unidadEjecucion',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lEmployeeJoiningDate'),
          value: 'fechaAlta',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          filterable: true,
          class: "headerTableColor",
          formatter: this.formatDate
        },
        {
          text: this.$t('lEmployeeLeavingDate'),
          value: 'fechaBaja',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          filterable: true,
          class: "headerTableColor",
          formatter: this.formatDate
        },
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%', class: "headerTableColor"}
      ]*/
    }
  },
  mounted() {
    this.getLineasNegocio()
    this.getUnidadesEjecucion()
  },
  methods: {
    forceRerender(){
      this.componentKey += 1;
    },
    getUnidadesEjecucion() {
      unidadesEjecucionService.getAllUnits()
          .then((response) => {
            this.unidadesEjecucion = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    buscarInformacion(userTextFilter) {
      this.userTextFilter = userTextFilter
      this.getLineasNegocio()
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
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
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
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.gestionAvisos('question', this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
          true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.editedItem = Object.assign({}, item) //Modificación: para que no aparezca el formulario pre-rellenado, solo se...
              this.deleteItemConfirm()                 //...cogen los datos cuando se confirma el borrado.
              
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
              this.activateLineasNegocio(item)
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
          this.editedItem = Object.assign({}, {});
        }
        this.nuevo = false;
        this.dialogSave = false;
      }
    },
    closeDelete() {
      this.resetearEditedItem()
    },
    deleteItemConfirm() {
      this.deleteLineasNegocio()
      this.closeDelete()
    },
    saveItemConfirm(editedItem) {
      this.saveLineasNegocio(editedItem)
      this.close()
    },
    deleteLineasNegocio() {
      this.message = this.$t('lDeleting')
      this.activaSpinner()
      lineasNegocioService.deleteLineasNegocio(this.editedItem.idLineaNegocio)
          .then(() => {
            this.getLineasNegocio()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))

          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })
    },
    activateLineasNegocio(item) {
      this.message = this.$t('lActivatingItem')
      this.activaSpinner()
      lineasNegocioService.activateLineasNegocio(item.idLineaNegocio)
          .then(() => {
            this.getLineasNegocio()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })
    },
    saveLineasNegocio(editedItem) {
      this.message = this.$t('lSaving')
      this.activaSpinner()
      this.editedItem = editedItem
      if (this.editedIndex === -1) {
        lineasNegocioService.addLineasNegocio(this.editedItem)
            .then(() => {
              this.getLineasNegocio()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.data["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivaSpinner()
            })
      } else {
        lineasNegocioService.updateLineasNegocio(this.editedItem)
            .then(() => {
              this.getLineasNegocio()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.data["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivaSpinner()
            })
      }
    },

    /*************************************************************************************************
     * Modificación: para que se quede guardado el número de items por página seleccionado,          *
     * se ha optado por separar en dos métodos el antiguo "getLineasNegocio", que ahora solo         *
     * estará operativo cuando se entre de primeras (mounted), mientras que para actualizar la tabla *
     * con los nuevos items por página seleccionados, se utilizará "actualizarTablaLineasNegocio",   *
     * que opera con un evento emitido desde "ComponenteTablaPaginacionBack".                        *
     *************************************************************************************************/

    actualizarTablaLineasNegocio(pageOptions) {
      this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.elements = []
      this.filterActive = this.$refs.componenteCabecera.filterActive
      
      this.optionsTable.itemsPerPage = pageOptions.itemsPerPage //Mediante el evento definido en el hijo, se actualiza la tabla.
      this.optionsTable.page = pageOptions.page

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      lineasNegocioService.getAllByFilter(this.userTextFilter, this.filterActive, optionsAux)
          .then((response) => {
            this.elements = response.data.content
            this.optionsTable.totalItems = response.data.totalElements
            this.optionsTable.totalPages = response.data.totalPages
            this.desactivaSpinner()
          })
          .catch((error) => {
            this.desactivaSpinner()
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getLineasNegocio(pageOptions) {
      //activamos el LoadSpinner
      this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.elements = []
      this.filterActive = this.$refs.componenteCabecera.filterActive
      
      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      lineasNegocioService.getAllByFilter(this.userTextFilter, this.filterActive, optionsAux)
          .then((response) => {
            this.elements = response.data.content
            this.optionsTable.totalItems = response.data.totalElements
            this.optionsTable.totalPages = response.data.totalPages
            this.desactivaSpinner()
          })
          .catch((error) => {
            this.desactivaSpinner()
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultPosition)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    headers() {
      const headersGenerales = [
      {
          text: this.$t('lBL'),
          value: 'lineaNegocio',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          class: "headerTableColor"
        },
        {
          text: this.$t('lEU'),
          value: 'unidadEjecucion',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          filterable: true,
          class: "headerTableColor"
        },
        
      ];

      const headerActivos = {
          text: this.$t('lEmployeeJoiningDate'),
          value: 'fechaAlta',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          filterable: true,
          class: "headerTableColor"
      };

      const headerNoActivos = {
          text: this.$t('lEmployeeLeavingDate'),
          value: 'fechaBaja',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          filterable: true,
          class: "headerTableColor"
      };

      const headerFinal = {
         value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%', class: "headerTableColor" 

      };

      return this.filterActive ? [...headersGenerales, headerActivos, headerFinal] : [...headersGenerales, headerActivos, headerNoActivos, headerFinal];
     
    },

    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewLineasNegocio') : this.$t('tEditLineasNegocio')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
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
