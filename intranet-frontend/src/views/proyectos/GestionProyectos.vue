<template>
  <div>
    <componente-cabecera :page-title="pageTitle"
                         :flag-filter-active="true"
                         :filter-active-function="toggleFilterCheckbox"
                         :flag-offer="true"
                         :flag-pedido="true"
                         :flag-work-team="true"
                         :add-function="addItem"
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
    ></componente-cabecera>
    <componente-tabla :elements="projectsItems" :headers="headers" :call-edit="editItem"></componente-tabla>
  </div>
</template>

<script>
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
import {estadosProyectoService} from "@/services/mantenimiento/estadosProyecto.service"
import {gestionarAvisos, mostrarMensajeError, mostrarSolicitudConfirmarOperacion} from "../../mixins/gestionAvisos"
import componenteCabecera from "@/components/ComponenteCabecera"
import componenteTabla from "@/components/ComponenteTabla"

export default {
  name: 'gestionProyectos',
  components:{
    componenteCabecera,
    componenteTabla
  },
  data() {
    return {
      optionsTable: {
        page: 1,
        itemsPerPage: 20,
        totalItems: 0,
        sortBy: ['proyecto.idProyecto'],
        sortDesc: [true],
        sorting: 'proyecto.idProyecto' + ',' + 'asc'
      },
      projectsItems: [],
      filterActive: true,
      editedItem: {proyecto: {idProyecto: -1,},},
      //Para saber si se está esperando a recibir la lista de proyectos del servidor
      waitingForProjects: false,
      estadosProyecto: [],
      headers: [
        {text: this.$t('lCode'), value: 'proyecto.idProyecto', align: 'left', sortable: true, filterable: true, width: '10%'},
        {text: this.$t('lName'), value: 'proyecto.nombre', align: 'left', sortable: true, filterable: true, width: '15%'},
        {text: this.$t('lCodeFather'), value: 'proyecto.proyectoPadre.idProyecto', align: 'left', sortable: true, filterable: true, width: '10%'},
        {text: this.$t('lStartDate'), value: 'proyecto.fechaInicio', align: 'left', sortable: true, filterable: true, width: '10%'},
        {text: this.$t('lEndDate'), value: 'proyecto.fechaFin', align: 'left', sortable: true, filterable: true, width: '10%'},
        {text: this.$t('lWarrantyDate'), value: 'proyecto.fechaGarantia', align: 'left', sortable: true, filterable: true, width: '10%'},
        {text: this.$t('lState'), value: 'proyecto.estadoProyecto.nombre', align: 'left', sortable: false, filterable: true, width: '10%'},
        {text: this.$t('lClient'), value: 'proyecto.cliente.nombre', align: 'left', sortable: true, filterable: true, width: '10%'},
        {text: this.$t('lMoreDetails'),value: 'tieneOferta', align: 'left', sortable: false, filterable: false, width: '10%'},
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%'}
      ],
      defaultProject: {idProyecto: -1}
    }
  },
  methods: {
    addItem() {
      this.$router.push('/intranet/gestionProyectos/proyecto/');
    },
    editItem(item) {
      this.editedIndex = this.projectsItems.indexOf(item)
      this.editedItem = Object.assign({}, item)
      let idProyectoEdit = this.editedItem.proyecto.idProyecto.toString();
      this.$router.push('/intranet/gestionProyectos/proyecto/' + idProyectoEdit);
      console.log(this.$router.currentRoute.fullPath)
    },

    getProjects(filterActive, UE, code, name,originProject,startDateInitial, starDateFinal,finalDateInitial, finalDateFinal , warantyDateInitial, warantyDateFinal,
    status,clientesSelectedIds,rtsSelectedIds,rcsSelectedIds, filterEquipoTrabajo,filterOferta,filterPedido) {
      this.projectsItems = []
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
          proyectosPadreSelectedIds:originProject,
          filterStartDateDesde: startDateInitial,
          filterStartDateHasta: starDateFinal,
          filterEndDateDesde: finalDateInitial,
          filterEndDateHasta: finalDateFinal,
          estados: status.toString(),
          clientesSelectedIds: clientesSelectedIds.toString(),
          rtsSelectedIds: rtsSelectedIds.toString(),
          rcsSelectedIds: rcsSelectedIds.toString(),
          filterWarrantyDateDesde: warantyDateInitial,
          filterWarrantyDateHasta: warantyDateFinal,
          filterEquipoTrabajo: filterEquipoTrabajo,
          filterOferta: filterOferta,
          filterPedido: filterPedido,
        }
        gestionProyectosService.retrieveProjects(params)
            .then((response) => {
              this.waitingForProjects=false
              this.projectsItems = response.data.content
              // Paginacion
              this.optionsTable.totalItems = response.data.totalElements

            })
            .catch((error) => {
              this.waitingForProjects=false
                gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      }
    },

    confirmExport(filterActive, UE, code, name,originProject,startDateInitial, starDateFinal,finalDateInitial, finalDateFinal , warantyDateInitial, warantyDateFinal,
                  status,clientesSelectedIds,rtsSelectedIds,rcsSelectedIds, filterEquipoTrabajo,filterOferta,filterPedido){
      if(this.unidadesEjecucionSelectedIds.toString().length == 0 &&
          this.rtsSelectedIds.toString().length == 0 &&
          this.rcsSelectedIds.toString().length == 0 &&
          this.searchVariableByCode.toString().length == 0 &&
          this.searchVariableByName.toString().length == 0 &&
          this.proyectosPadreSelectedFilter.toString().length == 0 &&
          this.estadosSelected.toString().length == 0 &&
          this.clientesSelectedFilter.toString().length == 0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportProjects'),this.$t('lExportProjects'),
            this.$t('bCancel').toUpperCase(),this.$t('bExport').toUpperCase()).then((result) => {
          if (result.isConfirmed) {
            this.exportProjects()
          }
        })
      }else{
        if(this.projectsItems == 0){
          gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lDataError'))
        }else{
          this.exportProjects()
        }
      }
    },
    exportProjects(){

        this.sorting()
        let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
        optionsAux.page = optionsAux.page-1
        if (!this.waitingForProjects){
          this.waitingForProjects=true
          let params = {
            pagination:optionsAux,
            activos: this.filterActive,
            unidadesEjecucion: this.unidadesEjecucionSelectedIds.toString(),
            searchByCode: this.searchVariableByCode,
            searchByName: this.searchVariableByName,
            proyectosPadreSelectedIds:this.proyectosPadreSelectedFilter,
            filterStartDateDesde: this.filterStartDateDesde,
            filterStartDateHasta: this.filterStartDateHasta,
            filterEndDateDesde: this.filterEndDateDesde,
            filterEndDateHasta: this.filterEndDateHasta,
            estados: this.estadosSelected.toString(),
            clientesSelectedIds: this.clientesSelectedFilter.toString(),
            rtsSelectedIds: this.rtsSelectedIds.toString(),
            rcsSelectedIds: this.rcsSelectedIds.toString(),
            filterWarrantyDateDesde: this.filterWarrantyDateDesde,
            filterWarrantyDateHasta: this.filterWarrantyDateHasta,
            filterEquipoTrabajo: this.filterEquipoTrabajo,
            filterOferta: this.filterOferta,
            filterPedido: this.filterPedido,
          }
          gestionProyectosService.exportProjects(params)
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
                gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                this.loadingExcel = false
              })
        }

    },
    getEstadosProyecto() {
      estadosProyectoService.getEstadosProyectoForActiveOrAllProjects(this.filterActive)
          .then((response) => {
            this.estadosProyecto = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    toggleFilterCheckbox(filterActive) {
      this.filterActive=filterActive
      this.estadosSelected = []
      //this.getProjects()
      this.getProjects(this.filterActive,'', '','','','','','','' ,'',
            '',
            '','','','', false,false,false)
      this.getEstadosProyecto()
    },

    clickSearchButton(filterActive, UE, code, name,originProject,startDateInitial, starDateFinal,finalDateInitial, finalDateFinal , warantyDateInitial, warantyDateFinal,
                      status,clientesSelectedIds,rtsSelectedIds,rcsSelectedIds, filterEquipoTrabajo,filterOferta,filterPedido){
      console.log('ue:' + UE.toString())
      this.getProjects(filterActive, UE, code, name,originProject,startDateInitial, starDateFinal,finalDateInitial, finalDateFinal , warantyDateInitial, warantyDateFinal,
          status,clientesSelectedIds,rtsSelectedIds,rcsSelectedIds, filterEquipoTrabajo,filterOferta,filterPedido)
      this.getClientes()
    },
    sorting() {
      if (this.optionsTable.sortBy.length === 1 && this.optionsTable.sortDesc.length === 1) {
        this.optionsTable.sorting = this.optionsTable.sortBy[0] + ',' + (this.optionsTable.sortDesc[0] ? 'desc' : 'asc')
      } else {
        this.optionsTable.sorting = 'proyecto.id' + ',' + 'asc'
      }
    }
  },
  computed: {
        pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted() {
    this.getEstadosProyecto()
    this.getProjects(this.filterActive,'', '','','','','','','' ,'',
        '',
        '','','','', false,false,false)
  },
  created() {
    window.addEventListener('keyup', (e) => {
      if (e.origin!==null && e.key === 'Enter') {
        this.getProjects(this.filterActive,'', '','','','','','','' ,'',
            '',
            '','','','', false,false,false)
      }
    });
  },
}
</script>

<style>




</style>
