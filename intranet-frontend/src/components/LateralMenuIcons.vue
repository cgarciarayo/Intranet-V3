<template>
  <!-- User's options -->
  <v-list :class="{menuLateralHoverDark: isDark, menuLateralHoverLight: !isDark}">
    <!-- Menu mi espacio -->
    <v-list-group style="color:white" no-action color="background4">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor">mdi-trello</v-icon></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white; ">
          {{$t("menu.personalSpace.title") }}
        </v-list-item-title>
      </template>
      <!-- IAs -->
      <v-list-item-group>
        <v-list-group style="color:white" sub-group no-action>
          <template v-slot:activator>
            <v-list-item-title style="color:white">{{
              $t("menu.personalSpace.menuIA.title")
            }}</v-list-item-title>
          </template>
          <v-list-item link :to="{ name: 'semanalIA' }">
            <v-list-item-title style="color:white">{{
              $t("menu.personalSpace.menuIA.IA")
            }}</v-list-item-title>
          </v-list-item>
          <v-list-item link :to="{ name: 'iasPasadas' }">
            <v-list-item-title style="color:white">{{
              $t("menu.personalSpace.menuIA.IAPass")
            }}</v-list-item-title>
          </v-list-item>
        </v-list-group>
      </v-list-item-group>
      <!--Cambio de cuenta bancaria-->
      <v-list-item link :to="{ name: 'modificacionCuentaBancaria' }">
        <v-list-item-title style="color:white">{{
          $t("menu.personalSpace.changeBankAccount")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Cambio de domicilio-->
      <v-list-item link :to="{ name: 'modificacionDomicilio' }">
        <v-list-item-title style="color:white">{{
          $t("menu.personalSpace.changeAddress")
        }}</v-list-item-title>
      </v-list-item>
    <!-- Solicitud de vacaciones-->
    <v-list-item link :to="{ name: 'solicitudVacacionesEmpleado' }">
      <v-list-item-title style="color:white">{{
          $t("menu.personalSpace.holidays")
        }}</v-list-item-title>
    </v-list-item>

    <!-- Consultas-->
    <v-list-item-group>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{
              $t("menu.personalSpace.consults.title")
            }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaEmpleado' }">
          <v-list-item-title style="color:white">{{
              $t("menu.personalSpace.consults.IAs")
            }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-item-group>
    </v-list-group>
    <!-- Menu Herramientas -->
    <v-list-group style="color:white" no-action>
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor">mdi-tools</v-icon></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">
          {{$t("menu.tools.title")}}
        </v-list-item-title>
      </template>
      <v-list-item @click="goTo('https://gitlab.futurespace.es', '_blank')">
        <v-list-item-title style="color:white">{{
          $t("menu.tools.gitLab")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="goTo('https://jenkins.futurespace.es', '_blank')">
        <v-list-item-title style="color:white">{{
          $t("menu.tools.jenkins")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="goTo('https://reporte.futurespace.es', '_blank')">
        <v-list-item-title style="color:white">{{
          $t("menu.tools.mantis")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="goTo('https://nexus.futurespace.es', '_blank')">
        <v-list-item-title style="color:white">{{
          $t("menu.tools.nexus")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="goTo('https://sonar.futurespace.es', '_blank')">
        <v-list-item-title style="color:white">{{
          $t("menu.tools.sonarQube")
        }}</v-list-item-title>
      </v-list-item>          
      <v-list-item @click="goTo('https://wekan.futurespace.es/', '_blank')">
        <v-list-item-title style="color:white">{{
          $t("menu.tools.wekan")
        }}</v-list-item-title>
      </v-list-item>
    </v-list-group>

    <!-- Mantenme informado
    <v-list-group style="color:white" no-action>
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-text-box</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.news.title")
        }}</v-list-item-title>
      </template> -->
     
    <!-- Recursos humanos -->
    <v-list-group style="color:white" no-action>
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-account-multiple-outline</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.rrhh.title")
        }}</v-list-item-title>
      </template>
      <!-- Asesoria Madrid -->
      <v-list-item
        :href="asesoria"
        target="_blank"
      >
        <v-list-item-title style="color:white">{{
          $t("menu.rrhh.advisory")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Blog -->
      <v-list-item
        :href="rrhhBlog"
        target="_blank"
      >
        <v-list-item-title style="color:white">{{
          $t("menu.rrhh.blog")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Calendario Madrid -->
      <v-list-item v-if="madrid" :href="calendarioMadrid" target="_blank">
        <v-list-item-title style="color:white">{{
          $t("menu.rrhh.calendar.title")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Calendario Cuenca -->
      <v-list-item v-if="cuenca" :href="calendarioCuenca" target="_blank">
        <v-list-item-title style="color:white">{{
          $t("menu.rrhh.calendar.title")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Corporate Benefits-->
      <v-list-item
        :href="corporateBenefits"
        target="_blank"
      >
        <v-list-item-title style="color:white">{{
          $t("menu.rrhh.corporateBenefits")
        }}</v-list-item-title>
      </v-list-item>
      <!--Medidas de conciliacion -->
      <!-- Medidas de conciliacion Madrid -->
      <!-- <v-list-item v-if="madrid" :href="medidasConciliacionMadrid" target="_blank"> -->
      <v-list-item @click="linkToMeasures" target="_blank">
        <v-list-item-title style="color:white">{{
          $t("menu.rrhh.conciliationMeasure.title")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Medidas de conciliacion Cuenca -->
      <!--<v-list-item v-if="cuenca" :href="medidasConciliacionCuenca" target="_blank">
        <v-list-item-title style="color:white">{{
          $t("menu.rrhh.conciliationMeasure.title")
        }}</v-list-item-title>
      </v-list-item> -->
      <!-- Trae a un amigo -->
      <v-list-item
        :href="traeteAUnAmigo"
        target="_blank"
      >
        <v-list-item-title style="color:white">{{
          $t("menu.rrhh.comeWithFriend")
        }}</v-list-item-title>
      </v-list-item>    
    </v-list-group>

    <!-- Sistemas -->
    <v-list-group style="color:white" no-action>
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-code-not-equal</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.system.title")
        }}</v-list-item-title>
      </template>
      <v-list-item :href="incidencias" target="_blank">
        <v-list-item-title style="color:white">{{
          $t("menu.system.incidents")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item :href="resources" target="_blank">
        <v-list-item-title style="color:white">{{
          $t("menu.system.resources")
        }}</v-list-item-title>
      </v-list-item>
    </v-list-group>

    <!-- RGPD-->
    <v-list-item
        style="color:white"
        :href="rgpd"
        target="_blank"
    >
      <v-list-item-icon class="mx-0"
      ><v-icon dense color="iconColor"
      >mdi-folder-plus-outline</v-icon
      ></v-list-item-icon
      >
      <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.rgpd")
        }}</v-list-item-title>
    </v-list-item>

    <!-- Normas ISO -->
    <v-list-item
        style="color:white"
        :href="normasIso"
        target="_blank"
    >
      <v-list-item-icon class="mx-0"
      ><v-icon dense color="iconColor"
      >mdi-lock-outline</v-icon
      ></v-list-item-icon
      >
      <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.normasIso")
        }}</v-list-item-title>
    </v-list-item>

    <!-- COMUNIDAD FUTURE -->
    <v-list-item style="color:white" no-action>
      <div>
        <v-list-item-icon class="mx-0"
          ><v-icon dense class="pt-5 ml-0 mb-0" v-if="mini" color="white"
            >mdi-circle-small</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title
          class="pt-0 mb-5 ml-1 font-weight-bold"
          v-if="!mini"
          style="color:white"
          >{{ $t("menu.dividers.communityFuture") }}</v-list-item-title
        >
      </div>
    </v-list-item>
    <v-list-item-group>
      <!-- Teambuilding
      <v-list-item style="color:white" link>
          <v-list-item-icon class="mx-0" ><v-icon dense color="iconColor">mdi-puzzle-outline</v-icon></v-list-item-icon>
          <v-list-item-title class="pl-3" style="color:white">{{ $t("menu.dividers.teamBuilding") }}</v-list-item-title>
      </v-list-item> -->
      <!-- RSC
      <v-list-item style="color:white"  link>
          <v-list-item-icon class="mx-0" ><v-icon dense color="iconColor">mdi-earth</v-icon></v-list-item-icon>
          <v-list-item-title class="pl-3" style="color:white">{{ $t("menu.dividers.rsc") }}</v-list-item-title>
      </v-list-item> -->
      <!-- Innovación
      <v-list-item style="color:white" group link>
          <v-list-item-icon class="mx-0" ><v-icon dense color="iconColor">mdi-flask-outline</v-icon></v-list-item-icon>
          <v-list-item-title class="pl-3" style="color:white">{{ $t("menu.dividers.innovation") }}</v-list-item-title>
      </v-list-item> -->
      <!-- Comunicación -->
      <v-list-group style="color:white" no-action>
        <template v-slot:activator>
          <v-list-item-icon class="mx-0"
            ><v-icon dense color="iconColor"
              >mdi-wechat</v-icon
            ></v-list-item-icon
          >
          <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
            $t("menu.dividers.communication.title")
          }}</v-list-item-title>
        </template>
        <!-- <v-list-item link>
          <v-list-item-title style="color:white">{{  $t("menu.dividers.communication.liveOnAir") }}</v-list-item-title>
        </v-list-item> -->
        <v-list-item :href="logotiposFS" target="_blank">
          <v-list-item-title style="color:white">{{
              $t("menu.dividers.communication.logotipos")
            }}</v-list-item-title>
        </v-list-item>
        <v-list-item :href="manualIdentidad" target="_blank">
          <v-list-item-title style="color:white">{{
              $t("menu.dividers.communication.manualIdentidad")
            }}</v-list-item-title>
        </v-list-item>
        <v-list-item :href="otrosRecursos" target="_blank">
          <v-list-item-title style="color:white">{{
              $t("menu.dividers.communication.otrosRecursos")
            }}</v-list-item-title>
        </v-list-item>
        <v-list-item :href="plantillasPresentaciones" target="_blank">
          <v-list-item-title style="color:white">{{
            $t("menu.dividers.communication.templates")
          }}</v-list-item-title>
        </v-list-item>
        <!-- <v-list-item link>
          <v-list-item-title style="color:white">{{$t("menu.dividers.communication.icons") }}</v-list-item-title>
        </v-list-item> -->
        <!-- <v-list-item link>
          <v-list-item-title style="color:white">{{$t("menu.dividers.communication.journalist") }}</v-list-item-title>
        </v-list-item> -->
      </v-list-group>
      <!-- Eventos -->
      <v-list-item
        style="color:white"
        :href="blogFutureBites"
        target="_blank"
      >
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-volume-medium</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.dividers.event")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Formación -->
      <v-list-group style="color:white" no-action>
        <template v-slot:activator>
          <v-list-item-icon class="mx-0"
            ><v-icon dense color="iconColor"
              >mdi-pencil-box-multiple-outline</v-icon
            ></v-list-item-icon
          >
          <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
            $t("menu.dividers.training.title")
          }}</v-list-item-title>
        </template>
        <!-- <v-list-item link>
          <v-list-item-title style="color:white">{{$t("menu.dividers.training.check") }}</v-list-item-title>
        </v-list-item> -->
        <v-list-item :href="cursosOnline" target="_blank">
          <v-list-item-title style="color:white">{{
              $t("menu.dividers.training.courses")
            }}</v-list-item-title>
        </v-list-item>
        <v-list-item v-if="madrid" :href="solicitudFormacionMadrid" target="_blank">
          <v-list-item-title style="color:white">{{
            $t("menu.dividers.training.request")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item v-if="cuenca" :href="solicitudFormacionCuenca" target="_blank">
          <v-list-item-title style="color:white">{{
              $t("menu.dividers.training.request")
            }}</v-list-item-title>
        </v-list-item>
        <!-- <v-list-item link>
          <v-list-item-title style="color:white">{{$t("menu.dividers.training.courses") }}</v-list-item-title>
        </v-list-item> -->
        <!-- <v-list-item link>
          <v-list-item-title style="color:white">{{$t("menu.dividers.training.ourKnolege") }}</v-list-item-title>
        </v-list-item> -->
      </v-list-group>
    </v-list-item-group>

    <!-- OTROS -->
    <v-list-item style="color:white" no-action>
      <div>
        <v-list-item-icon class="mx-0"
          ><v-icon dense class="pt-5 ml-0 mb-0 " v-if="mini" color="white"
            >mdi-circle-small</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title
          class="pt-0 mb-5 ml-1 font-weight-bold"
          v-if="!mini"
          style="color:white"
          >{{ $t("menu.others.title") }}</v-list-item-title
        >
      </div>
    </v-list-item>
    <!-- Preguntas -NO TIENE FUNCIONALIDAD POR AHORA
    <v-list-item link>
      <v-list-item-icon class="mx-0"><v-icon dense color="iconColor">mdi-help-circle-outline</v-icon></v-list-item-icon>
      <v-list-item-title class="pl-3" style="color:white">{{  $t("menu.others.questions") }}</v-list-item-title>
    </v-list-item> -->
    <!-- Project Leader -->
    <v-list-group style="color:white" no-action v-if="isPL">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-lightning-bolt-circle</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.others.projectLeader.title")
        }}</v-list-item-title>
      </template>
      <v-list-item link to="/intranet/gestionProyectos/responsableTécnico/proyectos">
        <v-list-item-title style="color:white">{{
          $t("menu.others.projectLeader.projects")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacaciones' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.projectLeader.holidaysValidator")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link to="/intranet/ia/validacion/responsableTécnico">
        <v-list-item-title style="color:white">{{
          $t("menu.others.projectLeader.IaValidation")
        }}</v-list-item-title>
      </v-list-item>      
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{
            $t("menu.others.projectLeader.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaRentabilidadMensualIngresos' }">
          <v-list-item-title style="color:white">{{
            $t(
              "menu.others.projectLeader.consults.monthlyIncomeDistribution"
            )
          }}</v-list-item-title>
        </v-list-item> 
        <v-list-item link to="/intranet/ia/consulta/responsableTécnico">
          <v-list-item-title style="color:white">{{
            $t("menu.others.projectLeader.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>               
        <v-list-item link to="/intranet/gestionProyectos/responsableTécnico">
          <v-list-item-title style="color:white">{{
            $t("menu.others.projectLeader.consults.projects")
          }}</v-list-item-title>
        </v-list-item>        
        <v-list-item link to="/intranet/vacaciones/consulta/responsableTécnico">
          <v-list-item-title style="color:white">{{
            $t("menu.others.projectLeader.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Espacio Validadores -->
    <v-list-group style="color:white" no-action v-if="isValidator">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-beaker-check-outline</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.others.validatorsSpace.title")
        }}</v-list-item-title>
      </template>      
      <v-list-item link :to="{ name: 'validacionVacaciones' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.validatorsSpace.holidaysValidation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link to="/intranet/ia/validacion/validador">
        <v-list-item-title style="color:white">{{
          $t("menu.others.validatorsSpace.IaValidation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{
            $t("menu.others.validatorsSpace.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link to="/intranet/ia/consulta/validador">
          <v-list-item-title style="color:white">{{
            $t("menu.others.validatorsSpace.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/validador">
          <v-list-item-title style="color:white">{{
            $t("menu.others.validatorsSpace.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Responsable comercial -->
    <v-list-group style="color:white" no-action v-if="isRC">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-briefcase-variant</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.others.comercialResponsable.title")
        }}</v-list-item-title>
      </template>
      <v-list-item link to="/intranet/gestionProyectos/responsableComercial/proyectos">
        <v-list-item-title style="color:white">{{
          $t("menu.others.comercialResponsable.projects")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{
            $t("menu.others.comercialResponsable.consults.title")
          }}</v-list-item-title>
        </template>  
        <v-list-item link :to="{ name: 'consultaRentabilidadMensualIngresos' }">
            <v-list-item-title style="color:white">{{
              $t( "menu.others.comercialResponsable.consults.monthlyIncomeDistribution")
          }}</v-list-item-title>
        </v-list-item>      
        <v-list-item link to="/intranet/ia/consulta/responsableComercial">
          <v-list-item-title style="color:white">{{
            $t("menu.others.comercialResponsable.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>
        
        <v-list-item link to="/intranet/gestionProyectos/responsableComercial">
          <v-list-item-title style="color:white">{{
            $t("menu.others.comercialResponsable.consults.costEffectiveness")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Managers -->
    <v-list-group style="color:white" no-action v-if="isManager">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-account-voice</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.others.managers.title")
        }}</v-list-item-title>
      </template>         
        <v-list-item link :to="{ name: 'solicitudSobreesfuerzo' }">
          <v-list-item-title style="color:white">{{
              $t("menu.others.managers.overexertion.overexertion")
            }}</v-list-item-title>
        </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacacionesManager' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.managers.validation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link to="/intranet/ia/validacion/Manager">
        <v-list-item-title style="color:white">{{
          $t("menu.others.projectLeader.IaValidation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{
              $t("menu.others.managers.consults.title")
            }}</v-list-item-title>
        </template>
        <v-list-item link to="/intranet/solicitudes/sobreesfuerzo/consulta/manager">
          <v-list-item-title style="color:white">{{
              $t("menu.others.managers.overexertion.consultoverexertion")
            }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/ia/consulta/manager">
          <v-list-item-title style="color:white">{{
              $t("menu.others.managers.consults.IAs")
            }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/manager">
          <v-list-item-title style="color:white">{{
              $t("menu.others.managers.consults.holidays")
            }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Directores -->
    <v-list-group style="color:white" no-action v-if="isDirector">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-account-tie</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.others.directors.title")
        }}</v-list-item-title>
      </template>
      <v-list-item link to="/intranet/gestionProyectos/director/proyectos">
        <v-list-item-title style="color:white">{{
          $t("menu.others.directors.projects")
        }}</v-list-item-title>
      </v-list-item>      
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{
            $t("menu.others.directors.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaRentabilidadMensualIngresos' }">
          <v-list-item-title style="color:white">{{
            $t(
              "menu.others.directors.consults.monthlyIncomeDistribution"
            )
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/ia/consulta/director">
          <v-list-item-title style="color:white">{{
            $t("menu.others.directors.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>        
        <v-list-item link to="/intranet/gestionProyectos/director">
          <v-list-item-title style="color:white">{{
            $t("menu.others.directors.consults.costEffectiveness")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/director">
          <v-list-item-title style="color:white">{{
            $t("menu.others.directors.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- RRHH y Administracion -->
    <v-list-group style="color:white" no-action v-if="isAdminQA || isAdmin">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-account-group-outline</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.others.administrationRrhh.title")
        }}</v-list-item-title>
      </template>  
      <v-list-item link :to="{ name: 'calendario' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.administrationRrhh.calendar.title")
        }}</v-list-item-title>
      </v-list-item>    
      <v-list-item link :to="{ name: 'empleado' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.administrationRrhh.employees")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'empleadosDeManager' }">
        <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.employeeManager")
          }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.signing.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'desgloseMensual' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.signing.mensual")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'fichajes' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.signing.signing")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'horasTotales' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.signing.totalHours")
          }}</v-list-item-title>
        </v-list-item>        
        <v-list-item link :to="{ name: 'tarjetas' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.signing.tarjets")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.menuIAs.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'administracion' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.menuIAs.week")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'largoPlazo' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.menuIAs.longTerm")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
      <v-list-item link to="/intranet/gestionProyectos/rrhh/proyectos">
        <v-list-item-title style="color:white">{{
          $t("menu.others.administrationRrhh.projects")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'solicitudVacacionesAdmin' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.administrationRrhh.holidays")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacacionesRRHH' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.administrationRrhh.validationHollidays")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionSobreesfurzo' }">
          <v-list-item-title style="color:white">{{
              $t("menu.others.administrationRrhh.overexertion.validateOverexertion")
          }}</v-list-item-title>
      </v-list-item>     
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaRentabilidadMensualIngresos' }">
          <v-list-item-title style="color:white">{{
            $t(
              "menu.others.administrationRrhh.consults.monthlyIncomeDistribution"
            )
          }}</v-list-item-title>
        </v-list-item>
         <v-list-item link to="/intranet/ia/consulta/administraciónRRHH">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>   
         <v-list-item link to="/intranet/gestionProyectos/administraciónRRHH">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.projects")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasProyectosCalidad' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.qualityProject")
          }}</v-list-item-title>
        </v-list-item>
        
        <v-list-item link :to="{ name: 'consultaEstadoValidacion' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.ValidationStatement")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultaEstado' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.IAsState")
          }}</v-list-item-title>
        </v-list-item>
            
        <v-list-item link :to="{ name: 'informeProductividad' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.yieldDocument")
          }}</v-list-item-title>
        </v-list-item>  
        <v-list-item link to="/intranet/solicitudes/sobreesfuerzo/consulta/administraciónRRHH">
          <v-list-item-title style="color:white">{{
              $t("menu.others.administrationRrhh.overexertion.consultoverexertion")
            }}</v-list-item-title>
        </v-list-item>       
        <v-list-item link to="/intranet/vacaciones/consulta/administraciónRRHH">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasVacacionesPasadas' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.PastHolidays")
          }}</v-list-item-title>
        </v-list-item>       
      </v-list-group>
    </v-list-group>
    <!-- Mantenimiento -->
    <v-list-group style="color:white" no-action v-if="isAdmin">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-traffic-cone</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">{{
          $t("menu.others.maintenance.title")
        }}</v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'alarmas' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.alerts")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'rentabilidad' }">
        <v-list-item-title style="color:white">{{
            $t("menu.others.maintenance.profitability")
          }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'clientes' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.clients")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'compañia' }">
              <v-list-item-title style="color:white">{{
                $t("menu.others.maintenance.company")
              }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'compromisos' }">
        <v-list-item-title style="color:white">{{$t("menu.others.maintenance.commitments") }}</v-list-item-title>
      </v-list-item>
      <v-list-item-group>
        <v-list-group style="color:white" sub-group no-action>
          <template v-slot:activator>
            <v-list-item-title style="color:white">{{
              $t("menu.others.maintenance.communication.title")
            }}</v-list-item-title>
          </template>
          <v-list-item link :to="{ name: 'videos' }">
            <v-list-item-title style="color:white">{{
              $t("menu.others.maintenance.communication.videos")
            }}</v-list-item-title>
          </v-list-item>
          <v-list-item link :to="{ name: 'documentos' }">
            <v-list-item-title style="color:white">{{
              $t("menu.others.maintenance.communication.documents")
            }}</v-list-item-title>
          </v-list-item>
        </v-list-group>
      </v-list-item-group>
      <v-list-item link :to="{ name: 'contactos' }">
        <v-list-item-title style="color:white">{{$t("menu.others.maintenance.contact") }}</v-list-item-title>
      </v-list-item>      
      <v-list-item link :to="{ name: 'estadosOferta' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.offertStatus")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'estadosProyecto' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.projectsStatus")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item :to="{ name: 'probabilidadesVenta' }">
        <v-list-item-title style="color:white">{{$t("menu.others.maintenance.probability") }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'puestos' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.stalls")
        }}</v-list-item-title>
      </v-list-item>

      <v-list-item link :to="{ name: 'roles' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.roles")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'sectores' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.sections")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'tipoActividad' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.activityTypes")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'tipoCliente' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.clientsType")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'tipoDesarrollo' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.developmentType")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'unidadesEjecucion' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.units")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'valores' }">
        <v-list-item-title style="color:white">{{
          $t("menu.others.maintenance.values")
        }}</v-list-item-title>
      </v-list-item>
    </v-list-group>

    <v-divider color="white" class="ml-5 mr-6 my-6"></v-divider>

    <v-list-item>
        <v-list-item-icon class="mx-0"
          >
          <v-icon 
            dense 
            color="iconColor"
          >
            mdi-logout-variant
          </v-icon>
          </v-list-item-icon
        >
        <v-list-item-title 
          class="pl-3 menu-title-bold pointer" 
          @click="logout()" 
          style="color:white; cursor: pointer"
        >
          {{$t('menu.tooltips.logOut')}}
        </v-list-item-title>
    </v-list-item>
  </v-list>
</template>

<script>
import { AUTH_LOGOUT } from '@/store/actions/auth';
import { comunicacionService } from '@/services/comunicacion/comunicacion.service'
export default {
  props: {
    mini: { type: Boolean },
    user: { type: Object, required: true },
    communications: { type: Array },
  },
  data() {
    return {
      isAdmin: false,
      isValidator: false,
      isRC: false,
      isComunicacion: false,
      isAdminQA: false,
      isDirector: false,
      isManager: false,
      isPL: false,
      resources: "https://drive.google.com/drive/folders/0B_7EFnQGBZXed0FIM0FVc2F2eG8?resourcekey=0-6ncZgqRoEz_LaB7vcfpp8Q",
      certificateFuture: "",
      securityCertificate: "",
      calendarioMadrid: "https://drive.google.com/file/d/1zMUtOiXYZDKuh6AQMu7MTyACMCNCkhN8/view?usp=sharing",
      calendarioCuenca: "https://drive.google.com/file/d/1TjWzyAIby7nG6Ts5Nc6qln-3t7lSgINe/view?usp=sharing",
      medidasConciliacionMadrid: "https://drive.google.com/file/d/1kYdiBaeUCBAlO6zx1WsMCtOrZsWbBTqR/view",
      medidasConciliacionCuenca: "https://drive.google.com/file/d/1W5cH7D_LJq8tPTD2-gI7V_t0UMGV0tcv/view",
      traeteAUnAmigo: "https://drive.google.com/file/d/1pyGLO_AddeZJcGRhqKgbdh0N_1przC7q/view",
      corporateBenefits: "https://comunicaciones.futurespace.es/2021/11/26/en-future-space-disfruta-del-black-friday-los-365-dias-del-ano/",
      rrhhBlog: "https://comunicaciones.futurespace.es/category/rrhh/",
      asesoria: "https://comunicaciones.futurespace.es/2021/10/01/servicio-de-atencion-al-empleado/",
      incidencias: "https://smax.tecnitia.com/idm-service/idm/v0/login?tenant=333306248&code=BKHU8IooBSi3bIZTFRZ1ws4WrVOfMf2mwvOkZKHdYKt7QogqGwHsWQLueDpNo1Ng%2Bwu0hAJm9Jh%2BeK%2F%2Behk4vwoH9GfJD7vypCtYZ6ZGAq78%2BpfdvcXNxvzIlyJ9bLEqsvQVvkPcKehZt9680kDaXnHcmlCDAYC9J4chhZfFtwhWgrxO4QUOO6hRkeEs%2F0b0gX4dww%2B%2FXufaGqxQ6AWjyR2H%2BE%2Bb5SO8XrehT87zTiHJ%2Fq3Mwhuaq3jbcKFYkYWvhYp1FYsNKOR4gtiX9L60ccOdHMdw9iRtKWBwvkyc2rqcgAZMnjWlUIWCYQ8LdMIWnItLDYqFaUU8BmOnZG3aFSW1I2mDiNHZ06sjkpMeybFDDzcAFV5edGOAW9HVHoy8SWfYyDA70y8S%2FUPuumL7RIrImYFLc%2F%2B%2B1B8QsnDkPStnoJ%2B83aMa541MFVXHrBl51Ks7I2pRBWidYXdOJBM06poVxwPJp2OwlkSkAUir7ZP6iCu1nJpsyCdDw5AoNjG72cvQH8Qr1gUNJZ0HaHLmAKdqFDhHnJlceee3MSI8o8lRRgnkRhx11sfGCT7XHxkP%2F%2FKM4PqLCdPnQnizmgSTMy%2F7YG9CHVbZnftzXcMvdocKkyv9zrdSSJMAPKE4wlFM8KSaqGFeWwms0hX244nG4hnavGn8oyX37gaLnpgeQpc5y%2Fj8NcphH4mhMZkQDaCKDpB4cUPw2v4Qu3%2B0ufFW8gKPg7tQUoXNtHdVM1HjMN4NUxA1%2F7vOGZyV3wHELksZoQZk%2FscoKJVpuTeJ3BU6imQsp1iQORBbeY1BZmkow61lyUVCF5z6iMdiegzlLXEgH4%2F9eX00K1Z959mrIgXqToJD4QRhqS%2BiWF5UrE5l4Em0j1%2BfV36ZPZcwaPGimamqm3%2ByeEZXTbiXDEbgeszZFJaiIWx35PUy5seTMD8J3hG%2FMLlZ0gsmeT4mDihRX%2FS%2BXcGKUezCtyS6vWGyk25R51K%2F2oS9cpmW3AZJsWebVi1Wy63f93cJMhRXqXUpuiFNSx%2BSaSZX4pv58Jsu1rf36F2Mi00IXqK762F%2B397C7dkmJxJeX5Dju2hK15RbeDIESQLQJClGLUZhFUjgf5SGCUEoEHL9dM02XCRw5aYnt3cz6NSfTOLTKBsb6HrNT2J%2BJes9H1J4u2TqyGxA&tryLocal=true",
      team: "",
      logotiposFS: "https://drive.google.com/drive/folders/0B5TvuvG5GxiZM0VCTElkYnJwTVk?resourcekey=0-9VyH9SezI4Xhjtzwb9plZg",
      manualIdentidad: "https://drive.google.com/file/d/18MPSSdWdNXZvT3NwN2YY_LKWejNPO3DE/view",
      plantillasPresentaciones: "https://drive.google.com/drive/folders/0B5TvuvG5GxiZYkR2ODE2NzN0VFU?resourcekey=0-2e-yaJmBQmfZKk4n_Q_vEQ",
      otrosRecursos: "https://drive.google.com/drive/folders/1Nzu1VkH-_Pw8Lels5vZgGJAHS8Y0k86E",
      blogFutureBites: "https://www.futurespace.es/blog-future-bites/",
      solicitudFormacionMadrid: "https://docs.google.com/document/d/0B5tj8Jy1IwVBZC1TWFhzdmtWSXM/edit?resourcekey=0-VIXzHowBqNkKcLNu_is0GQ",
      solicitudFormacionCuenca: "https://docs.google.com/document/d/1Bg8TszbgVUqHeKh_oWFuwRH32-4lfilS/edit",
      cursosOnline: "https://www.youtube.com/channel/UCE5B4NVXjFSgmbzEH93gdxw/featured",
      rgpd: "https://drive.google.com/drive/folders/10GHrWGEBekQ26FZ4vkOG99gULupyfEOj",
      normasIso: "https://drive.google.com/drive/folders/0B4ciacj3lKWseWVMakl2cWZqcDQ?resourcekey=0-v1aaWkGDuZ-NMfyfYrgh-w",
      madrid: false,
      cuenca: false,
    };
  },
  methods: {
    getUserLoggedIn() {
      this.madrid = this.user.oficina.idOficina === 1
      this.cuenca = this.user.oficina.idOficina === 2
    },
    goTo(link) {
      window.open(link);
    },
    /**
     * Sale de la sesión del usuario
     */
    toHome() {
      this.$router.push("/intranet/inicio");
    },
    logout() {
      this.$vuetify.theme.dark=false
      this.$router.push('/')
      this.$store.dispatch(AUTH_LOGOUT, true)
    },
    getDocumentation() {
      for (let a of this.communications) {
        if (a.idDocumento === 6) {
          this.vpn = a.url;
        }
        if (a.idDocumento === 7) {
          this.securityCertificate = a.url;
        }
        if (a.idDocumento === 8) {
          this.certificateFuture = a.url;
        }
        // if (a.idDocumento === 14) {
        //   this.calendarioMadrid = a.url;
        // }
        if (a.idDocumento === 2) {
          this.medidasConciliacionMadrid = a.url;
        }
        if (a.idDocumento === 3) {
          this.plantillasPresentaciones = a.url;
        }
        if (a.idDocumento === 5) {
          this.solicitudFormacion = a.url;
        }
      }
    },
    getRoles() {
      for (let i of this.user.roles) {
        if (i.nombre === "ROLE_ADMIN") {
          this.isAdmin = true;
        }
        if (i.nombre === "ROLE_RESP_COMERCIAL") {
          this.isRC = true;
        }
        if (i.nombre === "ROLE_VALIDADOR") {
          this.isValidator = true;
        }
        if (i.nombre === "ROLE_COMUNICACION") {
          this.isComunicacion = true;
        }
        if (i.nombre === "ROLE_ADMINIQA") {
          this.isAdminQA = true;
        }
        if (i.nombre === "ROLE_DIRECTOR") {
          this.isDirector = true;
        }
        if (i.nombre === "ROLE_JEFE_PROYECTO") {
          this.isPL = true;
        }
        if (i.nombre === "ROLE_MANAGER") {
          this.isManager = true;
        }
      }
    },
    linkToMeasures(){
      console.log('Entra')
        this.tipoDocumento = 'Conciliación'
        comunicacionService.getUrlByNameAndIdOficina(this.user.oficina.idOficina,this.tipoDocumento)
          .then((response) => {
            this.url = response.data
            this.goTo(this.url)
          })
      },
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  },
  beforeUpdate() {
    this.getRoles();
    this.getDocumentation();
  },
  mounted() {
    this.getUserLoggedIn()
  }
};
</script>
<style lang="scss">
.v-list-item__title {
  font-size: 14px !important;
}
.v-list-group__header__append-icon {
  min-width: 0 !important;
}
.v-list-item__icon i {
  color: white !important;
}



</style>
