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
                         :filter-active-function="getPuestos"
                         :add-function="addItem">
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultPosition"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :flagPuestos="true"
                        :flagNombre="true"
                        :years= "this.generateYears()"
                        :key="componentKey">
    </componente-dialogo>
    <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :call-active-item="activateItem"></componente-tabla>
  </div>
</template>

<script>
import {puestosService} from '@/services/mantenimiento/puestos.service'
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
    dialogAvisos,
  },
  data() {
    return {
      componentKey: 0, //Variable utilizada para refrescar el formulario de dar de alta un nuevo puesto.
      nameValidation : false,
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
      profitUpdate: false,
      conRentabilidad: false,
      elements: [],
      dialogSave: false,
      search: '',
      ancho: '60%',
      editedIndex: -1,
      editedItem: {
        costeHora: null,
        nombre: '',
        conRentabilidad: false,
        idPuesto: -1,
        periodo:'',
        idCiaUsuarioAlta: ''
      },
      headers: [
        {
          text: this.$t('lName'),
          value: 'nombre',
          cellClass: 'text-truncate ',
          align: 'left',
          width: '50%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lCostpHour'),
          value: 'costeHora',
          align: 'left',
          sortable: false,
          filterable: false,
          width: '20%',
          class: "headerTableColor"
        },
         {
          text: this.$t('lPeriod'),
          value: 'periodo',
          sortable: false,
          filterable: false,
          align: 'left',
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lWithProfitability'),
          value: 'conRentabilidad',
          align: 'left',
          width: '15%',
          type: 'checkbox',
          class: "headerTableColor"
        },
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '20%', class: "headerTableColor"}
      ],
      defaultPosition: {
        costeHora: null,
        nombre: '',
        conRentabilidad: false,
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idPuesto: -1,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: '',
        periodo:'',
        profitUpdate: false,
      }
    }
  },
  methods: {
    forceRerender() { //Metodo que sirve para resetear el dialog
      this.componentKey += 1;  
    },
    generateYears() {
      const currentYear = new Date().getFullYear();
      const years = [];
      for (let year = currentYear; year >= 1970; year--) {
        years.push(year);
      }
      return years;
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
      if (item.conRentabilidad) {
        this.profitUpdate = true
      }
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
      this.gestionAvisos('question', this.$t('tDeactivateItem'), this.$t('lDeactivateItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.editedItem = Object.assign({}, item) //Se cogen los datos del registro solo cuando se confirme el borrado...
              this.deleteItemConfirm()                 //...así se evita que el formulario aparezca relleno al entrar en "Alta". 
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
              this.activarPuesto(item)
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
      this.eliminarPuesto()
      this.closeDelete()
    },
    saveItemConfirm(editedItem) {
      if (editedItem.conRentabilidad === true) {
        this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lProfitability'), true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed) {
                this.crearPuesto(editedItem)
                this.close()
              } else if (result.isDismissed) {
                this.close()
              }
            })
      } else {
        this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lWithoutProfitability'), true, true)
      }
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.crearPuesto(editedItem)
              this.close()
            } else if (result.isDismissed) {
              this.close()
            }
          })
    },
    getPuestos() {

      this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.elements = []
      this.filterActive = this.$refs.componenteCabecera.filterActive
      puestosService.retrievePositions(this.filterActive)
          .then((response) => {
            this.elements = response.data
          })
          .catch((error) => {
            this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })
    },
    eliminarPuesto() {
      this.message = this.$t('lDeleting')
      this.activaSpinner()
      this.editedItem.conRentabilidad = false

      puestosService.eliminarPuesto(this.editedItem.idPuesto)
          .then(() => {

            this.getPuestos()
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
    activarPuesto(item) {
      this.message = this.$t('lActivatingItem')
      this.activaSpinner()
      puestosService.activatePosition(item)
          .then(() => {
            this.getPuestos()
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
    crearPuesto(editedItem) {
    this.nameValidation = false;
    this.message = this.$t('lSaving')
    this.activaSpinner()
    this.editedItem = editedItem
    if (this.editedItem.idPuesto === undefined) {
        this.activaSpinner()
        puestosService.addPosition(this.editedItem)
            .then(() => {
                this.getPuestos()
                this.resetearEditedItem()
                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
                let errorMessageKey = error.response && error.response.data && error.response.data.errorKey ? 'e' + error.response.data.errorKey : 'lPuestoAlreadyExists';
                this.gestionAvisos('warning', this.$t('tWarning'), this.$t(errorMessageKey), false, false);
            })
            .finally(() => {
                this.desactivaSpinner()
            })
        } else {
            puestosService.updatePosition(this.editedItem)
                .then(() => {
                    this.getPuestos()
                    this.resetearEditedItem()
                    this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                })
                .catch((error) => {
                    let errorMessageKey = error.response && error.response.data && error.response.data.errorKey ? 'e' + error.response.data.errorKey : 'eGenericError';
                    this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t(errorMessageKey), false, false);
                })
                .finally(() => {
                    this.desactivaSpinner()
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
      return this.editedIndex === -1 ? this.$t('tNewPosition') : this.$t('tEditPosition')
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
    this.getPuestos()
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
