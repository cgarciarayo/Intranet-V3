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
                  :flagNotRequiredEmployee="true"
                  :pageTitle="this.pageTitle"
                  :flagSelectorEmployee="true"
                  :flagManagers="true"
                  :flagEmpleadosVacacionesPasadas="true"
                  :flagExport="getFlagExport"
                  :filter-active-function="toggleFilterCheckbox"
                  :searchFunction="searchVacations"
                  :exportFunction="confirmExport">
    </componente-cabecera>

    <componente-tabla v-if="renderTable"
                      :elements="filteredEmpleados"
                      :headers="headers"
                      :flag-search="true"
                      :flag-vacaciones-pasadas="true"
                      class="mt-10"
    />
  </div>
</template>
<script>
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import componenteTabla from "@/components/ComponenteTabla";
import dialogAvisos from "@/components/Avisos/Dialog";
import loadSpinner from "@/components/LoadSpinner";
import LoadSpinner from "@/components/LoadSpinner";

export default {
  name: "ConsultaVacacionesPasadas",

  components: {
    LoadSpinner,
    ComponenteCabecera,
    componenteTabla,
    dialogAvisos
  },

  data() {
    return {
      //Renderizador de la tabla
      renderTable: false,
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

      //Variables usuario logged
      idCiaUsserLoggedIn: null,
      usserLoggedIn: {},
      rolesEmployee: {},
      isAdmin: false,
      // Variables para el selector de empleados
      selectedIds: [],
      // Variables para el selector de Manager
      managerSelectedIds: [],
      // Array que guarda la información con los empleados y sus vacaciones
      empleadosVacaciones: [],
      // String para filtro de búsqueda
      search: '',
      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,
      // Lista para la tabla
      listaEmpleadosVacaciones: null,
      // Valor del checkbox
      checkboxValue: true,
      // Modal para la carga de datos
      loading: false,
      // Headers tabla
      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', width: '5%', align: 'left', sortable: false, class: 'headerTableColor'},
        {text: this.$t('lEmployee'), value: 'empleado', width: '20%', align: 'left', sortable: false, class: 'headerTableColor'},
        {text: this.$t('lManager'), value: 'manager', width: '20%', align: 'left', sortable: false, class: 'headerTableColor'},
        {text: this.$t('lHolidayDaysPreviousYear'), value: 'diasVacacionesPasado', width: '20%', align: 'left',
          sortable: false, class: 'headerTableColor'},
        {text: this.$t('lHolidayDaysCurrentYear'), value: 'diasVacacionesPresente', width: '20%', align: 'left',
          sortable: false, class: 'headerTableColor'},
      ],
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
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
    getUserLogged(){
    let user = JSON.parse(this.$store.getters.user)
    this.usserLoggedIn = user
    this.rolesEmployee = user.roles
    this.idCiaUsserLoggedIn = user.idCiaEmpleado
    this.checkRolUser()
    },

    checkRolUser() {
      for (let i in  this.rolesEmployee) {
        if (this.rolesEmployee[i].idRol === 1) { //rol de admin
          this.isAdmin = true
        }
      }

    },

    searchVacations(){
      this.renderTable = true;
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      /**Para acceder a variables del hijo */
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      vacacionesService.getPastVacationDays(this.idCiaUsserLoggedIn, this.$refs.componenteCabecera.selectedIdsEmployees.toString(), this.$refs.componenteCabecera.managerSelectedIds.toString(),userLogged)
          .then((response) => {
            this.empleadosVacaciones = [];
            this.empleadosVacaciones = response.data
            if(this.empleadosVacaciones.length === 0){
              this.dialogLoadSpinner= false
              this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'), false, false)
            } else {
              this.employeesSelected = true
            }
            this.dialogLoadSpinner = false
            this.loading = false
          })
    },

    confirmExport(){
      /**Para acceder a variables del hijo */
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      if(this.selectedIds.length===0){
        this.gestionAvisos('question',this.$t('tExportPastVacationDays'),this.$t('lExportPastVacationsDays'),
            true, true)
            this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed) {
                  this.exportConsulta()
                }
              })
      }else{
        this.exportConsulta()
      }
    },

    exportConsulta(){
      /**Para acceder a variables del hijo */
      this.managerSelectedIds =  this.$refs.componenteCabecera.managerSelectedIds
      // activamos el LoadSpinner. TODO
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      vacacionesService.exportConsultaDiasVacacionesPasadas(this.idCiaUsserLoggedIn, this.selectedIds.toString(), this.managerSelectedIds.toString(),userLogged)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', `ConsultaDiasVacacionesPasadas.xlsx`);
            document.body.appendChild(link);
            link.click();
          }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
    },
    toggleFilterCheckbox () {
      this.checkboxValue=this.$refs.componenteCabecera.filterEmpleadosVacacionesPasadas
    },

  },

  mounted() {
    this.getUserLogged()
  },

  computed: {
    getFlagExport(){
      return this.filteredEmpleados.length > 0;
    },
    pageTitle() {
      return this.$route.meta.title
    },
    filteredEmpleados(){
      return this.empleadosVacaciones.filter((i) => {
        return !this.checkboxValue || (i.diasVacacionesPasado !== 0);
      })

    },
  },
}
</script>