<!-- CATEGORIA PROYECTOS (TIPO PROYECTOS) -->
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

    <load-spinner 
        :dialogLoadSpinner="dialogLoadSpinner"
        :message="message"/>

    <componente-cabecera 
      ref="componenteCabecera"
      :page-title="pageTitle"
      :search="search"
      :flag-search="true"
      :filter-search-function="filterSearchFunction"
      :flag-filter-active="true"
      :filter-active-function="getProjectTypes"
      :add-function="addItem">
    </componente-cabecera>

    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :itemPorDefecto="defaultCategoriaProyecto"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :key="componentKey"
                        :flagNombre="true">
    </componente-dialogo>

    <componente-tabla 
      :elements="filteredElements" :headers="headers"
      :call-edit="editItem"
      :call-delete="deleteItem" :call-active-item="activateItem">
    </componente-tabla>

  </div>

</template>

<script>

import { tiposProyectosService } from '@/services/mantenimiento/tipoProyectos.service.js'
import validations from '@/mixins/validations'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import componenteTabla from "@/components/ComponenteTabla"
import ComponenteDialogo from '@/components/ComponenteDialogo.vue';

export default {
  components:{
    dialogAvisos,
    ComponenteCabecera,
    LoadSpinner,
    componenteTabla,
    ComponenteDialogo
  },

  data () {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      dialogLoadSpinner: false,
      message: '',
      componentKey: 0,
      ancho: '500px',
      nuevo: false,
      
      filterActive: true,
      elements: [],
      dialogSave: false,
      search: '',
      editedIndex: -1,
      editedItem: {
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
        { text: this.$t('lName'), value: 'nombre', align: 'left', width: '50%' ,class: "headerTableColor"},
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' ,class: "headerTableColor"}
      ],

      defaultCategoriaProyecto: {
        idTipoProyecto: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModificacion: 0,
        idCiaUsuarioAlta: 0,
        idCiaUsuarioModificacion: 0,
        idCiaUsuarioBaja: 0
      },

      rules: {
        validations,
        maxLengthNombre: value => {
          return (!value || (value) && (value.trim().length <= 50)) || this.$t('lMaxLengthDefault');
        }
      },
    }
  },

  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },

    forceRerender() {
      this.componentKey += 1;  
    },

    activaSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactivaSpinner() {
      this.dialogLoadSpinner = false;
    },


    /**
     * Crea un nuevo registro en la tabla
     */
    addItem () {
      this.nuevo = true;
      this.editedIndex = - 1
      this.editedItem = Object.assign({}, this.defaultCategoriaProyecto)
      this.editItem(this.editedItem);
      this.forceRerender();
    },

    /**
     * Edita un registro de la tabla
     * @param item item de la tabla
     */
    editItem(item) {
      this.nuevo = false
      if (!this.nuevo) {
        this.editedIndex = this.elements.indexOf(item)
        this.editedItem = Object.assign({}, item)
      }
      if (this.editedIndex === -1) {
        this.nuevo = true
      } else 
      this.nuevo = false
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
      
    },

    /**
     * Elimina un registro de la tabla y muestra un mensaje de error o de confirmacion de la eliminacion
     * @param item item que se pretende eliminar
     */
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item);
      this.editedItem = Object.assign({}, item);
      this.gestionAvisos('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem')
                        ,true, true);
      this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.deleteItemConfirm();
          } else if (result.isDismissed) {
            this.closeDelete();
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

    /**
     * Cierra el dialogo de eliminar un registro, y resetea las validaciones
     */
    closeDelete () {
      this.resetearEditedItem();
    },

    /**
     * LLama al metodo de eliminar un registro y cierra ese dialogo
     */
    deleteItemConfirm () {
      this.deleteProjectType();
      this.closeDelete();
    },

    /**
     * Llama al metodo de guardar/editar un registro y cierra ese dialogo
     */
    saveItemConfirm(editedItem) {
        this.addCategoriaProyecto(editedItem);
        this.close();
    },

    /**
     * Solicitud al servicio de recoger todas las categorías de proyectos(tipos de proyecto) pasandole el filtro correspondiente
     */
    getProjectTypes () {
      this.dialogLoadSpinner = true;
      this.message = this.$t('lPerformingSearch');
      this.elements = [];
      this.filterActive = this.$refs.componenteCabecera.filterActive
      tiposProyectosService.retrieveTiposProyectos(this.filterActive)
          .then((response) => {
            this.elements = response.data
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

/**
 * Metodo que solicita al servicio eliminar las categorías de proyecto (tipo proyecto). 
 * Muestra un mensaje si ha ido OK o si hay un error
 */
    deleteProjectType () {
      tiposProyectosService.deleteTipoProyecto(this.editedItem.idTipoProyecto)
          .then(() => {
            this.getProjectTypes()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    /**
     * Metodo que realiza una solicitud al servicio para guardar o editar una categoría proyecto (tipo proyecto) 
     * en funcion de si se está en la ventana de alta o editar
     * @param {*} editedItem Categoría proyecto (tipo proyecto) que se va a dar de alta o se va a editar
     */
    addCategoriaProyecto(editedItem) {
      this.editedItem.nombre = editedItem.nombre;
      this.message = this.$t('lSaving');
      this.activaSpinner();

      if (this.editedItem.idTipoProyecto === -1) {
        tiposProyectosService.addTipoProyecto(this.editedItem)
        .then(() => {
          this.getProjectTypes();
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false);
          this.resetearEditedItem();
        })
        .catch((error) => {     
          if(error.response.data.errorKey == "1740" && error.response.data.message == "Activity already exists"){
            this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t("e1770"), false, false);
          } else if(error.response.data.errorKey == "1770" && error.response.data.message == "The Project Type already exists"){
            this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t("e1770"), false, false);
          } else {
            this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
          }
        })
        .finally(() => {
          this.desactivaSpinner();
        })

      } else {
        tiposProyectosService.updateTipoProyecto(this.editedItem)
        .then(() => {
          this.getProjectTypes();
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false);
          this.resetearEditedItem();
        })
        .catch((error) => {
          if(error.response.data.errorKey == "1740" && error.response.data.message == "Activity already exists"){
            this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t("e1770"), false, false);
          } else if(error.response.data.errorKey == "1770" && error.response.data.message == "The Project Type already exists"){
            this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t("e1770"), false, false);
          } else {
            this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
          }
        })
        .finally(() => {
          this.desactivaSpinner();
        })
      }
    },

    /**
     * Método que comprueba si se activa correctamente o no una categoría de proyecto que se ha eliminado o dado de baja
     * @param {*} item El proyecto seleccionado que se quiere activar
     */
    activateItem(item) {
    this.gestionAvisos('question', this.$t('tActivateItem'), this.$t('lActivateItem'), true, true);
    this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.activarTiposProyecto(item);
          } else if (result.isDenied) {
            this.isPersistent = false;
          }
        })
    },

    /**
     * Método que hace una solicitud al servicio para activar una categoría de proyecto que se ha eliminado o dado de baja
     * @param {*} item El proyecto seleccionado que se quiere activar
     */
    activarTiposProyecto(item) {
      this.message = this.$t('lActivatingItem');
      this.activaSpinner();
      tiposProyectosService.activarTiposProyecto(item)
          .then(() => {
            this.getProjectTypes();
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false);
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false);
          })
          .finally(() => {
            this.desactivaSpinner();
          })
    },

    /**
     * Metodo que al actualizar el check del filtro se vuelve a llamar al metodo
     */
    toggleFilterCheckbox () {
      this.getProjectTypes();
    },

    filterSearchFunction(search) {
      this.search = search;
    },

    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultCategoriaProyecto)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  
  },

  

  computed: {

    filteredElements() {
      return this.elements.filter((element) => {
        let toSearch = element.nombre
        .toLowerCase()
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, ''); // Elimina los acentos
        return (this.search ? !this.search.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').split(' ').some(
            p => !toSearch.toLowerCase().includes(p)) : ' ');
        })
    },

    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewProjectType') : this.$t('tEditProjectType');
    },

    pageTitle () {
      return this.$route.meta.title;
    },

    isDark() {
      return this.$vuetify.theme.dark;
    },

  },

  mounted () {
    this.getProjectTypes();
  }
}

</script>
