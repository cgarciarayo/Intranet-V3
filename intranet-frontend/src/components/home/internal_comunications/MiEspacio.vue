<template>
  <v-card class="mt-6 pt-3  mr-4 rounded-xl"  elevation="1" color="background3">
    <v-row no-gutters justify="center" class="pr-10 mt-2 ">
      <v-col cols="12" sm="6" class="justify-start">
        <v-row>
          <h2 class="pl-10 py-3 mx-5" ><span>{{ $t("home.mySpace.title")}}</span></h2></v-row>
        <v-row>
          <p class="pl-10 mx-5">{{ $t("home.mySpace.subtitle")}}</p>
        </v-row>
      </v-col>
      
      <v-col cols="12" sm="6" class="justify-sm-end" align-self="center" align="right">
        <!-- Se oculta boton de descarga informe IAs por peticion de RRHH -->
        <!-- <v-menu :close-on-content-click="false"  transition="slide-y-transition" offset-y max-width="150px">
          <template v-slot:activator="{ on:menu, attrs }">
            <v-btn color="primary"  class="class_descarga_informe pt-5 pb-5 pr-3 pl-3" v-bind="attrs" v-on={...menu}>
              <v-list-item >
                <v-list-item-title style="color: white">{{ $t("home.mySpace.IA.DownloadIA")}}</v-list-item-title>
                <v-list-item-icon class="px-0 mx-0"><v-icon>mdi-chevron-down</v-icon></v-list-item-icon>
              </v-list-item>
            </v-btn>
          </template>
          <v-card class="pa-0 ma-0" max-width="150px">
            <v-card-text class="pa-0 ma-0">
              <v-list class="pa-0 ma-0">
                <v-list-item @click="exportConsulta" class="py-0 ma-0">
                  <v-list-item-icon class="mr-2"><v-icon color="iconColor" dense>mdi-microsoft-excel</v-icon></v-list-item-icon>
                  <v-list-item-title>{{ $t("home.mySpace.IA.Excel")}}</v-list-item-title>
                </v-list-item>
              </v-list>
            </v-card-text>
          </v-card>
        </v-menu> -->
      </v-col>
    </v-row>
    <v-row no-gutters justify="center" class="px-8 mt-0 pb-5">
      <v-col cols="12" xs="3" sm="6" md="3" class="my-5">
          <v-card class="my-0 px-0 mx-3 py-0 rounded-lg d-flex flex-column" color="backgroundMiEspacio" height="100%" elevation="0" :style="borderStyleObject" >
            <v-row class="justify-center mt-1">
              <div style="position: relative; left: 0; top: 0;">
                <v-img  :src="require('../../../assets/graph.png')"></v-img>
              </div>
            </v-row>
            <v-row class="justify-center mt-3" >
              <h3 class="pb-0 px-2" align="center">{{ $t("menu.personalSpace.menuIA.title")}}</h3>
            </v-row>
            <v-row class="justify-center">
              <p class="pt-0 mt-0 mb-2 px-3" align="center">{{ $t("home.mySpace.IA.subtitle")}}</p>
            </v-row>
            <v-spacer></v-spacer>
            <v-card-actions class="max-0 px-0 pb-0 justify-end">
              <v-row class="ma-0 pa-0 group">
                <v-col cols="12" sm="6" md="6" class="columnasIAs border_right rounded-bl-lg pa-0" align="center">
                  <v-menu :close-on-content-click="false"  transition="slide-y-transition" offset-y>
                    <template v-slot:activator="{ on:menu, attrs }">
                      <v-list-item v-bind="attrs" v-on={...menu}>
                        <v-list-item-icon class="px-0 mx-0"> <v-icon x-small class="px-2 pb-0" color="iconColor"> mdi-square</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("menu.personalSpace.menuIA.IA")}}</v-list-item-title>
                        <v-list-item-icon class="px-0 mx-0"><v-icon  small color="iconColor">mdi-chevron-down</v-icon></v-list-item-icon>
                      </v-list-item>
                    </template>
                    <v-list>
                      <v-list-item link :to="{ name: 'semanalIA' }">
                        <v-list-item-icon class="mr-2"><v-icon color="iconColor" dense>mdi-text-box-plus-outline</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("home.mySpace.IA.goToIA")}}</v-list-item-title>
                      </v-list-item>
                      <v-list-item link :to="{ name: 'iasPasadas' }">
                        <v-list-item-icon class="mr-2"><v-icon color="iconColor" dense>mdi-book-plus</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("menu.personalSpace.menuIA.IAPass")}}</v-list-item-title>
                      </v-list-item>
                    </v-list>
                  </v-menu>
                </v-col>
                <v-col cols="12" sm="6" md="6" class=" py-0 px-0 rounded-br-lg columnasIAs" align="center">
                  <v-list-item link :to="{ name: 'semanalIA' }">
                    <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor"> mdi-square</v-icon></v-list-item-icon>
                    <v-list-item-title>{{ $t("home.mySpace.IA.pending")}}</v-list-item-title>
                    <v-list-item-avatar v-if="totalImputations!==0" color="red" size="20" v-text="totalImputations">
                    </v-list-item-avatar>
                  </v-list-item>
                </v-col>
              </v-row>
            </v-card-actions>
          </v-card>
      </v-col>
      <v-col cols="12" xs="3" sm="6" md="3" class="my-5">
          <v-card class="my-0 px-0 mx-3 py-0 rounded-lg d-flex flex-column" color="backgroundMiEspacio" height="100%" elevation="0" :style="borderStyleObject">
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <v-row class="justify-center pt-5">
              <div style="position: relative; left: 0; top: 0;">
                <v-img  :src="require('../../../assets/Documentos.png')" width="64px"></v-img>
              </div>
            </v-row>
            <v-row class="justify-center pt-2">
              <h3 class="pt-1" align="center">{{$t("documents.title") }}</h3>
            </v-row>
            <v-row class="justify-center">
              <p class="pt-0 mt-0 mb-2 px-3" align="center">{{$t("documents.subtitle") }}</p>
            </v-row>
            <v-spacer></v-spacer>
            <v-card-actions class="max-0 px-0 pb-0 justify-end">
              <v-row class="ma-0 pa-0 group">
                <v-col cols="12" sm="6" md="6" class="pa-0 rounded-bl-lg columnasIAs border_right" align="center">
                  <v-list-item v-on:click="linkToMeasures" target="_blank">
                    <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon></v-list-item-icon>
                    <v-list-item-title>{{$t("documents.options.conciliationMeasures") }}</v-list-item-title>
                  </v-list-item>
                </v-col>
                <v-col cols="12" sm="6" md="6" class="pa-0 rounded-br-lg columnasIAs"  align="center">
                  <v-list-item v-on:click="linkToComunication" target="_blank">
                    <v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon>
                    <v-list-item-title>{{$t("documents.options.viewMore") }}</v-list-item-title>
                  </v-list-item>
                </v-col>
              </v-row>
            </v-card-actions>
          </v-card>
      </v-col>
      <v-col cols="12" xs="3" sm="6" md="3" class="my-5">

          <v-card class="my-0 px-0 mx-3 py-0 rounded-lg d-flex flex-column" color="backgroundMiEspacio" height="100%" elevation="0" :style="borderStyleObject">
            <v-spacer></v-spacer>
            <v-row class="justify-center pt-5">
              <div style="position: relative; left: 0; top: 0;">
                <v-img  :src="require('../../../assets/mundo.png')" width="45px"></v-img>
              </div>
            </v-row>
            <v-row class="justify-center pt-2">
              <h3 class="pt-1" align="center">{{ $t("home.mySpace.Holidays.title")}}</h3>
            </v-row>
            <v-row class="justify-center">
              <p class="pt-0 mt-0 mb-2 px-3" align="center">{{ $t("home.mySpace.Holidays.subtitle")}}</p>
            </v-row>
            <v-spacer></v-spacer>
            <v-card-actions class="max-0 px-0 pb-0 justify-end">
              <v-row class="ma-0 pa-0 group">
                <v-col cols="12" sm="6" md="6" class="py-0 px-0 rounded-bl-lg columnasIAs border_right"  align="center">
                  <v-list-item v-on:click="linkToCalendar" target="_blank">
                    <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon></v-list-item-icon>
                    <v-list-item-title>{{ $t("documents.options.calendar")}}</v-list-item-title>
                  </v-list-item>
                </v-col>
                <v-col cols="12" sm="6" md="6" class=" px-0 rounded-br-lg columnasIAs py-0"  align="center">
                  <v-list-item link :to="{ name: 'solicitudVacacionesEmpleado' }">
                    <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon></v-list-item-icon>
                    <v-list-item-title>{{ $t("home.mySpace.Holidays.request")}}</v-list-item-title>
                  </v-list-item>
                </v-col>
              </v-row>
            </v-card-actions>
        </v-card>
      </v-col>
      <v-col cols="12" xs="3" sm="6" md="3" class="my-5">

          <v-card class=" px-0 mx-3 py-0 rounded-lg d-flex flex-column" height="100%" color="backgroundMiEspacio" elevation="0" :style="borderStyleObject">
            <v-spacer></v-spacer>
            <v-row class="justify-center pt-5">
              <v-img  :src="require('../../../assets/Solicitudes.png')" alt="Left image" max-width="65px">
              </v-img>
            </v-row>
            <v-row class="justify-center pt-2">
              <h3 class="pt-1 justify-end" align="center">{{ $t("home.mySpace.Request.title")}}</h3>
            </v-row>
            <v-row class="justify-center">
              <p class="pt-0 mt-0 mb-2 px-3" align="center">{{ $t("home.mySpace.Request.subtitle")}}</p>
            </v-row>
            <v-spacer></v-spacer>
            <v-card-actions class="max-0 px-0 pb-0 justify-end">
              <v-row class="ma-0 pa-0 group">
                <v-col cols="12" sm="6" md="6" class="py-0 px-0 rounded-bl-lg columnasIAs border_right"  align="center">
                  <v-menu :close-on-content-click="false"  transition="slide-y-transition" offset-y>
                    <template v-slot:activator="{ on:menu, attrs }">
                      <v-list-item  v-bind="attrs" v-on={...menu}>
                        <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-1 pb-0" color="iconColor"> mdi-square</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("home.mySpace.Request.personal")}}</v-list-item-title>
                        <v-list-item-icon class="px-0 mx-0"><v-icon class="px-2" small color="iconColor">mdi-chevron-down</v-icon></v-list-item-icon>
                      </v-list-item>
                    </template>
                    <v-list>
                      <v-list-item link :to="{ name: 'modificacionDomicilio' }">
                        <v-list-item-icon class="mr-2"><v-icon color="iconColor" dense>mdi-home</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("menu.personalSpace.changeBankAccount")}}</v-list-item-title>
                      </v-list-item>
                      <v-list-item link :to="{ name: 'modificacionCuentaBancaria' }">
                        <v-list-item-icon class="mr-2"><v-icon color="iconColor" dense>mdi-bank-outline</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("menu.personalSpace.changeAddress")}}</v-list-item-title>
                      </v-list-item>
                    </v-list>
                  </v-menu>
                </v-col>
                <v-col cols="12" sm="6" md="6" class=" pa-0 rounded-br-lg columnasIAs" align="center">
                  <v-list-item v-on:click="linkToPermissions" target="_blank">
                    <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon></v-list-item-icon>
                    <v-list-item-title>{{ $t("home.mySpace.Request.permissions")}}</v-list-item-title>
                  </v-list-item>
                </v-col>
              </v-row>
            </v-card-actions>
          </v-card>
      </v-col>
    </v-row>
  </v-card>
