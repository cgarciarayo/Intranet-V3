<template>
  <div>
    <componente-cabecera 
                ref="componenteCabecera"
                :pageTitle="this.pageTitle"
                :flagNameEmployee="true"
                :user="user"
                :flagInitialMonth="true"
                :flagFinalMonth="true"
                :flagStatus="true"
                :estados="estadosNecesarios"
                :searchFunction="searchIAs"
                  />
    
        <!-- Template de la tabla -->
        <v-card v-if="buscar" elevation="0" color="background3" class="rounded-xl ma-2 mt-5 card-consultas">
          <template>
            <v-data-table
              :headers="headers"
              :items="itemsIAs"
              :loading-text="$t('lLoading')"
              :no-data-text="$t('tNoDataFound')"
              :footer-props="footerProps"
            >
              <template v-slot:[`item.fechaInicio`]="{ item }">
                {{ formatterDate(item.fechaInicio) }}
              </template>

              <template v-slot:[`item.fechaFin`]="{ item }">
                {{ formatterDate(item.fechaFin) }}
              </template>

              <template v-slot:[`item.actions`]="{ item }">
                <v-icon
                  :color="'primary'"
                  :disabled="
                    item.idEstadoImputacion != 1 && item.idEstadoImputacion != 4
                  "
                  @click="
                    $router.push({ name: 'iasPasadasEditar', params: item })
                  "
                  class="mr-2"
                >
                  mdi-pencil
                </v-icon>
              </template>
            </v-data-table>
          </template>
        </v-card>
      </div>
   
</template>
<script>
import validations from "../../mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';


export default {

  components: {
    ComponenteCabecera
  },

  data() {
    return {
      name: "IAsPasadas",
      //Rules of validation
      nowDate: new Date().toISOString().slice(0, 10),

      rules: {
        val: validations,
      },
      headers: [
        {
          text: this.$t("lStartDate"),
          value: "fechaInicio",
          align: "center",
          sortable: true,
          filterable: true,
          width: "25%",
        },
        {
          text: this.$t("lEndDate"),
          value: "fechaFin",
          align: "center",
          sortable: true,
          filterable: true,
          width: "25%",
        },
        {
          text: this.$t("lState"),
          value: "estadoImputacion",
          align: "center",
          sortable: true,
          filterable: true,
          width: "25%",
        },
        {
          text: this.$t("lActions"),
          value: "actions",
          align: "center",
          sortable: false,
          filterable: false,
          width: "25%",
        },
      ],
      itemsIAs: [],
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: -1 },
        ],
      },

      //Initial and final Month
      fechaInicio: "",
      fechaFin: "",

      //Validation of variable
      validFechas: false,
      filterActive: false,

      buscar: false,

      //Modals of time
      modalFechaIni: false,
      modalFechaFin: false,

      selectedEstadoIAs: [],
      selectedEstadoIAsId: [],
      estadoIAs: [],
      estadosNecesarios: [],
      user: {},
    };
  },
  methods: {
    searchIAs() {
      /*Aquí llamo al servicio de las IAs y mando como parametros
      El periodo del tiempo y el estado de las IAS
      */ 
      this.itemsIAs = [];
      this.buscar = true;
      let selectedEstadoIAsId = []

      this.$refs.componenteCabecera.estadosSelected.forEach(function(e) {
        selectedEstadoIAsId.push(e.charAt(0));
      });
      this.selectedEstadoIAsId = selectedEstadoIAsId.map(function(item) {
        return parseInt(item, 10);
      });

      
      let params = {
        fechaInicio: this.$refs.componenteCabecera.filterStartMonth+ "-01",
        fechaFin: this.$refs.componenteCabecera.filterFinalMonth+ "-31",
        estadosIAs: this.selectedEstadoIAsId,
      };

      if (params.fechaInicio != "" && params.fechaFin != "") {

        imputacionesActividadService.getIAsEmpleadosEstados(params)
          .then((response) => {
            this.itemsIAs = response.data;
            this.itemsIAs.forEach((item) => {

              item.controlVista = 1
              item.nombre = this.user.nombre+" "+this.user.primerApellido+" "+this.user.segundoApellido
              });
          })
          .catch((error) => {
            console.log(error);
          });
      } else {

        imputacionesActividadService.getAllIAsEmpleadosEstados(params)
          .then((response) => {
            this.itemsIAs = response.data;
            this.itemsIAs.forEach((item) => {
              item.pageTitle = i18n.t('tIAsPasadas')
              item.controlVista = 1;
              item.nombre = this.user.nombre+" "+this.user.primerApellido+" "+this.user.segundoApellido;
            });
          })
          .catch((error) => {
            console.log(error);
          });
      }
    },
    getEstadosIAs() {
      imputacionesActividadService.getEstadoIas()
        .then((response) => {
          this.estadoIAs = response.data;
          
          this.estadosNecesarios.push(this.estadoIAs[0].idEstadoImputacion+" - "+this.estadoIAs[0].nombre);
          this.estadosNecesarios.push(this.estadoIAs[1].idEstadoImputacion+" - "+this.estadoIAs[1].nombre);
          this.estadosNecesarios.push(this.estadoIAs[3].idEstadoImputacion+" - "+this.estadoIAs[3].nombre);

        })
        .catch((error) => {
          console.log(error);
        });
    },

    formatterDate(value) {
      if (value==null || value ==='') return null
      let date = new Date(value);
      return (date.getDate() < 10 ? "0" + date.getDate() : date.getDate()) +
        "/" +
        (date.getMonth() + 1 < 10
          ? "0" + (date.getMonth() + 1)
          : date.getMonth() + 1) +
        "/" +
        date.getFullYear();

    },
    getUserLoggedIn() {
      this.user = JSON.parse(this.$store.getters.user)
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    fechaIniFormatedDate(){
      return this.formatterDate(this.fechaInicio)
    },
    fechaFinFormatedDate(){
      return this.formatterDate(this.fechaFin)
    }
  },
  mounted() {
    this.getEstadosIAs();
    this.getUserLoggedIn();
  },
};
</script>
