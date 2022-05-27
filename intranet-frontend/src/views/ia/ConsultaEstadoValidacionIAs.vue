<template>
  <div>

    <componente-cabecera
                  ref="componenteCabecera"
                  :pageTitle="this.pageTitle"
                  :flagInitialDate="true"
                  :flagFinalDate="true"
                  :flagManagers="true"
                  :flagRT="true"
                  :searchFunction="searchStatusValidations"
                  :exportFunction="confirmExport"
                  />
  
       <!-- tabla con los datos de los estados de managers -->
        <v-card  elevation="0" color="background3" class="rounded-xl ma-2 mt-5 card-consultas" fluid v-if="finalManagers" >
          <v-row>
            <div  class="mt-7 mb-5 ml-6"><h2>{{ $t("lManagers") }}</h2></div>
          </v-row>
          <v-container fluid v-for="(manager,i) in this.listaFinalManagers" :key="i">
            <v-card>
              <v-card-title>
                    <b>{{ manager.idCiaEmpleado+' - '+manager.nombre }}</b>
              </v-card-title>

              <v-data-table
              
                :headers="headersManager"
                :items="manager.empleados"
                :footer-props="footerProps"
                :hide-default-footer="(manager.empleados.length > 10 ? false : true)"
                >

               <template v-slot:body="{ items }">
                <tr v-for="(item, i) in items" :key="i">
                  <td v-for="header in headersManager"
                      class="text-center "
                      :key="header.idCiaEmpleado"
                  >
                    <div v-if="header.value === 'idCiaEmpleado'">
                      {{ item.idCiaEmpleado }}
                    </div>
                    <div v-else-if="header.value === 'nombre'">
                      {{ item.nombre }}
                    </div>
                    <div v-else  :class="item[header.value]  ? item[header.value].estado : 'Ninguno'">

                         {{ item[header.value] ? item[header.value].estado : "" }}
                    </div>
                  </td>
                </tr>
               </template>
              </v-data-table>
            </v-card>

          </v-container>
        </v-card>
      <!-- tabla con los datos de los estados de responsables tecnicos -->
        <v-card  elevation="0" color="background3" class="rounded-xl ma-2 mt-5 card-consultas" fluid v-if="finalRTs">
            <v-row >
                <div  class="mt-7 mb-5 ml-6"><h2>{{ $t("lRoleFilter1s") }}</h2></div>
            </v-row>
          <v-container fluid v-for="(rt,e) in this.listaFinalRTs" :key="e">
            <v-card >
              <v-card-title>
                  <b>{{ rt.idCiaEmpleado+' - '+rt.nombre }}</b>
              </v-card-title>
        
            <v-data-table
                :headers="headersRT"
                :items="rt.projects"
                :footer-props="footerProps"
                :hide-default-footer="(rt.projects.length > 10? false : true)"
            >

            <template v-slot:body="{ items }">
                <tr v-for="(item, i) in items" :key="i">
                  <td v-for="header in headersRT"
                      class="text-center "
                      :key="header.idCiaEmpleado"
                  >
                    <div v-if="header.value === 'codigo'">
                      {{ item.codigo }}
                    </div>
                    <div v-else-if="header.value === 'nombre'">
                      {{ item.nombre }}
                    </div>
                    <div v-else  :class="item[header.value]  ? item[header.value].estado : 'Ninguno'">
                        
                        {{ item[header.value] ? item[header.value].estado : "" }}
                    </div>
                  </td>
                </tr>
               </template>
            </v-data-table>
            </v-card>

          </v-container>
        </v-card>  

    
  </div>
</template>
<script>

import { imputacionesActividadService } from "../../services/ia/imputacionesActividad.service";
import validations from "@/mixins/validations";
import { gestionarAvisos, gestionarErrores } from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';