</template>


<script>

import {empleadosService} from "@/services/mantenimiento/empleados.service"
import {gestionarErrores} from "@/mixins/gestionAvisos"
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service"
import { comunicacionService } from "../../../services/comunicacion/comunicacion.service"

export default {
  name: 'miEspacio',
  data() {
    return {
      value: [0, 10, 5, 3, 10, 15, 5, 0, 9, 0],
      user: [],
      show: false,
      documents: [],
      totalImputations: 0,
      empleadoImputaciones: [],
      fechaInicio: '',
      fechaFin: new Date(),
      projectSelectedIds: [],
      executionUnitSelectedIds: [],
      tipoDocumento: '',
      url: '',
    }
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark
    },
    borderStyleObject() {
      let color = this.isDark ? 'transparent !important' : '#c4c4c4 !important'
      return {
        borderColor: color,
        borderStyle: 'solid !important',
        borderWidth: '0.5px !important',
        paddingTop: '12px !important'
      }
    }

    },
    methods: {
      searchIAs() {
        imputacionesActividadService.getEmployeeIas(this.idCiaEmpleado, this.fechaInicio, this.fechaFin, this.projectSelectedIds, this.executionUnitSelectedIds)
            .then((response) => {
              this.empleadoImputaciones = [];
              this.empleadoImputaciones = response.data;
            })
            .catch((error) => {
              console.log(error);
            })
            .finally(() => {
              for (let i of this.empleadoImputaciones) {
                if (i.estado === 'Rechazada') {
                  this.totalImputations = 1;
                }
              }
            })
      },
      goTo(link) {
        window.open(link)
      },
      exportConsulta() {
        var d = new Date()
        d.setDate(this.fechaFin.getDate() + -90)
        this.fechaInicio = d
        const inicio = this.fechaInicio.getFullYear() + '-' + this.fechaInicio.getMonth() + '-' + this.fechaInicio.getDay()
        const fin = this.fechaFin.getFullYear() + '-' + this.fechaFin.getMonth() + '-' + this.fechaFin.getDay()
        console.log("ENTRADA cia:" + this.user.idCiaEmpleado + " fecha Inicio: " + inicio + " Fecha Fin: " + fin + " idS: " + this.projectSelectedIds
            + "ue: " + this.executionUnitSelectedIds)
        imputacionesActividadService.exportIAsConsultaEmpleado(this.user.idCiaEmpleado, inicio, fin,
            this.projectSelectedIds, this.executionUnitSelectedIds)
            .then((response) => {
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement("a");
              link.href = url;
              link.setAttribute("download", "IAsConsultaEmpleado" + this.fechaInicio + "-" + this.fechaFin + ".xlsx");
              document.body.appendChild(link);
              link.click()
            })
            .catch((error) => {
              gestionarErrores(error, "error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      },
      linkToMeasures(){
        this.tipoDocumento = 'Conciliación'
        comunicacionService.getUrlByNameAndIdOficina(this.user.oficina.idOficina,this.tipoDocumento)
          .then((response) => {
            this.url = response.data
            this.goTo(this.url)
          })
      },
      linkToCalendar(){
        this.tipoDocumento = 'Calendario'
        comunicacionService.getUrlByNameAndIdOficina(this.user.oficina.idOficina,this.tipoDocumento)
          .then((response) => {
            this.url = response.data
            this.goTo(this.url)
          })
      },
      linkToComunication(){
        this.tipoDocumento = 'Comunicación'
        comunicacionService.getUrlByNameAndIdOficina(this.user.oficina.idOficina,this.tipoDocumento)
          .then((response) => {
            this.url = response.data
            this.goTo(this.url)
          })
      },
      linkToPermissions(){
        this.tipoDocumento = 'Permisos'
        comunicacionService.getUrlByNameAndIdOficina(this.user.oficina.idOficina,this.tipoDocumento)
          .then((response) => {
            this.url = response.data
            this.goTo(this.url)
          })
      }
    },
    created() {
      empleadosService.getUserLoggedIn()
          .then((response) => {
            this.user = response.data

          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
          /**
          .finally(() => {
            if (this.user.oficina.idOficina === 1) {
              this.conciliationMeasures = "https://drive.google.com/file/d/10B6TUUj1636GULLcudELtrP9IO2My5zI/view"
              this.calendar = "https://drive.google.com/file/d/10B6TUUj1636GULLcudELtrP9IO2My5zI/view"
              this.comunicacionInterna = "https://drive.google.com/drive/folders/0B_7EFnQGBZXeV25LX2dPUmhSaXM?resourcekey=0-modLvzv3zrrAbUzTPYp36w"
              this.permisos = "https://drive.google.com/drive/u/0/folders/0B5tj8Jy1IwVBdG9Sa0VQTVpoX0E?resourcekey=0-ik1CwNA5V0gVk6-7Os24KA"
            } else {
              this.conciliationMeasures = "https://drive.google.com/file/d/1W5cH7D_LJq8tPTD2-gI7V_t0UMGV0tcv/view?usp=sharing"
              this.calendar = "https://drive.google.com/file/d/1QoVJH7KcVYbcgnQn_0KdXL8QbNoi0A7N/view?usp=sharing"
              this.comunicacionInterna = "https://drive.google.com/drive/folders/0B_7EFnQGBZXeV25LX2dPUmhSaXM?resourcekey=0-modLvzv3zrrAbUzTPYp36w&usp=sharing"
              this.permisos = "https://drive.google.com/drive/folders/1_cIUWA0ZaupTll5zqRmc-atVh9tmiZKk?usp=sharing"
            }
          }) */
    },
}
</script>
<style lang="scss">
.columnasIAs{
  background-color: rgba(2, 111, 193, 0.1);

}
@media(min-width: 600px){
  .border_right{
    border-right: solid 1px #C0BCBCBA !important;
  }
}

</style>