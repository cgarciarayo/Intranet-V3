<template>
    <div>
      <componente-cabecera  ref="componenteCabecera"
                            :page-title="pageTitle"
                            :flagInitialMonth="true"
                            :flagFinalMonth="true"
                            :flagSelectorProject="true"
                            :searchFunction="true"
      >
      </componente-cabecera>
      <!-- <dialog-avisos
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
      >
      </dialog-avisos>
      <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                    :message="message"
      />-->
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
    },
    data() {
      return {
      }
    },
    methods: {
      calcucular(){
        //este metodo lo paso como prop a ComponenteCabecera
      }
    },
    computed: {
      pageTitle() {
        return this.$route.meta.title;
      },
    },
    mounted() {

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
  