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
  >
  </dialog-avisos>
  <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"
  />
  <componente-cabecera  :page-title="pageTitle"
                        :flag-search="true"
                        :search="search"
                        :filter-search-function="filterSearchFunction"
                        :add-function="addItem">
  </componente-cabecera>
  <componente-dialogo ref="componenteDialogo"
                      :ancho="ancho" 
                      :cerrar="close" 
                      :dialogo="dialogEdit"
                      :flagVideo="true"
                      :flagNombre="true"
                      @guardarDatos="actionSelection"
                      :tiposVideo="tiposVideo"
                      :titulo="itemDialogTitle"
                      :key="componentKey">
  </componente-dialogo>
  <componente-tabla v-if="videos && videos.length > 0" :elements="filteredElements" :headers="headers" :call-edit="editItem"
                    :call-delete="deleteItem">
  </componente-tabla>
</div>
</template>

<script>
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js'
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from "../../components/ComponenteDialogo.vue"

export default {
  name: 'videos',
  mixins:[dateFormatting],
  components:{
    componenteTabla,
    ComponenteCabecera,
    ComponenteDialogo,
    LoadSpinner,
    dialogAvisos
  },
  data () {
    return {
      componentKey : 0,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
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

      nuevo: false,
      ancho: '560px',
      dialogEdit: false,
      fechaPublicacion: null,
      editedIndex: -1,
      editedItem: {
        idVideo: null,
        nombre: null,
        descripcion: null,
        url: null,
        idTipoVideo: null,
        fechaPublicacion: null,
      },
      headers: [
        { text: this.$t('lPublicationDate'), value: 'fechaPublicacion', sortable: false, align: 'left', width: 100,class: "headerTableColor" },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, filterable: true, cellClass: 'text-truncate truncate-config', width: 100,class: "headerTableColor" },
        { text: this.$t('lUrl'), value: 'url', sortable: false, align: 'left', cellClass: 'text-truncate truncate-config', width: 100,class: "headerTableColor" },
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' ,class: "headerTableColor" }
      ],
      search: '',
      videos: [],
      tiposVideo: [],
       tiposVideoSelector: []
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewVideo') : this.$t('tEditVideo')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    filteredElements() {
      return this.videos.filter((element) => {
        let toSearch = element.nombre ? element.nombre.normalize('NFD').replace(/[\u0300-\u036f]/g, "") : '';
        let searchTerm = this.search ? this.search.normalize('NFD').replace(/[\u0300-\u036f]/g, "") : '';

        return (this.search ? !searchTerm.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : true);
      });
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  methods: {
    forceRerender(){
      this.componentKey += 1;
    },
    activarSpinner(){
      this.dialogLoadSpinner = true
    },
    desactivarSpinner(){
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    filterSearchFunction(search) {
      this.search = search
    },
    getVideos () {
      //activamos el LoadSpinner
      this.activarSpinner()
      this.message = this.$t('lPerformingSearch')
      const originView = 'cmVideos'
      comunicacionService.getVideos(originView)
        .then((response) => {
          this.videos = response.data
          this.desactivarSpinner()
        })
        .catch((error) => {
          this.desactivarSpinner()
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    actionSelection (editedItem) {
      this.dialogEdit = false
      if (editedItem.idVideo != null) {
        this.updateVideo(editedItem)
      } else {
        this.newVideo(editedItem)
      }
      this.close()
    },
    addItem () {
      this.nuevo = true
      this.editItem(this.editedItem)
      this.forceRerender();
    },
    editItem (item) {
      this.nuevo = false

      if(!this.nuevo){
        this.editedIndex = this.videos.indexOf(item)
        this.editedItem = Object.assign({}, item)
      }
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.$refs.componenteDialogo.fechaPublicacionFormateada = this.setSeparatorToDatePickerDays(this.$refs.componenteDialogo.editedItem.fechaPublicacion)
      this.dialogEdit = true
    },
    deleteItem (item) {
      this.editedIndex = this.videos.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.gestionAvisos('question', this.$t('tDeleteItem'), this.$t('lDeleteVideo'),
          true, true)
          this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed) {
                  this.deleteVideo(item)
                }
              })
    },
    newVideo (editedItem) {
      this.activarSpinner()
      this.message = this.$t('lSaving')
      comunicacionService.newVideo(editedItem)
        .then(() => {
          this.getVideos()
          this.desactivarSpinner()
          this.resetearEditedItem()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
        })
        .catch((error) => {
          this.desactivarSpinner()
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.data["errorKey"]), false, false)
        })
    },
    updateVideo (editedItem) {
      this.activarSpinner()
      this.message = this.$t('lSaving')
      comunicacionService.updateVideo(editedItem)
        .then(() => {
          this.getVideos()
          this.desactivarSpinner()
          this.resetearEditedItem()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
        })
        .catch((error) => {
          this.desactivarSpinner()
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.data["errorKey"]), false, false)
        })
    },
    deleteVideo (item) {
      this.activarSpinner()
      this.message = this.$t('lPerformingOperation')
      const idVideo = item.idVideo
      comunicacionService.deleteVideo(idVideo)
        .then(() => {
          this.desactivarSpinner()
          this.getVideos()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lDeleteAlert'), false, false)
        })
        .catch((error) => {
          this.desactivarSpinner()
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    getTiposVideo(){
      comunicacionService.getTiposVideo()
        .then((response) => {
          this.tiposVideo = response.data
        })
        .catch((error) => {
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    close() {
      if (this.dialogEdit) {
        this.dialogEdit = false; // Cierra el diálogo de edición sin restablecer los valores
      } else {
        if (!this.nuevo) {
          this.editedIndex = -1;
          this.editedItem = Object.assign({}, {});
        }
        this.nuevo = false;
        this.dialogEdit = false;
      }
    },
    resetearEditedItem(){
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, {})
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
      this.$refs.componenteDialogo.fechaPublicacionFormateada = null
    }
  },
  mounted () {
    this.getVideos()
    this.getTiposVideo()
  }
}
</script>
