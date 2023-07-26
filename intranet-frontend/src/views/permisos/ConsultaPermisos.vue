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
    ></dialog-avisos>
         <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
        <v-row class="mt-5 mb-5 ml-0">
        <div>
          <h2>{{ this.pageTitle }}</h2>
        </div>
      </v-row>
      <v-row>
        <v-text-field
          clearable
          outlined
          v-model="permissionSearched"
          class="text-field-class ml-3"
          append-icon="mdi-magnify"
          :label="$t('lFilerPermisos')"
        />
      </v-row>
         </v-card>
          <v-card
      elevation="0"
      class="rounded-xl mt-5 mr-3 ml-3 px-3"
      tile
      color="background3"
    >
          <!--Cabecera de la tabla-->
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
            >{{ }} {{ $t("lElementsFounded") }}</v-subheader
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
         :search="permissionSearched"
         :disable-sort="true"
         @page-count="pageOptions.pageCount = $event"
         :items-per-page="pageOptions.itemsPerPage"
         :options.sync="pageOptions"
         hide-default-footer
         :no-data-text="this.$t('tNoDataAvailable')"
         fixed-header
         class="elevation-0 table mt-3 mb-3"
         :loading-text="$t('lLoading')"
         :class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
        }"
         >
         <template  v-slot:[`item.actions`]="{item}">
            <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn
                icon
                v-on="on"
                :disabled="!item.justificado"
              >
                <v-icon dense style="color: #026FC1">
                  mdi-file-download  
                </v-icon>
              </v-btn>
            </template>
          </v-menu>
        </template>
        <template #[`item.periodoPermiso`]="{ item }">
          <v-div class="justify-center my-4">
          <v-row>
        <div style="width: 110px">
              <span>{{formateDatePeriodo(item.fechaInicio)}}</span>
            </div>
            <div class="mr-2">
                <v-icon
                  class="mx-2"
                  :class="{
                    flecha_icon_dark: isDark,
                    flecha_icon_light: !isDark,
                  }"
                  small
                >
                  mdi-arrow-right-box
                </v-icon>
              </div>
              <div>
                <span>{{formateDatePeriodo(item.fechaFin)}}</span>
              </div>
          </v-row>
          </v-div>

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
                  {{formateDatePeriodo(item.fechaSolicitud)}}
        </template>
         </v-data-table>
  </v-card>
  <v-card color="transparent" elevation="0" class="px-5">
    <v-row class="mt-3 d-flex flex-row justify-space-between">
      <v-col cols="auto">
        <v-row  class="ml-2">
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
import DialogAvisos from "@/components/Avisos/Dialog";
export default {
    name:'consultaPermisos',
    components: { LoadSpinner, DialogAvisos },
    data(){
        return{
            dialogLoadSpinner: false,
            message: null,
            permissionSearched:"",
            //Avisos
            stringAviso: "",
            titleAviso: "",
            icon: "",
            buttonYesOrNo: false,
            itemsPerPageList: [5, 10, 15, 20],
            pageOptions: {
                page: 1,
                itemsPerPage: 5,
                totalPages: 0,
                pageCount: 0,
            },
            requests : [],
            headers:[
                 {text: this.$t('lCode'), value: 'empleado.idCiaEmpleado', align: 'left', sortable: true, class: 'headerTableColor'},
                 {text: this.$t('lEmployee'), value: 'empleado', align: 'left', sortable: true, class: 'headerTableColor', filterable:false,},
                 {
                text: this.$t("lPermissionType"),
                value: "permiso.nombre",
                class: "headerTableColor",
                cellClass: "text-truncate truncate-config",
                filterable:false,
                },
                {
                text: this.$t("lDateRequest"),
                value: "fechaSolicitud",
                class: "headerTableColor",
                cellClass: "text-truncate truncate-config",
                filterable:false,
                },
                {
          text: this.$t('lNunPermissionPeriod'),
          value: 'periodoPermiso',
          align: 'left',
          class: "headerTableColor"
        },
                {
          text: this.$t('lState'),
          value: 'estado.estado',
          class: "headerTableColor",
        cellClass: "text-truncate truncate-config",
        filterable:false,
        },
        {
          value: "actions",
          align: "right",
          class: "headerTableColor",
          filterable:false,
        },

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
    validar() {
      return this.$refs.form.validate();
    },
    getArrayNumPages(value) {
      let range = (start, stop, step) =>
        Array.from(
          { length: (stop - start) / step + 1 },
          (_, i) => start + i * step
        );
      return range(1, value, 1);
    },
    formateDatePeriodo(date){
      let fecha = new Date(date);
      let numMonth = fecha.getMonth();
      let year = fecha.getFullYear();
      let month = null;
      let day = fecha.getDate();
      switch (numMonth) {
        case 0:
          month = "Ene";
          break;
        case 1:
          month = "Feb";
          break;
        case 2:
          month = "Mar";
          break;
        case 3:
          month = "Abr";
          break;
        case 4:
          month = "May";
          break;
        case 5:
          month = "Jun";
          break;
        case 6:
          month = "Jul";
          break;
        case 7:
          month = "Ago";
          break;
        case 8:
          month = "Sep";
          break;
        case 9:
          month = "Oct";
          break;
        case 10:
          month = "Nov";
          break;
        case 11:
          month = "Dic";
          break;
      }
      fecha = day + " de " + month + " " + year;
      return fecha;

    },
    getRequests(){
        this.message = this.$t("lPerformingSearch");
        this.activeSpinner();
        this.requests = [];
        permisosService.getAllRequest()
        .then((response)=>{
             this.requests=response.data;
             console.log(this.requests);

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
     computed: {
    
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.getRequests()
 
  },
}
</script>