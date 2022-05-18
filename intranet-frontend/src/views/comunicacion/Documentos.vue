<template>
  <div>
    <div class="mt-5 ml-5" v-if=this.pageTitle>
        <h2>{{this.pageTitle}}</h2>
    </div>
    <v-card class="ma-5" elevation="4" tile>
      <v-card-title>
        <v-text-field v-model="search" append-icon="mdi-magnify" :label="$t('lFilter')"
                      outlined hide-details class="text-field-class mr-6">
        </v-text-field>
        <v-spacer></v-spacer>
        <v-spacer></v-spacer>
        <v-btn right color="primary" @click="editItem(defaultIdOffice)">
          {{ $t('bAdd') }}
        </v-btn>
      </v-card-title>
      <v-data-table :headers="headers" :items="documents"
      :items-per-page="10" :search="search"
      :loading="this.documents.length === 0" :footer-props="footerProps"
      sort-by="fechaPublicacion" sort-desc>
          <template v-slot:[`item.fechaModi`]="{ item }">
            <span v-if="item.fechaModi != null">{{new Date(item.fechaModi).toLocaleString()}}</span>
          </template>
          <template v-slot:[`item.fechaPublicacion`]="{ item }">
            <span v-if="item.fechaPublicacion != null">{{ item.fechaPublicacion.split('-').reverse().join('/') }}</span>
          </template>
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon color="primary" v-bind="attrs" class="mr-2" v-on="on" @click="editItem(item)">
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('ttEdit') }}</span>
            </v-tooltip>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon color="error" v-bind="attrs" class="mr-2" v-on="on" @click="deleteItem(item)">
                  mdi-delete
                </v-icon>
              </template>
              <span>{{ $t('ttDelete') }}</span>
            </v-tooltip>
          </template>

          <template v-slot:top>
            <v-dialog v-model="dialogEdit" persistent max-width="45%">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{ itemDialogTitle }}</span>
                  </v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row>
                        <v-col cols="auto">
                          <v-autocomplete outlined   class="text-field-class v-selector-class"
                            v-model="editedItem.idOficina" :items="offices"
                            :item-text="item => item.nombre" item-value="idOficina"
                            :label="$t('lOffice')" append-icon="mdi-office-building-marker-outline">
                          </v-autocomplete>
                        </v-col>
                        <v-col cols="auto">
                          <v-menu
                              v-model="modalInit"
                              :close-on-content-click="false"
                              :nudge-right="40"
                              transition="scale-transition"
                              offset-y
                              min-width="auto"
                          >
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field
                                  outlined
                                  class="text-field-class"
                                  hide-details
                                  append-icon="event"
                                  readonly
                                  v-bind="attrs"
                                  v-on="on"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  v-model="editedItem.fechaPublicacion"
                                  :rules="[rules.required]"
                                  :label="$t('lPublicationDate')">
                              </v-text-field>
                            </template>
                            <v-date-picker
                                v-model="fechaPublicacion"
                                locale="es-ES"
                                @input="dateSelection(fechaPublicacion)"
                                :first-day-of-week="1"
                            >
                            </v-date-picker>
                          </v-menu>
                        </v-col>
                        <v-col cols="auto">
                          <v-text-field
                              outlined
                              class="text-field-class  "
                              clearable
                              v-model="editedItem.nombre"
                              :rules="[rules.required,rules.notEmptyText]"
                              :label="$t('lName')"
                              :placeholder="$t('lRequiredPlaceholder')"
                          ></v-text-field>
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
                    </v-container>
                  </v-card-text>
                  <v-card-actions class="pb-4">
                    <v-spacer></v-spacer>
                      <v-btn color="secondary" @click="dialogEdit = false; $refs.form.reset()">{{ $t('bCancel') }}</v-btn>
                      <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
                    <v-spacer></v-spacer>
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
import { oficinasService } from '@/services/oficinas/oficinas.service'
import validations from '@/mixins/validations'
import {gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos } from "@/mixins/gestionAvisos";

const originView = 'cmDocumentos'

export default {
  name: 'documents',
  data () {
    return {
      defaultIdOffice: { idOficina: 0 },
      dialogEdit: false,
      modalInit: false,
      fechaPublicacion: null,
      documents: [],
      editedIndex: -1,
      editedItem: {},
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', sortable: false },
        { text: this.$t('lOffice'), value: 'oficinas.nombre', align: 'center', sortable: false },
        { text: this.$t('lPublicationDate'), value: 'fechaPublicacion', align: 'center', sortable: false },
        { text: this.$t('lModificationDate'), value: 'fechaModi', align: 'center', sortable: false },
        { text: this.$t('lUrl'), value: 'url', sortable: false },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%'}
      ],
      rules: validations,
      offices: [],
      search: ''
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewDocument') : this.$t('tEditDocument')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  methods: {
    getDocuments () {

      comunicacionService.getDocuments(originView)
        .then((response) => {
          this.documents = response.data
        })
    },
    getAllOffices() {
      oficinasService.getAllOffices(originView)
          .then((response) => {
            this.offices = response.data
          })
    },
    parseDate (date) {
      if (!date) return null
      const [month, day, year] = date.split('/')
      return `${year}-${month.padStart(2, '0')}-${day.padStart(2, '0')}`
    },
    actionSelection (editedItem) {
      if (this.$refs.form.validate()) {
        this.dialogEdit = false

        if (editedItem.idDocumento != null) {
          this.updateDocument(editedItem)
        } else {
          this.newDocument(editedItem)
        }
        this.$refs.form.reset()
      }
    },
    editItem (item) {
      this.editedIndex = this.documents.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEdit = true
    },
    deleteItem (item) {
      this.editedIndex = this.documents.indexOf(item)
      this.editedItem = Object.assign({}, item)
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteItem'),this.$t('lDeleteDocument'),
          this.$t('bCancel').toUpperCase(), this.$t('bDelete').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.deleteDocument(item)
        }
      })
      this.$refs.form.reset()
    },
    newDocument (editedItem) {
      comunicacionService.newDocument(editedItem)
        .then(() => {
          this.getDocuments()
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'))
        })
        .catch(() => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    updateDocument (editedItem) {
      comunicacionService.updateDocument(editedItem)
        .then(() => {
          this.getDocuments()
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
        })
        .catch(() => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    deleteDocument (item) {
      const idDocumento = item.idDocumento

      comunicacionService.deleteDocument(idDocumento)
        .then(() => {
          this.getDocuments()
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lDeleteAlert'))
        })
        .catch(() => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      this.$refs.form.reset()
    },
    dateSelection(fechaPublicacion){
      this.modalInit = false
      this.editedItem.fechaPublicacion = fechaPublicacion
    },

  },
  mounted () {
    this.getDocuments()
    this.getAllOffices()
  }
}
</script>

<style scoped>

</style>
