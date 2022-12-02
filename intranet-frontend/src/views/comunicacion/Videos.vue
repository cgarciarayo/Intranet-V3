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
  <v-dialog v-model="dialogEdit" @click:outside="dialogEdit = false; $refs.form.reset()" persistent max-width="500px">
    <v-form ref="form">
      <v-card tile color="background3" class="pa-10">
        <v-row class="pb-4">
          <h3 class="ml-3">{{ itemDialogTitle }}</h3>
        </v-row>
        <v-row justify="space-between">
          <!-- <v-col cols="12" sm="6">
            <v-menu v-model="modalDate"
                    ref="dialogFecha" :close-on-content-click="false"
                    transition="scale-transition" offset-y max-width="290px">
              <template v-slot:activator="{ on, attrs }">
                <v-text-field outlined
                              class="text-field-class" append-icon="mdi-calendar"
                              @click:append="on.click"
                              :placeholder="$t('lRequiredPlaceholder')"
                              readonly :label="$t('lPublicationDate')"
                              v-model="fechaPublicacionFormateada"
                              v-bind="attrs" v-on="on" :rules="[rules.required]">
                </v-text-field>
              </template>
              <v-date-picker v-model="editedItem.fechaPublicacion"
                              locale="es-ES" :first-day-of-week="1"
                              show-current @input="modalDate = false;fechaPublicacionFormateada = setSeparatorToDatePickerDays(editedItem.fechaPublicacion)">
              </v-date-picker>
            </v-menu>
          </v-col> -->
          <v-col cols="12">
            <v-text-field
                v-model="editedItem.nombre"
                append-icon="mdi-video-outline"
                :rules="[rules.required,rules.notEmptyText]"
                :label="$t('lName')"
                outlined
                class="text-field-class"
                clearable
                :placeholder="$t('lRequiredPlaceholder')"
            ></v-text-field>
          </v-col>
        </v-row>
        <!-- <v-row>
          <v-col cols="12">
            <v-autocomplete
              outlined
              class="text-field-class"
              append-icon="mdi-menu"
              v-model="editedItem.idTipoVideo"
              :items="tiposVideo"
              :item-text="item => item.nombre"
              item-value="idTipoVideo"
              :label="$t('lVideoType')"
              :placeholder="$t('lRequiredPlaceholder')"
              :rules="rulesRequieredNotNull">
            </v-autocomplete>
          </v-col>
        </v-row> -->
        <v-row>
          <v-col cols="12">
            <v-text-field
                outlined
                class="text-field-class"
                clearable
                append-icon="mdi-web"
                v-model="editedItem.url"
                :rules="[rules.required,rules.notEmptyText]"
                :label="$t('lUrl')"
                :placeholder="$t('lRequiredPlaceholder')"
            ></v-text-field>
          </v-col>
        </v-row>
        <v-row>
          <v-col cols="12">
            <v-textarea
                outlined
                class="text-field-class"
                v-model="editedItem.descripcion"
                :rules="[rules.required]"
                :label="$t('lDescription')"
                :counter="600"
                rows="1"
            ></v-textarea>
          </v-col>
        </v-row>
        <v-row class="justify-start">
            <v-btn class="mr-5 ml-3" color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
            <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="dialogEdit = false; $refs.form.reset()">{{ $t('bCancel') }}</v-btn>
        </v-row>
      </v-card>
    </v-form>
  </v-dialog>
  <componente-tabla v-if="filteredElements && filteredElements.length > 0" :elements="filteredElements" :headers="headers" :call-edit="editItem"
                    :call-delete="deleteItem"></componente-tabla>
</div>
</template>

<script>
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js'
import validations from '@/mixins/validations'
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: 'videos',
  mixins:[dateFormatting],
  components:{
    componenteTabla,
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos
  },
  data () {
    return {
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

      rulesRequieredNotNull: [value => value != null || this.$t('lRequired')],

      dialogEdit: false,
      modalInit: false,
      modalDate: false,
      fechaPublicacion: null,
      fechaPublicacionFormateada: null,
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
      rules: validations,
      search: '',
      videos: [],
      tiposVideo: [],
      // tiposVideoSelector: []
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewVideo') : this.$t('tEditVideo')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.videos.filter((element) => {
          let toSearch = element.nombre

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  methods: {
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
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      const originView = 'cmVideos'
      comunicacionService.getVideos(originView)
        .then((response) => {
          this.videos = response.data
          this.dialogLoadSpinner = false
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    actionSelection (editedItem) {
      if (this.$refs.form.validate()) {
        this.dialogEdit = false

        if (editedItem.idVideo != null) {
          this.updateVideo(editedItem)
        } else {
          this.newVideo(editedItem)
        }
        this.$refs.form.reset()
      }
    },
    addItem () {
      this.editItem(this.editedItem)
      this.fechaPublicacionFormateada = null
    },
    editItem (item) {
      this.editedIndex = this.videos.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.fechaPublicacionFormateada = this.setSeparatorToDatePickerDays(this.editedItem.fechaPublicacion)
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
      comunicacionService.newVideo(editedItem)
        .then(() => {
          this.getVideos()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    updateVideo (editedItem) {
      comunicacionService.updateVideo(editedItem)
        .then(() => {
          this.getVideos()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    deleteVideo (item) {
      const idVideo = item.idVideo
      comunicacionService.deleteVideo(idVideo)
        .then(() => {
          this.getVideos()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lDeleteAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    getTiposVideo(){
      comunicacionService.getTiposVideo()
        .then((response) => {
          this.tiposVideo = response.data
          console.log(this.tiposVideo)
        })
        .catch((error) => {
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
  },
  mounted () {
    this.getVideos()
    this.getTiposVideo()
  }
}
</script>

<style scoped>

</style>
