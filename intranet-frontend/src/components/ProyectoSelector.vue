<template>
  <v-dialog
      v-model="dialogProyectoSelector"
      persistent
      max-width="800px"
      hide-overlay
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <div class="mt-5 pl-5" v-if=this.pageTitle>
          <h1>{{this.pageTitle}}</h1>
        </div>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>
        <!-- Tabla -->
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
        >
          <!-- footer de la tabla-->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
        <v-card-actions>
          <v-spacer></v-spacer>
          <v-btn
              color="secondary"
              @click="cancel"
          >
            {{ $t('bCancel') }}
          </v-btn>
          <v-btn
              color="primary"
              @click="save"
          >
            {{ $t('bSave') }}
          </v-btn>
          <v-spacer></v-spacer>
        </v-card-actions>
      </v-card>
    </div>
  </v-dialog>
</template>
<script>
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
import {empleadosService} from '@/services/mantenimiento/empleados.service.js'
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name:'proyectoSelector',
  props: {
    dialogProyectoSelector: {
      type: Boolean,
      default: false
    },
    proyectoSelected: null,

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

      elements: [],
      proyectos: [{}],
      selectedProyecto: [],
      defaultProyecto: [{}],
      emptySelection: [{}],
      search: '',
      filterActive: true,

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lCode'), value: 'idProyecto', align: 'start', sortable: true, filterable: true, width: '15%'  },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '12%' },
       // { text: this.$t('lCodeFather'), value: 'proyectoPadre.idProyecto', align: 'start', sortable: true, filterable: true, width: '18%' },
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lState'), value: 'estadoProyecto.nombre', align: 'start', sortable: true, filterable: true, width: '20%' },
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

    cancel(){
      this.$emit('cancel')
      this.selectedProyecto = this.emptySelection
    },
    save(){
      this.$emit('save', this.selectedProyecto)
      // this.selectedProyecto = this.emptySelection
    },
    checkView(){
      if(this.$route.name === 'consultaVacacionesRT') {
        if(this.esAdmin){
          this.retrieveProyectos()
        }else
          if(this.esRT){
          this.retrieveProyectosByRT()
        }
      }else
        this.retrieveProyectos()
    },
    getUserLogged(){
      empleadosService.getUserLoggedIn().then((response) => {
        this.usserLoggedIn=response.data
        this.rolesEmployee=response.data.roles
        this.idCiaUsserLoggedIn=response.data.idCiaEmpleado
        console.log(this.idCiaUsserLoggedIn)
        this.checkRolUser()
        this.checkView()
      })
    },
    checkRolUser(){
      for (let i =0; i<this.rolesEmployee.length; i++){
        if(this.rolesEmployee[i].idRol===1){ //rol de admin
          this.esAdmin=true
        }else if(this.rolesEmployee[i].idRol===5){ //rol de RT
          this.esRT=true
        }
      }
    },
  },

  computed: {
    pageTitle () {
      return this.$t('tSelectProject')
    },
  },
  watch: {
    proyectoSelected: function(){
      this.selectedProyecto = this.proyectoSelected
    },
  },
  mounted () {
    this.selectedProyecto = this.proyectoSelected
    this.getUserLogged()
  }
}
</script>
