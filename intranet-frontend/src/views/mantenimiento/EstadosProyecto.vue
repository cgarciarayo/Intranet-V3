<template>
  <div >
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="false"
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
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultEstadosProyecto"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :flagNombre="true">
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
                                   @updateData="getEstadosProyecto"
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
    },
    editItem(item) {
      if (!this.nuevo) {
        this.editedIndex = this.elements.indexOf(item)
        this.editedItem = Object.assign({}, item)
      }
      if (this.editedIndex === -1) {
        this.nuevo = true
      } else this.nuevo = false
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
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
    getEstadosProyecto(pageOptions) {
      //activamos el LoadSpinner
      console.log("getEstadosProyecto")
      this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.filterActive = this.$refs.componenteCabecera.filterActive
      console.log(pageOptions)
      if (pageOptions === undefined) {
        this.optionsTable.page = 1
        this.optionsTable.itemsPerPage = 10
      } else {
        this.optionsTable.page = pageOptions.page
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
      }
      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1
      this.elements = []
      this.loadingData = true
      estadosProyectoService.retrieveEstadosProyecto(optionsAux, this.filterActive)
          .then((response) => {
            console.log(response.data)
            /*this.elements = response.data.content
            this.optionsTable.totalItems = response.data.totalElements
            this.optionsTable.totalPages = response.data.totalPages*/

            //Se guardan tan sólo ACUERDO, FINALIZADO, PEDIDO, PROPUESTA, PERDIDA Y CIERRE

            optionsAux.itemsPerPage = response.data.totalElements
            
            estadosProyectoService.retrieveEstadosProyecto(optionsAux, this.filterActive).then((response) =>{
              console.log(response)

              this.optionsTable.totalItems = response.data.totalElements
              this.optionsTable.totalPages = response.data.totalPages

              for(let i=0; i<response.data.totalElements; i++){
                let estado = response.data.content[i].idEstadoProyecto
                if( estado == 3 || estado == 4 || estado == 6 || estado == 351 || estado == 5 || estado == 7){
                  this.elements.push( response.data.content[i] )
                }
              }
              console.log(this.elements)

              this.loadingData = false
            }).catch((error) => {
              this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivaSpinner()
            })

          })
          .catch((error) => {
            this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)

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
      if (this.editedItem.idEstadoProyecto === -1) {
        estadosProyectoService.addEstadosProyecto(this.editedItem)
            .then(() => {
              this.getEstadosProyecto()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
              
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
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
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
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
