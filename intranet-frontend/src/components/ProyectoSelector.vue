<template>
  <v-dialog
      v-model="dialogProyectoSelector"
      persistent
      max-width="1000px"
      overlay-opacity="0"
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <div class="mt-5 pl-5" v-if=this.pageTitleFinal>
          <h2>{{ this.pageTitleFinal }}</h2>
        </div>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              outlined
              class="text-field-class mr-6"
              v-model="search"
              append-icon="mdi-magnify"
              :label="$t('lFilterProjects')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>
        <!-- Tabla -->
        <v-container>
          <v-layout style="max-height: 55vh"> <!--vh is equivalent to %-->
            <v-flex style="overflow: auto">
        <v-data-table
            v-model="selectedProyecto"
            :headers="headers"
            :items="elements"
            :loading="this.elements.length === 0"
            :single-select="singleSelection"
            show-select
            class="elevation-1"
            :search="search"
            :footer-props="footerProps"
            item-key="idProyecto"
            return-object
            style="margin: 5px"
        >
          <template slot="item.fechaInicio" slot-scope="{ item }">
              {{ (item.fechaInicio).split('-').reverse().join('-') }}
          </template>
          <template v-if="item.fechaFin !== null" slot="item.fechaFin" slot-scope="{ item }">
            {{ (item.fechaFin).split('-').reverse().join('-') }}
          </template>
          <!-- footer de la tabla-->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
            </v-flex>
          </v-layout>
        </v-container>
        <v-card-actions>
          <v-spacer></v-spacer>
          <v-btn color="secondary" @click="cancel">
            {{ $t('bCancel') }}
          </v-btn>
          <v-btn color="primary" @click="save">
            {{ $t('bSave') }}
          </v-btn>
        </v-card-actions>
      </v-card>
    </div>
  </v-dialog>
</template>
<script>
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name:'proyectoSelector',
  props: {
    dialogProyectoSelector: {
      type: Boolean,
      default: false
    },
    proyectoSelected: null,

    pageTitle:{
      type: String,
      default: null
    },
    proyectosList:{
      type: Array,
      default: null
    },
    // Multi-selection enable
    singleSelection: {
      type: Boolean,
      default: false
    },
  },
  data () {
    return {
      usserLoggedIn:{},
      idCiaUsserLoggedIn: null,
      proyectosIds: [],
      esRT: false,
      rolesEmployee:{},
      esAdmin: false,
      esRC: false,
      esDirector: false,
      esValidador: false,
      esManager: false,

      elements: [],
      proyectos: [{}],
      selectedProyecto: [],
      afterSelectionProyecto: [{}],
      emptySelection: [{}],
      search: '',
      filterActive: true,

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        {text: this.$t('lCode'), value: 'idProyecto', align: 'start', sortable: true, filterable: true},
        {text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true},
        // { text: this.$t('lCodeFather'), value: 'proyectoPadre.idProyecto', align: 'start', sortable: true, filterable: true, width: '18%' },
        {text: this.$t('lStartDate'), value: 'fechaInicio', align: 'start', sortable: true, filterable: true},
        {text: this.$t('lEndDate'), value: 'fechaFin', align: 'start', sortable: true, filterable: true},
        {text: this.$t('lState'), value: 'estadoProyecto', align: 'start', sortable: true, filterable: true},
      ],
    }
  },
  methods: {
    retrieveProyectos (){
      this.elements = []
      gestionProyectosService.getAllActiveProjects().then((response) => {
            this.elements = response.data
            // Paginacion
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    retrieveProyectosByRT (){
      this.elements = []
      gestionProyectosService.getProjectsByIdRT(this.usserLoggedIn.idCiaEmpleado).then((response) => {
        this.elements = response.data
      })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    retrieveProyectosByRC (){
      this.elements = []
      gestionProyectosService.getProjectsByIdRC(this.usserLoggedIn.idCiaEmpleado).then((response) => {
        this.elements = response.data
      })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    retrieveProyectosByValidador() {
      gestionProyectosService.getProjectsByIdValidador(this.usserLoggedIn.idCiaEmpleado)
          .then(response => {
            this.elements = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    retrieveProyectosByManager() {
      gestionProyectosService.getProjectsByIdManager(this.usserLoggedIn.idCiaEmpleado)
          .then(response => {
            this.elements = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    cancel() {
      this.$emit('cancel')
      this.selectedProyecto = this.afterSelectionProyecto
    },
    save() {
      this.$emit('save', this.selectedProyecto)
      this.afterSelectionProyecto = this.selectedProyecto
      this.selectedProyecto = this.emptySelection
    },
    checkView() {

      if (this.$route.name === 'consultaVacacionesRT' || this.$route.name === 'consultaPL') {
        if (this.esAdmin) {
          this.retrieveProyectos()
        } else if (this.esRT) {
          this.retrieveProyectosByRT()
        }
      } else if (this.$route.name === 'consultasProyectosResponsableComercialRentabilidad' || this.$route.name === 'consultaRC') {
        if (this.esAdmin) {
          this.retrieveProyectos()
        } else if (this.esRC) {
          this.retrieveProyectosByRC()
        }
      } else if (this.$route.name === 'consultaValidador') {
        if (this.esAdmin) {
          this.retrieveProyectos()
        } else if (this.esValidador) {
          this.retrieveProyectosByValidador()
        }
      } else if (this.$route.name === 'consultasProyectosResponsableTecnicoRentabilidad') {
        if (this.esRT) {
          this.retrieveProyectosByRT()
        }
      } else if (this.$route.name === 'consultaManager') {
        if (this.esManager) {
          this.retrieveProyectosByManager()
        }
      }else if (this.$route.name === 'consultasProyectosDirectorRentabilidad') {
        if (this.esDirector)
          this.elements = this.proyectosList
      }else{
        this.retrieveProyectos()
      }
        
    },
    getUserLogged(){
      let user = JSON.parse(this.$store.getters.user)
      this.usserLoggedIn = user
      this.rolesEmployee = user.roles
      this.idCiaUsserLoggedIn = user.idCiaEmpleado
      this.checkRolUser()
      this.checkView()
    },
    checkRolUser(){
      for (let i =0; i<this.rolesEmployee.length; i++){
        if(this.rolesEmployee[i].idRol===1){ //rol de admin
          this.esAdmin= true
        }else if(this.rolesEmployee[i].idRol===4){ //rol de Director
          this.esDirector= true
        }else if(this.rolesEmployee[i].idRol===5){ //rol de RT
          this.esRT= true
        }else if(this.rolesEmployee[i].idRol===7){ //rol de RC
          this.esRC = true
        } else if (this.rolesEmployee[i].idRol === 9) { //rol de Validador
          this.esValidador = true
        } else if (this.rolesEmployee[i].idRol === 6) { //rol de Manager
          this.esManager = true
        }
      }
    },
  },

  computed: {
    pageTitleFinal () {
      if (this.pageTitle == null){
        return this.$t('tSelectProject')
      }else {
        return this.pageTitle
      }
    },
  },
  watch: {
    proyectoSelected: function(){
      this.selectedProyecto = this.proyectoSelected
    },
    proyectosList: function (){
      this.elements = this.proyectosList
    }
  },
  mounted() {
    // this.selectedProyecto = this.proyectoSelected
    // if (this.proyectosList == null) {
    //   this.retrieveProyectos()
    // } else {
    //   this.elements = this.proyectosList
    // }
    if(this.proyectosList != null)
      this.elements = this.proyectosList
    this.getUserLogged()
  }
}
</script>
