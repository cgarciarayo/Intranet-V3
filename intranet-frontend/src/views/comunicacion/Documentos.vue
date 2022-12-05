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
                          :search="search"
                          :filter-search-function="filterSearchFunction"
                          :flag-search="true"
                          :add-function="addItem">
    </componente-cabecera>
    <v-dialog v-model="dialogEdit" @click:outside="close" persistent max-width="500px">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-10">
          <v-row class="pb-4"><h3 class="ml-3">{{ itemDialogTitle }}</h3></v-row>
          <v-row justify="space-between">
            <!-- <v-col cols="12" md="6" sm="6">
              <v-autocomplete outlined :rules="[rules.requiredNumeric]" class="text-field-class v-selector-class"
                              v-model="editedItem.idOficina" :items="offices"
                              :item-text="item => item.nombre" item-value="idOficina"
                              :label="$t('lOffice')" append-icon="mdi-office-building-marker-outline">
              </v-autocomplete>
             </v-col> -->
            <!-- <v-col cols="12" md="6" sm="6">
              <v-menu  v-model="modalDate"
                        :close-on-content-click="true"
                        :nudge-right="40"
                        transition="scale-transition"
                        offset-y
                        min-width="auto" >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field outlined class="text-field-class"
                                hide-details
                                append-icon="event"
                                @click:append="on.click"
                                readonly
                                v-bind="attrs"
                                v-on="on"
                                :placeholder="$t('lRequiredPlaceholder')"
                                :value="setSeparatorToDatePickerDays(editedItem.fechaPublicacion)"
                                :rules="[rules.required]"
                                :label="$t('lPublicationDate')">
                  </v-text-field>
                </template>
                <v-date-picker v-model="editedItem.fechaPublicacion"
                                locale="es-ES"
                                @input="$refs.dialogFecha.save(editedItem.fechaPublicacion)">
                </v-date-picker>
              </v-menu>
            </v-col> -->
          </v-row>
          <v-row>
            <v-col>
              <v-text-field
                  outlined
                  class="text-field-class"
                  clearable
                  append-icon="mdi-file-document-outline"
                  v-model="editedItem.nombre"
                  :rules="[rules.required,rules.notEmptyText,rules.alphanumericPlus]"
                  :label="$t('lName')"
                  :placeholder="$t('lRequiredPlaceholder')"
              ></v-text-field>
            </v-col>
          </v-row>
          <v-row>
            <v-col>
              <v-text-field
                  outlined
                  class="text-field-class"
                  clearable
                  append-icon="mdi-web"
                  v-model="editedItem.url"
                  :rules="[rules.required,rules.notEmptyText,rules.web]"
                  :label="$t('lUrl')"
                  :placeholder="$t('lRequiredPlaceholder')"
              ></v-text-field>
            </v-col>
          </v-row>
          <v-row class="justify-start">

              <v-btn class="mr-5 ml-3" color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="close">{{ $t('bCancel') }}</v-btn>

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
import { oficinasService } from '@/services/oficinas/oficinas.service'
import validations from '@/mixins/validations'
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

const originView = 'cmDocumentos'

export default {
  name: 'documents',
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

      dialogEdit: false,
      modalDate: '',
      fechaPublicacion: null,
      documents: [],
      editedIndex: -1,
      editedItem: {
        idDocumento: -1,
        nombre: '',
        idCiaUsuarioAlta: '',
      },
      defaultItem:{
        idDocumento: -1,
        nombre: '',
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: '',
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', sortable: true, cellClass: 'text-truncate truncate-config', width: 100, align:'left',class: "headerTableColor"/* TODO REVISAR , width: '15%' */},
        { text: this.$t('lOffice'), value: 'oficinas.nombre', align: 'left', sortable: true, width: 100 ,class: "headerTableColor"},
        { text: this.$t('lPublicationDate'), value: 'fechaPublicacion', align: 'left', sortable: true,width: 100,class: "headerTableColor" },
        { text: this.$t('lModificationDate'), value: 'fechaModi', align: 'left', sortable: false,width: 100 ,class: "headerTableColor"},
        { text: this.$t('lUrl'), value: 'url', sortable: false, cellClass: 'text-truncate truncate-config', width: 100, align:'left',class: "headerTableColor"/* TODO REVISAR , width: '10%',align:'left'*/},
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%',class: "headerTableColor"}
      ],
      rules: validations,
      offices: [],
      search: '',
      user: '',
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewDocument') : this.$t('tEditDocument')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.documents.filter((element) => {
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
    getDocuments () {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      comunicacionService.getDocuments(originView)
        .then((response) => {
          this.dialogLoadSpinner = false
          this.documents = response.data
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"], false, false)
          );
        });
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
    actionSelection () {
        if (this.editedItem.idDocumento === -1) {
          this.newDocument(this.editedItem)
        } else {
          this.updateDocument(this.editedItem)
        }
    },
    addItem () {
      this.editItem(this.editedItem)
    },
    editItem (item) {
      this.editedIndex = this.documents.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEdit = true
    },
    deleteItem (item) {
      this.editedIndex = this.documents.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.gestionAvisos('question',this.$t('tDeleteItem'),this.$t('lDeleteDocument'),
          true, true)
          this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed) {
                  this.deleteItemConfirm()
                } else if (result.isDismissed) {
                  this.closeDelete()
                }
              })
    },
    newDocument () {
      this.editedItem.fechaPublicacion= new Date()
      this.editedItem.idOficina = this.user.oficina.idOficina
      console.log(this.editedItem.idOficina )
      
      comunicacionService.newDocument(this.editedItem)
        .then(() => {
          this.getDocuments()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
        })
        .catch(() => {
          this.gestionAvisos('error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    updateDocument () {
      comunicacionService.updateDocument(this.editedItem)
        .then(() => {
          this.getDocuments()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
        })
        .catch(() => {
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    deleteDocument () {
      comunicacionService.deleteDocument(this.editedItem.idDocumento)
        .then(() => {
          this.getDocuments()
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lDeleteAlert'), false, false)
        })
        .catch(() => {
          this.gestionAvisos( 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    close () {
      this.dialogEdit = false
      this.editedItem = Object.assign({}, this.defaultItem)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultItem)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteDocument()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.actionSelection()
        this.close()
      }
    },
    validate () {
      return this.$refs.form.validate()
    },
    clearValidations () {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
    },
  },
  mounted () {
    this.getDocuments()
    this.getAllOffices()
    this.user = JSON.parse(this.$store.getters.user)
  
  }
}
</script>

<style scoped>

</style>
