<template>
  <div>
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="userTextFilter"
                         :filter-active-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-search-function="buscarInformacion"
                         :add-function="addItem"
                         :flag-search-with-pagination="true">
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
                        :itemPorDefecto="defaultItem"
                        :paises="paises"
                        :provincias="provincias"
                        :flagCompania="true"
                        :flagNombre="true"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :key="componentKey">
    </componente-dialogo>
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="elements"
                                   :call-edit="editItem"
                                   :call-delete="deleteItem"
                                   :call-active-item="activateItem"
                                   :total-pages="optionsTable.totalPages"
                                   :total-items="optionsTable.totalItems"
                                   :loading-data="loadingData"
                                   :search="userTextFilter"
                                   @updateData="actualizarTablaCompanias"
                                   :optionsTable="optionsTable"
    ></ComponenteTablaPaginacionBack>
  </div>
</template>

<script>

import {companiaService} from '@/services/mantenimiento/compania.service'
import {sectoresService} from '@/services/mantenimiento/sectores.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';

export default {
  name: 'compania',
  components: {
    ComponenteCabecera,
    ComponenteDialogo,
    ComponenteTablaPaginacionBack,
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

      elements: [],
      sectores: [],
      tiposCliente: [],
      paises: [],
      optionsTable: {
        page: 1,
        itemsPerPage: 10,
        totalItems: 0,
        totalPages: 0,
      },
      nuevo: false,
      ancho: '600px',
      provincias: [],
      dialogSave: false,
      dialogEmpleadoByPuestoSelector: false,
      userTextFilter: '',
      filterActive: true,
      addButtonColor: this.$vuetify.theme.themes.light.primary,
      editedIndex: -1,
      editedItem: {
        idCompania: -1,
        nombre: null,
        cif: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        provincia: null,
        pais: null,
        telefono1: null,
        telefono2: null,
        fax: null,
        web: null,
        sector: null,
      },
      defaultItem: {
        idCompania: -1,
        nombre: null,
        cif: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        provincia: null,
        pais: null,
        telefono1: null,
        telefono2: null,
        fax: null,
        web: null,
        sector: null,
      },
      headers: [
        {
          text: this.$t('lName'),
          value: 'nombre',
          sortable: true,
          filterable: true,
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          class: "headerTableColor"
        },
        {
          text: this.$t('lCif'),
          value: 'cif',
          align: 'left',
          sortable: true,
          filterable: true,
          class: "headerTableColor"
        },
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
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class: "headerTableColor"}
      ],
      empleados: [],
      selectedEmpleado: [{}],
      defaultEmpleado: [{}],
      afterSelectionEmpleado: [{}],
      loadingData: false,
      defaultCommitment: {
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCompania: -1,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: ''
      }
    }
  },
  methods: {

    /***********************************************************************************************************
     * Modificación: el método "forceRerender" se utiliza para refrescar el formulario de dar de alta, debido  *
     * a que tras intentar guardar una compañia ya existente, al volver a entrar se mostraban en rojo los      * 
     * campos obligatorios.                                                                                    *
     ***********************************************************************************************************/
    forceRerender() {
      this.componentKey += 1;  
    },
    activaSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivaSpinner() {
      this.dialogLoadSpinner = false
    },
    buscarInformacion(userTextFilter) {
      this.userTextFilter = userTextFilter
      this.retrieveCompanias()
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
      this.userTextFilter = search
      this.retrieveCompanias()
    },

    addItem() {
      this.nuevo = true;
      this.editedItem = Object.assign({}, this.defaultItem); // Usa un objeto vacío o predeterminado.
      this.editedIndex = -1; // Reinicia el índice, indicando que no estamos editando nada.
      this.editItem(this.editedItem); // Llama a editItem con el nuevo objeto.
    },

    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.gestionAvisos('question', this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
          true, true)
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
    activateItem(item) {
      this.gestionAvisos('question', this.$t('tActivateItem'), this.$t('lActivateItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activateCompania(item)
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
    },

    close() {
      if (this.dialogSave) {
        this.dialogSave = false; // Cierra el diálogo de guardado.
      } else {
        // Restablece el estado de "nuevo" y los datos de edición.
        this.editedIndex = -1;
        this.editedItem = Object.assign({}, this.defaultItem);
        this.nuevo = false;
      }
    },

    cancelEmpleadoSelector() {
      this.dialogEmpleadoByPuestoSelector = false
    },
    saveEmpleadoSelector(empleado) {
      this.dialogEmpleadoByPuestoSelector = false
      this.editedItem.empleadoTAM = empleado != null ? empleado : null
    },

    saveItemConfirm(editedItem) {
      this.saveCompania(editedItem); // Llama al servicio para guardar la compañía.
      this.resetearEditedItem(); // Limpia el estado de edición después de guardar.
      this.close(); // Cierra el diálogo.
    },

    /*************************************************************************************************
     * Modificación: para que se quede guardado el número de items por página seleccionado,          *
     * se ha optado por separar en dos métodos el antiguo "retrieveCompanias", que ahora solo        *
     * estará operativo cuando se entre de primeras (mounted), mientras que para actualizar la tabla *
     * con los nuevos items por página seleccionados, se utilizará "actualizarTablaCompanias",       *
     * que opera con un evento emitido desde "ComponenteTablaPaginacionBack".                        *
     *************************************************************************************************/

     actualizarTablaCompanias(pageOptions, showSpinner = false) {
        this.message = this.$t('lPerformingSearch')
        if (showSpinner)
          this.activaSpinner()
        this.filterActive = this.$refs.componenteCabecera.filterActive

        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage //Mediante el evento definido en el hijo, se actualiza la tabla.
        this.optionsTable.page = pageOptions.page

        let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
        optionsAux.page = optionsAux.page - 1

        this.elements = []
        this.loadingData = true
        companiaService.getCompaniaPageable(this.userTextFilter, optionsAux, this.filterActive,userLogged)
            .then((response) => {
              this.elements = response.data.content
              this.optionsTable.totalItems = response.data.totalElements
              this.optionsTable.totalPages = response.data.totalPages
              this.loadingData = false
            })
            .catch((error) => {
              if (error.response)
                this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              if (showSpinner)
                this.desactivaSpinner()
            })
    },

    retrieveCompanias(pageOptions, showSpinner = false) {
      this.message = this.$t('lPerformingSearch')
      if (showSpinner)
        this.activaSpinner()
      this.filterActive = this.$refs.componenteCabecera.filterActive

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.elements = []
      this.loadingData = true
      companiaService.getCompaniaPageable(this.userTextFilter, optionsAux, this.filterActive,userLogged)
          .then((response) => {
            this.elements = response.data.content
            this.optionsTable.totalItems = response.data.totalElements
            this.optionsTable.totalPages = response.data.totalPages
            this.loadingData = false
          })
          .catch((error) => {
            if (error.response)
              this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            if (showSpinner)
              this.desactivaSpinner()
          })
    },
    retrieveSectores() {
      sectoresService.retrieveSectors(true)
          .then((response) => {
            this.sectores = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    retrieveUbicaciones() {
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    saveCompania(editedItem) {
      this.forceRerender(); //Se refresca el formulario para que no se muestren campos obligatorios en rojo al volver a entrar.
      this.editedItem = editedItem
      this.message = this.$t('lSaving')
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (this.editedItem.idCompania === -1) {
        companiaService.createCompania(this.editedItem,userLogged)
        .then(() => {
          this.retrieveCompanias()
          this.resetearEditedItem()
          this.buscarInformacion(null) //Para que se muestre de nuevo la tabla completa.
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
        })
            .catch((error) => {
              this.resetearEditedItem()
              if(error.response.data.errorKey == "1916" && error.response.data.message == "Company already exists"){
                this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t("tErrorAlertCompania"), false, false);
              } else if(error.response.data.errorKey == "1920" && error.response.data.message == 'Company name already exists'){
                this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t("e1920"), false, false);
              } else if(error.response.data.errorKey == "1921" && error.response.data.message == 'Company CIF already exists'){
                this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t("e1921"), false, false);
              } else {
                this.gestionAvisos('error',this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
              }
            })
          } else {
        companiaService.updateCompania(this.editedItem,userLogged)
            .then(() => {
              this.retrieveCompanias()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.resetearEditedItem()
              this.gestionAvisos('warning', this.$t('tWarning'),  this.$t('tWarningCompania'), false, false)
            })
      }
    },
    closeDelete() {
      this.resetearEditedItem()
    },
    deleteCompania() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.message = this.$t('lDeleting')
      companiaService.deleteCommitment(this.editedItem.idCompania,userLogged)
          .then(() => {
            this.retrieveCompanias()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })

    },
    activateCompania(item) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.message = this.$t('lActivatingItem')
      companiaService.activateCommitment(item,userLogged)
          .then(() => {
            this.retrieveCompanias()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    deleteItemConfirm() {
      this.deleteCompania()
      this.closeDelete()
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultItem)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewCompany') : this.$t('tEditCompany')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  created() {
    this.retrieveSectores()
    this.retrieveUbicaciones()
  }
  ,
  mounted() {
    this.retrieveCompanias(undefined, true)
  }
}
</script>

