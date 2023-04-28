<template>
  <div class="vista-mantenimiento">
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
                         :filter-active-function="getProbVentas"
                         :add-function="addItem">
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultProbVentas"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :flagProbabilidad="true">
    </componente-dialogo>
    <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :call-active-item="activateItem"></componente-tabla>
  </div>
</template>

<script>
import {probVentasService} from '@/services/mantenimiento/probVentas.service'
import validations from '@/mixins/validations'
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';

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
      rules: validations,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
      editedIndex: -1,
      editedProbVentas: {
        idProbabilidadesVentas: -1,
        probabilidad: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModificacion: 0,
        idCiaUsuarioAlta: 0,
        idCiaUsuarioModificacion: 0,
        idCiaUsuarioBaja: 0
      },
      headers: [
        {text: this.$t('lProbability'), value: 'probabilidad', align: 'left', width: '50%', class: "headerTableColor"},
        {
          text: this.$t('lState'),
          value: 'estado',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: false,
          filterable: false,
          class: "headerTableColor"
        },
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%', class: "headerTableColor"}
      ],
      defaultProbVentas: {
        idProbabilidadesVentas: -1,
        probabilidad: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModificacion: 0,
        idCiaUsuarioAlta: 0,
        idCiaUsuarioModificacion: 0,
        idCiaUsuarioBaja: 0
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
    /**
     * Crea un nuevo registro en la tabla
     */
    addItem() {
      this.nuevo = true
      this.editItem(this.editedProbVentas)
    },
    /**
     * Edita un registro de la tabla
     * @param item item de la tabla
     */
    editItem(item) {
      if (!this.nuevo) {
        this.editedIndex = this.elements.indexOf(item)
        this.editedProbVentas = Object.assign({}, item)
      }
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedProbVentas
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },
    /**
     * Elimina un registro de la tabla y muestra un mensaje de error o de confirmacion de la eliminacion
     * @param item item que se pretende eliminar
     */
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedProbVentas = Object.assign({}, item)
      this.gestionAvisos('question', this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
          true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.deleteItemConfirm(item.idProbabilidadesVenta)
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
              this.activateProbVentas(item)
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
    },
    /**
     * Cierra el dialogo de guardar/editar un registro
     */
    close() {
      if (!this.nuevo) {
        this.editedIndex = -1
        this.editedProbVentas = Object.assign({}, {})
      }
      this.nuevo = false
      this.dialogSave = false
    },
    /**
     * Cierra el dialogo de eliminar un registro, y resetea las validaciones
     */
    closeDelete() {
      this.resetearEditedItem()
    },
    /**
     * LLama al metodo de eliminar un registro y cierra ese dialogo
     */
    deleteItemConfirm(idProbabilidadesVenta) {
      this.deleteProbVentas(idProbabilidadesVenta)
      this.closeDelete()
    },
    /**
     * Llama al metodo de guardar/editar un registro y cierra ese dialogo
     */
    saveItemConfirm(editedItem) {
      this.sendProbVentas(editedItem)
    },
    /**
     * Llama  al servicio de recoger todos las probabilidades de ventas pasandole el filtro correspondiente
     */
    getProbVentas() {
      //activamos el LoadSpinner
      this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.elements = []
      this.filterActive = this.$refs.componenteCabecera.filterActive

      probVentasService.retrieveProbVentas(this.filterActive)
          .then((response) => {
            this.elements = response.data
            for (let elemento of this.elements)
              elemento.probabilidad = String(elemento.probabilidad + '%')
            this.desactivaSpinner()
          })
          .catch((error) => {
            this.desactivaSpinner()
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    /**
     * Metodo que llama al servicio de eliminar las probabilidades de ventas, mostrando un mensaje si ha ido bien o mal
     */
    deleteProbVentas(idProbabilidadesVenta) {
      this.message = this.$t('lDeleting')
      this.activaSpinner()
      probVentasService.deleteProbVentas(idProbabilidadesVenta)
          .then(() => {
            this.getProbVentas()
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
    activateProbVentas(item) {
      this.message = this.$t('lActivatingItem')
      this.activaSpinner()
      item.probabilidad = Number(this.editedProbVentas.probabilidad.split('%')[0])
      probVentasService.activateProbVentas(item)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
            this.getProbVentas()
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })
    },
    /**
     * Metodo que llama al servicio de guardar o ediatr una probabilidad de venta en funcion de si se esstá en la ventana de guardar o de editar
     */
    sendProbVentas(editedItem) {
      this.message = this.$t('lSaving')
      this.activaSpinner()
      this.editedProbVentas = editedItem
      this.editedProbVentas.probabilidad = Number(this.editedProbVentas.probabilidad.split('%')[0])
      if (this.editedProbVentas.idProbabilidadesVentas === -1) {
        probVentasService.addProbVentas(this.editedProbVentas)
            .then(() => {
              this.getProbVentas()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivaSpinner()
            })
      } else {
        probVentasService.updateProbVentas(this.editedProbVentas)
            .then(() => {
              this.getProbVentas()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivaSpinner()
            })
      }
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedProbVentas = Object.assign({}, this.defaultProbVentas)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewSellProbability') : this.$t('tEditSellProbability')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    filteredElements() {
      return this.elements.filter((element) => {
        let toSearch = element.probabilidad
        return (this.search ? !this.search.toLowerCase().split(' ').some(
            p => !toSearch.toLowerCase().includes(p)) : ' ')

      })
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.getProbVentas()
  }
}
</script>
