<template>
  <div>
    <LoadSpinner
      :dialogLoadSpinner.sync="dialogLoadSpinner"
      :message.sync="message"
      :progressColor.sync="progressColor"
    />
    <div class="mt-5 ml-5" v-if="this.pageTitle">
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <v-form ref="form" lazy-validation>
      <v-card class="ma-5 card-consultas" tile elevation="4">
        <v-card-title>
          <v-row>
            <!-- Fecha inicio -->
            <v-col cols="12" sm="6" md="2">
              <v-menu
                class="px-4 ma-4"
                ref="menuFechaInicio"
                v-model="modalInit"
                :close-on-content-click="false"
                :nude-right="40"
                transition="scale-transition"
                offset-y
                min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    class="text-field-class"
                    outlined
                    :value="formatearFecha(fechaInicio)"
                    :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month"
                    :label="$t('lStartDate')"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                  @input="modalInit = false"
                  v-model="fechaInicio"
                  :max="nowDate"
                  width="300"
                  locale="es-ES"
                  :first-day-of-week="1"
                >
                </v-date-picker>
              </v-menu>
            </v-col>
            <!-- Fecha fin -->
            <v-col cols="12" sm="6" md="2">
              <v-menu
                ref="menuFechaFin"
                v-model="modalFin"
                :close-on-content-click="false"
                :disabled="!fechaInicio"
                transition="scale-transition"
                offset-y
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    class="text-field-class"
                    outlined
                    :value="formatearFecha(fechaFin)"
                    :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month-outline"
                    :label="$t('lEndDate')"
                    :disabled="!fechaInicio"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                  @input="modalFin = false"
                  v-model="fechaFin"
                  :min="fechaInicio"
                  width="300"
                  locale="es-ES"
                  :first-day-of-week="1"
                >
                </v-date-picker>
              </v-menu>
            </v-col>
            <!-- Campo de texto para buscar manager -->
            <v-col cols="12" sm="6" md="3">
              <v-text-field
                class="text-field-class"
                outlined
                :value="managerSelectedIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('lManagers')"
                :disabled="!fechaFin"
                @click="openDialogManager()"
                @click:clear="
                  managerSelected = [];
                  managerSelectedIds = [];
                  empDisabled = false;
                "
              >
              </v-text-field>
              <empleado-selector
                :dialogEmpleadoSelector.sync="dialogManagerSelector"
                :empleadoSelected.sync="managerSelected"
                :empleadosList.sync="managerList"
                :page-title="this.$t('tSelectManagers')"
                :singleSelection="false"
                @cancel="dialogManagerSelector = false"
                @save="saveManagerSelector"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar responsable técnico -->
            <v-col cols="12" sm="6" md="4">
              <v-text-field
                class="text-field-class"
                outlined
                :value="rTSelectedIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('lRoleFilter1')"
                :disabled="!fechaFin"
                @click="openDialogResponsablesTecnicos"
                @click:clear="
                  rTSelected = [];
                  rTSelectedIds = [];
                  (empDisabled = false);
                "
              >
              </v-text-field>
              <empleado-selector
                :dialogEmpleadoSelector.sync="dialogRTSelector"
                :empleadoSelected.sync="rTSelected"
                :empleadosList.sync="rTList"
                :page-title="this.$t('tSelectRT')"
                :singleSelection="false"
                @cancel="dialogRTSelector = false"
                @save="saveResponsableTecnicosSelector"
              >
              </empleado-selector>
            </v-col>
            <v-col cols="12">
              <!-- Botones de buscar y exportar-->
              <v-btn
                class=""
                right
                @click="searchStatusValidations"
                color="primary"
                :disabled="!fechaFin || !fechaInicio"
                >{{ $t("bSearch") }}</v-btn
              >

              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn
                    class="ma-3"
                    right
                    :loading="dialogLoadSpinner"
                    @click="confirmExport"
                    v-bind="attrs"
                    v-on="on"
                    color="primary"
                    :disabled="!fechaFin || !fechaInicio"
                    >{{ $t("bExport") }}</v-btn
                  >
                </template>
                <span>{{ $t("ttExcelExport") }}</span>
              </v-tooltip>
            </v-col>
          </v-row>
        </v-card-title>
        <!-- tabla con los datos de los estados de managers -->
        <v-container fluid v-if="finalManagers" >
          
          <h2>{{ $t("lManagers") }}</h2>

          <v-container fluid v-for="(manager,i) in this.listaFinalManagers" :key="i">
            <v-card >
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

        </v-container>

        <!-- tabla con los datos de los estados de responsables tecnicos -->
        <v-container fluid v-if="finalRTs">
          
          <h2>{{ $t("lRoleFilter1s") }}</h2>

          <v-container fluid v-for="(rt,e) in this.listaFinalRTs" :key="e">
            <v-card>
              <v-card-title>
                  <b>{{ rt.idCiaEmpleado+' - '+rt.nombre }}</b>
              </v-card-title>
            </v-card>

            <v-data-table
                :headers="headersRT"
                :items="rt.projects"
                :footer-props="footerProps"
                :hide-default-footer="(rt.projects.length > 10 ? false : true)"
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
          </v-container>
          
        </v-container>
      </v-card>
    </v-form>
  </div>
</template>
<script>
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { imputacionesActividadService } from "../../services/ia/imputacionesActividad.service";
import LoadSpinner from "@/components/LoadSpinner";
import empleadoSelector from "@/components/EmpleadoSelector";
import validations from "@/mixins/validations";
import { gestionarAvisos, gestionarErrores } from "@/mixins/gestionAvisos";
import Dashboard from '../../layouts/Dashboard.vue';

