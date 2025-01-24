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
    <load-spinner
            :dialogLoadSpinner="dialogLoadSpinner"
            :message="message"
            />

    <componente-cabecera
                  ref="componenteCabecera"
                  :pageTitle="this.pageTitle"
                  :flagInitialDate="true"
                  :flagFinalDate="true"
                  :flag-expand-date-range="true"
                  :flagSelectorProject="true"
                  :flagUE="true"
                  :flagExport = "getFlagExport"
                  :searchFunction="searchIAs"
                  :exportFunction="exportConsulta" 
                  />

    <ComponenteTablaConsultaIAs v-if="dateSelected && listaFinal.length !== 0" :headersFinal="headersFinal" :injected-items="listaFinal"
                                :total="{total:0}" :flag-consulta-empleado="true" :flag-filtro="flagFiltro"
                                class="mx-3 class_tables_consultaIAsEmpleado mt-10">
    </ComponenteTablaConsultaIAs>

    <ComponenteTablaResponsivaConsultaIAs v-if="dateSelected && listaFinal.length !== 0" :data-table="listaFinal" :headers-final="headersFinal"
                                          :flag-consulta-empleado="true" :flag-filtro="flagFiltro" class="mx-3 class_tables_responsive mt-10">
    </ComponenteTablaResponsivaConsultaIAs>


  </div>
</template>
<script>

import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { calendarioService } from "@/services/mantenimiento/calendario.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import ComponenteTablaConsultaIAs from "@/components/ComponenteTablaConsultaIAs";
import ComponenteTablaResponsivaConsultaIAs from "@/components/ComponenteTablaResponsivaConsulta";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import {empleadosService} from "@/services/mantenimiento/empleados.service";

