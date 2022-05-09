<template>
<div>
  <div class="mt-5 ml-5" v-if=this.pageTitle>
      <h2>{{ this.pageTitle }}</h2>
  </div>
  <v-card  class="ma-5" elevation="4" tile>
    <v-card-title>
      <v-text-field v-model="search" append-icon="mdi-magnify" :label="$t('lVideoFilter')"
                    outlined hide-details class="text-field-class mr-6">
      </v-text-field>
      <v-spacer></v-spacer>
      <v-spacer></v-spacer>
      <v-btn right color="primary" @click="editItem(defaultCoverValue)">
        {{ $t('bAdd') }}
      </v-btn>
    </v-card-title>
    <v-data-table :headers="headers"
    :items="videos" :search="search"
    :loading="this.videos.length === 0" :footer-props="footerProps"
    sort-by="fechaPublicacion" sort-desc>
      <template v-slot:[`item.portada`]="{ item }">
        <span>
           <v-icon color="green" v-if="item.portada === true">
             mdi-check-circle-outline
           </v-icon>
        </span>
      </template>
      <template v-slot:[`item.fechaPublicacion`]="{ item }">
          <span v-if="item.fechaPublicacion != null">{{ item.fechaPublicacion.split('-').reverse().join('-') }}</span>
      </template>
      <template v-slot:[`item.nombre`]="{ item }">
        <v-tooltip max-width="50%" top>
          <template v-slot:activator="{ on, attrs }">
          <p v-bind="attrs" v-on="on">{{ item.nombre }}</p>
          </template>
          <span top v-if="item.descripcion !=null">{{ item.descripcion }}</span>
          <span top v-else>{{ $t('lNoVideoDescription')}}</span>
        </v-tooltip>
      </template>
      <template v-slot:[`item.actions`]="{ item }">
        <v-tooltip top>
          <template v-slot:activator="{ on, attrs }">
            <v-icon color="primary" v-bind="attrs" class="mr-2" v-on="on" @click="editItem(item)">mdi-pencil</v-icon>
          </template>
          <span>{{ $t('ttEdit') }}</span>
        </v-tooltip>
        <v-tooltip top>
          <template v-slot:activator="{ on, attrs }">
            <v-icon color="error" v-bind="attrs" class="mr-2" v-on="on" @click="deleteItem(item)">mdi-delete</v-icon>
          </template>
          <span>{{ $t('ttDelete') }}</span>
        </v-tooltip>
      </template>
      <template v-slot:top>
        <v-dialog v-model="dialogEdit" persistent max-width="45%">
          <v-form ref="form">
            <v-card tile>
              <v-card-title>
                <h2>{{ itemDialogTitle }}</h2>
              </v-card-title>
              <v-card-text>
                <v-container>
                  <v-row>
                    <v-col cols="12" sm="4">
                      <v-menu class="px-4 ma-4" v-model="modalDate"
                              ref="dialogFecha" :close-on-content-click="false"
                              transition="scale-transition" offset-y max-width="290px" min-width="auto">
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field outlined
                                        class="text-field-class mt-2" append-icon="mdi-calendar"
                                        v-model="editedItem.fechaPublicacion"  :placeholder="$t('lRequiredPlaceholder')"
                                        readonly :label="$t('lPublicationDate')"
                                        v-bind="attrs" v-on="on" :rules="[rules.required]">
                          </v-text-field>
                        </template>
                        <v-date-picker v-model="editedItem.fechaPublicacion"
                                       locale="es-ES" :first-day-of-week="1" class="mt-4"
                                       show-current @input="modalDate = false">
                        </v-date-picker>
                      </v-menu>
                    </v-col>
                    <v-col cols="12" sm="5" align-self="center">
                      <v-text-field
                          v-model="editedItem.nombre"
                          :rules="[rules.required,rules.notEmptyText]"
                          :label="$t('lName')"
                          outlined
                          class="text-field-class"
                          readonly
                          clearable
                          :placeholder="$t('lRequiredPlaceholder')"
                      ></v-text-field>
                    </v-col>
                    <v-col cols="12" sm="3">
                      <v-checkbox class="mb-4 mt-0"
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
                          readonly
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
                          :rules="[(editedItem.portada === false) || rules.required ]"
                          :label="$t('lDescription')"
                          :counter="600"
                          rows="1"
                        ></v-textarea>
                      </v-col>
                  </v-row>
                </v-container>
              </v-card-text>

              <v-card-actions class="pb-4 justify-end" >
                  <v-btn color="secondary" @click="dialogEdit = false; $refs.form.reset()">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
              </v-card-actions>
            </v-card>
          </v-form>
        </v-dialog>
      </template>

      <template v-slot:[`footer.page-text`]="props">
        {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
      </template>
    </v-data-table>
  </v-card>
</div>
</template>

<script>
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js'
import validations from '@/mixins/validations'
import {gestionarErrores, gestionarAvisos,mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";

export default {
  name: 'videos',
  data () {
    return {
      dialogEdit: false,
      defaultCoverValue: { portada: false },
      modalDate:false,
      editedIndex: -1,
      editedItem: {},
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      headers: [
        { text: this.$t('lCover'), value: 'portada', align: 'center', sortable: false, width: '5%' },
        { text: this.$t('lPublicationDate'), value: 'fechaPublicacion', sortable: false, align: 'center', width: '15%' },
        { text: this.$t('lName'), value: 'nombre', align: 'center', sortable: false, filterable: true, width: '30%' },
        { text: this.$t('lUrl'), value: 'url', sortable: false, align: 'center', width: '30%' },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '10%' }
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
    }
  },
  methods: {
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
    editItem (item) {
      this.editedIndex = this.videos.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEdit = true
    },
    deleteItem (item) {
      this.editedIndex = this.videos.indexOf(item)
      this.editedItem = Object.assign({}, item)
      mostrarSolicitudConfirmarOperacion('question', this.$t('tDeleteItem'), this.$t('lDeleteVideo'),
          this.$t('bCancel').toUpperCase(), this.$t('bDelete').toUpperCase()).then((result) => {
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
