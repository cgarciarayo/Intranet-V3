<template>
     <div class="vista-validacionManager">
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
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    > </dialog-avisos>
        <v-card
      elevation="0"
      class="rounded-xl mt-5 mr-3 ml-3 px-3"
      tile
      color="background3"
    >
    <v-row  class="pt-5 ml-3 pb-5">
        <h2 class="font-weight-bold mt-1">{{ this.pageTitle }}</h2>
    </v-row>
    <v-row class="d-flex flex-row justify-space-between mb-8">
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0 hide_element1000px">{{
            this.$t("lRowsPerPage")
          }}</v-subheader>
          <v-select
            v-model="pageOptions.itemsPerPage"
            :items="itemsPerPageList"
            class="px-3 mx-3 mt-2 py-0 "
            style="max-width: 90px"
          ></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-md-flex"
            >{{  }} {{ $t("lElementsFounded") }}</v-subheader
          >
          <p class="mb-0 mt-3 pr-0 hide_element1000px">{{ $t("lGoToPage") }}</p>
          <v-select
            v-model="pageOptions.page"
            :items="getArrayNumPages(pageOptions.totalPages)"
            class="px-3 mr-1 mt-2 py-0"
            style="max-width: 90px"
          ></v-select>
        </v-row>
      </v-row>
    <v-data-table
    :headers="headers"
    :items="requests"
    fixed-header
    class="elevation-0 table mt-3 mb-3"
    :loading-text="$t('lLoading')"
    :no-data-text="this.$t('tNoDataAvailable')"
    :items-per-page="pageOptions.itemsPerPage"
    @page-count="pageOptions.pageCount = $event"
    :header-props="{ sortIcon: null }"
    :disable-sort="true"
    :options.sync="pageOptions"
    :class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
        }"
    >
     <template #[`item.validarPermisoManager`]="{ item }">
        <v-tooltip bottom>
            <template #activator="{ on, attrs }">
        <v-btn
                icon
                small
                color="green"
                @click="confirmarValidate(item)"
                v-bind="attrs"
                v-on="on"
              >
                <v-icon>mdi-check-circle-outline</v-icon>
              </v-btn>
            </template>
             <span>{{ $t("tValidate") }}</span>
        </v-tooltip>
        <v-tooltip bottom>
            <template #activator="{ on, attrs }">
              <v-btn
                icon
                small
                color="red"
                @click="confirmarRechazo(item)"
                v-bind="attrs"
                v-on="on"
              >
                <v-icon>mdi-close-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{ $t("bReject") }}</span>
          </v-tooltip>
     </template>
     <template v-slot:[`item.fechaInicio`]="{item}">
          {{ new Date(item.fechaInicio).toLocaleDateString()}}

        </template>
        <template v-slot:[`item.fechaFin`]="{item}">
          {{new Date(item.fechaFin).toLocaleDateString()}}
        </template>
         <template v-slot:[`item.empleado`]="{item}">
          {{item.empleado.nombre+' '+item.empleado.primerApellido+' '+item.empleado.segundoApellido}}
        </template>
<template v-slot:[`item.empleado.idCiaEmpleado`]="{item}">
       <span
            style="font-weight: bold"
            :class="{
              codigoEmpleadoDark: isDark,
              codigoEmpleadoLight: !isDark,
            }"
            >{{ item.empleado.idCiaEmpleado }}</span
          >
</template>
<template  v-slot:[`item.fechaSolicitud`]="{item}">
                  {{new Date(item.fechaSolicitud).toLocaleDateString()}}
        </template>
    </v-data-table>
        </v-card>
