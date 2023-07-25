<template>
  <!-- User's options -->
  <v-list
    :class="{ menuLateralHoverDark: isDark, menuLateralHoverLight: !isDark }"
  >
    <!-- Menu mi espacio -->
    <v-list-group style="color: white" no-action color="background4">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor">mdi-trello</v-icon></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.personalSpace.title") }}
        </v-list-item-title>
      </template>
      <!-- IAs -->
      <v-list-item-group>
        <v-list-group style="color: white" sub-group no-action>
          <template v-slot:activator>
            <v-list-item-title style="color: white">{{
              $t("menu.personalSpace.menuIA.title")
            }}</v-list-item-title>
          </template>
          <v-list-item link :to="{ name: 'semanalIA' }">
            <v-list-item-title style="color: white">{{
              $t("menu.personalSpace.menuIA.IA")
            }}</v-list-item-title>
          </v-list-item>
          <v-list-item link :to="{ name: 'iasPasadas' }">
            <v-list-item-title style="color: white">{{
              $t("menu.personalSpace.menuIA.IAPass")
            }}</v-list-item-title>
          </v-list-item>
        </v-list-group>
      </v-list-item-group>
      <!--Cambio de cuenta bancaria-->
      <v-list-item link :to="{ name: 'modificacionCuentaBancaria' }">
        <v-list-item-title style="color: white">{{
          $t("menu.personalSpace.changeBankAccount")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Cambio de domicilio-->
      <v-list-item link :to="{ name: 'modificacionDomicilio' }">
        <v-list-item-title style="color: white">{{
          $t("menu.personalSpace.changeAddress")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Solicitud de vacaciones-->
      <v-list-item link :to="{ name: 'solicitudVacacionesEmpleado' }">
        <v-list-item-title style="color: white">{{
          $t("menu.personalSpace.holidays")
        }}</v-list-item-title>
      </v-list-item>
    </v-list-item>
    <!-- Solicitud de permisos-->
    <v-list-item link :to="{ name: 'solicitudPermisosEmpleado' }">
      <v-list-item-title style="color:white">{{
          $t("menu.personalSpace.permissions")
        }}</v-list-item-title>
    </v-list-item>



      <!-- Consultas-->
      <v-list-item-group>
        <v-list-group style="color: white" sub-group no-action>
          <template v-slot:activator>
            <v-list-item-title style="color: white">{{
              $t("menu.personalSpace.consults.title")
            }}</v-list-item-title>
          </template>
          <v-list-item link :to="{ name: 'consultaEmpleado' }">
            <v-list-item-title style="color: white">{{
              $t("menu.personalSpace.consults.IAs")
            }}</v-list-item-title>
          </v-list-item>
        </v-list-group>
      </v-list-item-group>
    </v-list-group>
    <!-- Menu Herramientas -->
    <v-list-group style="color: white" no-action>
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor">mdi-tools</v-icon></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.tools.title") }}
        </v-list-item-title>
      </template>
      <v-list-item @click="linkToDocumentNoOfi('Git')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.tools.gitLab")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocumentNoOfi('Jenkins')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.tools.jenkins")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocumentNoOfi('Mantis')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.tools.mantis")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocumentNoOfi('Nexus')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.tools.nexus")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocumentNoOfi('Sonar')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.tools.sonarQube")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocumentNoOfi('Wekan')" target="_blank">
        <v-list-item-title style="color: white">{{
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
    <v-list-group style="color: white" no-action>
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-account-multiple-outline</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.rrhh.title")
        }}</v-list-item-title>
      </template>
      <!-- Asesoria Madrid -->
      <v-list-item @click="linkToDocumentNoOfi('Asesoria')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.rrhh.advisory")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Blog -->
      <v-list-item @click="linkToDocumentNoOfi('RRHHBlog')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.rrhh.blog")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Calendario Madrid -->
      <v-list-item @click="linkToDocument('Calendario')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.rrhh.calendar.title")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Corporate Benefits-->
      <v-list-item @click="linkToDocumentNoOfi('Corporate')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.rrhh.corporateBenefits")
        }}</v-list-item-title>
      </v-list-item>
      <!--Medidas de conciliacion -->
      <!-- Busca el documento adecuado según oficina -->
      <v-list-item @click="linkToDocument('Conciliación')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.rrhh.conciliationMeasure.title")
        }}</v-list-item-title>
      </v-list-item>

      <!-- Trae a un amigo -->
      <!-- <v-list-item :href="traeteAUnAmigo" target="_blank">  -->
      <v-list-item @click="linkToDocumentNoOfi('Traete')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.rrhh.comeWithFriend")
        }}</v-list-item-title>
      </v-list-item>
    </v-list-group>

    <!-- Sistemas -->
    <v-list-group style="color: white" no-action>
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-code-not-equal</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.system.title")
        }}</v-list-item-title>
      </template>
      <v-list-item @click="linkToDocumentNoOfi('SMAX')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.system.incidents")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocumentNoOfi('Recursos')" target="_blank">
        <v-list-item-title style="color: white">{{
          $t("menu.system.resources")
        }}</v-list-item-title>
      </v-list-item>
    </v-list-group>

    <!-- RGPD-->
    <v-list-item @click="linkToDocumentNoOfi('RGPD')" target="_blank">
      <v-list-item-icon class="mx-0"
        ><v-icon dense color="iconColor">mdi-folder-plus-outline</v-icon>
      </v-list-item-icon>
      <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
        $t("menu.rgpd")
      }}</v-list-item-title>
    </v-list-item>

    <!-- Normas ISO -->
    <v-list-item @click="linkToDocumentNoOfi('ISO')" target="_blank">
      <v-list-item-icon class="mx-0">
        <v-icon dense color="iconColor">mdi-lock-outline</v-icon>
      </v-list-item-icon>
      <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
        $t("menu.normasIso")
      }}</v-list-item-title>
    </v-list-item>

    <!-- COMUNIDAD FUTURE -->
    <v-list-item style="color: white" no-action>
      <div>
        <v-list-item-icon class="mx-0"
          ><v-icon dense class="pt-5 ml-0 mb-0" v-if="mini" color="white"
            >mdi-circle-small</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title
          class="pt-0 mb-5 ml-1 font-weight-bold"
          v-if="!mini"
          style="color: white"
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
      <v-list-group style="color: white" no-action>
        <template v-slot:activator>
          <v-list-item-icon class="mx-0"
            ><v-icon dense color="iconColor">mdi-wechat</v-icon>
          </v-list-item-icon>
          <v-list-item-title
            class="pl-3 menu-title-bold"
            style="color: white"
            >{{ $t("menu.dividers.communication.title") }}</v-list-item-title
          >
        </template>
        <!-- <v-list-item link>
          <v-list-item-title style="color:white">{{  $t("menu.dividers.communication.liveOnAir") }}</v-list-item-title>
        </v-list-item> -->

        <!--Logotipos-->
        <v-list-item @click="linkToDocumentNoOfi('Logotipos')" target="_blank">
          <v-list-item-title style="color: white">{{
            $t("menu.dividers.communication.logotipos")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item @click="linkToDocumentNoOfi('Identidad')" target="_blank">
          <v-list-item-title style="color: white">{{
            $t("menu.dividers.communication.manualIdentidad")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item @click="linkToDocumentNoOfi('OtrosR')" target="_blank">
          <v-list-item-title style="color: white">{{
            $t("menu.dividers.communication.otrosRecursos")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item
          @click="linkToDocumentNoOfi('PlantillasP')"
          target="_blank"
        >
          <v-list-item-title style="color: white">{{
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
      <v-list-item @click="linkToDocumentNoOfi('FutureB')" target="_blank">
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-volume-medium</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.dividers.event")
        }}</v-list-item-title>
      </v-list-item>
      <!-- Formación -->
      <v-list-group style="color: white" no-action>
        <template v-slot:activator>
          <v-list-item-icon class="mx-0">
            <v-icon dense color="iconColor"
              >mdi-pencil-box-multiple-outline</v-icon
            >
          </v-list-item-icon>

          <v-list-item-title
            class="pl-3 menu-title-bold"
            style="color: white"
            >{{ $t("menu.dividers.training.title") }}</v-list-item-title
          >
        </template>
        <!-- <v-list-item link>
          <v-list-item-title style="color:white">{{$t("menu.dividers.training.check") }}</v-list-item-title>
        </v-list-item> -->
        <v-list-item @click="linkToDocumentNoOfi('CursosO')" target="_blank">
          <v-list-item-title style="color: white">{{
            $t("menu.dividers.training.courses")
          }}</v-list-item-title>
        </v-list-item>
        <!-- Solicitudes de formación según oficina-->
        <v-list-item @click="linkToDocument('SolicitudF')" target="_blank">
          <v-list-item-title style="color: white">{{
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
    <v-list-item style="color: white" no-action>
      <div>
        <v-list-item-icon class="mx-0"
          ><v-icon dense class="pt-5 ml-0 mb-0" v-if="mini" color="white"
            >mdi-circle-small</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title
          class="pt-0 mb-5 ml-1 font-weight-bold"
          v-if="!mini"
          style="color: white"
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
    <v-list-group style="color: white" no-action v-if="isPL">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-lightning-bolt-circle</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.others.projectLeader.title")
        }}</v-list-item-title>
      </template>
      <v-list-item
        link
        to="/intranet/gestionProyectos/responsableTécnico/proyectos"
      >
        <v-list-item-title style="color: white">{{
          $t("menu.others.projectLeader.projects")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacaciones' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.projectLeader.holidaysValidator")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link to="/intranet/ia/validacion/responsableTécnico">
        <v-list-item-title style="color: white">{{
          $t("menu.others.projectLeader.IaValidation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color: white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color: white">{{
            $t("menu.others.projectLeader.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaRentabilidadMensualIngresos' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.projectLeader.consults.monthlyIncomeDistribution")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/ia/consulta/responsableTécnico">
          <v-list-item-title style="color: white">{{
            $t("menu.others.projectLeader.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/gestionProyectos/responsableTécnico">
          <v-list-item-title style="color: white">{{
            $t("menu.others.projectLeader.consults.projects")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/responsableTécnico">
          <v-list-item-title style="color: white">{{
            $t("menu.others.projectLeader.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Espacio Validadores -->
    <v-list-group style="color: white" no-action v-if="isValidator">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-beaker-check-outline</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.others.validatorsSpace.title")
        }}</v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'validacionVacaciones' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.validatorsSpace.holidaysValidation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link to="/intranet/ia/validacion/validador">
        <v-list-item-title style="color: white">{{
          $t("menu.others.validatorsSpace.IaValidation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color: white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color: white">{{
            $t("menu.others.validatorsSpace.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link to="/intranet/ia/consulta/validador">
          <v-list-item-title style="color: white">{{
            $t("menu.others.validatorsSpace.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/validador">
          <v-list-item-title style="color: white">{{
            $t("menu.others.validatorsSpace.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Responsable comercial -->
    <v-list-group style="color: white" no-action v-if="isRC">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-briefcase-variant</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.others.comercialResponsable.title")
        }}</v-list-item-title>
      </template>
      <v-list-item
        link
        to="/intranet/gestionProyectos/responsableComercial/proyectos"
      >
        <v-list-item-title style="color: white">{{
          $t("menu.others.comercialResponsable.projects")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color: white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color: white">{{
            $t("menu.others.comercialResponsable.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaRentabilidadMensualIngresos' }">
          <v-list-item-title style="color: white">{{
            $t(
              "menu.others.comercialResponsable.consults.monthlyIncomeDistribution"
            )
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/ia/consulta/responsableComercial">
          <v-list-item-title style="color: white">{{
            $t("menu.others.comercialResponsable.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>

        <v-list-item link to="/intranet/gestionProyectos/responsableComercial">
          <v-list-item-title style="color: white">{{
            $t("menu.others.comercialResponsable.consults.costEffectiveness")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Managers -->
    <v-list-group style="color: white" no-action v-if="isManager">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-account-voice</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.others.managers.title")
        }}</v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'solicitudSobreesfuerzo' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.managers.overexertion.overexertion")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacacionesManager' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.managers.validation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link to="/intranet/ia/validacion/Manager">
        <v-list-item-title style="color: white">{{
          $t("menu.others.projectLeader.IaValidation")
        }}</v-list-item-title>
      </v-list-item>
      <!--Manager>Vacaciones por empleado
          Ocultado hasta nuevo aviso 18/05-->
      <!--<v-list-item link :to="{ name: 'dashboardManager' }">
        <v-list-item-title style="color: white">{{
            $t("menu.others.managers.holidaysEmployees")
          }}</v-list-item-title>
      </v-list-item>
      -->
      <v-list-group style="color: white" sub-group no-action>

      <v-list-item link to="/intranet/permisos/validacionPermisos/manager">
        <v-list-item-title style="color:white">
          {{ $t("menu.others.projectLeader.PermissionValidation")}}
        </v-list-item-title>
      </v-list-item>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color: white">{{
            $t("menu.others.managers.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item
          link
          to="/intranet/solicitudes/sobreesfuerzo/consulta/manager"
        >
          <v-list-item-title style="color: white">{{
            $t("menu.others.managers.overexertion.consultoverexertion")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/ia/consulta/manager">
          <v-list-item-title style="color: white">{{
            $t("menu.others.managers.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/manager">
          <v-list-item-title style="color: white">{{
            $t("menu.others.managers.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Directores -->
    <v-list-group style="color: white" no-action v-if="isDirector">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-account-tie</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.others.directors.title")
        }}</v-list-item-title>
      </template>
      <v-list-item link to="/intranet/gestionProyectos/director/proyectos">
        <v-list-item-title style="color: white">{{
          $t("menu.others.directors.projects")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color: white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color: white">{{
            $t("menu.others.directors.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaRentabilidadMensualIngresos' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.directors.consults.monthlyIncomeDistribution")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/ia/consulta/director">
          <v-list-item-title style="color: white">{{
            $t("menu.others.directors.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/gestionProyectos/director">
          <v-list-item-title style="color: white">{{
            $t("menu.others.directors.consults.costEffectiveness")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/director">
          <v-list-item-title style="color: white">{{
            $t("menu.others.directors.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- RRHH y Administracion -->
    <v-list-group style="color: white" no-action v-if="isAdminQA || isAdmin">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-account-group-outline</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.others.administrationRrhh.title")
        }}</v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'calendario' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.administrationRrhh.calendar.title")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'empleado' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.administrationRrhh.employees")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'empleadosDeManager' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.administrationRrhh.employeeManager")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color: white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.signing.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'desgloseMensual' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.signing.mensual")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'fichajes' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.signing.signing")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'horasTotales' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.signing.totalHours")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'tarjetas' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.signing.tarjets")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
      <v-list-group style="color: white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.menuIAs.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'administracion' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.menuIAs.week")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'largoPlazo' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.menuIAs.longTerm")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
      <v-list-item link to="/intranet/gestionProyectos/rrhh/proyectos">
        <v-list-item-title style="color: white">{{
          $t("menu.others.administrationRrhh.projects")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'solicitudVacacionesAdmin' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.administrationRrhh.holidays")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacacionesRRHH' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.administrationRrhh.validationHollidays")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'validacionSobreesfurzo' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.administrationRrhh.overexertion.validateOverexertion")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-group style="color: white" sub-group no-action>
          <v-list-item-title style="color:white">{{
              $t("menu.others.administrationRrhh.overexertion.validateOverexertion")
          }}</v-list-item-title>

      </v-list-item>
      <!--Validacion Permisos-->
           <v-list-item link to="/intranet/permisos/validacionPermisos/administraciónRRHH">
        <v-list-item-title style="color:white">{{
          $t("menu.others.administrationRrhh.validationPermissions")
        }}</v-list-item-title>

      </v-list-item>
      <v-list-group style="color:white" sub-group no-action>
        <template v-slot:activator>
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.consults.title")
          }}</v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaRentabilidadMensualIngresos' }">
          <v-list-item-title style="color: white">{{
            $t(
              "menu.others.administrationRrhh.consults.monthlyIncomeDistribution"
            )
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/ia/consulta/administraciónRRHH">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.consults.IAs")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/gestionProyectos/administraciónRRHH">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.consults.projects")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasProyectosCalidad' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.consults.qualityProject")
          }}</v-list-item-title>
        </v-list-item>

        <v-list-item link :to="{ name: 'consultaEstadoValidacion' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.consults.ValidationStatement")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultaEstado' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.consults.IAsState")
          }}</v-list-item-title>
        </v-list-item>

        <v-list-item link :to="{ name: 'informeProductividad' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.consults.yieldDocument")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item
          link
          to="/intranet/solicitudes/sobreesfuerzo/consulta/administraciónRRHH"
        >
          <v-list-item-title style="color: white">{{
            $t(
              "menu.others.administrationRrhh.overexertion.consultoverexertion"
            )
          }}</v-list-item-title>
        </v-list-item>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultaPermisosRRHH' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.permissions")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/solicitudes/sobreesfuerzo/consulta/administraciónRRHH">
          <v-list-item-title style="color:white">{{
              $t("menu.others.administrationRrhh.overexertion.consultoverexertion")
            }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/administraciónRRHH">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'consultasVacacionesPasadas' }">
          <v-list-item-title style="color: white">{{
            $t("menu.others.administrationRrhh.consults.PastHolidays")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>
    <!-- Mantenimiento -->
    <v-list-group style="color: white" no-action v-if="isAdmin || isComunicacion">
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-traffic-cone</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">{{
          $t("menu.others.maintenance.title")
        }}</v-list-item-title>
      </template>
      <v-list-item link v-if="isAdmin" :to="{ name: 'alarmas' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.alerts")
        }}</v-list-item-title>
      </v-list-item>
      <!--COMENTADO PARA OCULTARLO POR PETICION DE RRHH-->
      <!--<v-list-item link  v-if="isAdmin" :to="{ name: 'rentabilidad' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.profitability")
        }}</v-list-item-title>
      </v-list-item>-->
      <v-list-item link  v-if="isAdmin" :to="{ name: 'clientes' }">
        <v-list-item-title style="color: white">{{
      <v-list-item link  v-if="isAdmin" :to="{ name: 'rentabilidad' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.profitability")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link  v-if="isAdmin" :to="{ name: 'clientes' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.clients")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link  v-if="isAdmin" :to="{ name: 'compañia' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.company")
        }}</v-list-item-title>
      </v-list-item>
      <!--COMENTADO PARA OCULTARLO-->
      <!--<v-list-item link :to="{ name: 'compromisos' }">
        <v-list-item-title style="color:white">{{$t("menu.others.maintenance.commitments") }}</v-list-item-title>
      </v-list-item>-->
      <v-list-item-group v-if="isAdmin || isComunicacion">
        <v-list-group style="color: white" sub-group no-action>
          <template v-slot:activator>
            <v-list-item-title style="color: white">{{
              $t("menu.others.maintenance.communication.title")
            }}</v-list-item-title>
          </template>
          <v-list-item link :to="{ name: 'videos' }">
            <v-list-item-title style="color: white">{{
              $t("menu.others.maintenance.communication.videos")
            }}</v-list-item-title>
          </v-list-item>
          <v-list-item link :to="{ name: 'documentos' }">
            <v-list-item-title style="color: white">{{
              $t("menu.others.maintenance.communication.documents")
            }}</v-list-item-title>
          </v-list-item>
        </v-list-group>
      </v-list-item-group>
      <!--COMENTADO PARA OCULTAR-->
      <!--<v-list-item link :to="{ name: 'contactos' }">
        <v-list-item-title style="color:white">{{$t("menu.others.maintenance.contact") }}</v-list-item-title>
      </v-list-item>-->
      <v-list-item v-if="isAdmin" link :to="{ name: 'estadosOferta' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.offertStatus")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item v-if="isAdmin" link :to="{ name: 'estadosProyecto' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.projectsStatus")
        }}</v-list-item-title>
      </v-list-item>
      <!--COMENTADO PARA OCULTAR-->
      <!--<v-list-item link:to="{ name: 'probabilidadesVenta' }">
        <v-list-item-title style="color:white">{{$t("menu.others.maintenance.probability") }}</v-list-item-title>
      </v-list-item>-->
      <v-list-item link v-if="isAdmin" :to="{ name: 'puestos' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.stalls")
        }}</v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'roles' }">
        <v-list-item-title style="color: white">{{
      <v-list-item link v-if="isAdmin" :to="{ name: 'permisos' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.permissions")
        }}</v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'roles' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.roles")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link v-if="isAdmin" :to="{ name: 'sectores' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.sections")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link v-if="isAdmin" :to="{ name: 'tipoActividad' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.activityTypes")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link v-if="isAdmin" :to="{ name: 'tipoCliente' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.clientsType")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link v-if="isAdmin" :to="{ name: 'tipoDesarrollo' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.developmentType")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link v-if="isAdmin" :to="{ name: 'unidadesEjecucion' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.units")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link v-if="isAdmin" :to="{ name: 'valores' }">
        <v-list-item-title style="color: white">{{
          $t("menu.others.maintenance.values")
        }}</v-list-item-title>
      </v-list-item>
    </v-list-group>

    <v-divider color="white" class="ml-5 mr-6 my-6"></v-divider>

    <v-list-item>
      <v-list-item-icon class="mx-0">
        <v-icon dense color="iconColor">mdi-logout-variant</v-icon>
      </v-list-item-icon>
      <v-list-item-title
        class="pl-3 menu-title-bold pointer"
        @click="logout()"
        style="color: white; cursor: pointer"
      >
        {{ $t("menu.tooltips.logOut") }}
      </v-list-item-title>
    </v-list-item>
  </v-list>
</template>

<script>
import { AUTH_LOGOUT } from "@/store/actions/auth";
import { comunicacionService } from "@/services/comunicacion/comunicacion.service";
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
      isAdminQA:false,
      isRC: false,
      isComunicacion: false,
      isDirector: false,
      isManager: false,
      isPL: false,
      certificateFuture: "",
      securityCertificate: "",
      team: "",
      madrid: false,
      cuenca: false,
    };
  },
  methods: {
    getUserLoggedIn() {
      this.madrid = this.user.oficina.idOficina === 1;
      this.cuenca = this.user.oficina.idOficina === 2;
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
      this.$vuetify.theme.dark = false;
      this.$router.push("/");
      this.$store.dispatch(AUTH_LOGOUT, true);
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
    linkToDocument(tipoDocumento) {
      this.tipoDocumento = tipoDocumento;
      comunicacionService
        .getUrlByNameAndIdOficina(
          this.user.oficina.idOficina,
          this.tipoDocumento
        )
        .then((response) => {
          this.url = response.data;
          this.goTo(this.url);
        });
    },
    linkToDocumentNoOfi(tipoDocumento) {
      this.tipoDocumento = tipoDocumento;
      comunicacionService
        .getUrlByNameAndIdOficina(null, this.tipoDocumento)
        .then((response) => {
          this.url = response.data;
          this.goTo(this.url);
        });
    },
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  beforeUpdate() {
    this.getRoles();
    this.getDocumentation();
  },
  mounted() {
    this.getRoles();
    this.getUserLoggedIn();
  },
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
