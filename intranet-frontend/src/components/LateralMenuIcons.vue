<template>
  <!-- User's options -->
  <v-list>
    <!-- Menu mi espacio -->
    <v-list-group style="color:white" group no-action>
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-trello</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.personalSpace.title") }}</v-list-item-title>
      </template>
      <!-- IAs -->
      <v-list-item-group >
        <v-list-group style="color:white" sub-group no-action>
          <template v-slot:activator>
            <v-list-item-title style="color:white">{{ $t("menu.personalSpace.menuIA.title") }}</v-list-item-title>
          </template>
        <v-list-item link :to="{ name: 'semanalIA' }">
          <v-list-item-title style="color:white">{{ $t("menu.personalSpace.menuIA.IA") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'iasPasadas' }">
          <v-list-item-title style="color:white">{{ $t("menu.personalSpace.menuIA.IAPass") }}</v-list-item-title>
        </v-list-item>
        </v-list-group>
      </v-list-item-group>
      <!-- Consultas-->
      <v-list-item-group>
        <v-list-group style="color:white" sub-group no-action>
          <template v-slot:activator>
            <v-list-item-title style="color:white">{{ $t("menu.personalSpace.consults.title") }}</v-list-item-title>
          </template>
          <v-list-item link :to="{ name: 'consultaEmpleado' }">
            <v-list-item-title style="color:white">{{ $t("menu.personalSpace.consults.IAs") }}</v-list-item-title>
          </v-list-item>
        </v-list-group>
      </v-list-item-group>
      <!-- Solicitud de vacaciones-->
      <v-list-item link :to="{ name: 'solicitudVacacionesEmpleado' }">
            <v-list-item-title style="color:white">{{ $t("menu.personalSpace.holidays") }}</v-list-item-title>
      </v-list-item>
      <!--Cambio de cuenta bancaria-->
      <v-list-item link :to="{ name: 'modificacionCuentaBancaria' }">
        <v-list-item-title style="color:white">{{ $t("menu.personalSpace.changeBankAccount") }}</v-list-item-title>
      </v-list-item>
      <!-- Cambio de domicilio-->
      <v-list-item link :to="{ name: 'modificacionDomicilio' }">
        <v-list-item-title style="color:white">{{ $t("menu.personalSpace.changeAddress") }}</v-list-item-title>
      </v-list-item>
    </v-list-group>


    <!-- Menu Herramientas -->
    <v-list-group style="color:white" group no-action>
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-tools</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.tools.title") }}</v-list-item-title>
      </template>
    </v-list-group>
    <!-- Mantenme informado -->
    <v-list-group style="color:white" group no-action>
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-text-box</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.news.title") }}</v-list-item-title>
      </template>
    </v-list-group>
    <!-- Recursos humanos -->
    <v-list-group style="color:white" group no-action>
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-account-multiple-outline</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.rrhh.title") }}</v-list-item-title>
      </template>
    </v-list-group>
    <!-- Sistemas -->
    <v-list-group style="color:white" group no-action>
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-code-not-equal</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.system.title") }}</v-list-item-title>
      </template>
    </v-list-group>


  <!-- COMUNIDAD FUTURE -->
    <v-list-item style="color:white" group no-action>
      <div>
        <v-list-item-icon ><v-icon class="pt-5 ml-7 mb-0" v-if="mini" color="white">mdi-circle-small</v-icon></v-list-item-icon>
        <v-list-item-title class="pt-0 mb-5" v-if="!mini" style="color:white">{{ $t("menu.dividers.communityFuture") }}</v-list-item-title>
      </div>  
    </v-list-item>
    <template v-slot:activator>
      <v-list-item-icon><v-icon color="primary">mdi-circle</v-icon></v-list-item-icon>
      <v-list-item-title style="color:white">{{ $t("menu.dividers.communityFuture") }}</v-list-item-title>
    </template>
    <v-list-item-group>
      <!-- Teambuilding -->
      <v-list-group style="color:white" group no-action>
        <template v-slot:activator>
          <v-list-item-icon><v-icon color="primary">mdi-puzzle-outline</v-icon></v-list-item-icon>
          <v-list-item-title style="color:white">{{ $t("menu.dividers.teamBuilding") }}</v-list-item-title>
        </template>
      </v-list-group>
      <!-- RSC -->
      <v-list-group style="color:white" group no-action>
        <template v-slot:activator>
          <v-list-item-icon><v-icon color="primary">mdi-earth</v-icon></v-list-item-icon>
          <v-list-item-title style="color:white">{{ $t("menu.dividers.rsc") }}</v-list-item-title>
        </template>
      </v-list-group>
      <!-- Innovación -->
      <v-list-group style="color:white" group no-action>
        <template v-slot:activator>
          <v-list-item-icon><v-icon color="primary">mdi-flask-outline</v-icon></v-list-item-icon>
          <v-list-item-title style="color:white">{{ $t("menu.dividers.innovation") }}</v-list-item-title>
        </template>
      </v-list-group>
      <!-- Comunicación -->
      <v-list-group style="color:white" group no-action v-if="isComunicacion">
        <template v-slot:activator>
          <v-list-item-icon><v-icon color="primary">mdi-wechat</v-icon></v-list-item-icon>
          <v-list-item-title style="color:white">{{ $t("menu.dividers.communication") }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'videos' }">
          <v-list-item-title style="color:white">{{  $t("menu.dividers.video") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'documentos' }">
          <v-list-item-title style="color:white">{{$t("menu.dividers.documents") }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
      <!-- Eventos -->
      <v-list-group style="color:white" group no-action>
        <template v-slot:activator>
          <v-list-item-icon><v-icon color="primary">mdi-volume-medium</v-icon></v-list-item-icon>
          <v-list-item-title style="color:white">{{ $t("menu.dividers.event") }}</v-list-item-title>
        </template>
      </v-list-group>
      <!-- Fromacion -->
      <v-list-group style="color:white" group no-action>
        <template v-slot:activator>
          <v-list-item-icon><v-icon color="primary">mdi-pencil-box-multiple-outline</v-icon></v-list-item-icon>
          <v-list-item-title style="color:white">{{ $t("menu.dividers.training") }}</v-list-item-title>
        </template>
      </v-list-group>
    </v-list-item-group>


    <!-- OTROS -->
    <v-list-item style="color:white" group no-action>
      <div>
        <v-list-item-icon><v-icon class="pt-5 ml-7 mb-0" v-if="mini" color="white">mdi-circle-small</v-icon></v-list-item-icon>
        <v-list-item-title class="pt-0 mb-5" v-if="!mini" style="color:white">{{ $t("menu.others.title") }}</v-list-item-title>
      </div>  
    </v-list-item>
    <!-- Preguntas -NO TIENE FUNCIONALIDAD POR AHORA -->
    <v-list-item link>
      <v-list-item-icon><v-icon color="primary">mdi-help-circle-outline</v-icon></v-list-item-icon>
      <v-list-item-title style="color:white">{{  $t("menu.others.questions") }}</v-list-item-title>
    </v-list-item>
    <!-- Project Leader -->
    <v-list-group style="color:white" group no-action v-if="isPL">
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-lightning-bolt-circle</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.others.projectLeader.title") }}</v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'proyectos' }">
        <v-list-item-title style="color:white">{{  $t("menu.others.projectLeader.projects") }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionIAs' }">
        <v-list-item-title style="color:white">{{  $t("menu.others.projectLeader.IaValidation") }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacaciones' }">
        <v-list-item-title style="color:white">{{$t("menu.others.projectLeader.holidaysValidator") }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{$t("menu.others.projectLeader.consults.title") }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaPL' }">
          <v-list-item-title style="color:white">{{$t("menu.others.projectLeader.consults.IAs") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultaVacacionesRT' }">
          <v-list-item-title style="color:white">{{$t("menu.others.projectLeader.consults.holidays") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasProyectosResponsableTecnicoRentabilidad' }">
          <v-list-item-title style="color:white">{{$t("menu.others.projectLeader.consults.projects") }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Espacio Validadores -->
    <v-list-group style="color:white" group no-action v-if="isValidator">
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-beaker-check-outline</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.others.validatorsSpace.title") }}</v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'consultaValidador' }">
        <v-list-item-title style="color:white">{{  $t("menu.others.validatorsSpace.IAs") }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacaciones' }">
        <v-list-item-title style="color:white">{{ $t("menu.others.validatorsSpace.holidays") }}</v-list-item-title>
      </v-list-item>
    </v-list-group>
    <!-- Responsable comercial -->
    <v-list-group style="color:white" group no-action  v-if="isRC">
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-briefcase-variant</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.others.comercialResponsable.title") }}</v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'consultasProyectosResponsableComercialRentabilidad' }">
        <v-list-item-title style="color:white">{{  $t("menu.others.comercialResponsable.consults.costEffectiveness") }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'consultaRC' }">
        <v-list-item-title style="color:white">{{ $t("menu.personalSpace.consults.comercialResponsable") }}</v-list-item-title>
      </v-list-item>
    </v-list-group>
    <!-- Managers -->
    <v-list-group style="color:white" group no-action>
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-account-voice</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.others.managers.title") }}</v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'consultaEstadoValidacion' }">
        <v-list-item-title style="color:white">{{  $t("menu.others.managers.IAs") }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacacionesManager' }">
        <v-list-item-title style="color:white">{{  $t("menu.others.managers.validation") }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{$t("menu.others.managers.consults.title") }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaManager' }">
          <v-list-item-title style="color:white">{{$t("menu.others.managers.consults.IAs") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasVacacionesManager' }">
          <v-list-item-title style="color:white">{{$t("menu.others.managers.consults.holidays") }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
      <v-list-item link :to="{ name: 'sobreesfuerzo' }">
        <v-list-item-title style="color:white">{{$t("menu.others.managers.overexertion") }}</v-list-item-title>
      </v-list-item>
    </v-list-group>
    <!-- Directores -->
    <v-list-group style="color:white" group no-action v-if="isDirector">
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-account-tie</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.others.directors.title") }}</v-list-item-title>
      </template>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{$t("menu.others.directors.consults.title") }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaDirector' }">
          <v-list-item-title style="color:white">{{ $t("menu.personalSpace.consults.director") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultaVacacionesDirector' }">
          <v-list-item-title style="color:white">{{$t("menu.others.directors.consults.holidays") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasProyectosDirectorRentabilidad' }">
          <v-list-item-title style="color:white">{{$t("menu.others.directors.consults.costEffectiveness") }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- RRHH y Administracion -->
    <v-list-group style="color:white" group no-action v-if="isAdminQA || isAdmin">
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-account-group-outline</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.others.administrationRrhh.title") }}</v-list-item-title>
      </template>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.menuIAs.title") }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'administracion' }">
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.menuIAs.week") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'largoPlazo' }">
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.menuIAs.longTerm") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultaEstado' }">
          <v-list-item-title style="color:white">Consulta Estado IAs</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'informeProductividad' }">
          <v-list-item-title style="color:white">Informe Productividad</v-list-item-title>
        </v-list-item>
      </v-list-group>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.signing.title") }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'fichajes' }">
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.signing.signing") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'horasTotales' }">
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.signing.totalHours") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'desgloseMensual' }">
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.signing.mensual") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'tarjetas' }">
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.signing.tarjets") }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
      <v-list-item link :to="{ name: 'SolicitudVacacionesAdmin' }">
        <v-list-item-title style="color:white">{{  $t("menu.others.administrationRrhh.validationHollidays") }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacacionesRRHH' }">
        <v-list-item-title style="color:white">{{  $t("menu.others.administrationRrhh.holidays") }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.consults.title") }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaAdmin' }">
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.consults.IAs") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultaVacacionesAdmin' }">
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.consults.holidays") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasProyectosAdminRentabilidad' }">
          <v-list-item-title style="color:white">{{$t("menu.others.administrationRrhh.consults.projects") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasVacacionesPasadas' }">
          <v-list-item-title style="color:white">Consulta Vacaciones Pasadas</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultaRentabilidad' }">
          <v-list-item-title style="color:white">Consulta Rentabilidad</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasProyectosCalidad' }">
          <v-list-item-title style="color:white">Consulta Calidad proyectos</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
      <!-- Mantenimiento -->
    <v-list-group style="color:white" group no-action  v-if="isAdmin || isAdminQA">
      <template v-slot:activator>
        <v-list-item-icon><v-icon color="primary">mdi-traffic-cone</v-icon></v-list-item-icon>
        <v-list-item-title style="color:white">{{ $t("menu.others.maintance") }}</v-list-item-title>
      </template>
      <v-list-item-group>
        <v-list-item v-for="submenu in maintenanceMenu" :key="submenu.title" link :to="{name: $t(submenu.link)}" >
        <v-list-item-title style="color:white">{{ submenu.title }}</v-list-item-title>
        </v-list-item>
      </v-list-item-group>
    </v-list-group>
    <v-list-item>
      <v-list-item-icon><v-icon color="primary">mdi-logout</v-icon></v-list-item-icon>
      <v-list-item-title style="color:white">{{ $t("menu.logOut") }}</v-list-item-title>
    </v-list-item>
    <v-divider style="color:white" inset dark></v-divider>
  </v-list>
</template>

<script>


export default {
  props:{
    menu:{type: Array, required: true},
    mini: { type: Boolean },
    user:{type:Array, required: true}
  },
  data () {
    return {
      maintenanceMenu:[],
      isAdmin:false,
      isValidator:false,
      isRC:false,
      isComunicacion:false,
      isAdminQA:false,
      isDirector:false,
      isPL: false
    }
  },
  computed:{
    maintenanceMenuCreated(){
      return this.getMaintenanceMenuInitial()
    },
    getRolesMenu(){
      return this.getRoles()
    }
  },
  methods: {
    /**
     * Sale de la sesión del usuario
     */
    toHome () {
      this.$router.push('/intranet/inicio')
    },
    getRoles () {
     for(let i=0;i<this.user.roles.length;i++){
       if(this.user.roles[i].nombre ==="ROLE_ADMIN"){
         this.isAdmin =true
       }
       if(this.user.roles[i].nombre ==="ROLE_RESP_COMERCIAL"){
         this.isRC =true
       }
       if(this.user.roles[i].nombre ==="ROLE_VALIDADOR"){
         this.isValidator =true
       }
       if(this.user.roles[i].nombre ==="ROLE_COMUNICACION"){
         this.isComunicacion =true
       }
       if(this.user.roles[i].nombre ==="ROLE_ADMINIQA"){
         this.isAdminQA =true
       }
       if(this.user.roles[i].nombre ==="ROLE_DIRECTOR"){
         this.isDirector =true
       }
       if(this.user.roles[i].nombre ==="ROLE_JEFE_PROYECTO"){
         this.isPL =true
       }
     }
    },
    /**
     *
     * @returns {[]}
     */
    getMaintenanceMenuInitial(){
      for(let i=0;i<this.menu.length;i++){
        if(this.menu[i].title === 'Mantenimiento'){
          for(let a=0;a<this.menu[i].subMenu.length;a++){
            this.maintenanceMenu.push({title:this.menu[i].subMenu[a].title,link:this.menu[i].subMenu[a].id})
          }
        }
      }
      return this.maintenanceMenu
    }
  },
}
</script>
<style lang="scss">
.v-list-item__title {
  font-size: 15px !important;
}
.v-list-group__header__append-icon { 
  min-width: 0 !important;
}
.v-list-item__icon i {
  color: white !important;
  
}
</style>