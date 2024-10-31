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
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="getAllTiposDesarrollo"
                         :add-function="addItem">
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultPosition"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :key="componentKey"
                        :flagNombre="true">
    </componente-dialogo>
    <componente-tabla :elements="filteredElements" :headers="headers"
                      :call-edit="editItem"
                      :call-delete="deleteItem" :call-active-item="activateItem"></componente-tabla>
  </div>
</template>

<script>
import {tipoDesarrolloService} from '@/services/mantenimiento/tiposDesarrollo.service.js'
import componenteTabla from "@/components/ComponenteTabla"
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '@/components/ComponenteDialogo.vue';

export default {
  components: {
    componenteTabla,
    ComponenteCabecera,
    ComponenteDialogo,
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
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,

      filterActive: true,
      nuevo: false,
      elements: [],
      dialogSave: false,
      search: '',
      ancho: '500px',
      editedIndex: -1,
      editedItem: {
        idTipoDesarrollo: -1,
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
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class: "headerTableColor"}
      ],
      defaultPosition: {
        idTipoDesarrollo: -1,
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
    forceRerender() {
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
      this.editedIndex = -1;
      this.editedItem = Object.assign({}, this.defaultPosition)
      this.forceRerender()
    },
    editItem(item) {
      this.nuevo = false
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
      this.dischargeTipoDesarrollo()
      this.closeDelete()
    },
    saveItemConfirm(editedItem) {
      this.addTipoDesarrollo(editedItem)
      this.close()
    },
    getAllTiposDesarrollo() {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      this.filterActive = this.$refs.componenteCabecera.filterActive
      tipoDesarrolloService.getAllTiposDesarrollo(this.filterActive)
          .then((response) => {
            this.elements = response.data
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    dischargeTipoDesarrollo() {
      this.message = this.$t('lDeleting')
      this.activaSpinner()
      tipoDesarrolloService.dischargeTipoDesarrollo(this.editedItem.idTipoDesarrollo)
          .then(() => {
            this.getAllTiposDesarrollo()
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
    activateItem(item) {

      this.gestionAvisos('question', this.$t('tActivateItem'), this.$t('lActivateItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activateTipoDesarrollo(item)
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
    },
    /*************************************************************************************
     * Modificación: se asignan los nuevos valores para el objeto "editedItem". Solo es  *
     * necesario el nombre, ya que fechas y el id del usuario se asignan en el back.     *
     *************************************************************************************/
    addTipoDesarrollo(editedItem) {
    this.editedItem.nombre = editedItem.nombre;
    this.message = this.$t('lSaving');
    this.activaSpinner();
    const serviceMethod = this.editedItem.idTipoDesarrollo === -1 ? tipoDesarrolloService.createTipoDesarrollo : tipoDesarrolloService.updateTipoDesarrollo;

    serviceMethod(this.editedItem)
      .then(() => {
      this.getAllTiposDesarrollo();
      //this.resetearEditedItem();
      this.gestionAvisos('success', this.$t('tOkAlert'), this.$t(this.editedItem.idTipoDesarrollo === -1 ? 'lRegisterAlert' : 'lEditAlert'), false, false);
      //MODIFICACIÓN: Se cambia this.resetearEditedItem() después de gestionAvisos() porque este método lo que hace
      //es cambiar el valor de idTipoDesarrollo a - 1 al reiniciar this.editedItem e this.IndexItem a valores
      //predeterminados, y provoca que siempre entre en la misma condición(dar de alta)
      this.resetearEditedItem();
      })
      .catch((error) => {
        if(error.response.data.errorKey == "1761" && error.response.data.message == "Development type already exist"){
            this.gestionAvisos('warning',this.$t('tWarning'), this.$t("lTypeDevelopmentAlreadyExists"), false, false);
          } else {
            this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
          }
      })
      .finally(() => {
        this.desactivaSpinner();
      });
  },

    activateTipoDesarrollo(item) {
      this.message = this.$t('lActivatingItem')
      this.activaSpinner()
      tipoDesarrolloService.activateTipoDesarrollo(item)
          .then(() => {
            this.getAllTiposDesarrollo()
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
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultPosition)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewDevelopmentType') : this.$t('tEditDevelopmentType')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    filteredElements() {
      return this.elements.filter((element) => {
        let toSearch = element.nombre
        .toLowerCase()
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, ''); // Elimina los acentos
        return (this.search ? !this.search.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').split(' ').some(
            p => !toSearch.toLowerCase().includes(p)) : ' ')
        })
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.getAllTiposDesarrollo()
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
