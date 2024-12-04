<template>
  <div>
    <componente-cabecera ref="componenteCabecera" :page-title="pageTitle"
                         :search="userTextFilter"
                         :flag-search-with-pagination="true"
                         :filter-search-function="filterSearchFunction"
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
                        :key="componentKey"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :flagCliente="true"
                        :flagNombre="true"
                        :flagEmailGenerico="true"
                        @guardarDatos="saveItemConfirm"
                        :paises="paises"
                        :provincias="provincias"
                        :sectores="sectores"
                        :tiposCliente="tiposCliente"
                        :titulo="itemDialogTitle">
    </componente-dialogo>
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="elements"
                                   :call-edit="editItem"
                                   :total-pages="totalPages"
                                   :total-items="totalItems"
                                   @updateData="retrieveClientes"
                                   :optionsTable="optionsTable">
    </ComponenteTablaPaginacionBack>
  </div>
</template>

<script>
import {clientesService} from '@/services/mantenimiento/clientes.service'
import {sectoresService} from '@/services/mantenimiento/sectores.service'
import {tipoclientesService} from '@/services/mantenimiento/tipoClientes.service'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';

export default {
  name: 'clientes',
  components: {
    ComponenteCabecera,
    ComponenteTablaPaginacionBack,
    ComponenteDialogo,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      componentKey: 0, //Variable utilizada para refrescar el formulario de dar de alta un nuevo cliente.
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

      nuevo: false,
      alta: false,
      elements: [],
      sectores: [],
      tiposCliente: [],
      paises: [],
      totalPages: 0,
      totalItems: 0,
      provincias: [],
      dialogSave: false,
      userTextFilter: '',
      addButtonColor: this.$vuetify.theme.themes.light.primary,
      ancho: '900px',
      editedIndex: -1,
      editedItem: {
        idCliente: -1,
        nombre: null,
        email: null,
        cif: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        provincia: null,
        pais: null,
        telefono1: null,
        telefono2: null,
        web: null,
        exCliente: false,
        empleadoTAM: null,
        tipoCliente: null,
        sector: null,
      },
      defaultItem: {
        idCliente: -1,
        nombre: null,
        email: null,
        cif: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        provincia: null,
        pais: null,
        telefono1: null,
        telefono2: null,
        web: null,
        exCliente: false,
        empleadoTAM: null,
        tipoCliente: null,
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
          width: 100,
          class: "headerTableColor"
        },
        {
          text: this.$t('lEmail'),
          value: 'email',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: false,
          filterable: false,
          class: "headerTableColor"
        },
        {
          text: this.$t('lCif'),
          value: 'cif',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lType') + ' ' + this.$t('lClient'),
          value: 'tipoCliente.nombre',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: true,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lSector'),
          value: 'sector.nombre',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: true,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lEmployeeTamSdm'),
          value: 'empleadoTAM',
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
      optionsTable: {},
    }
  },
  methods: {

    /**********************************************************************************************************
     * Modificacion: el método "forceRerender" se utiliza para refrescar el formulario de dar de alta un      *
     * nuevo cliente, ya que al intentar guardar un cliente con un CIF existente, al volver a entrar en       *
     * este formulario, los campos obligatorios se mostraban de partida en rojo. Al refrescar el formulario,  *
     * se ha solucionado este problema.                                                                       *
     **********************************************************************************************************/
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
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp()
      }
    },
    filterSearchFunction(userTextFilter) {
      this.userTextFilter = userTextFilter
      this.retrieveClientes(undefined)
    },
    addItem() {
      this.nuevo = true
      this.alta = true // ---> Se utiliza para diferenciar "Alta" de "Editar".
      this.editItem(this.editedItem)
    },
    editItem(item) {
      this.nuevo = false
      if (!this.nuevo && this.alta == false) {
        this.editedIndex = this.elements.indexOf(item)
        this.editedItem = Object.assign({}, item)
      }
      else if(this.alta == true) //Solo si se está en el caso "Alta", se comprobará el campo TAM/SDM.
      {
        if((item.nombre == null)|(item.email = null)|(item.cif == null)|(item.pais == null)|(item.codigoPostal == null)|(item.localidad == null))
        {
              item.empleadoTAM = null; //Campo "empleadoTAM" a null para que no aparezca relleno al volver a entrar.
              this.alta = false
        }
      }
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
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
    saveItemConfirm(editedItem) {
      this.saveCliente(editedItem)
      this.close()
    },

    /*************************************************************************************************
     * Modificación: para que se quede guardado el número de items por página seleccionado,          *
     * se ha optado por actualizar la tabla con los emitido por el componente hijo,                  *
     * "ComponenteTablaPaginacionBack", y se creará el objeto "options" según el caso en el que      *
     * se esté ("undefined" se produce cuando se realiza una búsqueda, los restantes cuando solo se  *
     * pulsa en el desplegable para cambiar items por página).                                       *
     *************************************************************************************************/

    retrieveClientes(options, showSpinner = false) {
      //activamos el LoadSpinner
      if (showSpinner)
        this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      if (options === undefined) {
        options ={
          page: 1,
          itemsPerPage: this.itemsPage,
          sorting: 'idCliente' + ',' + 'asc',
          userTextFilter: this.userTextFilter,
        }
      } else {
          this.itemsPage = options.itemsPerPage
          options={
          page: options.page,
          itemsPerPage: options.itemsPerPage,
          sorting: 'idCliente' + ',' + 'asc',
          userTextFilter: this.userTextFilter,
          }
      }

      this.forceRerender() //Se refresca la parte de abajo del formulario al pulsar el aspa del buscador para resetear el nº de página.
      this.elements = []
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      let optionsAux = JSON.parse(JSON.stringify(options))
      optionsAux.page = optionsAux.page - 1
      clientesService.getClientsPageable(this.userTextFilter, optionsAux,userLogged)
          .then((response) => {
            this.elements = response.data.content
            this.totalPages = response.data.totalPages
            this.totalItems = response.data.totalElements
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.data["errorKey"]), false, false)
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
            this.gestionAvisos(('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false))
          })
    },
    retrieveTiposCliente() {
      tipoclientesService.getAllTipoCliente(true)
          .then((response) => {
            this.tiposCliente = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    retrieveUbicaciones() {
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.desactivaSpinner()
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          .catch((error) => {
            this.desactivaSpinner()
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    saveCliente(editedItem) {
      // Refresca la interfaz para evitar validaciones prematuras
      this.forceRerender(); 
      this.editedItem = editedItem;
      this.message = this.$t('lOnlySaving');
      this.activaSpinner();

      const action = (this.editedItem.idCliente !== null && this.editedItem.idCliente !== undefined && this.editedItem.idCliente !== -1) ? 'updateCliente' : 'createCliente';
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      clientesService[action](this.editedItem,userLogged)
        .then((response) => {
          this.retrieveClientes();
          this.resetearEditedItem();
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t(action === 'createCliente' ? 'lRegisterAlert' : 'lEditAlert'), false, false);
        })
        .catch((error) => {
          this.retrieveClientes();
          this.resetearEditedItem();
          if(error.response.data.message == 'Client country is null' && error.response.data.errorKey == '1624'){
            this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('lCountryNotNull'), false, false)
          }else if(error.response.data.message == 'Client region is null' && error.response.data.errorKey == '1625'){
            this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('lRegionNotNull'), false, false)
          }else{
            this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false)
          }
        })
        .finally(() => {
          this.desactivaSpinner();
        });
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultItem)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewClient') : this.$t('tEditClient')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  created() {
    this.retrieveClientes(undefined,true)
    this.retrieveSectores()
    this.retrieveTiposCliente()
    this.retrieveUbicaciones()
  }
}
</script>

