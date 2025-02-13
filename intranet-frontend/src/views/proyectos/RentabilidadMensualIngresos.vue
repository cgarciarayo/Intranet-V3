<template>
  <div>
    <load-spinner 
            :dialogLoadSpinner="dialogLoadSpinner"
            :message="message"
            />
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

        <componente-cabecera
                            ref="componenteCabecera"
                            :pageTitle="this.pageTitle"
                            :flag-filter-only-active="true"
                            :flagUEGMI="true"
                            :filter-active-function="toggleFilterCheckbox"
                            :flagInitialMonth="true"
                            :flagFinalMonth="true"
                            :flagSelectorProject="true"
                            :flagCliente="true"
                            :flagExport="getFlagExport"
                            :searchFunction="getRentabilidadProyectos"
                            :exportFunction="confirmExport"
                            />

        <componente-tabla-expandible
                          v-if="itemsProjects && itemsProjects.length > 0"
                          :headers="headers"
                          :elements="itemsProjects"
                          :search="search"
                          keyTable="code"
                          :flagDMI="true"
                          :headersDatails="headersDatails"
                            />

    </div>

</template>
<script>
import {consultasRentabilidadService} from "../../services/proyectos/consultasRentabilidad.service"
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import ComponenteTablaExpandible from "@/components/ComponenteTablaExpandible";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: "consultaRentabilidadMensualIngresos",
  mixins:[dateFormatting],
  components: {
    ComponenteCabecera,
    LoadSpinner,
    ComponenteTablaExpandible,
    dialogAvisos
  },
  data() {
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

      //fechas
      fechaInicio: '',
      fechaFin: '',
      filterActive: true,
      //IDs seleccionados
      selectedProyectoId: [],
      selectedUEIds: [],
      selectedClientsIds: [],
      //Modals of expanded data
      expanded: [],
      //Spinner
      dialogLoadSpinner : false,
      message : '',
      // String for searching
      search: "",
      // Listas de proyectos
      itemsProjects: [],
      //Variable sessionStorage
      rolEmpleado: null,
      userLogged: null,
      userRoles: null,
      roles: [],
      //headers
      headers: [
        {text: this.$t("lCode"), value: "code", align: "left", sortable: false, filterable: true, width: "10%",class: "headerTableColor"},
        {text: this.$t("lName"), value: "name", align: "left", sortable: false, filterable: true, width: "15%",class: "headerTableColor"},
        {text: this.$t("lEU"), value: "unitExecution", align: "left", filterable: true, width: "20%", sortable: false,class: "headerTableColor"},
        {text: this.$t("lDevelopmentType"), value: "developmentType", align: "left", filterable: true, width: "15%", sortable: false,class: "headerTableColor"},
        {text: this.$t("lClient"), value: "client", align: "left", filterable: true, width: "10%", sortable: false,class: "headerTableColor"},
        {text: this.$t("lStartDateShort"), value: "fechaInicio", align: "left", filterable: true, width: "125px", sortable: false,class: "headerTableColor"},
        {text: this.$t("lEndDateShort"), value: "fechaFin", align: "left", filterable: true, width: "125px", sortable: false,class: "headerTableColor"},
        {text: this.$t("lWarrantyDateShort"), value: "fechaGarantia", align: "left", filterable: true, width: "150px", sortable: false,class: "headerTableColor"},
        {text: "", value: "data-table-expand",align: "center", sortable: false, filterable: false,class: "headerTableColor"},
      ],
      headersDatails: [
        {text: this.$t("lMonth"), value: "month", align: "left", sortable: false, filterable: true, width: "8%",class: "headerTableColor"},
        {text: this.$t("lAdvenceLevel"), value: "progress", align: "left", sortable: false, filterable: true, width: "8%",class: "headerTableColor"},
        {text: this.$t("lEarnings"), value: "earnings", align: "left", sortable: false, filterable: true, width: "10%",class: "headerTableColor"},
      ],

    };
  },
  methods: {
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
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    formatterEuro(value) {
     let result = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR'})
     return result.format(value)
    },
    toggleFilterCheckbox(){
      this.filterActive=this.$refs.componenteCabecera.filterOnlyActive
    },
    getRentabilidadProyectos() {
      //activamos el LoadSpinner
      this.activarSpinner()
      this.message = this.$t('lPerformingSearch')

      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      this.selectedUEIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
      this.selectedClientsIds = this.$refs.componenteCabecera.clientesSelectedFilter
      this.filterActive = this.$refs.componenteCabecera.filterOnlyActive

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      consultasRentabilidadService.getDistribucionMensualIngresos(this.fechaInicio +"-01", this.fechaFin +"-31", this.selectedProyectoId, this.selectedUEIds, this.selectedClientsIds, this.filterActive, this.rolEmpleado, userLogged)
        .then((response) => {
          this.itemsProjects = [];
          this.itemsProjects = response.data;

          if (this.itemsProjects.length == 0) {
            this.gestionAvisos("warning",this.$t("tInfoAlert"),this.$t("lNoDataProfitability"), false, false);
          }
        })
        .catch((error) => {
          this.gestionAvisos("error",this.$t("tErrorAlert"),this.$t("e" + error.response.headers["errorKey"]), false, false);

        })
          .finally(()=>{
            this.desactivarSpinner()
          });
    },

    confirmExport( ){
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth

      if ( this.fechaInicio && this.fechaFin) {

        this.gestionAvisos("question",this.$t("tExport"),this.$t("lExportGeneral"),true, true)
        this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta();
          }
        })
      } else {
        this.exportConsulta()
      }

    },

    exportConsulta(){
        //activamos el LoadSpinner
        this.activarSpinner()
        this.message = this.$t('lProcessingExcel')
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
        this.selectedUEIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
        this.selectedClientsIds = this.$refs.componenteCabecera.clientesSelectedFilter
        this.filterActive = this.$refs.componenteCabecera.filterOnlyActive
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        consultasRentabilidadService.exportDistribucionMensualIngresos(this.fechaInicio +"-01", this.fechaFin +"-31", this.selectedProyectoId, this.selectedUEIds, this.selectedClientsIds, this.filterActive, this.rolEmpleado, userLogged)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `DistribucionMensualIngresos.${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`)
            document.body.appendChild(link)
            link.click()

          })
          .catch((error) => {
            console.log(error)
            this.gestionAvisos("error",this.$t("tErrorAlert"),this.$t("e" + error.response.headers["errorKey"]), false, false);
          })
            .finally(()=>{
              this.desactivarSpinner()
            })

    },

    /**
     * Obtiene la información del usuario logueado desde el estado global (almacenado this.$store) 
     * y actualiza las propiedades locales userLogged, userRoles, y los roles específicos del usuario.
     */
    getUserLogged(){
      const user = JSON.parse(this.$store.getters.user);
      this.userLogged = user
      this.userRoles = user.roles;
      this.getUserRoles();
    },

    /**
     * Procesa la lista de roles del usuario (userRoles) y guarda los nombres de los roles en la propiedad local roles.
     */
    getUserRoles(){
      this.userRoles.forEach((rol, index) => {
        this.roles[index] = this.userRoles[index].nombre;
      })
    },
    
  },

  computed: {
    getFlagExport(){
      return this.itemsProjects.length > 0
    },
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  
  mounted() {
    this.getUserLogged();

    /**
     * El siquiente bloque de código evalua los roles que tiene un empleado y por la sección que entra en el menú lateral
     * a consulta/Distribucion Mensual Ingresos. Su finalidad es establecer el valor de la variable rolEmpleado para 
     * posteriormente enviarla al back. Así poder diferenciar desde que sección se va a realizar la consulta.
     */
  
    // Si el usuario no tiene ninguno de estos roles, entra desde sección "Directores", rolEmpleado se establece en 'A'
    // Rol "Director"
    console.log("roles", this.roles)
    if(!this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')) {

      this.rolEmpleado = 'A'

    // Si el usuario es jefe de proyecto pero no admin ni RC, si no entraría a la sección desde "directores"
    // Rol "Jefe Proyecto" y/o "Director"
    } else if (!this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && this.roles.includes('ROLE_JEFE_PROYECTO')) {
      if(sessionStorage.getItem('responsableTecnico')) {
          this.rolEmpleado = 'P';

        }else {
          this.rolEmpleado = 'A';
        }    
        
    // Si el usuario es Responsable Comercial pero no admin ni PL, si no entraría a la sección desde "directores"
    // Rol "Responsable Comercial" y/o "Director" 
    } else if (!this.roles.includes('ROLE_ADMIN') && this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')) {
        if(sessionStorage.getItem('responsableComercial')) {
          this.rolEmpleado = 'R';

        } else {
          this.rolEmpleado = 'A';
        }    
        
    // Si el usuario es comercial y jefe de proyecto pero no admin, si no entraría a la sección desde "directores"
    // Rol "Responsable Comercial", "Jefe Proyecto" y/o "Director" 
    } else if (!this.roles.includes('ROLE_ADMIN') && this.roles.includes('ROLE_RESP_COMERCIAL') && this.roles.includes('ROLE_JEFE_PROYECTO')) {
        if(sessionStorage.getItem('responsableComercial')) {       
          this.rolEmpleado = 'R';
        } 

        else if(sessionStorage.getItem('responsableTecnico')) {
          this.rolEmpleado = 'P';

        }else {
          this.rolEmpleado = 'A';
        }    
        
    // Si el usuario es admin o director pero no tiene roles comerciales ni de jefe de proyecto,
    // Rol "RRHH y Administración" y/o "Director"
    } else if((this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')) 
               || (this.roles.includes('ROLE_DIRECTOR') && (this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')))) {
          this.rolEmpleado = 'A';

    // Si el usuario es admin y jefe de proyecto, si no entraría a la sección desde "directores"
    // Rol "RRHH y Administración", "Jefe Proyecto" y/o "Director"
    } else if (this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && this.roles.includes('ROLE_JEFE_PROYECTO')) {      
        if(sessionStorage.getItem('admin')){ 
          this.rolEmpleado = 'A';

        } else if(sessionStorage.getItem('responsableTecnico')) {
          this.rolEmpleado = 'P';

        } else {
          this.rolEmpleado = 'A';

        }    
        
    // Si el usuario es admin y Responsable Comercial, si no entraría a la sección desde "directores"
    // Rol "RRHH y Administración", "Responsable Comercial" y/o "Director"    
    } else if (this.roles.includes('ROLE_ADMIN') && this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')) {
        if(sessionStorage.getItem('admin')){ 
          this.rolEmpleado = 'A';

        } else if(sessionStorage.getItem('responsableComercial')) {
          this.rolEmpleado = 'R';

        } else {
          this.rolEmpleado = 'A';
        }  

    // Si el usuario tiene todos los roles
    } else if (this.roles.includes('ROLE_ADMIN') && this.roles.includes('ROLE_RESP_COMERCIAL') && this.roles.includes('ROLE_JEFE_PROYECTO')) {
        if(sessionStorage.getItem('admin')) {     
          this.rolEmpleado = 'A'

        } else if(sessionStorage.getItem('responsableComercial')) { 
          this.rolEmpleado = 'R'
        
        } else if(sessionStorage.getItem('responsableTecnico')) { 
          this.rolEmpleado = 'P'

        } else {
          this.rolEmpleado = 'A'
        } 
    }
 
  }

};
</script>