export default {
  name: "ConsultaEmpleado",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    ComponenteTablaConsultaIAs,
    ComponenteTablaResponsivaConsultaIAs,
    LoadSpinner,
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

      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      //id del empleado
      idCiaEmpleado: null,
      // Variables para el selector de proyecto`
      projectSelectedIds: [],
      // Variables para el selector de Unidad de Ejecución
      executionUnitSelectedIds: [],
      //contador total de horas imputadas
      totalImputado: [],
      //horas de cada jornada
      horasJornada: {},
      // String para filtro de búsqueda
      search: "",
      // imputaciones del empleado
      dateSelected: false,
      empleadoImputaciones: [],
      // Reglas de validación
      rules: {
        val: validations,
      },
      // Propiedades para el pie de tabla
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [ 5, 10, 20, { text: this.$t("lAll"), value: "-1" },],
        "page-text": "{0}-{1} " + this.$t("lFooterOf") + " {2}",
      },
      empleado: null,

    };
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },

    getIdEmpleado() {
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado
      let userLogged = this.idCiaEmpleado
      empleadosService.getEmployeesByIdCia(this.idCiaEmpleado,userLogged)
          .then((response)=>{
            this.empleado = response.data
          })
          .catch((error)=>{
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
          })
    },

    searchIAs() {
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t('lPerformingSearch')
        //establecemos el valor de la variables accediendo al componente hijo
        this.fechaInicio =this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
        this.projectSelectedIds = this.$refs.componenteCabecera.selectedProyectoId
        this.executionUnitSelectedIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

        imputacionesActividadService.getEmployeeIas(this.idCiaEmpleado, this.fechaInicio, this.fechaFin, this.projectSelectedIds, this.executionUnitSelectedIds,userLogged)
          .then((response) => {
            this.empleadoImputaciones = [];
            this.empleadoImputaciones = response.data;
            this.getCalendarsByEmployeeAndDates();
            if (this.empleadoImputaciones.length === 0) {
              this.dialogLoadSpinner = false
              this.gestionAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoIAs"), false, false)
            } else {
              this.dateSelected = true;
            }
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            console.log(error);
          });
      //metodo contador total
      this.totalImputado = 0;
    },
    //metodo para horas de la jornada
    getCalendarsByEmployeeAndDates() {
      calendarioService.getCalendarsByEmployeeAndDates(this.idCiaEmpleado, this.fechaInicio, this.fechaFin)
        .then((response) => {
          this.horasJornada = [];
          this.horasJornada = response.data;
          this.contadorHorasEsperadas();
        })
        .catch((error) => {
          console.log(error);
        });
    },
    //metodo para contador total
    contadorTotal( data) {
      let listas = data;
      let suma = {};
      let header = this.headersFinal;
      header = header.slice(4, header.length);

      suma["key"] = this.$t('lTotalHoursCharged')
      suma["total"] = 0;
      header.forEach(function(head) {
        suma[head.value] = 0;
      });
      listas.forEach(function(lista) {
        suma["total"] = suma["total"] + lista.total;

        header.forEach(function(head) {
          if (lista[head.value] !== undefined) {
            suma[head.value] = suma[head.value] + lista[head.value].value;
          }
        });
      });
      suma["actividad"] = this.$t('lTotalHoursCharged')
      this.totalImputado = suma;
    },
    //contador para las horas totales esperadas
    contadorHorasEsperadas() {
      let jornadas = this.horasJornada;
      let suma = {};
      let header = this.headersFinal;
      let horasSemanales = this.empleado.horasSemanales;
      suma["total"] = 0;
      suma["actividad"] = this.$t("lTotalexpectedHours")
      suma["key"] = this.$t("lTotalexpectedHours")
      header = header.slice(4, header.length);

      let fechasJornadas = jornadas.map(function(fecha){
        return fecha.fechaCalendario
      })


      header.forEach(function (head) {
        if(new Date(head.value).getDay() !== 0 && new Date(head.value).getDay() !== 6){
          const tieneJornadaAplicada = fechasJornadas.filter(fecha => head.value === fecha)
          //En caso de que exista
          if(tieneJornadaAplicada.length !== 0) {

            jornadas.forEach(function(jornada) {
                if (tieneJornadaAplicada[0] === jornada.fechaCalendario) {
                  if(horasSemanales < 40){
                    console.log(horasSemanales)
                    suma[head.value] = horasSemanales/5;
                    suma["total"] = suma["total"] + horasSemanales/5;
                  }else{
                    suma[head.value] = jornada.tipoJornada.horas;
                    suma["total"] = suma["total"] + jornada.tipoJornada.horas;
                  }
                  
                }
            });

            //Borrado de la fecha
            let index = fechasJornadas.indexOf(tieneJornadaAplicada[0]);
            if (index > -1) {
              fechasJornadas.splice(index, 1);
            }
            //En caso de que no exista tipo de jornada asociado a ese dia
          }else{
            if(horasSemanales !== null){
              suma[head.value] = horasSemanales/5;
              suma["total"] = suma["total"] + horasSemanales/5;
              //En el caso de que el empleado no tenga el dato de las horas semanales se seteará 8 por defecto
            }else{
              suma[head.value] = 8;
              suma["total"] = suma["total"] + 8;
            }
          }
          //Caso del fin de semana
        }else{
          suma[head.value] = 0
        }
      });
      this.horasJornada = suma;
    },

    exportConsulta() {
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t("lProcessingExcel")
        //establecemos el valor de la variables accediendo al componente hijo
        this.fechaInicio =this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
        this.projectSelectedIds = this.$refs.componenteCabecera.selectedProyectoId
        this.executionUnitSelectedIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

        imputacionesActividadService.exportIAsConsultaEmpleado(this.idCiaEmpleado, this.fechaInicio, this.fechaFin, this.projectSelectedIds, this.executionUnitSelectedIds,userLogged)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download","IAsConsultaEmpleado"+  this.fechaInicio+" "+this.fechaFin+".xlsx" )
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]),false, false)
          })
    },
  },
  computed: {
    getFlagExport(){
      return this.empleadoImputaciones.length > 0;
    },
    flagFiltro(){
      if (this.projectSelectedIds)
        return this.projectSelectedIds.length !== 0
      else return false
    },
    pageTitle() {
      return this.$route.meta.title;
    },
    headersFinal() {
      let header = [];
      let a = {
        text: this.$t("lCode"),
        value: "codigo",
        width: "100",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(a);

      let b = {
        text: this.$t("hProjectName"),
        value: "nombre",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(b);

      let d = {
        text: this.$t("lActivity"),
        value: "actividad",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(d);
      let e = {
        text: this.$t("hTotal"),
        value: "total",
        width: "80",
        align: "center",
        class: ["headerTableColor", "pl-6"],
        sortable: false,
        font: "bold"
      };
      header.push(e);
      // tengo que recorrer desde fecha inicio hasta fecha fin poniendo 1 y 0
      let inicio = new Date(this.fechaInicio);
      let fin = new Date(this.fechaFin);

      /*********
       * Se establecen las horas de inicio y fin a 0. Las que el sistema  
       * asigna por defecto generan problemas con el último día del filtro
       *********/
      inicio.setHours(0, 0, 0, 0);
      fin.setHours(0, 0, 0, 0);

      while (fin.getTime() >= inicio.getTime()) {
        let currentMonth = inicio.getMonth() + 1;
        if (currentMonth < 10) {
          currentMonth = "0" + currentMonth;
        }
        let currenDate = inicio.getDate();
        if (currenDate < 10) {
          currenDate = "0" + currenDate;
        }
        let o = {
          text: currenDate + "." + currentMonth + "." + inicio.getFullYear(),
          value: inicio.getFullYear() + "-" + currentMonth + "-" + currenDate,
          width: "90",
          align: "center",
          class: "headerTableColor",
          sortable: false,
        };
        header.push(o);
        inicio.setDate(inicio.getDate() + 1);
      }

      return header;
    },
    listaFinal() {
      let lista = [];
      let fInicio = new Date(this.fechaInicio + '-01')
      let fFin = new Date(this.fechaFin + '-31')


      this.empleadoImputaciones.forEach(function(impu) {
        if (impu.length !== 0) {
          let ob = {
            codigo: impu.codigo,
            nombre: impu.nombre,
            actividad: impu.actividad,
            key: impu.codigo + "-" + impu.actividad
          };
          ob[impu.fecha] = {
            value: impu.horasImputadas,
            color: impu.estado,
          };
         
          let contadorTotal = impu.horasImputadas;
          // lo agregamos al total
          ob["total"] = contadorTotal;
          // buscamos en la lista si la imputación tiene la misma actividad y codigo de proyecto
          // Entrará al if en el caso de que no se encuentre
          if ( lista.findIndex((proyecto) => proyecto.codigo === ob["codigo"] &&  proyecto.actividad === ob["actividad"]) !== -1 ) {

            lista.map(function(proyecto) {
           
              //modificamos el array si coinciden ambos datos
              if ( proyecto.codigo === ob["codigo"] && proyecto.actividad === ob["actividad"]) {
                let totalFinal = proyecto.total; //guardamos el total antes de fusionarlo para que no se pierda el valor
                Object.assign(proyecto, ob); // los fusionamos
                proyecto.total = totalFinal + contadorTotal; // sumamos el total de todos los periodos
              }
            });
          } else {
            // si no existe lo agregamos
            lista.push(ob);
          }
        }
      })
      this.contadorTotal(lista)
      let ob = {}

      if(lista.length !== 0){
        const totalImputadoArray = Object.entries(this.totalImputado).map((e) => ( { [e[0]] : e[1]}))
        totalImputadoArray.forEach(function(element){

        let year = Object.keys(element)[0]
        if(Object.values(element) === 'Total horas imputadas'){
          ob['actividad'] = 'Total horas imputadas'
          ob['key'] = 'Total horas imputadas'
        }else if(Object.keys(element) === 'total'){
          ob['total'] = Object.values(element)[0]
        }else if(Object.values(element) !== 0 && !isNaN(Object.values(element))){
          ob[year] = {value: Object.values(element)[0], color: 'Diferencia_horas'}
        }else{
          ob[year] = {value: Object.values(element)[0], color: 'Ninguno'}
        }
      })
      let fechaPuntero = new Date(fInicio)
          while(fFin.getTime() > fechaPuntero.getTime()){
            ob["actividad"] = 'Domingo'
            if(fechaPuntero.getDay() === 6){
              ob[fechaPuntero.getFullYear() + '.' + (fechaPuntero.getMonth() + 1) + '.' + fechaPuntero.getDate()] === ob["actividad"]
            }else if(fechaPuntero.getDay() === 0){
              ob[fechaPuntero.getFullYear() + '.' + (fechaPuntero.getMonth() + 1) + '.' + fechaPuntero.getDate()] === ob["actividad"]
            }else{
              ob[fechaPuntero.getFullYear() + '.' + (fechaPuntero.getMonth() + 1) + '.' + fechaPuntero.getDate()] = 0
            }
            fechaPuntero.setDate(fechaPuntero.getDate() + 1)
          }

        lista.push(ob)
        lista.push(this.horasJornada)
      }

      return lista;
    },
    isDark(){
      return this.$vuetify.theme.dark
    }
  },
  created() {
    this.getIdEmpleado(-1);
  },
};
</script>

