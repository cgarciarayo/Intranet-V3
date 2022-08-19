<template>
  <div>
    <componente-cabecera
                  ref="componenteCabecera"
                  :pageTitle="this.pageTitle"
                  :flagSelectorEmployee="true"
                  :flagManagers="true"
                  :flagEmpleadosVacacionesPasadas="true"
                  :filter-active-function="toggleFilterCheckbox"
                  :searchFunction="searchVacations"
                  :exportFunction="confirmExport">
    </componente-cabecera>

    <componente-tabla v-if="employeesSelected"
                      :elements="filteredEmpleados"
                      :headers="headers"
                      :flag-search="true"
                      :flag-vacaciones-pasadas="true"
    />
  </div>
</template>


<script>
import {gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos} from "@/mixins/gestionAvisos";
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import componenteTabla from "@/components/ComponenteTabla";

export default {
  name: "ConsultaVacacionesPasadas",

  components: {
    ComponenteCabecera,
    componenteTabla,
  },

  data() {
    return {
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
      ]
    }
  },

  methods: {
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
      // activamos el LoadSpinner. TODO: Implementar LoadSpinner
      this.message = this.$t('lPerformingSearch')
      /**Para acceder a variables del hijo */

      vacacionesService.getPastVacationDays(this.idCiaUsserLoggedIn, this.$refs.componenteCabecera.selectedIdsEmployees.toString(), this.$refs.componenteCabecera.managerSelectedIds.toString())
          .then((response) => {
            this.empleadosVacaciones = [];
            this.empleadosVacaciones = response.data
            if(this.empleadosVacaciones.length === 0){
              gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'))
            } else {
              this.employeesSelected = true
            }
            this.loading = false
          })
    },

    confirmExport(){
      /**Para acceder a variables del hijo */
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees

      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportPastVacationDays'),this.$t('lExportPastVacationsDays'),
            this.$t('bCancel'),this.$t('bExport')).then((result) => {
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

      vacacionesService.exportConsultaDiasVacacionesPasadas(this.idCiaUsserLoggedIn, this.selectedIds.toString(), this.managerSelectedIds.toString())
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', `ConsultaDiasVacacionesPasadas.xlsx`);
            document.body.appendChild(link);
            link.click();
          }).catch((error) => {
        gestionarErrores(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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