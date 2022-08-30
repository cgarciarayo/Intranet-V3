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
    ></dialog-avisos>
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
            <v-card-actions class="ma-0 px-0 pb-0 mt-5 justify-end">
              <v-row class="ma-0 pa-0 group">
                <v-col cols="12" sm="6" md="6" class="columnasIAs border-top border_right rounded-bl-lg pa-0" align="center" >
                  <v-menu style="max-height: 24px !important" :close-on-content-click="false"  transition="slide-y-transition" offset-y>
                     <template v-slot:activator="{ on: menu, attrs }">
                      <v-tooltip content-class="custom-tooltip" bottom>
                        <template v-slot:activator="{ on: tooltip }">
                          <v-list-item v-bind="attrs" v-on={...tooltip,...menu} dense>
                            <v-list-item-icon class="px-0 mx-0"> <v-icon x-small class="px-2 pb-0" color="iconColor"> mdi-square</v-icon></v-list-item-icon>
                            <v-list-item-title>{{ $t("menu.personalSpace.menuIA.IA")}}</v-list-item-title>
                            <v-list-item-icon class="px-0 mx-0"><v-icon  small color="iconColor">mdi-chevron-down</v-icon></v-list-item-icon>
                          </v-list-item>
                        </template>
                        <span>{{ $t("menu.personalSpace.menuIA.IA")}}</span>
                      </v-tooltip>
                    </template>
                    <v-list style="max-height: 105px !important" class="pa-0">
                      <v-list-item class="listItem-height" link :to="{ name: 'semanalIA' }">
                        <v-list-item-icon class="mr-2"><v-icon color="iconColor" dense>mdi-text-box-plus-outline</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("home.mySpace.IA.goToIA")}}</v-list-item-title>
                      </v-list-item>
                      <v-list-item class="listItem-height" link :to="{ name: 'iasPasadas' }">
                        <v-list-item-icon class="mr-2"><v-icon color="iconColor" dense>mdi-book-plus</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("menu.personalSpace.menuIA.IAPass")}}</v-list-item-title>
                      </v-list-item>
                    </v-list>
                  </v-menu>
                </v-col>
                <v-col cols="12" sm="6" md="6" class=" pa-0 rounded-br-lg border-top columnasIAs" align="center">
                  <v-tooltip content-class="custom-tooltip" bottom>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">
                        <v-list-item link :to="{ name: 'semanalIA' }" dense>
                          <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor"> mdi-square</v-icon></v-list-item-icon>
                          <v-list-item-title>{{ $t("home.mySpace.IA.pending")}}</v-list-item-title>
                          <v-list-item-avatar v-if="totalImputations!==0" color="red" size="20" v-text="totalImputations">
                          </v-list-item-avatar>
                        </v-list-item>
                      </span>
                    </template>
                    <span>{{ $t("home.mySpace.IA.pending")}}</span>
                  </v-tooltip>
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
            <v-card-actions class="max-0 px-0 pb-0 mt-5 justify-end">
              <v-row class="ma-0 pa-0 group">
                <v-col cols="12" sm="6" md="6" class="pa-0 rounded-bl-lg columnasIAs border-top border_right" align="center">
                  <v-tooltip content-class="custom-tooltip" bottom>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">
                        <v-list-item v-on:click="linkToMeasures" target="_blank" dense>
                          <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon></v-list-item-icon>
                          <v-list-item-title>{{$t("documents.options.conciliationMeasures") }}</v-list-item-title>
                        </v-list-item>
                      </span>
                    </template>
                    <span>{{$t("documents.options.conciliationMeasures") }}</span>
                  </v-tooltip>
                </v-col>
                <v-col cols="12" sm="6" md="6" class="pa-0 rounded-br-lg columnasIAs border-top"  align="center">
                  <v-tooltip content-class="custom-tooltip" bottom>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">
                        <v-list-item v-on:click="linkToComunication" target="_blank" dense>
                          <v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon>
                          <v-list-item-title>{{$t("documents.options.viewMore") }}</v-list-item-title>
                        </v-list-item>
                      </span>
                    </template>
                    <span>{{$t("documents.options.viewMore") }}</span>
                  </v-tooltip>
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
            <v-card-actions class="max-0 px-0 pb-0 mt-5 justify-end">
              <v-row class="ma-0 pa-0 group">
                <v-col cols="12" sm="6" md="6" class="pa-0 rounded-bl-lg columnasIAs border-top border_right"  align="center">
                  <v-tooltip content-class="custom-tooltip" bottom>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">
                        <v-list-item v-on:click="linkToCalendar" target="_blank" dense>
                          <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon></v-list-item-icon>
                          <v-list-item-title>{{ $t("documents.options.calendar")}}</v-list-item-title>
                        </v-list-item>
                      </span>
                    </template>
                    <span>{{ $t("documents.options.calendar")}}</span>
                  </v-tooltip>
                </v-col>
                <v-col cols="12" sm="6" md="6" class=" pa-0 rounded-br-lg columnasIAs py-0 border-top"  align="center">
                  <v-tooltip content-class="custom-tooltip" bottom>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">
                        <v-list-item link :to="{ name: 'solicitudVacacionesEmpleado' }" dense>
                          <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon></v-list-item-icon>
                          <v-list-item-title>{{ $t("home.mySpace.Holidays.request")}}</v-list-item-title>
                        </v-list-item>
                      </span>
                    </template>
                    <span>{{ $t("home.mySpace.Holidays.request")}}</span>
                  </v-tooltip>                        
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
            <v-card-actions class="max-0 px-0 pb-0 mt-5 justify-end">
              <v-row class="ma-0 pa-0 group">
                <v-col cols="12" sm="6" md="6" class="pa-0 rounded-bl-lg columnasIAs border-top border_right"  align="center">
                  <v-menu style="max-height: 24px !important" :close-on-content-click="false"  transition="slide-y-transition" offset-y>
                    <template v-slot:activator="{ on: menu, attrs }">
                      <v-tooltip content-class="custom-tooltip" bottom>
                        <template v-slot:activator="{ on: tooltip }">
                          <v-list-item  v-bind="attrs" v-on={...tooltip,...menu} dense>
                            <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-1 pb-0" color="iconColor"> mdi-square</v-icon></v-list-item-icon>
                            <v-list-item-title>{{ $t("home.mySpace.Request.personal")}}</v-list-item-title>
                            <v-list-item-icon class="px-0 mx-0"><v-icon class="px-2" small color="iconColor">mdi-chevron-down</v-icon></v-list-item-icon>
                          </v-list-item>
                        </template>
                        <span>{{ $t("home.mySpace.Request.personal")}}</span>
                      </v-tooltip>
                    </template>
                    <v-list style="max-height: 105px !important" class="pa-0">
                      <v-list-item class="listItem-height" link :to="{ name: 'modificacionDomicilio' }">
                        <v-list-item-icon class="mr-2"><v-icon color="iconColor" dense>mdi-home</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("menu.personalSpace.changeAddress")}}</v-list-item-title>
                      </v-list-item>
                      <v-list-item class="listItem-height" link :to="{ name: 'modificacionCuentaBancaria' }">
                        <v-list-item-icon class="mr-2"><v-icon color="iconColor" dense>mdi-bank-outline</v-icon></v-list-item-icon>
                        <v-list-item-title>{{ $t("menu.personalSpace.changeBankAccount")}}</v-list-item-title>
                      </v-list-item>
                    </v-list>
                  </v-menu>
                </v-col>
                <v-col cols="12" sm="6" md="6" class=" pa-0 rounded-br-lg columnasIAs border-top" align="center">
                  <v-tooltip content-class="custom-tooltip" bottom>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">
                        <v-list-item v-on:click="linkToPermissions" target="_blank" dense>
                          <v-list-item-icon class="px-0 mx-0"><v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon></v-list-item-icon>
                          <v-list-item-title>{{ $t("home.mySpace.Request.permissions")}}</v-list-item-title>
                        </v-list-item>
                      </span>
                    </template>
                    <span>{{ $t("home.mySpace.Request.permissions")}}</span>
                  </v-tooltip>
                </v-col>
              </v-row>
            </v-card-actions>
          </v-card>
      </v-col>
    </v-row>
  </v-card>
  </div>
</template>


<script>

import {empleadosService} from "@/services/mantenimiento/empleados.service"
import { comunicacionService } from "../../../services/comunicacion/comunicacion.service"
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: 'miEspacio',
  components:{
    dialogAvisos
  },
  data() {
    return {
      user: [],
      documents: [],
      totalImputations: 0,
      tipoDocumento: '',
      url: '',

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
      gestionAvisos(icon, title, message, persistent, buttons){
        this.icon = icon
        this.titleAviso = title
        this.stringAviso = message
        this.isPersistent = persistent
        this.buttonYesOrNo = buttons

        !this.buttonYesOrNo ?
            this.$refs.modalDialog.popUp(): ''
      },
      goTo(link) {
        window.open(link)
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
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
}
</script>
<style lang="scss">
.columnasIAs{
  background-color: rgba(2, 111, 193, 0.1);
  max-height: 40px !important;

}
@media(min-width: 600px){
  .border_right{
    border-right: solid 1px #C0BCBCBA !important;
  }
}
.border-top{
  border-top: solid 1px #C0BCBCBA !important;
}
.listItem-height{
  max-height: 20px !important;
}
</style>