export default {
  name: "consultaEstadoValidacion",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      // Variables para el selector de Manager
      managerSelectedIds: [],

      // Variables para el selector de Responsable Técnico
      rTSelectedIds: [],

      //Donde se guardan los estados de las validaciones de los managers
      statusValidationsManagers: [],
      listaFinalManagers: [],
      //Donde se guardan los estados de las validaciones de los RT
      statusValidationsRTs: [],
      listaFinalRTs: [],

      finalManagers: false,
      finalRTs: false,
      //donde se guardan los periodos de RT y managers
      periodosManagers: [],
      
      // Modal para la carga de datos
      loading: false,

      // Reglas de validación
      rules: {
        val: validations,
      },

      // Propiedades para el pie de tabla
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [5,10,20,{ text: this.$t("lAll"), value: "-1" }],
      },
    };
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    headersManager() {

      let header = [];

      let p = { text: this.$t("lCode"), value: "idCiaEmpleado", width: "50", align: "center", sortable: false }
      header.push(p);

      let q = { text: this.$t("lEmployee"), value: "nombre", width: "100", align: "center", sortable: false }
      header.push(q)
      // creamos las cebeceras de fechas
      this.periodosManagers.forEach(function(periodo){

        let ob = { text: periodo, value: periodo, width: "90", align: "center", sortable: false }
        header.push(ob)

      })

      return header;
    },

    headersRT() {
      let header = [];

      let o = { text: this.$t("lCode"), value: "codigo", width: "100", align: "center", sortable: false}
      header.push(o)

      let r = { text: this.$t("lProject"), value: "nombre", width: "100", align: "center", sortable: false}
      header.push(r)
      // creamos las cebeceras de fechas
      this.periodosManagers.forEach(function(periodo){

        let ob = { text: periodo, value: periodo, width: "90", align: "center", sortable: false }
        header.push(ob)

      })

      return header;
    },

  },

  methods: {

    getPeriodoByDate(date) {
      let fecha;
      if (date !== "") {
        fecha = new Date(date)
      } else {
        fecha = new Date()
      }
      let fechas = []

      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1))).toISOString().substring(0, 10);
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1)).toISOString().substring(0, 10);
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2)).toISOString().substring(0, 10);
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3)).toISOString().substring(0, 10);
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4)).toISOString().substring(0, 10);
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5)).toISOString().substring(0, 10);
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6)).toISOString().substring(0, 10);
      return fechas;
    },

    listaEmpleadosManager() {

      let lista = [];
      //creamos la lista a mostrar en la tabla de managers
      this.statusValidationsManagers.forEach(function(manager) {

        let ob = {
              idCiaEmpleado: manager.idCiaEmpleado,
              nombre: manager.nombre,
              empleados: []
          }

          manager.empleados.forEach(function(empleado){

            let emp = {
              idCiaEmpleado: empleado.idCiaEmpleado,
              nombre: empleado.nombre
            }

            empleado.periodos.forEach(function(fecha){

              emp[fecha.periodo] = { estado: fecha.estado === 'Validada' ? fecha.estado : 'Pendiente' }
           })

           ob.empleados.push(emp)
          })

          lista.push(ob)
      })
      //console.log(lista)
      this.listaFinalManagers = lista
    },

    listaProyectosRTs() {

      let listaRT = [];
      //creamos la lista a mostrar en la tabla de RT
      this.statusValidationsRTs.forEach(function(validation) {

          let rt = {
            idCiaEmpleado: validation.idCiaEmpleado,
            nombre: validation.nombre,
            projects: []
          }

          validation.proyectos.forEach(function(proyecto){

            let pro = {
              codigo: proyecto.codigo,
              nombre: proyecto.nombre
            }

            proyecto.periodos.forEach(function(fecha){

              pro[fecha.periodo] =  { estado: fecha.estado === 'Validada' ? fecha.estado : 'Pendiente'}

            })
            rt.projects.push(pro)
          })
          listaRT.push(rt)
      })
    //console.log(listaRT)
    this.listaFinalRTs = listaRT
    },

    getPeriodos(){
      imputacionesActividadService.getPeriodosValidations((this.getPeriodoByDate(this.fechaInicio)[0]),(this.getPeriodoByDate(this.fechaFin)[6]))
      .then((response) =>{
        this.periodosManagers = response.data
      })
      .catch((error) => {
        console.log(error)
      })
    },

    confirmExport() {
      
        this.loading = true

        imputacionesActividadService.exportIAsConsultaEstadoValidaciones((this.getPeriodoByDate(this.fechaInicio)[0]),this.fechaFin,this.managerSelectedIds,this.rTSelectedIds)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", "IAs Estado Validaciones " + this.fechaInicio +" " +this.fechaFin +".xlsx")
            document.body.appendChild(link)
            link.click()
          })
          .catch((error) => {
            console.log(error)
          })
      
    },
    searchStatusValidations() {
      
        this.loading = true
        this.finalManagers = false
        this.finalRTs = false
        this.message = this.$t("lSearching")
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.fechaInicio =this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
        this.managerSelectedIds = this.$refs.componenteCabecera.managerSelectedIds
        this.rTSelectedIds = this.$refs.componenteCabecera.rtsSelectedIds

         if(this.rTSelectedIds.length !== 0 && this.managerSelectedIds.length === 0){
          // consultamos RT
          this.getRTStatusValidations()
        }else if(this.rTSelectedIds.length === 0 && this.managerSelectedIds.length !== 0){
          //consultamos manager
          this.getManagerStatusValidations()
        }else {
          // si no se han seleccionado ids de managers ni RT se realizan las dos consultas
          //consultamos manager
          this.getManagerStatusValidations()
          //  consultamos RT
          this.getRTStatusValidations()
        }

    },
    
    //Método para obtener validaciones del Manager
    getManagerStatusValidations(){
        imputacionesActividadService.getStatusValidationsManagers((this.getPeriodoByDate(this.fechaInicio)[0]), this.fechaFin, this.managerSelectedIds)
              .then((response) => {
                this.statusValidationsManagers = response.data

                  if (this.statusValidationsManagers.length === 0) {
                    this.loading = false
                    gestionarAvisos("warning", this.$t("tInfoAlert"),this.$t("lNoIAs"))

                  }else{
                    this.finalManagers = true
                    this.getPeriodos()
                    this.listaEmpleadosManager()
                  }

              })
              .catch((error) => {
                console.log(error);
          })
    },
    
    //Método para obtener validaciones del Responsable Técnico
    getRTStatusValidations(){
        imputacionesActividadService.getStatusValidationsRT((this.getPeriodoByDate(this.fechaInicio)[0]), this.fechaFin, this.rTSelectedIds)
            .then((response) => {
                this.statusValidationsRTs = response.data

                if(this.statusValidationsRTs.length === 0){
                    this.loading = false
                    gestionarAvisos("warning", this.$t("tInfoAlert"),this.$t("lNoIAs"))
                }else {
                      this.listaProyectosRTs()
                      this.finalRTs = true
                      this.getPeriodos()
                }
            })
            .catch((error) =>{
              console.log(error)
            })
    }
  },
  created() {
    this.getManagers();
    this.getResponsablesTecnicos();
  },
};
</script>
<style scoped>
.Pendiente {
  background-color: #F5B7B1;
}

.Validada {
  background-color: #7DCEA0;
}

.Ninguno {
  background-color: #e0dbd7;
}
</style>