<v-card color="transparent" elevation="0" class="px-5">
    <v-row class="mt-3 d-flex flex-row justify-space-between">
      <v-col cols="auto">
        <v-row class="ml-2">
          <p class="mb-0 mt-3 pr-0">{{this.$t('lRowsPerPage')}}</p>
          <v-select v-model="pageOptions.itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0" style="max-width: 90px"></v-select>
        </v-row>
      </v-col>
      <v-col cols="auto" class="custom-pagination" >
        <v-pagination   v-model="pageOptions.page" :length="pageOptions.pageCount" :total-visible="5" class="mt-n2"></v-pagination>
      </v-col>
      <v-col cols="auto" md="auto" class="mr-0">
        <v-row justify="end">
          <p class="mb-0 mt-3 pr-0">{{this.$t('lGoToPage')}}</p>
          <v-select v-model="pageOptions.page" :items="getArrayNumPages(pageOptions.pageCount)" class="px-3 mr-1 mt-2 py-0" style="max-width: 90px" ></v-select>
        </v-row>
      </v-col>
    </v-row>
  </v-card>
     </div>
</template>
<script>

import { permisosService } from "@/services/permisos/permisos.service";
import LoadSpinner from "../../components/LoadSpinner.vue";
import validations from "@/mixins/validations";
import DialogAvisos from "@/components/Avisos/Dialog";
export default ({
   name:"validacionPermisos",
   components: { LoadSpinner, DialogAvisos },
   data(){
    return{
      //Dialogos
      dialogLoadSpinner: false,
      message: null,
      itemsPerPageList: [5, 10, 15, 20],
      pageOptions: {
        page: 1,
        itemsPerPage: 5,
        totalPages: 0,
        pageCount: 0,
      },
      requests:[],
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      headers:[
        
        {text: this.$t('lCode'), value: 'empleado.idCiaEmpleado', align: 'left', sortable: true, class: 'headerTableColor'},
        {text: this.$t('lEmployee'), value: 'empleado', align: 'left', sortable: true, class: 'headerTableColor'},
        {
          text: this.$t("lPermissionType"),
          value: "permiso.nombre",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
         {
          text: this.$t("lDateRequest"),
          value: "fechaSolicitud",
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
          text: this.$t('tValidate'),
          value: 'validarPermisoManager',
          class: 'headerTableColor'
        }
        
      ]

    }

   },
  methods:{
      activeSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactiveSpinner() {
      this.dialogLoadSpinner = false;
    },
     gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
     confirmaOperacionConTextArea(icon, title, message, label, textAreaValidation, textArea, persistent, buttonAcceptOrReject) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.labelTextArea = label
      this.flagTextArea = textArea
      this.textAreaValidation = textAreaValidation
      this.isPersistent = persistent
      this.buttonAccpetOrReject = buttonAcceptOrReject
      this.buttonYesOrNo = false
    },
    getRequests(){
      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
      this.requests = [];

    permisosService.getRequests(this.$route.params.originView)
    .then((response=>{
      this.requests=response.data;
      console.log(this.requests);
    }))
    .catch((error) => {
          this.gestionAvisos(
            error,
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
    getArrayNumPages(value) {
      let range = (start, stop, step) =>
        Array.from(
          { length: (stop - start) / step + 1 },
          (_, i) => start + i * step
        );
      return range(1, value, 1);
    },
    confirmarRechazo(item){
     
      this.confirmaOperacionConTextArea('question', this.$t('tPermissionReject'), this.$t('lPermissionValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'), this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'), true, true, true)
        this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              item.isValidada=false;
              permisosService.updateEstadoSolicitudValidacion(this.$route.params.originView,item,result.value)
              .then(()=>{
                
              this.getRequests()
              })
             
            }
          })
          .catch((error) => {
          this.gestionAvisos(
            error,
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
    confirmarValidate(item){
      console.log(item)
      this.gestionAvisos('question', this.$t('tPermissionAccept'), this.$t('lPermissionValidationAccept'), true, true)
          this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
               item.isValidada=true;
               permisosService.updateEstadoSolicitudValidacion(this.$route.params.originView,item,'')
               .then(()=>{
              this.getRequests()
              })
             
            }
          })
          .catch((error) => {
          this.gestionAvisos(
            error,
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
    }
  },
   computed:{
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
   },
   mounted(){
    this.getRequests()
    console.log(this.$route)
   }
})
</script>
