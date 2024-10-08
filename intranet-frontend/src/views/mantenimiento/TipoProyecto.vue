<template> 
  <div>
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
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"/>
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="getAllProjectTypes"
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
                      :call-delete="deleteItem" :call-active-item="activateItem">
    </componente-tabla>
  </div>
</template>

<script>
import { tiposProyectosService } from '@/services/mantenimiento/tipoProyectos.service.js'
import componenteTabla from "@/components/ComponenteTabla"
import validations from '@/mixins/validations'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import ComponenteDialogo from '@/components/ComponenteDialogo.vue';
import LoadSpinner from '@/components/LoadSpinner.vue';

export default {
  components:{
    componenteTabla,
    ComponenteCabecera,
    ComponenteDialogo,
    dialogAvisos,
    LoadSpinner,
  },
  data () {
    return {
      componentKey: 0,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      // Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,
      
      filterActive: true,
      nuevo: false,
      elements: [],
      dialogSave: false,
      search: '',
      ancho: '500px',
      rules: {
        validations,
        maxLengthNombre: value => {
          return (!value || (value && value.trim().length <= 50)) || this.$t('lMaxLengthDefault')
        }
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedProjectType: {
        idTipoProyecto: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModificacion: 0,
        idCiaUsuarioAlta: 0,
        idCiaUsuarioModificacion: 0,
        idCiaUsuarioBaja: 0
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'left', width: '50%', class: "headerTableColor"},
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%', class: "headerTableColor" }
      ],
      defaultProjectType: {
        idTipoProyecto: -1,
        nombre: '',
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
    addItem () {
      this.editItem(this.defaultProjectType)
    },
    /**
     * Edita un registro de la tabla
     * @param item item de la tabla
     */
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedProjectType = Object.assign({}, item)
      this.dialogSave = true
    },
    /**
     * Elimina un registro de la tabla y muestra un mensaje de confirmación
     * @param item item que se pretende eliminar
     */
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedProjectType = Object.assign({}, item)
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
    /**
     * Cierra el diálogo de guardar/editar un registro
     */
    close () {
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
    /**
     * Cierra el diálogo de eliminar un registro, y resetea las validaciones
     */
    closeDelete () {
      this.editedProjectType = Object.assign({}, this.defaultProjectType)
      this.editedIndex = -1
      this.clearValidations()
    },
    /**
     * LLama al método de eliminar un registro y cierra ese diálogo
     */
    deleteItemConfirm () {
      this.deleteProjectType()
      this.closeDelete()
    },
    /**
     * Llama al método de guardar/editar un registro y cierra ese diálogo
     */
    saveItemConfirm () {
      if (this.validate()) {
        this.sendProjectType()
        this.close()
      }
    },
    getAllProjectTypes (filterActive) {
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      this.filterActive = this.$refs.componenteCabecera.filterActive
      tiposProyectosService.getAllTiposProyectos(this.filterActive)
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
    /**
     * Llama al servicio de activar un tipo de proyecto
     * @param {Object} item - Ítem a activar
     */
    activateProjectType(item) {
      this.dialogLoadSpinner = true
      this.message = this.$t('lActivatingItem')
      tiposProyectosService.activateTipoProyecto(item)
        .then(() => {
          this.getAllProjectTypes(this.filterActive)
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + (error.response && error.response.headers["errorKey"])), false, false)
        })
        .finally(() => {
          this.dialogLoadSpinner = false
        })
    },
    /**
     * Método que llama al servicio de eliminar los tipos de proyecto, mostrando un mensaje si ha ido bien o mal
     */
    deleteProjectType () {
      tiposProyectosService.deleteTipoProyecto(this.editedProjectType.idTipoProyecto)
          .then(() => {
            this.getAllProjectTypes(this.filterActive)
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    /**
     * Método que llama al servicio de guardar o editar un tipo de proyecto en función de si se está en la ventana de guardar o de editar
     */
    sendProjectType () {
      if (this.editedProjectType.idTipoProyecto === -1) {
        tiposProyectosService.addTipoProyecto(this.editedProjectType)
            .then(() => {
              this.getAllProjectTypes(this.filterActive)
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
      } else {
            tiposProyectosService.updateTipoProyecto(this.editedProjectType)
            .then(() => {
              this.getAllProjectTypes(this.filterActive)
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
      }
    },
    /**
     * Método que valida los requisitos
     * @returns {*}
     */
    validate () {
      return this.$refs.form.validate()
    },
    /**
     * Método que resetea las validaciones
     * @returns {*}
     */
    clearValidations () {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
    },
    /**
     * Método que si se actualiza el check del filtro se vuelve a llamar al método
     */
    toggleFilterCheckbox () {
      this.getAllProjectTypes(this.filterActive)
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewProjectType') : this.$t('tEditProjectType')
    },
    pageTitle () {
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
  mounted () {
    this.getAllProjectTypes(this.filterActive)
  }
}
</script>

<style lang="scss">
.v-list-item__title {
  font-size: 14px !important;
  color: var(--list-item-title-color)!important;
}
.v-list-group__header__append-icon {
  min-width: 0 !important;
}
.v-list-item__icon i {
  color: white !important;
}
</style>