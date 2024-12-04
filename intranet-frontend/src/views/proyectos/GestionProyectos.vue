<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
    >
    </dialog-avisos>
    <load-spinner
    :dialog-load-spinner="dialogLoadSpinner"
    :message="message"></load-spinner>
    <componente-cabecera ref="componenteCabecera"
                         class="mb-10"
                         :page-title="pageTitle"
                         :flag-export="getFlagExport"
                         :flag-filter-only-active="true"
                         :filter-active-function="toggleFilterCheckbox"
                         :flag-offer="true"
                         :flag-pedido="true"
                         :flag-work-team="true"
                         :add-function="this.$route.params.originView==='rrhh'|| this.$route.params.originView==='director' || this.$route.params.originView==='responsableComercial'||this.$route.params.originView==='responsableTécnico'?addItem:null"
                         :export-function="confirmExport"
                         :search-function="clickSearchButton"
                         :flag-u-e="true"
                         :flag-r-c="true"
                         :flag-name="true"
                         :flag-status="true"
                         :flagRT="true"
                         :flag-code="true"
                         :flag-origin-project="true"
                         :flag-cliente="true"
                         :flag-inital-date-between="true"
                         :flag-final-date-between="true"
                         :flag-waranty-date-between="true"
                         :estados="estadosProyecto"
                         :flag-gestion-proyectos="true"
                         :flag-kick-off-date="true"
    ></componente-cabecera>
    <componente-tabla-paginacion-back
        class="mt-5"
        ref="componenteTabla"
        :flag-proyectos="true"
        :flag-is-admin="empleadoAdmin"
        :total-items="optionsTable.totalItems"
        :elements="projectsItems"
        :headers="headers"
        :total-pages="optionsTable.totalPages"
        :loading-data="loadingData"
        :call-edit="editItem"
        :call-delete="deleteItem"
        :call-active-item="activeItem"
        @updateData="updatePage"
        @downloadOfferEvent="getLastOffer"
        @downloadOrderEvent="getLastOrder"
        :optionsTable="optionsTable"
    ></componente-tabla-paginacion-back>
  </div>
</template>

<script>
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
import {estadosProyectoService} from "@/services/mantenimiento/estadosProyecto.service"
import {ofertasService} from "@/services/mantenimiento/ofertas.service";
import {pedidosService} from "@/services/mantenimiento/pedidos.service";
import componenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";
import componenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import loadSpinner from "@/components/LoadSpinner";

