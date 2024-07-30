<template>
  <div >
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="getEstadosProyecto"
                         :add-function="addItem">
    </componente-cabecera>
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
    <!-- flag-proyectos para fechaBaja -->
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :flag-proyectos="false"
                        :itemPorDefecto="defaultEstadosProyecto"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :flagNombre="true"
                        :key = "componentKey"
                        >
    </componente-dialogo>
    <!--
    <componente-tabla :elements="filteredElements" 
                      :headers="headers" 
                      :call-edit="editItem"
                      :call-delete="deleteItem" 
                      :call-active-item="activateItem"></componente-tabla>
                      -->
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="filteredElements"
                                   :call-edit="editItem"
                                   :call-delete="deleteItem"
                                   :call-active-item="activateItem"
                                   :total-pages="optionsTable.totalPages"
                                   :total-items="optionsTable.totalItems"
                                   :loading-data="loadingData"
                                   :flagProyectos="false"
                                   @updateData="actualizarTablaEstadosProyecto"
    ></ComponenteTablaPaginacionBack>
  </div>
</template>

<script>
import {estadosProyectoService} from '@/services/mantenimiento/estadosProyecto.service'
//import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";


export default {
  components: {
   // componenteTabla,
    ComponenteCabecera,
    ComponenteDialogo,
    ComponenteTablaPaginacionBack,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      componentKey: 0,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagProyectos: false,
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      optionsTable: {
        page: 1,
        itemsPerPage: 10,
        totalItems: 0,
        totalPages: 0,
      },
      nuevo: false,
      filterActive: true,
      elements: [],
      elementsEstado : [], 
      dialogSave: false,
      search: '',
      ancho: '500px',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
      editedIndex: -1,
      editedItem: {
        idEstadoProyecto: -1,
        idCiaUsuarioAlta: '',
        nombre: ''
      },
      headers: [
        {
          text: this.$t('lName'),
          value: 'nombre',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: false,
          filterable: true,
          class: "headerTableColor"
        },
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '30%', class: "headerTableColor"}
      ],
      loadingData: false,
      defaultEstadosProyecto: {
        idEstadoProyecto: -1,
        nombre: '',
        fechaAlta: 0,
        idCiaUsuarioAlta: '',
        fechaModi: 0,
        idCiaUsuarioModi: '',
        fechaBaja: null,
        idCiaUsuarioBaja: ''
      }
    }
  },
  methods: {
    forceRerender(){
      this.componentKey += 1;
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
      this.nuevo = false
      if (!this.nuevo) {
        this.editedIndex = this.elements.indexOf(item)
        this.editedItem = Object.assign({}, item)
      }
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
              this.activateEstadoProyecto(item)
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
      this.deleteEstadosProyecto()
      this.closeDelete()
    },
    saveItemConfirm(editedItem) {
      this.sendEstadosProyecto(editedItem)
    },

    /*************************************************************************************************
     * Modificación: para que se quede guardado el número de items por página seleccionado,          *
     * se ha optado por separar en dos métodos el antiguo "getEstadosProyecto", que ahora solo       *
     * estará operativo cuando se entre de primeras (mounted), mientras que para actualizar la tabla *
     * con los nuevos items por página seleccionados, se utilizará "actualizarTablaEstadosProyecto", *
     * que opera con un evento emitido desde "ComponenteTablaPaginacionBack".                        *
     *************************************************************************************************/

     actualizarTablaEstadosProyecto(pageOptions) {
      this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.elements = []
      this.filterActive = this.$refs.componenteCabecera.filterActive
      
      this.optionsTable.itemsPerPage = pageOptions.itemsPerPage //Mediante el evento definido en el hijo, se actualiza la tabla.
      this.optionsTable.page = pageOptions.page

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      estadosProyectoService.retrieveEstadosProyecto( optionsAux, this.filterActive)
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

    getEstadosProyecto(pageOptions) {
      //activamos el LoadSpinner
      this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.elements = []
      this.filterActive = this.$refs.componenteCabecera.filterActive

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1
      this.loadingData = true

      estadosProyectoService.retrieveEstadosProyecto(optionsAux, this.filterActive)
          .then((response) => {
            this.elements = response.data.content
            this.optionsTable.totalItems = response.data.totalElements
            this.optionsTable.totalPages = response.data.totalPages
            this.loadingData = false
          })
          .catch((error) => {
            this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
                this.desactivaSpinner()
          }).finally(() => {
              this.desactivaSpinner()
            })
    },
    
    deleteEstadosProyecto() {
      this.message = this.$t('lDeleting')
      this.activaSpinner()
      estadosProyectoService.deleteEstadosProyecto(this.editedItem.idEstadoProyecto)
          .then(() => {
            this.getEstadosProyecto()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })
    },
    activateEstadoProyecto(item) {
      this.message = this.$t('lActivatingItem')
      this.activaSpinner();
      estadosProyectoService.activateEstadoProyecto(item)
          .then(() => {
            this.getEstadosProyecto()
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
    sendEstadosProyecto(editedItem) {
      this.message = this.$t('lSaving')
      this.activaSpinner()
      this.editedItem = editedItem
      if (this.editedItem.idEstadoProyecto === undefined) { // ---> Debe ser undefined y no "-1" para que guarde el nuevo estado a crear.
        estadosProyectoService.addEstadosProyecto(this.editedItem)
            .then(() => {
              this.getEstadosProyecto()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
              
            })
            .catch((error) => {
              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEstadoProyecto'),
                  false, false)
            })
            .finally(() => {
              this.close();
              this.desactivaSpinner()
            })
      } else {
        estadosProyectoService.updateEstadosProyecto(this.editedItem)
            .then(() => {
              this.getEstadosProyecto()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tWarning'),
                  this.$t('lEstadoProyecto'), false, false)
            })
            .finally(() => {
              this.close();
              this.desactivaSpinner()
            })
      }
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultEstadosProyecto)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewProyectState') : this.$t('tEditProyectState')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    filteredElements() {
      return this.elements.filter((element) => {
        let toSearch = element.nombre
        return (this.search ? !this.search.toLowerCase().split(' ').some(
              p => !toSearch.toLowerCase().includes(p)) : ' ')
      })
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.getEstadosProyecto()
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

</style>
