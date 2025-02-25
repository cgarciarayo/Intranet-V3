<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
    >
    </dialog-avisos>
    <componente-cabecera 
                ref="componenteCabecera"
                :pageTitle="this.pageTitle"
                :flagNameEmployee="true"
                :user="user"
                :flagInitialMonth="true"
                :flagFinalMonth="true"
                :flag-i-as-pasadas="true"
                :estados="estadosNecesarios"
                :searchFunction="searchIAs"
                  />

    <componente-tabla
                  v-if="itemsIAs && itemsIAs.length > 0"
                  :headers="headers"
                  :elements="itemsIAs"
                  :redirect="true"
                  />
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"
    />
  </div>
</template>
<script>

import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import ComponenteTabla from '../../components/ComponenteTabla.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'
import DialogAvisos from "@/components/Avisos/Dialog";


export default {

  components: {
    ComponenteCabecera,
    ComponenteTabla,
    LoadSpinner,
    DialogAvisos
  },

  data() {
    return {
      name: "IAsPasadas",
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,

      headers: [
        {
          text: this.$t("lStartDate"),
          value: "fechaInicio",
          sortable: true,
          filterable: true,
          width: "25%",
          class: "headerTableColor"
        },
        {
          text: this.$t("lEndDate"),
          value: "fechaFin",
          sortable: true,
          filterable: true,
          width: "25%",class: "headerTableColor"
        },
        {
          text: this.$t("lState"),
          value: "estadoImputacion",
          sortable: true,
          filterable: true,
          width: "25%",class: "headerTableColor"
        },
        {
          text: this.$t("lActions"),
          value: "actions",
          sortable: true,
          filterable: false,
          width: "25%",class: "headerTableColor"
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

      selectedEstadoIAs: [],
      selectedEstadoIAsId: [],
      estadoIAs: [],
      estadosNecesarios: [],
      user: {},
    };
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      this.buttonYesOrNo ?
          this.$refs.modalDialog.popUpPromise():
          this.$refs.modalDialog.popUp()

    },
    searchIAs() {
      /*Aquí llamo al servicio de las IAs y mando como parametros
      El periodo del tiempo y el estado de las IAS
      */ 
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.itemsIAs = []
      let selectedEstadoIAsId = []

      this.$refs.componenteCabecera.estadosSelected.forEach(function(e) {
        selectedEstadoIAsId.push(e);
      });
      this.selectedEstadoIAsId = selectedEstadoIAsId.map(function(item) {
        return parseInt(item, 10);
      });

      
      let params = {
        idCiaEmpleado: this.user.idCiaEmpleado,
        fechaInicio: this.$refs.componenteCabecera.filterStartMonth+ "-01",
        fechaFin: this.$refs.componenteCabecera.filterFinalMonth+ "-31",
        estadosIAs: this.selectedEstadoIAsId,
      };
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      if (params.fechaInicio != "" && params.fechaFin != "") {

        imputacionesActividadService.getIAsEmpleadosEstados(params)
          .then((response) => {
            this.itemsIAs = response.data || []; // Aseguramos que no sea null por si la lista viene vacía
            this.itemsIAs.forEach((item) => {

              item.controlVista = 1
              item.nombre = this.user.nombre+" "+this.user.primerApellido+" "+this.user.segundoApellido
              });

              if (Object.values(this.itemsIAs).length === 0) {
                this.gestionAvisos('warning',this.$t("tInfoAlert"), this.$t("lNoIAs"), false, false)
              }
              this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            console.log(error);
          });
      } else {

        imputacionesActividadService.getAllIAsEmpleadosEstados(params,userLogged)
          .then((response) => {
            this.itemsIAs = response.data || []; // Aseguramos que no sea null por si la lista viene vacía
            this.itemsIAs.forEach((item) => {
              item.pageTitle = i18n.t('tIAsPasadas')
              item.controlVista = 1;
              item.nombre = this.user.nombre+" "+this.user.primerApellido+" "+this.user.segundoApellido;
            });

            if (Object.values(this.itemsIAs).length === 0) {
              this.gestionAvisos('warning',this.$t("tInfoAlert"), this.$t("lNoIAs"), false, false)
            }
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            console.log(error);
          });
      }
    },
    getEstadosIAs() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService.getEstadoIas(userLogged)
        .then((response) => {
          this.estadoIAs = response.data;
          this.estadosNecesarios.push({id: this.estadoIAs[0].idEstadoImputacion, nombre: this.estadoIAs[0].nombre});
          this.estadosNecesarios.push({id: this.estadoIAs[1].idEstadoImputacion, nombre: this.estadoIAs[1].nombre});
          this.estadosNecesarios.push({id: this.estadoIAs[3].idEstadoImputacion, nombre: this.estadoIAs[3].nombre});
        })
        .catch((error) => {
          console.log(error);
        })
    },
    getUserLoggedIn() {
      this.user = JSON.parse(this.$store.getters.user)
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    
  },
  mounted() {
    this.getEstadosIAs();
    this.getUserLoggedIn();
  },
};
</script>
