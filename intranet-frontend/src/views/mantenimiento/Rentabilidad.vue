<template>
  <div>
    <componente-cabecera  ref="componenteCabecera"
                          :page-title="pageTitle"
                          :flagInitialMonth="true"
                          :flagFinalMonth="true"
                          :flagSelectorProject="true"
                          :calculateFunction="calculateProfitability"
    />
    <dialog-avisos  ref="modalDialog"
                    :string="stringAviso"
                    :title="titleAviso"
                    :flag-button-yes-or-no="buttonYesOrNo"
                    :icon="icon"
    />
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"
    />
  </div> 
</template>
  
<script>
  import "quill/dist/quill.core.css";
  import "quill/dist/quill.snow.css";
  import "quill/dist/quill.bubble.css";
  import { rentabilidadService } from "@/services/mantenimiento/rentabilidad.service.js";
  import LoadSpinner from '../../components/LoadSpinner.vue'
  import dialogAvisos from "@/components/Avisos/Dialog";
  import ComponenteCabecera from "@/components/ComponenteCabecera"
  
  export default {
    components:{
      ComponenteCabecera,
      dialogAvisos,
      LoadSpinner
    },
    data() {
      return {
        name: "CalcularRentabilidad",
        //LoadSpinner
        dialogLoadSpinner: false,
        message: '',
        //Avisos
        stringAviso: '',
        titleAviso: '',
        icon: '',
        buttonYesOrNo: false,

        filter: {
          fechaInicioRango: '',
          fechaFinRango: '',
          idsProyecto: [],
        },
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
      calculateProfitability(fechaInicioRango, fechaFinRango, idsProyecto){
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t('lPerformingSearch')

        this.filter.fechaInicioRango = fechaInicioRango
        this.filter.fechaFinRango = fechaFinRango
        this.filter.idsProyecto = idsProyecto

        rentabilidadService.integracionIAsRentabilidad(this.filter)
        .then(() => {
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lCalculationAlert'), false, false)
          this.dialogLoadSpinner = false
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
          this.gestionAvisos("error",this.$t("tErrorAlert"),this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"]), false, false);
        });
      }
    },
    computed: {
      pageTitle() {
        return this.$route.meta.title;
      },
    },
  };
</script>
<style>
  .switch-estado {
    position: relative;
    top: 10px;
  }
  @media only screen and (min-width: 580px) and (max-width: 1527px) {
    .switch-estado {
      display: none;
    }
  }
</style>
  