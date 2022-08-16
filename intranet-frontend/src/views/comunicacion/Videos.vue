<template>
<div>
  <componente-cabecera  :page-title="pageTitle"
                        :flag-search="true"
                        :search="search"
                        :filter-search-function="filterSearchFunction"
                        :add-function="addItem">
  </componente-cabecera>
  <v-dialog v-model="dialogEdit" persistent max-width="45%">
    <v-form ref="form">
      <v-card tile>
        <v-card-title>
          <h2>{{ itemDialogTitle }}</h2>
        </v-card-title>
        <v-card-text>
          <v-container>
            <v-row>
              <v-col cols="12" sm="6">
                <v-menu class="px-4 ma-4" v-model="modalDate"
                        ref="dialogFecha" :close-on-content-click="false"
                        transition="scale-transition" offset-y max-width="290px" min-width="auto">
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
              </v-col>
              <v-col cols="12" sm="6">
                <v-text-field
                    v-model="editedItem.nombre"
                    :rules="[rules.required,rules.notEmptyText]"
                    :label="$t('lName')"
                    outlined
                    class="text-field-class"
                    clearable
                    :placeholder="$t('lRequiredPlaceholder')"
                ></v-text-field>
              </v-col>
            </v-row>
            <v-row>
              <v-col cols="auto">
                <v-checkbox class="mt-0"
                            v-model="editedItem.portada"
                            :label="$t('lCoverVideo')" append-icon="mdi-film">
                </v-checkbox>
              </v-col>
            </v-row>
            <v-row>
              <v-col>
                <v-text-field
                    outlined
                    class="text-field-class  "
                    clearable
                    v-model="editedItem.url"
                    :rules="[rules.required,rules.notEmptyText]"
                    :label="$t('lUrl')"
                    :placeholder="$t('lRequiredPlaceholder')"
                ></v-text-field>
              </v-col>
            </v-row>
            <v-row>
              <v-col>
                <v-textarea
                    outlined
                    class="text-field-class"
                    v-model="editedItem.descripcion"
                    :rules="[!editedItem.portada || rules.required ]"
                    :label="$t('lDescription')"
                    :counter="600"
                    rows="1"
                ></v-textarea>
              </v-col>
            </v-row>
          </v-container>
        </v-card-text>

        <v-card-actions class="pb-4">
          <v-row class="mx-2 mb-3 justify-start">
            <v-col cols="auto">
              <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
            </v-col>
            <v-col cols="auto">
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="dialogEdit = false; $refs.form.reset()">{{ $t('bCancel') }}</v-btn>
            </v-col>
          </v-row>
        </v-card-actions>
      </v-card>
    </v-form>
  </v-dialog>
  <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                    :call-delete="deleteItem"></componente-tabla>
</div>
</template>

<script>
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js'
import validations from '@/mixins/validations'
import {gestionarErrores, gestionarAvisos,mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"

export default {
  name: 'videos',
  mixins:[dateFormatting],
  components:{
    componenteTabla,
    ComponenteCabecera
  },
  data () {
    return {
      dialogEdit: false,
      defaultCoverValue: { portada: false },
      modalInit: false,
      modalDate: false,
      fechaPublicacion: null,
      fechaPublicacionFormateada: null,
      editedIndex: -1,
      editedItem: {},
      headers: [
        { text: this.$t('lCover'), value: 'portada', align: 'left', sortable: false, width: 100 ,class: "headerTableColor"},
        { text: this.$t('lPublicationDate'), value: 'fechaPublicacion', sortable: false, align: 'left', width: 100,class: "headerTableColor" },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, filterable: true, cellClass: 'text-truncate truncate-config', width: 100,class: "headerTableColor" },
        { text: this.$t('lUrl'), value: 'url', sortable: false, align: 'left', cellClass: 'text-truncate truncate-config', width: 100,class: "headerTableColor" },
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' ,class: "headerTableColor" }
      ],
      rules: validations,
      search: '',
      videos: []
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

          return !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p))

        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  methods: {
    filterSearchFunction(search) {
      this.search = search
    },
    getVideos () {
      const originView = 'cmVideos'

      comunicacionService.getVideos(originView)
        .then((response) => {
          this.videos = response.data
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
      this.editedItem.portada = false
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
      mostrarSolicitudConfirmarOperacion('question', this.$t('tDeleteItem'), this.$t('lDeleteVideo'),
          this.$t('bCancel'), this.$t('bDelete')).then((result) => {
        if (result.isConfirmed) {
          this.deleteVideo(item)
        }
      })
      this.$refs.form.reset()
    },
    newVideo (editedItem) {
      comunicacionService.newVideo(editedItem)
        .then(() => {
          this.getVideos()
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    updateVideo (editedItem) {
      comunicacionService.updateVideo(editedItem)
        .then(() => {
          this.getVideos()
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    deleteVideo (item) {
      const idVideo = item.idVideo

      comunicacionService.deleteVideo(idVideo)
        .then(() => {
          this.getVideos()
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lDeleteAlert'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      this.$refs.form.reset()
    }
  },
  mounted () {
    this.getVideos()
  }
}
</script>

<style scoped>

</style>
