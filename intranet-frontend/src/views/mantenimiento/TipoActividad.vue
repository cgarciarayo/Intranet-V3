<template>
  <div>
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="getActivities"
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
                        :itemPorDefecto="defaultActivity"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :flagNombre="true"
                        :key="componentKey">
    </componente-dialogo>
    <componente-tabla 
      :elements="filteredElements" 
      :headers="headers"
      :call-edit="editItem"
      :call-delete="deleteItem"
      :call-active-item="activateItem">
    </componente-tabla>
  </div>
</template>

<script>
import {tipoActividadService} from '@/services/mantenimiento/tipoActividades.service'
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
      componentKey: 0, //Variable utilizada para refrescar el formulario de dar de alta un nuevo tipo actividad.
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
        nombre: '',
        idTipoActividad: -1,
        idCiaUsuarioAlta: -1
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
      defaultActivity: {
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idTipoActividad: -1,
        idCiaUsuarioAlta: -1,
        idCiaUsuarioModi: -1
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
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      this.flagTextArea = false;
      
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
      if (this.editedIndex === -1) {
        this.nuevo = true
      } else this.nuevo = false
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = { ...item }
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
              this.activateTipoActividad(item)
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
    },
    close() {
      if (this.dialogSave) {
        this.dialogSave = false;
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
      this.deleteActivity()
      this.closeDelete()
    },
    saveItemConfirm(editedItem) {
      this.sendActivity(editedItem)
      this.close()
    },
    getActivities() {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      this.filterActive = this.$refs.componenteCabecera.filterActive
      this.elements = []
      tipoActividadService.retrieveActivities(this.filterActive)
          .then((response) => {
            this.elements = response.data
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.data.errorKey), false, false)
          })
    },
    deleteActivity() {
      this.activaSpinner()
      this.message = this.$t('lOnlySaving')
      tipoActividadService.deleteActivity(this.editedItem.idTipoActividad)
          .then(() => {
            this.getActivities()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.data.errorKey), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    sendActivity(editedItem) {
      this.editedItem = editedItem
      this.activaSpinner()
      this.message = this.$t('lOnlySaving')
      if (this.editedIndex === -1) {
        tipoActividadService.addActivity(this.editedItem)
            .then(() => {
              this.getActivities()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), 
                    this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error',
                    this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
      } else {
        this.activaSpinner()
        this.message = this.$t('lOnlySaving')
        tipoActividadService.updateActivity(this.editedItem)
            .then(() => {
              this.getActivities()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'),
                    this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.data.errorKey), false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
      }
    },
    activateTipoActividad(item) {
      this.message = this.$t('lActivatingItem')
      
      this.activaSpinner()
      tipoActividadService.activateTipoActividad(item)
          .then(() => {
            this.getActivities()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.data.errorKey), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = { ...this.defaultPosition };
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewActivity') : this.$t('tEditActivity')
    },
    pageTitle: function () {
      return this.$route.meta.title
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
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.getActivities()
  }
}
</script>