export default {
  name: "consultaEstadoValidacion",

  components: {
    LoadSpinner,
    empleadoSelector
  },
  data() {
    return {
      //fecha de hoy para limitar date-pikcers
      nowDate: new Date().toISOString().slice(0, 10),
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de Manager
      dialogManagerSelector: false,
      managerSelected: [],
      managerSelectedIds: [],
      managerList: [],

      // Variables para el selector de Responsable Técnico
      dialogRTSelector: false,
      rTSelected: [],
      rTSelectedIds: [],
      rTList: [],

      //Donde se guardan los estados de las validaciones de los managers
      statusValidationsManagers: [],
      listaFinalManagers: [],
      //Donde se guardan los estados de las validaciones de los RT
      statusValidationsRTs: [],
      listaFinalRTs: [],

      dateSelected: false,
      finalManagers: false,
      finalRTs: false,
      //donde se guardan los periodos de RT y managers
      periodosManagers: [],
      // String para filtro de búsqueda
      search: "",

      // Modal para la carga de datos
      loading: false,

      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",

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

      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1))).toISOString().substring(0, 10);
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 1)).toISOString().substring(0, 10);
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 2)).toISOString().substring(0, 10);
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 3)).toISOString().substring(0, 10);
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 4)).toISOString().substring(0, 10);
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 5)).toISOString().substring(0, 10);
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 6)).toISOString().substring(0, 10);
      return fechas;
    },

     formatearFecha(date) {
      if (date) {
        let fecha = date.toString().split("-")
        return fecha[2] + "/" + fecha[1] + "/" + fecha[0]
      }
      else {
        return ""
      }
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
              
              emp[fecha.periodo] = {
                estado: fecha.estado == 'Validada' ? fecha.estado : 'Pendiente'
              }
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

              pro[fecha.periodo] =  {
                      estado: fecha.estado == 'Validada' ? fecha.estado : 'Pendiente'
              }
              

            })

            rt.projects.push(pro)    

          })
          listaRT.push(rt)
      })
    console.log(listaRT)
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
      if (this.$refs.form.validate()) {
        this.loading = true
        this.message = this.$t("lSearching");

        imputacionesActividadService.exportIAsConsultaEstadoValidaciones((this.getPeriodoByDate(this.fechaInicio)[0]),this.fechaFin,this.managerSelectedIds,this.rTSelectedIds)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", "IAsConsultaEstadoValidaciones" + this.fechaInicio +"-" +this.fechaFin +".xlsx")
            document.body.appendChild(link)
            link.click()
          })
          .catch((error) => {
            console.log(error)
          })
      }
    },
    searchStatusValidations() {
      if (this.$refs.form.validate()) {
        this.loading = true
        this.finalManagers = false
        this.finalRTs = false
        this.message = this.$t("lSearching")
        
         if(this.rTSelectedIds.length != 0 && this.managerSelectedIds.length == 0){
          // consultamos RT
          this.getRTStatusValidations()
        }else if(this.rTSelectedIds.length == 0 && this.managerSelectedIds.length != 0){
          //consultamos manager
          this.getManagerStatusValidations()
        }else {
          // si no se han seleccionado ids de managers ni RT se realizan las dos consultas
          //consultamos manager
          this.getManagerStatusValidations()
          //  consultamos RT
          this.getRTStatusValidations()
        }
        
      }
      
    },
    //Métodos para Managers
    getManagers() {
      this.managerList = [];
      empleadosService
        .getAllManagers(true)
        .then((response) => {
          this.managerList = response.data;
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("lErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
    },

    openDialogManager() {
      this.dialogManagerSelector = true;
    },

    saveManagerSelector(managers) {
      this.managerSelectedIds = [];
      this.managerSelected = managers;
      for (let mng of managers) {
        this.managerSelectedIds.push(mng.idCiaEmpleado);
      }
      this.dialogManagerSelector = false;
      this.empDisabled = managers.length !== 0;
    },

    getManagerStatusValidations(){
        imputacionesActividadService.getStatusValidationsManagers((this.getPeriodoByDate(this.fechaInicio)[0]), this.fechaFin, this.managerSelectedIds)
              .then((response) => {
                this.statusValidationsManagers = response.data
                
                  if (this.statusValidationsManagers.length == 0) {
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
    //Métodos para Responsables Técnicos
    saveResponsableTecnicosSelector(responsablesTecnicos) {
      this.rTSelectedIds = [];
      this.rTSelected = responsablesTecnicos;
      for (let rt of responsablesTecnicos) {
        this.rTSelectedIds.push(rt.idCiaEmpleado);
      }
      this.dialogRTSelector = false;
      this.empDisabled = responsablesTecnicos.length !== 0;
      this.uEDisabled = responsablesTecnicos.length !== 0;
    },

    openDialogResponsablesTecnicos() {
      this.dialogRTSelector = true;
    },

    getResponsablesTecnicos() {
      let idRolResponsableTecnico = 5;
      empleadosService.getEmployeesByIdRol(idRolResponsableTecnico)
        .then((response) => {
          this.rTList = response.data;
        })
        .catch((error) => {
          gestionarErrores(error, "error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"]) )
        })
    },

    getRTStatusValidations(){
        imputacionesActividadService.getStatusValidationsRT((this.getPeriodoByDate(this.fechaInicio)[0]), this.fechaFin, this.rTSelectedIds)
            .then((response) => {
                this.statusValidationsRTs = response.data

                if(this.statusValidationsRTs.length == 0){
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
  background-color: #aed6f1;
}

.Validada {
  background-color: #7dcea0;
}

.Ninguno {
  background-color: #e0dbd7;
}
</style>
