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
                         :flag-search="true"
                         :search="search"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="retrieveEstadosOferta"
                         :add-function="addItem">
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultPosition"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :flagNombre="true"
                        :key="componentKey"
                        >
    </componente-dialogo>
    <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :call-active-item="activateItem"></componente-tabla>
  </div>
</template>

<script>
import {estadosOfertaService} from '@/services/mantenimiento/estadosOferta.service.js'
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';

export default {
  components: {
    componenteTabla,
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos,
    ComponenteDialogo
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
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,

      nuevo: false,
      filterActive: true,
      elements: [],
      dialogSave: false,
      search: '',
      ancho: '500px',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
      editedIndex: -1,
      editedItem: {
        idEstadoOferta: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: ''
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
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '40%', class: "headerTableColor"}
      ],
      defaultPosition: {
        idEstadoOferta: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: ''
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
              this.activateEstadoOferta(item)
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
      this.dischargeEstadoOferta()
      this.closeDelete()
    },
    saveItemConfirm(editedItem) {
      this.saveEstadoOferta(editedItem)
      this.close()
    },
    retrieveEstadosOferta() {
      this.message = this.$t('lPerformingSearch')
      this.activaSpinner()
      this.filterActive = this.$refs.componenteCabecera.filterActive
      estadosOfertaService.getAllEstadosOferta(this.filterActive)
          .then((response) => {
            this.elements = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    activateEstadoOferta(item) {
      this.message = this.$t('lActivatingItem')
      this.activaSpinner()
      estadosOfertaService.activateEstadoOferta(item)
          .then(() => {
            this.retrieveEstadosOferta()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    dischargeEstadoOferta() {
      this.activaSpinner()
      this.message = this.$t('lOnlySaving')
      estadosOfertaService.dischargeEstadoOferta(this.editedItem.idEstadoOferta)
          .then(() => {
            this.retrieveEstadosOferta()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    saveEstadoOferta(editedItem) {
      if(this.editedIndex == -1){
        this.editedItem.idEstadoOferta = this.editedIndex
        this.editedItem.nombre = editedItem.nombre
      }
      else{
        this.editedItem = editedItem
      }
      this.activaSpinner()
      this.message = this.$t('lOnlySaving')
      if (this.editedItem.idEstadoOferta === -1) {
        estadosOfertaService.createEstadoOferta(this.editedItem)
            .then(() => {
              this.resetearEditedItem()
              this.retrieveEstadosOferta()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
      } else {
        this.activaSpinner()
        this.message = this.$t('lOnlySaving')
        estadosOfertaService.updateEstadoOferta(this.editedItem)
            .then(() => {
              this.resetearEditedItem()
              this.retrieveEstadosOferta()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
      }
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultPosition)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewOfferState') : this.$t('tEditOfferState')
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
    this.retrieveEstadosOferta()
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
