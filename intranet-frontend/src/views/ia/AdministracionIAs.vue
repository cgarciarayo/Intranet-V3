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
                        :flagInitialDate="true"
                        :flagEstadosImputaciones="true"
                        :estadosImputaciones="estadosIAsSelect"
                        :searchFunction="searchIAs"
                         />

    <v-card elevation="0" color="background3" class="rounded-xl card-formValidacionIA pa-5 mb-10 mx-3">
      <v-row>
        <v-col>
          <span class="font-weight-bold">{{ $t("limputationWeek") }}: </span>
            <label>  {{ this.fechas[0].split("-")[2] + " " + this.monthNames[parseInt(this.fechas[0].split("-")[1], 10) - 1] +
            " - " + this.fechas[6].split("-")[2] + " " + this.monthNames[parseInt(this.fechas[6].split("-")[1], 10) - 1] }}
            </label>

        </v-col>
      </v-row>
    </v-card>

    <componente-tabla
              v-if="objectDataTable.length !== 0"
              :elements="objectDataTable" 
              :headers="headers" 
              :flagSearch="true"
              :search="search" 
              :call-edit="editItem"
           />

  </div>
</template>
<script>
import validations from "../../mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import dialogAvisos from '../../components/Avisos/Dialog.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'

export default {
  mixins:[dateFormatting],
  components:{
    ComponenteCabecera,
    componenteTabla,
    dialogAvisos,
    LoadSpinner
  },
  data() {
    return {
      rules: {
        val: validations,
      },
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

      monthNames: [
        "enero",
        "febrero",
        "marzo",
        "abril",
        "mayo",
        "junio",
        "julio",
        "agosto",
        "septiembre",
        "octubre",
        "noviembre",
        "diciembre",
      ],

      fechas: [],
      dateSelected: "",
      search: "",
      modalFechaIni:false,
      estadoImputacion: "",
      selectedEstadoIAs: [],
      estadoSelected: "",
      estadosNecesarios: [],
      estadosIAsSelect: [],

      buscar: false,
      headers: [
        {text: this.$t("lCode"), value: "idCiaEmpleado", align: "left", sortable: false, filterable: true, width: "15%",class: "headerTableColor"},
        {text: this.$t("lEmployee"), value: "nombre", align: "left", sortable: false, filterable: true, width: "35%",class: "headerTableColor"},
        {text: this.$t("lHours"), value: "horas", align: "left", sortable: false, filterable: true, width: "10%",class: "headerTableColor"},
        {text: this.$t("lState"), value: "nombreEstado", align: "left", sortable: false, filterable: true, width: "20%",class: "headerTableColor"},
        { value: "actions", align: "center", sortable: false, filterable: false, width: "20%",class: "headerTableColor"},
      ],
      itemsIAs: [],
      objectDataTable: [],

      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
      progressColor: 'blue',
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

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    editItem(item){
      this.$router.push({ name: 'iasPasadasEditar', params: item })
    },
    parseDate (date) {
      if (date==null || date ==='') return null

      return date.split('-').reverse().join('/')
    },
    searchIAs() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.message = this.$t('lPerformingSearch')
      this.activarSpinner()
      this.buscar = true;
      this.itemsIAs = [];
      this.objectDataTable = [];
      this.getPeriodoByDate(this.$refs.componenteCabecera.filterInitialDate)

      let params = {
        fechaInicio: this.fechas[0],
        fechaFin: this.fechas[6],
        estadosIAs: this.calculateId(this.$refs.componenteCabecera.estadoSelected),
      };


      imputacionesActividadService.allIAsEmployeesStateAdmin(params,userLogged)
        .then((response) => {
          this.itemsIAs = response.data;
          if(response.data.length === 0){
            this.gestionAvisos('warning',this.$t("tInfoAlert"), this.$t("lNoIAs"), false, false)
          }else{
            this.setObjetoDataTable(this.itemsIAs);
          }
        })
        .catch((error) => {
          console.log(error)
          this.gestionAvisos("error",this.$t("tErrorAlert"),this.$t("e" + error.response.headers["errorKey"]), false, false);
        })
          .finally(()=>{
            this.desactivarSpinner()
          })
    },
    setObjetoDataTable() {
      this.objectDataTable = [];

      for (let i in this.itemsIAs) {
        let data = {
          pageTitle: this.$t("tIAsAdmin"),
          idCiaEmpleado: this.itemsIAs[i].empleados.idCiaEmpleado,
          nombre: this.itemsIAs[i].empleados.nombre + " " +
            this.itemsIAs[i].empleados.primerApellido + " " + this.itemsIAs[i].empleados.segundoApellido,
          estadoImputacion: {
            idEstadoImputacion: this.itemsIAs[i].idEstadoImputacion,
            nombre: this.calculateName(this.itemsIAs[i].idEstadoImputacion),
          },
          nombreEstado: this.calculateName(this.itemsIAs[i].idEstadoImputacion),
          horas: this.calculateHoras(this.itemsIAs[i].empleados.horasImputadas),
          fechaInicio: this.fechas[0],
          fechaFin: this.fechas[6],
          controlVista: 2,
        };
        this.objectDataTable.push(data);
      }
    },
    calculateName(name) {
      switch (name) {
        case 1:
          this.estadoImputacion = "Pendiente"
          break
        case 2:
          this.estadoImputacion = "Completada"
          break
        case 3:
          this.estadoImputacion = "Validada"
          break
        case 4:
          this.estadoImputacion = "Rechazada"
          break
        case 5:
          this.estadoImputacion = "Modificada"
          break
        case 6:
          this.estadoImputacion = "Desconocido"
          break
      }

      return this.estadoImputacion
    },
    calculateId(name) {
      switch (name) {
        case "Pendiente":
          return 1
        case "Completada":
          return 2
        case "Validada":
          return 3
        case "Rechazada":
          return 4
        case "Modificada":
          return 5
        case "Desconocido":
          return 6
        case "Todos":
          return 7
      }

    },
    calculateHoras(horas) {
      let suma = 0;
      horas.forEach((item) => (suma += item.first))
      return suma;
    },
    getPeriodoByDate(date) {
      let fecha = null

      if(date !== ""){
        fecha = new Date(date)
      }else{
        fecha = new Date()
      }

      let fechas = []
      fechas[0] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1)
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[1] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[2] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[3] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[4] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[5] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[6] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6
        )
      )
        .toISOString()
        .substring(0, 10)
      this.fechas = fechas
      this.modalFechaIni=false
    },

    getEstadosIAs() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService.getEstadoIas(userLogged)
        .then((response) => {
          this.estadosNecesarios = response.data;
          const todos = {
            idEstadoImputacion: "7",
            nombre: "Todos",
          }
          this.estadosNecesarios.push(todos);
      
          // listado de estados de las IAs que se muestra en el select
          let listado = [];

          this.estadosNecesarios.forEach(function(estadoIA) {
            listado.push(estadoIA.nombre)   
          })
          this.estadosIAsSelect = listado
        })
        .catch((error) => {
          console.log(error);
        });
    },

  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },

  },
  
  created() {
    let fecha = new Date();
    let fechas = [];
    fechas[0] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1)
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[1] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[2] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[3] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[4] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[5] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[6] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6
      )
    )
      .toISOString()
      .substring(0, 10);
    this.fechas = fechas;
    this.getEstadosIAs();
  },
};
</script>