export default {
  name: 'gestionProyectos',
  components:{
    loadSpinner,
    componenteCabecera,
    dialogAvisos,
    componenteTablaPaginacionBack
  },
  data() {
    return {
      itemsPage: 10,
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,

      totalPages: 0,
      totalItems: 0,

      optionsTable: {
        page: 1,
        itemsPerPage: 10,
        totalItems: 0,
        totalPages: 0,
        sortBy: ['proyecto.idProyecto'],
        sortDesc: [true],
        sorting: 'proyecto.idProyecto' + ',' + 'asc'
      },

      projectsItems: [],
      filterActive: true,
      unidadesEjecucionSelectedIds: [],
      searchVariableByCode: '',
      searchVariableByName: '',
      proyectosPadreSelectedIds: '',
      filterStartDateDesde: '',
      filterStartDateHasta: '',
      filterEndDateDesde: '',
      filterEndDateHasta: '',
      filterWarrantyDateDesde: '',
      filterWarrantyDateHasta: '',
      filterKickOffDate: '',
      estadosSelected: [],
      clientesSelectedFilter: [],
      rtsSelectedIds: [],
      rcsSelectedIds: [],
      filterEquipoTrabajo:false,
      filterOferta:false,
      filterPedido:false,
      roles: [],
      empleadoAdmin: null,
      editedItem: {proyecto: {idProyecto: -1,},},
      //Para saber si se está esperando a recibir la lista de proyectos del servidor
      waitingForProjects: false,
      userLoggedInRoles: null,
      estadosProyecto: [],
      headers: [
        {text: this.$t('lCode'), value: 'proyecto.idProyecto', align: 'left', sortable: true, filterable: true, class:['headerTableColor']},
        {text: this.$t('lName'), value: 'proyecto.nombre', align: 'left', sortable: true, cellClass: 'text-truncate truncate-config', width: 100, filterable: true, class:['headerTableColor']},
        {text: this.$t('lCodeFather'), value: 'proyecto.idProyectoPadre', align: 'left', sortable: true, filterable: true, class:['headerTableColor']},
        {text: "Fecha Inicio", value: 'proyecto.fechaInicio', align: 'left', sortable: true, filterable: true, class:['headerTableColor']},
        {text: this.$t('lEndDate'), value: 'proyecto.fechaFin', align: 'left', sortable: true, filterable: true, class:['headerTableColor']},
        {text: "Fecha Garantía", value: 'proyecto.fechaGarantia', align: 'left', sortable: true, filterable: true, class:['headerTableColor']},
        {text: this.$t('lState'), value: 'proyecto.estadoProyecto.nombre', align: 'left', sortable: true, cellClass: 'text-truncate truncate-config', width: 100, filterable: true, class:['headerTableColor']},
        {text: this.$t('lClient'), value: 'proyecto.cliente.nombre', align: 'left', sortable: true, cellClass: 'text-truncate truncate-config', filterable: true, width: 100 , class:['headerTableColor']},
        {text: this.$t('lMoreDetails'),value: 'tieneOferta', align: 'left', sortable: true,filterable: false, class:['headerTableColor']},
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class:['headerTableColor']}
      ],
      defaultProject: {idProyecto: -1},
      loadingData: false,
      filteredElements: false,
      dialogLoadSpinner: false,
      message: '',
    }
  },
  methods: {

    refreshTableData() {
      this.getProjects(
        this.filterActive,
        this.UE,
        this.code,
        this.name,
        this.originProject,
        this.startDateInitial,
        this.starDateFinal,
        this.finalDateInitial,
        this.finalDateFinal,
        this.warantyDateInitial,
        this.warantyDateFinal,
        this.kickOffDate,
        this.status,
        this.clientesSelectedIds,
        this.rtsSelectedIds,
        this.rcsSelectedIds,
        this.filterEquipoTrabajo,
        this.filterOferta,
        this.filterPedido,
        this.optionsTable
      );
    },

    sorting() {
      if (this.optionsTable.sortBy.length === 1 && this.optionsTable.sortDesc.length === 1) {
        this.optionsTable.sorting = this.optionsTable.sortBy[0] + ',' + (this.optionsTable.sortDesc[0] ? 'desc' : 'asc')
      } else {
        this.optionsTable.sorting = 'proyecto.id' + ',' + 'asc'
      }
    },

    getUserLoggedInRolesAndIdCia() {
      let user = JSON.parse(this.$store.getters.user)
      this.userLoggedInRoles = user.roles
      this.getUserRoles()
      this.checkAdmin()
    },
    getUserRoles() {
      this.userLoggedInRoles.forEach((rol, index) => {
        this.roles[index] = this.userLoggedInRoles[index].nombre;
      });
    },
    checkAdmin() {
      if (this.roles.includes('ROLE_ADMIN')) {
        this.empleadoAdmin = true
      }
      else {
        this.empleadoAdmin = false
      }
    },
    activarSpinner(){
      this.dialogLoadSpinner = true
    },
    desactivarSpinner(){
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      if(!this.buttonYesOrNo){
        this.$refs.modalDialog.popUp()
      }
    },
    addItem() {
      this.$router.push('/intranet/gestionProyectos/proyecto');
    },
    editItem(item) {
      this.editedIndex = this.projectsItems.indexOf(item)
      this.editedItem = Object.assign({}, item)
      let idProyectoEdit = this.editedItem.proyecto.idProyecto.toString();
      this.$router.push('/intranet/gestionProyectos/proyecto/' + this.$route.params.originView +'/'+ idProyectoEdit);

    },

    deleteItem(item) {
      this.editedIndex = this.projectsItems.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.gestionAvisos(
        "question",
        this.$t("tDeactivateItem"),
        this.$t("lDeactivateProject"),
        true,
        true
      );
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          this.deleteItemConfirm();
        } else if (result.isDismissed) {
          //this.closeDelete();
        }
      });
    },

    deleteProject(){
      this.activarSpinner();
      this.message = this.$t("lPerformingOperation");
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      gestionProyectosService
        .updateFechaBaja(this.editedItem.proyecto.idProyecto,userLogged)
        .then(() => {
          this.desactivarSpinner();
          this.getProjects(this.filterActive, this.unidadesEjecucionSelectedIds, this.searchVariableByCode, this.searchVariableByName,this.proyectosPadreSelectedIds,this.filterStartDateDesde,
          this.filterStartDateHasta,this.filterEndDateDesde, this.filterEndDateHasta , this.filterWarrantyDateDesde, this.filterWarrantyDateHasta, this.filterKickOffDate, this.estadosSelected,
          this.clientesSelectedFilter,this.rtsSelectedIds,this.rcsSelectedIds,this.filterEquipoTrabajo, this.filterOferta,this.filterPedido)
          // this.gestionAvisos(
          //   "success",
          //   this.$t("tOkAlert"),
          //   this.$t("lDeleteAlert"),
          //   false,
          //   false
          // );
        })
        .catch((error) => {
          console.log(error);
          this.desactivarSpinner();
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data["errorKey"]),
            false,
            false
          );
        });
    },

    deleteItemConfirm() {
      this.deleteProject();
      //this.closeDelete();
    },

    activeItem(item) {
      this.editedIndex = this.projectsItems.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.gestionAvisos('question', this.$t('tActivateItem'), this.$t('lActivateItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activateItemConfirm();
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
          
    },

    activeProject(){
      this.activarSpinner();
      this.message = this.$t("lPerformingOperation");
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      gestionProyectosService
        .borrarFechaBaja(this.editedItem.proyecto.idProyecto,userLogged)
        .then(() => {
          this.desactivarSpinner();
          this.getProjects(this.filterActive, this.unidadesEjecucionSelectedIds, this.searchVariableByCode, this.searchVariableByName,this.proyectosPadreSelectedIds,this.filterStartDateDesde,
          this.filterStartDateHasta,this.filterEndDateDesde, this.filterEndDateHasta , this.filterWarrantyDateDesde, this.filterWarrantyDateHasta, this.filterKickOffDate, this.estadosSelected,
          this.clientesSelectedFilter,this.rtsSelectedIds,this.rcsSelectedIds,this.filterEquipoTrabajo, this.filterOferta,this.filterPedido)
          // this.gestionAvisos(
          //   "success",
          //   this.$t("tOkAlert"),
          //   this.$t("lDeleteAlert"),
          //   false,
          //   false
          // );
        })
        .catch((error) => {
          console.log(error);
          this.desactivarSpinner();
          this.gestionAvisos(
            "success",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data["errorKey"]),
            false,
            false
          );
        });
    },
    activateItemConfirm(){
      this.activeProject();
    },


    updatePage(pageOptions){
      this.getProjects(this.filterActive, this.unidadesEjecucionSelectedIds, this.searchVariableByCode, this.searchVariableByName,this.proyectosPadreSelectedIds,this.filterStartDateDesde,
          this.filterStartDateHasta,this.filterEndDateDesde, this.filterEndDateHasta , this.filterWarrantyDateDesde, this.filterWarrantyDateHasta, this.filterKickOffDate, this.estadosSelected,
          this.clientesSelectedFilter,this.rtsSelectedIds,this.rcsSelectedIds,this.filterEquipoTrabajo, this.filterOferta,this.filterPedido, pageOptions)
    },
    getProjects(filterActive, UE, code, name, originProject, startDateInitial, starDateFinal,finalDateInitial, finalDateFinal , warantyDateInitial, warantyDateFinal, kickOffDate,
    status,clientesSelectedIds,rtsSelectedIds,rcsSelectedIds, filterEquipoTrabajo,filterOferta,filterPedido, pageOptions) {

      /*****************************************************************************************
       * Modificación: para que se quede guardado el número de items por página seleccionado,  *
       * se guarda el último valor en "itemsPerPage", así se carga siempre el último valor.    *
       *****************************************************************************************/

      if (pageOptions === undefined) {
        this.optionsTable.page = 1
        this.optionsTable.itemsPerPage = this.itemsPage
      } else {
        this.optionsTable.page = pageOptions.page
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
        this.itemsPage = pageOptions.itemsPerPage
      }

      this.loadingData = true
      this.projectsItems = []
      this.sorting()
      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page-1
      if (!this.waitingForProjects){
        this.waitingForProjects=true
        
        let params = {
          pagination: optionsAux,
          activos: filterActive,
          unidadesEjecucion: UE ? UE.toString() : "", // Asegura que no sea undefined
          searchByCode: code || "", // Usa un valor por defecto si está vacío
          searchByName: name || "",
          proyectosPadreSelectedIds: originProject || [],
          filterStartDateDesde: startDateInitial || null,
          filterStartDateHasta: starDateFinal || null,
          filterEndDateDesde: finalDateInitial || null,
          filterEndDateHasta: finalDateFinal || null,
          estados: status ? status.toString() : "", // Asegura que no sea undefined
          clientesSelectedIds: clientesSelectedIds ? clientesSelectedIds.toString() : "", // Asegura que no sea undefined
          rtsSelectedIds: rtsSelectedIds ? rtsSelectedIds.toString() : "", // Asegura que no sea undefined
          rcsSelectedIds: rcsSelectedIds ? rcsSelectedIds.toString() : "", // Asegura que no sea undefined
          filterWarrantyDateDesde: warantyDateInitial || null,
          filterWarrantyDateHasta: warantyDateFinal || null,
          filterKickOffDate: kickOffDate || null,
          filterEquipoTrabajo: filterEquipoTrabajo || null,
          filterOferta: filterOferta || null,
          filterPedido: filterPedido || null,
        };
        /**
         * Modificacion: se quita el warning al no encontrar registros, ya que en la tabla ya aparece un mensaje indicando,
         * lo mismo y es menos invasivo para el usuario
         */
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        gestionProyectosService.retrieveProjects(params, this.$route.params.originView,userLogged)
            .then((response) => {
              this.waitingForProjects=false
              this.projectsItems = response.data.content
              if (this.projectsItems.length === 0) {
                this.desactivarSpinner();
               
              } else {
                this.filteredElements = true;
              }
              this.loadingData = false

              // Paginacion
              this.optionsTable.totalItems = response.data.totalElements
              this.optionsTable.totalPages = response.data.totalPages
              this.optionsTable.page = response.data.number + 1
              this.$refs.componenteTabla.pageOptions.page = this.optionsTable.page
            })
            .catch((error) => {
              this.waitingForProjects=false
              this.gestionAvisos('error',this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false )
            })
      }
    },
    getLastOffer(urlUltimaOferta){
      ofertasService.downloadOffer(urlUltimaOferta.toString())
        .then(async (response) =>{
           let blob = new Blob([response.data], {type: 'application/*'})
           let name = response.headers.downloadfilename
           // Se procesa la respuesta
           const urlUltimaOferta = window.URL.createObjectURL(blob)
           const link = document.createElement('a')
           link.href = urlUltimaOferta
           link.setAttribute('download', name)
           document.body.appendChild(link)
           link.click()
           document.parentNode.removeChild(link)
          }).catch((error) => {
            if(error&&error.response&&error.response.header){
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
            }
          })
    },
    getLastOrder(uriUltimoPedido){
      pedidosService.downloadOrder(uriUltimoPedido.toString())
                .then(async (response) =>{
                   let blob = new Blob([response.data], {type: 'application/*'})
                   let name = response.headers.downloadfilename
                   // Se procesa la respuesta
                   const uriUltimoPedido = window.URL.createObjectURL(blob)
                   const link = document.createElement('a')
                   link.href = uriUltimoPedido
                   link.setAttribute('download', name)
                   document.body.appendChild(link)
                   link.click()
                   document.parentNode.removeChild(link)

                  }).catch((error) => {
                    if(error&&error.response&&error.response.header){
                    this.gestionAvisos('error',this.$t('tErrorAlert'),
                        this.$t('e' + error.response.headers["errorKey"]), false, false)
                    }
                  })
    },
    confirmExport(){
      this.getDataChild()
      this.searchVariableByCode = this.searchVariableByCode === null? '' : this.searchVariableByCode;
      this.searchVariableByName = this.searchVariableByName === null? '' : this.searchVariableByName;
      this.proyectosPadreSelectedIds = this.proyectosPadreSelectedIds === null? '' : this.proyectosPadreSelectedIds;
      if(this.unidadesEjecucionSelectedIds.toString().length == 0 &&
          this.rtsSelectedIds.toString().length == 0 &&
          this.rcsSelectedIds.toString().length == 0 &&
          this.searchVariableByCode.toString().length == 0 &&
          this.searchVariableByName.toString().length == 0 &&
          this.proyectosPadreSelectedIds.toString().length == 0 &&
          this.estadosSelected.toString().length == 0 &&
          this.clientesSelectedFilter.toString().length == 0){
        this.gestionAvisos('question',this.$t('tExportProjects'),this.$t('lExportProjects'), true, true)
            this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed) {
                this.exportProjects(this.filterActive, this.unidadesEjecucionSelectedIds, this.searchVariableByCode, this.searchVariableByName,this.proyectosPadreSelectedIds,this.filterStartDateDesde,
                          this.filterStartDateHasta,this.filterEndDateDesde, this.filterEndDateHasta , this.filterWarrantyDateDesde, this.filterWarrantyDateHasta, this.filterKickOffDate, this.estadosSelected,
                          this.clientesSelectedFilter,this.rtsSelectedIds,this.rcsSelectedIds,this.filterEquipoTrabajo, this.filterOferta,this.filterPedido)
              }
        })
      }else{
        if(this.projectsItems == 0){
          this.gestionAvisos('warning',this.$t('tInfoAlert'), this.$t('lDataError'), false, false)
        }else{
          this.exportProjects(this.filterActive, this.unidadesEjecucionSelectedIds, this.searchVariableByCode, this.searchVariableByName,this.proyectosPadreSelectedIds,this.filterStartDateDesde,
                      this.filterStartDateHasta,this.filterEndDateDesde, this.filterEndDateHasta , this.filterWarrantyDateDesde, this.filterWarrantyDateHasta, this.filterKickOffDate, this.estadosSelected,
                      this.clientesSelectedFilter,this.rtsSelectedIds,this.rcsSelectedIds,this.filterEquipoTrabajo, this.filterOferta,this.filterPedido)
        }
      }
    },
    exportProjects(filterActive, UE, code, name,originProject,startDateInitial, starDateFinal,finalDateInitial, finalDateFinal , warantyDateInitial, warantyDateFinal, kickOffDate,
                  status,clientesSelectedIds,rtsSelectedIds,rcsSelectedIds, filterEquipoTrabajo,filterOferta,filterPedido){

      this.activarSpinner()
      this.message = this.$t('lExportingData')
        this.sorting()
        let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
        optionsAux.page = optionsAux.page-1
        if (!this.waitingForProjects){
          this.waitingForProjects=true
          let params = {
            pagination:optionsAux,
            activos: filterActive,
            unidadesEjecucion: UE.toString(),
            searchByCode: code,
            searchByName: name,
            proyectosPadreSelectedIds: originProject,
            filterStartDateDesde: startDateInitial,
            filterStartDateHasta: finalDateInitial,
            filterEndDateDesde: starDateFinal,
            filterEndDateHasta: finalDateFinal,
            estados: status.toString(),
            clientesSelectedIds: clientesSelectedIds.toString(),
            rtsSelectedIds: rtsSelectedIds.toString(),
            rcsSelectedIds: rcsSelectedIds.toString(),
            filterWarrantyDateDesde: warantyDateInitial,
            filterWarrantyDateHasta: warantyDateFinal,
            filterKickOffDate: kickOffDate,
            filterEquipoTrabajo: filterEquipoTrabajo,
            filterOferta: filterOferta,
            filterPedido: filterPedido,
          }
          let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
          gestionProyectosService.exportProjects(params, this.$route.params.originView,userLogged)
              .then((response) => {
                try{
                  this.loadingExcel = false
                  this.waitingForProjects = false
                  const url = window.URL.createObjectURL(new Blob([response.data]));
                  const link = document.createElement('a');
                  link.href = url;
                  link.setAttribute('download', 'ConsultaProyectos.xlsx');
                  document.body.appendChild(link);
                  link.click();
                }
                catch (e){}
              })
              .catch((error) => {
                this.gestionAvisos('error',this.$t('lErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false )
                this.loadingExcel = false
              })
              .finally(()=>{
                this.desactivarSpinner()
              })
        }

    },
    getEstadosProyecto() {
      estadosProyectoService.getEstadosProyectoForActiveOrAllProjects(this.filterActive)
          .then((response) => {
            this.estadosProyecto = response.data
          })
          .catch((error) => {
            console.log(error.response);
            this.gestionAvisos('error',this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false )
          })
    },

    toggleFilterCheckbox() {
      this.filterActive=this.$refs.componenteCabecera.filterOnlyActive
      //this.estadosSelected = []
      this.getEstadosProyecto()
    },

    getDataChild(){
      this.filterActive= this.$refs.componenteCabecera.filterActive
      this.unidadesEjecucionSelectedIds= this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
      this.searchVariableByCode= this.$refs.componenteCabecera.searchVariableByCode
      this.searchVariableByName= this.$refs.componenteCabecera.searchVariableByName
      this.proyectosPadreSelectedIds= this.$refs.componenteCabecera.proyectosPadreSelectedFilter
      this.filterStartDateDesde= this.$refs.componenteCabecera.filterStartDateDesde
      this.filterStartDateHasta= this.$refs.componenteCabecera.filterStartDateHasta
      this.filterEndDateDesde= this.$refs.componenteCabecera.filterEndDateDesde
      this.filterEndDateHasta= this.$refs.componenteCabecera.filterEndDateHasta
      this.filterWarrantyDateDesde=this.$refs.componenteCabecera.filterWarrantyDateDesde
      this.filterWarrantyDateHasta= this.$refs.componenteCabecera.filterWarrantyDateHasta
      this.filterKickOffDate=this.$refs.componenteCabecera.filterKickOffDate
      this.estadosSelected= this.$refs.componenteCabecera.estadosSelected
      this.clientesSelectedFilter= this.$refs.componenteCabecera.clientesSelectedFilter
      this.rtsSelectedIds= this.$refs.componenteCabecera.rtsSelectedIds
      this.rcsSelectedIds= this.$refs.componenteCabecera.rcsSelectedIds
      this.filterEquipoTrabajo= this.$refs.componenteCabecera.filterEquipoTrabajo
      this.filterOferta= this.$refs.componenteCabecera.filterOferta
      this.filterPedido= this.$refs.componenteCabecera.filterPedido
    },
    comprobarCheckbox(){
      if(this.filterActive===false){
        this.estadosSelected=[]
      }else{
        this.estadosSelected=this.$refs.componenteCabecera.estadosSelected
      }
    },
    clickSearchButton(){
      this.comprobarCheckbox()
      this.getDataChild()
      this.toggleFilterCheckbox()
      this.getProjects(this.filterActive, this.unidadesEjecucionSelectedIds, this.searchVariableByCode, this.searchVariableByName,this.proyectosPadreSelectedIds,this.filterStartDateDesde,
                      this.filterStartDateHasta,this.filterEndDateDesde, this.filterEndDateHasta , this.filterWarrantyDateDesde, this.filterWarrantyDateHasta, this.filterKickOffDate, this.estadosSelected,
                      this.clientesSelectedFilter,this.rtsSelectedIds,this.rcsSelectedIds,this.filterEquipoTrabajo, this.filterOferta,this.filterPedido)

    },
  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
    getFlagExport(){
      return this.projectsItems.length > 0;
    }
  },

  watch: {

    "optionsTable.sortDesc": function (newValue) {
      this.refreshTableData();
    },

  },

  mounted() {
    this.getEstadosProyecto()
    this.getProjects(this.filterActive,'', '','','','','','','' ,'',
        '',
        '','','','','', false,false,false)
    this.getUserLoggedInRolesAndIdCia();
  }
}
</script>


