<template>
  <div>
    <!--Spinner-->
    <load-spinner 
    :dialogLoadSpinner="dialogLoadSpinner"
    :message="message"  
    ></load-spinner>
    <!--Dialogo de avisos-->
    <dialog-avisos
      ref="modalDialog"
      :string="stringAviso"
      :title="titleAviso"
      :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon"
    >
    </dialog-avisos>
    <!--Cabecera-->
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="mt-5 mb-5 ml-0">
        <div>
          <h2>{{ this.pageTitle }}</h2>
        </div>
      </v-row>
      <v-row>
        <v-autocomplete
          :disabled="disableSelector"
          v-model="newRequest.permissionType"
          outlined
          class="v-selector-class"
          :items="permissions.map((e)=>e.nombre)"
          :label="$t('tPermissionsManteinance')"
          append-icon="mdi-text"
          :rules="[rules.val.required]"
        >
        </v-autocomplete>
      </v-row>
      <v-row class="justificacion-botonera mr-1">
        <v-btn @click="setShowForm" class="mr-5 ml-3" color="primary">
          {{ this.$t("bRequest") }}
        </v-btn>
      </v-row>
    </v-card>
    <!--FORMULARIOS-->
    <v-card
      v-if="showForm && this.newRequest.permissionType!=''"
      elevation="0"
      color="background3"
      class="rounded-xl cabeceraStyle"
    >
      <v-row class="mt-5 mb-5 ml-0">
        <div>
          <h2>{{ this.newRequest.permissionType }}</h2>
        </div>
        <v-tooltip content-class="custom-tooltip" right>
          <template  v-slot:activator="{ on, attrs }">
            <v-icon
            size="small"
            style="margin-top: 4px"
            v-bind="attrs"
            v-on="on">mdi-information</v-icon>
          </template>
          <span> {{this.formPermission.descripcion}}</span>
        </v-tooltip>
      </v-row>
      <v-row class="mt-5 mb-5 ml-0">
         <div>
        <strong>{{ this.$t("lDaysNumber")}} :  </strong>{{this.formPermission.dias}}
          </div> 
      </v-row>
      <v-row v-if="this.formPermission.condicionEspecial" class="mt-5 mb-5 ml-0">
        <div>
          <strong>{{this.$t("lPermissionCondition")}} :</strong> {{this.formPermission.descCondicionEspecial}}
        </div>
        
      </v-row>
      <v-row v-if="this.formPermission.condicionEspecial" class="mt-5 mb-5 ml-0">
      <div>
          <strong>{{this.$t("lDaysExtra")}} :</strong> {{this.formPermission.diasExtra}}
        </div>
      </v-row>
      <v-row v-if="!this.formPermission.casoPorHoras" class="mt-5 mb-5 ml-0">
        <v-col cols="12" sm="6">
          <v-menu
            ref="dialogFecha"
            :close-on-content-click="false"
            transition="scale-transition"
            offset-y
            max-width="290px"
            v-model="startDateDialog"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-calendar"
                persistent-hint
                @click:append="on.click"
                readonly
                v-model="newRequest.fechaInicio"
                v-bind="attrs"
                v-on="on"
                :label="$t('lStartDate')"
                :rules="[rules.val.required]"
              ></v-text-field>
            </template>
            <v-date-picker
              :min="now"
              locale="es-ES" first-day-of-week="1"
              show-current
              v-model="newRequest.fechaInicio"
              @input="startDateDialog=false"
            ></v-date-picker>
          </v-menu>
        </v-col>
        
        <v-col cols="12" sm="6">
          <v-menu
            ref="dialogFecha"
            :close-on-content-click="false"
            transition="scale-transition"
            offset-y
            max-width="290px"
            v-model="finishDateDialog"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field
                v-model="newRequest.fechaFin"
                outlined
                class="text-field-class"
                append-icon="mdi-calendar"
                readonly
                v-bind="attrs"
                v-on="on"
                :label="$t('lEndDate')"
                @click:append="on.click"
                :rules="[rules.val.required]"
                @click  ="sumarDias(newRequest.fechaInicio)"
              ></v-text-field>
            </template>
            <v-date-picker
              :max="this.sumado"
              locale="es-ES" first-day-of-week="1"
              show-current
              :min="newRequest.fechaInicio"
              v-model="newRequest.fechaFin"
              @input="finishDateDialog=false"
            ></v-date-picker>
          </v-menu>
        </v-col>
      </v-row>
      <v-row v-if="this.formPermission.casoPorHoras" class="mt-5 mb-5 ml-0">
          <v-col cols="12" sm="6">
            <v-menu
            ref="dialogFecha"
            :close-on-content-click="false"
            transition="scale-transition"
            offset-y
            max-width="290px">
            <template v-slot:activator="{ on, attrs }">

              <v-text-field
               outlined
               class="text-field-class"
               readonly
               v-bind="attrs"
               v-on="on"
              ></v-text-field>
              </template>
              <v-date-picker no title=" scrollable">
                <v-time-picker></v-time-picker>
              </v-date-picker>
            
            </v-menu>
            
            
          </v-col>
          <v-col  cols="12" sm="6">


          </v-col>
      </v-row>
      <v-row class="d-flex justificacion-botonera mr-5">
          <v-btn class="mr-2" @click="sendRequest()" color="primary">{{ $t("bSave") }}</v-btn>
          <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="showForm=false;newRequest.permissionType='';disableSelector=false">{{ $t("bCancel") }}</v-btn>
      </v-row>
    </v-card>
    <!--HISTORIAL DE PERMISOS-->
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="pt-5 ml-3 pb-5">
        <h2 class="font-weight-bold mt-1 ">
          {{ this.$t("lRecordPermissions") }}
        </h2>
        <div class="ml-2 mt-n1" v-show="!record">
          <v-btn icon plain @click="recordTrue" large>
            <v-icon>
              mdi-menu-down
            </v-icon>
          </v-btn>
        </div>
        <div class="ml-2 mt-n1" v-show="record">
          <v-btn icon plain @click="recordFalse" large>
            <v-icon>
              mdi-menu-up
            </v-icon>
          </v-btn>
        </div>
      </v-row>

      <v-data-table
        :items="requests"
        v-if="record"
        :headers="headers"
        hide-default-footer
        fixed-header
        class="elevation-0 table mt-3 mb-3"
        :no-data-text="this.$t('tNoDataAvailable')"
        :class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
        }"
      >
        <template v-slot:[`item.justificante`]="{}">
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn
                icon
                v-on="on"
              >
                <v-icon>
                  mdi-file-plus
                </v-icon>
              </v-btn>  
            </template>
          </v-menu>
        </template>
        <template  v-slot:[`item.actions`]="{}">
            <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn
                icon
                v-on="on"
              >
                <v-icon>
                  mdi-file-download  
                </v-icon>
              </v-btn>
            </template>
          </v-menu>
        </template>
        <template v-slot:[`item.fechaInicio`]="{item}">
          {{ new Date(item.fechaInicio).toLocaleDateString()}}

        </template>
        <template v-slot:[`item.fechaFin`]="{item}">
          {{new Date(item.fechaFin).toLocaleDateString()}}
        </template>
      </v-data-table>
    </v-card>
    
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import DialogAvisos from "@/components/Avisos/Dialog";
import LoadSpinner from '../../components/LoadSpinner.vue';
import {permisosService} from '@/services/permisos/permisos.service'
export default {
  name: "solicitudPermisos",
  components: {
    DialogAvisos,
    LoadSpinner
  },
  data() {
    return {
      user: {},

      record: false,
      showForm: false,
      now:false,
      sumado:"",
      disableSelector:false,
      //Condiciones permisos
      hourCondition:false,
      specialCondition:false,
      //Spinner
      message:null,
      dialogLoadSpinner:false,
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      //fechas
      startDateDialog:false,
      finishDateDialog:false,
      //Solicitudes
      newRequest:{},
      requests:[],

      formPermission:{},
      permissions:[],
       fechaSumanda:null, 
      rules: {
        val: validations,
      },
      headers: [
        {
          text: this.$t("lPermissionType"),
          value: "permiso.nombre",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lDateRequest"),
          value: "dateRequest",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lStartDate"),
          value: "fechaInicio",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lEndDate"),
          value: "fechaFin",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },

        {
          text: this.$t("lProof"),
          value: "justificante",
          class: "headerTableColor",
        },
        {
          value: "actions",
          align: "right",
          class: "headerTableColor",
        },
      ],
    
    };
  },
  methods: {
    sendRequest(){
      this.newRequest.idTipoPermiso=this.permissions.filter((e)=>e.nombre==this.newRequest.permissionType)[0].idTipoPermiso;
      console.log(this.newRequest)
      this.message = this.$t("lSaving");
      this.activeSpinner();
        permisosService.createSolicitud(this.newRequest,this.user.idCiaEmpleado)
        .then(()=>{
          this.getPermissionsTypes();
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lRegisterAlert"),
            false,
            false
          );
        })
        .catch((error)=>{
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        })
         .finally(() => {
          this.desactiveSpinner();
        });
    },
    formatDate(){

    },
   sumarDias(fechaInicio){
    this.sumado=''
    const fecha=new Date(fechaInicio);
   fecha.setDate(fecha.getDate()+this.formPermission.dias+this.formPermission.diasExtra-1);
   console.log(fecha)
    this.month = '' + (fecha.getMonth() + 1);
    this.days=''+fecha.getDate();

    this.year=fecha.getFullYear();
  if (this.month.length < 2) {
        this.month = '0' + this.month;
      }
      if (this.days.length < 2) {
        this.days = '0' + this.days;
      }

    this.sumado=[this.year,this.month,this.days].join('-')


   },
    dateNow() {
      this.now = new Date();
      this.month = '' + (this.now.getMonth() + 1);
      this.day = '' + this.now.getDate();
      this.year = this.now.getFullYear();

      if (this.month.length < 2) {
        this.month = '0' + this.month;
      }
      if (this.day.length < 2) {
        this.day = '0' + this.day;
      }
      this.now = [ this.year,this.month,this.day].join('-')
    
    },
    activeSpinner(){
      this.dialogLoadSpinner=true;
    },
    desactiveSpinner(){
      this.dialogLoadSpinner=false;
    },
    getUserLoggedIn() {
      this.user = JSON.parse(this.$store.getters.user);
    },
    getPermissionsTypes() {
      this.message = this.$t('lPerformingSearch')
      this.activeSpinner()
      this.permissions=[]
      permisosService.getPermissions(this.permissionSearched,this.filterActive)
      .then((response)=>{
        this.permissions=response.data;
      })
      .catch((error) => {
            this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
      .finally(()=>{
        this.desactiveSpinner()
      })
    },
    getRequests(){
      
      this.message = this.$t('lPerformingSearch')
      this.activeSpinner()
      this.requests=[];
    permisosService.getRequest(this.user.idCiaEmpleado)
    .then((response)=>{
      this.requests=response.data;

     
    })
    .catch((error) => {
            this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
      .finally(()=>{
        this.desactiveSpinner()
      })
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;

      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    recordTrue() {
      this.record = true;
    },
    recordFalse() {
      this.record = false;
    },
    setShowForm() {      
      if (this.newRequest.permissionType === null || this.newRequest.permissionType === "") {
        this.gestionAvisos('warning', this.$t('tNoPermissionSelected'), this.$t('lNoPermissionSelected'), false, false)
      } else {
        this.formPermission=Object.assign({}, this.permissions.filter((e)=>e.nombre==this.newRequest.permissionType))[0];
        this.disableSelector=true;
        this.showForm = true;
      }
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.dateNow();
    this.getUserLoggedIn();
    this.getPermissionsTypes()
    this.getRequests();
  },
};
</script>

<style></style>
