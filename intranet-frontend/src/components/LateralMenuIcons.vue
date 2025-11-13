<template>
  <!-- User's options -->
  <v-list
    :class="{ menuLateralHoverDark: isDark, menuLateralHoverLight: !isDark }"
  >
    <!-- Menu mi espacio -->
    <v-list-group
      style="color: white"
      group
      no-action
      :value="activeGroup === ($t('menu.personalSpace.title'))"
      @click="toggleGroupState($t('menu.personalSpace.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-trello</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.personalSpace.title") }}
        </v-list-item-title>
      </template>

      <!-- IAs -->
      <v-list-group
        style="color: white"
        sub-group
        no-action
        :value="activeSubGroup === ($t('menu.personalSpace.menuIA.title'))"
        @click="toggleSubGroupState($t('menu.personalSpace.menuIA.title'))"
      >
      <template v-slot:activator>
        <v-list-item-title style="color: white">
          {{ $t("menu.personalSpace.menuIA.title") }}
        </v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'semanalIA' }" @click.stop>
          <v-list-item-title style="color: white">
            {{ $t("menu.personalSpace.menuIA.IA") }}
          </v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'iasPasadas' }" @click.stop>
          <v-list-item-title style="color: white">
            {{ $t("menu.personalSpace.menuIA.IAPass") }}
          </v-list-item-title>
      </v-list-item>
    </v-list-group>

    <!-- Mis fichajes-->
      <v-list-item link :to="{ name: 'misFichajes' }" @click.native="setActiveItem('misFichajes')">
        <v-list-item-title style="color: white">
          {{ $t("menu.personalSpace.timeEntry") }}
        </v-list-item-title>
      </v-list-item>

      <!-- Cambio de cuenta bancaria -->
      <v-list-item link :to="{ name: 'modificacionCuentaBancaria' }" @click.native="setActiveItem('modificacionCuentaBancaria')">
        <v-list-item-title style="color: white">
          {{ $t("menu.personalSpace.changeBankAccount") }}
        </v-list-item-title>
      </v-list-item>

      <!-- Cambio de domicilio -->
      <v-list-item link :to="{ name: 'modificacionDomicilio' }" @click.native="setActiveItem('modificacionDomicilio')">
        <v-list-item-title style="color: white">
          {{ $t("menu.personalSpace.changeAddress") }}
        </v-list-item-title>
      </v-list-item>

      <!-- Solicitud de vacaciones -->
      <v-list-item link :to="{ name: 'solicitudVacacionesEmpleado' }" @click.native="setActiveItem('solicitudVacacionesEmpleado')">
        <v-list-item-title style="color: white">
          {{ $t("menu.personalSpace.holidays") }}
        </v-list-item-title>
      </v-list-item>

      <!-- Consultas -->
      <v-list-group
        style="color: white"
        sub-group
        no-action
        :value="activeSubGroup === $t('menu.personalSpace.consults.title')"
        @click="toggleSubGroupState($t('menu.personalSpace.consults.title'))"
      >
        <template v-slot:activator>
          <v-list-item-title style="color: white">
            {{ $t('menu.personalSpace.consults.title') }}
          </v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'consultaEmpleado' }">
          <v-list-item-title style="color: white">
            {{ $t('menu.personalSpace.consults.IAs') }}
          </v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>

    <!-- Herramientas -->
    <v-list-group 
      style="color: white" 
      group
      no-action 
      :value="activeGroup === $t('menu.tools.title')"
      @click="toggleGroupState($t('menu.tools.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-tools</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.tools.title") }}
        </v-list-item-title>
      </template>

      <v-list-item 
        @click="linkToDocumentNoOfi('Git'); setActiveItem('Git')"
        :class="{ 'active-item': activeItem === 'Git' }"
        target="_blank"
      >
        <v-list-item-title :style="activeItem === 'Git'">
          {{ $t("menu.tools.gitLab") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocumentNoOfi('Jenkins'); setActiveItem('Jenkins')"
        :class="{ 'active-item': activeItem === 'Jenkins' }"
        target="_blank"
      >
        <v-list-item-title :style="activeItem === 'Jenkins'">
          {{ $t("menu.tools.jenkins") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocumentNoOfi('Mantis'); setActiveItem('Mantis')"
        :class="{ 'active-item': activeItem === 'Mantis' }"
        target="_blank"
      >
        <v-list-item-title :style="activeItem === 'Mantis'">
          {{ $t("menu.tools.mantis") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocumentNoOfi('Nexus'); setActiveItem('Nexus')"
        :class="{ 'active-item': activeItem === 'Nexus' }"
        target="_blank"
      >
        <v-list-item-title :style="activeItem === 'Nexus'">
          {{ $t("menu.tools.nexus") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocumentNoOfi('Sonar'); setActiveItem('Sonar')"
        :class="{ 'active-item': activeItem === 'Sonar' }"
        target="_blank"
      >
        <v-list-item-title :style="activeItem === 'Sonar'">
          {{ $t("menu.tools.sonarQube") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocumentNoOfi('Azure Boards'); setActiveItem('Azure Boards')"
        :class="{ 'active-item': activeItem === 'Azure Boards' }"
        target="_blank"
      >
        <v-list-item-title :style="activeItem === 'Azure Boards'">
          {{ $t("menu.tools.azureBoards") }}
        </v-list-item-title>
      </v-list-item>
    </v-list-group>

    <!-- Recursos humanos -->
    <v-list-group 
      style="color: white" 
      group
      no-action 
      :value="activeGroup === $t('menu.rrhh.title')"
      @click="toggleGroupState($t('menu.rrhh.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-account-multiple-outline</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.rrhh.title") }}
        </v-list-item-title>
      </template>

      <v-list-item 
        @click="linkToDocumentNoOfi('Asesoria'); setActiveItem('Asesoria')"
        :class="{ 'active-item': activeItem === 'Asesoria' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">
          {{ $t("menu.rrhh.advisory") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocumentNoOfi('RRHHBlog'); setActiveItem('RRHHBlog')"
        :class="{ 'active-item': activeItem === 'RRHHBlog' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">
          {{ $t("menu.rrhh.blog") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocument('Calendario'); setActiveItem('Calendario')"
        :class="{ 'active-item': activeItem === 'Calendario' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">
          {{ $t("menu.rrhh.calendar.title") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocumentNoOfi('Corporate'); setActiveItem('Corporate')"
        :class="{ 'active-item': activeItem === 'Corporate' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">
          {{ $t("menu.rrhh.corporateBenefits") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocument('Conciliación'); setActiveItem('Conciliación')"
        :class="{ 'active-item': activeItem === 'Conciliación' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">
          {{ $t("menu.rrhh.conciliationMeasure.title") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocumentNoOfi('Traete'); setActiveItem('Traete')"
        :class="{ 'active-item': activeItem === 'Traete' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">
          {{ $t("menu.rrhh.comeWithFriend") }}
        </v-list-item-title>
      </v-list-item>
    </v-list-group>

    <!-- Sistemas -->
    <v-list-group 
      style="color: white"
      group
      no-action 
      :value="activeGroup === $t('menu.system.title')"
      @click="toggleGroupState($t('menu.system.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-code-not-equal</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.system.title") }}
        </v-list-item-title>
      </template>

      <v-list-item 
        @click="linkToDocumentNoOfi('SMAX'); setActiveItem('SMAX')"
        :class="{ 'active-item': activeItem === 'SMAX' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">
          {{ $t("menu.system.incidents") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item 
        @click="linkToDocumentNoOfi('Recursos'); setActiveItem('Recursos')"
        :class="{ 'active-item': activeItem === 'Recursos' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">
          {{ $t("menu.system.resources") }}
        </v-list-item-title>
      </v-list-item>
    </v-list-group>

    <!-- RGPD -->
    <v-list-item 
      @click="linkToDocumentNoOfi('RGPD'); setActiveItem('RGPD')" 
      :class="{ 'active-item': activeItem === 'RGPD' }"
      target="_blank"
    >
      <v-list-item-icon class="mx-0">
        <v-icon dense color="iconColor">mdi-folder-plus-outline</v-icon>
      </v-list-item-icon>
      <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
        {{ $t("menu.rgpd") }}
      </v-list-item-title>
    </v-list-item>

    <!-- Normas ISO -->
    <v-list-item @click="linkToDocumentNoOfi('ISO'); setActiveItem('ISO')"
        :class="{ 'active-item': activeItem === 'ISO' }"
        target="_blank"
    >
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
        <v-list-item-icon class="mx-0">
          <v-icon dense class="pt-5 ml-0 mb-0" v-if="mini" color="white">mdi-circle-small</v-icon>
        </v-list-item-icon>
        <v-list-item-title
          class="pt-0 mb-5 ml-1 font-weight-bold"
          v-if="!mini"
          style="color: white"
        >
          {{ $t("menu.dividers.communityFuture") }}
        </v-list-item-title>
      </div>
    </v-list-item>

    <!-- Comunicación -->
    <v-list-group 
      style="color: white" 
      group
      no-action 
      :value="activeGroup === $t('menu.dividers.communication.title')"
      @click="toggleGroupState($t('menu.dividers.communication.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-wechat</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.dividers.communication.title") }}
        </v-list-item-title>
      </template>

      <!-- Logotipos -->
      <v-list-item 
        @click="linkToDocumentNoOfi('Logotipos'); setActiveItem('Logotipos')"
        :class="{ 'active-item': activeItem === 'Logotipos' }"
        target="_blank">
        <v-list-item-title style="color: white">
          {{ $t("menu.dividers.communication.logotipos") }}
        </v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocumentNoOfi('Identidad'); setActiveItem('Identidad')"
        :class="{ 'active-item': activeItem === 'Identidad' }"
        target="_blank">
        <v-list-item-title style="color: white">
          {{ $t("menu.dividers.communication.manualIdentidad") }}
        </v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocumentNoOfi('OtrosR'); setActiveItem('OtrosR')"
        :class="{ 'active-item': activeItem === 'OtrosR' }"
        target="_blank">
        <v-list-item-title style="color: white">
          {{ $t("menu.dividers.communication.otrosRecursos") }}
        </v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocumentNoOfi('PlantillasP'); setActiveItem('PlantillasP')"
        :class="{ 'active-item': activeItem === 'PlantillasP' }"
        target="_blank">
        <v-list-item-title style="color: white">
          {{ $t("menu.dividers.communication.templates") }}
        </v-list-item-title>
      </v-list-item>
    </v-list-group>

    <!-- Eventos -->
    <v-list-item 
      @click="linkToDocumentNoOfi('FutureB'); setActiveItem('FutureB')"
      :class="{ 'active-item': activeItem === 'FutureB' }"
      target="_blank"
    >
      <v-list-item-icon class="mx-0">
        <v-icon dense color="iconColor">mdi-volume-medium</v-icon>
      </v-list-item-icon>

      <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
        {{ $t("menu.dividers.event") }}
      </v-list-item-title>
    </v-list-item>

    <!-- Formación -->
    <v-list-group 
      style="color: white"
      group
      no-action 
      :value="activeGroup === $t('menu.dividers.training.title')"
      @click="toggleGroupState($t('menu.dividers.training.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-pencil-box-multiple-outline</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.dividers.training.title") }}
        </v-list-item-title>
      </template>
      <v-list-item @click="linkToDocumentNoOfi('CursosO'); setActiveItem('CursosO')"
        :class="{ 'active-item': activeItem === 'CursosO' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">{{ $t("menu.dividers.training.courses") }}</v-list-item-title>
      </v-list-item>
      <v-list-item @click="linkToDocument('SolicitudF'); setActiveItem('SolicitudF')"
        :class="{ 'active-item': activeItem === 'SolicitudF' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">{{ $t("menu.dividers.training.request") }}</v-list-item-title>
      </v-list-item>

      <v-list-item @click="linkToDocumentNoOfi('PortalConocimiento'); setActiveItem('PortalConocimiento')"
        :class="{ 'active-item': activeItem === 'PortalConocimiento' }"
        target="_blank"
      >
        <v-list-item-title style="color: white">{{ $t("menu.dividers.training.portalConocimiento") }}</v-list-item-title>
      </v-list-item>
      
    </v-list-group>

    <!-- OTROS -->
    <v-list-item 
      style="color: white" 
      no-action 
      v-if="isAdmin || isPL || isValidator || isRC || isManager || isDirector || isComunicacion"
    >
      <div>
        <v-list-item-icon class="mx-0">
          <v-icon dense class="pt-5 ml-0 mb-0" v-if="mini" color="white">mdi-circle-small</v-icon>
        </v-list-item-icon>
        <v-list-item-title
          class="pt-0 mb-5 ml-1 font-weight-bold"
          v-if="!mini"
          style="color: white"
          >{{ $t("menu.others.title") }}
        </v-list-item-title>
      </div>
    </v-list-item>

    <!-- Project Leader -->
    <v-list-group 
      style="color: white" 
      group
      no-action 
      v-if="isPL" 
      :value="activeGroup === $t('menu.others.projectLeader.title')"
      @click="toggleGroupState($t('menu.others.projectLeader.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-lightning-bolt-circle</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.others.projectLeader.title") }}
        </v-list-item-title>
      </template>

      <v-list-item
        @click="saveAndRedirectPL(); setActiveItem('projectsPL')"
        :class="{ 'active-item': activeItem === 'projectsPL' }"
      >
        <v-list-item-title style="color: white">
          {{ $t("menu.others.projectLeader.projects") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link :to="{ name: 'validacionVacaciones' }" @click.native="setActiveItem('validacionVacaciones')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.projectLeader.holidaysValidator") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link to="/intranet/ia/validacion/responsableTécnico" @click.native="setActiveItem('IaValidationRT')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.projectLeader.IaValidation") }}
        </v-list-item-title>
      </v-list-item>

      <!-- Consultas Proyectos Subgroup PL -->
      <v-list-group 
        style="color: white" 
        sub-group 
        no-action
        :value="activeSubGroup === 'projectLeaderConsultsPL'"
        @click="toggleSubGroupState('projectLeaderConsultsPL')"
      >
        <template v-slot:activator>
          <v-list-item-title style="color: white">
            {{ $t("menu.others.projectLeader.consults.title") }}
          </v-list-item-title>
        </template>

        <!-- MENÚ LATERAL -> Project Leader/Consultas/DistribucionMensualIngresos -->
        <v-list-item @click="saveAndRedirectConsultaDistMenIngr('responsableTecnico')">
          <v-list-item-title style="color: white">
            {{ $t("menu.others.projectLeader.consults.monthlyIncomeDistribution") }}
          </v-list-item-title>
        </v-list-item>

        <v-list-item link to="/intranet/ia/consulta/responsableTécnico">
          <v-list-item-title style="color: white">
            {{ $t("menu.others.projectLeader.consults.IAs") }}
          </v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/gestionProyectos/responsableTécnico">
          <v-list-item-title style="color: white">
            {{ $t("menu.others.projectLeader.consults.projects") }}
          </v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/responsableTécnico">
          <v-list-item-title style="color: white">
            {{ $t("menu.others.projectLeader.consults.holidays") }}
          </v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>

    <!-- Espacio Validadores -->
    <v-list-group 
      style="color: white" 
      group
      no-action  
      v-if="isValidator"
      :value="activeGroup === $t('menu.others.validatorsSpace.title')"
      @click="toggleGroupState($t('menu.others.validatorsSpace.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-beaker-check-outline</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.others.validatorsSpace.title") }}
        </v-list-item-title>
      </template>
      <v-list-item link :to="{ name: 'validacionVacaciones' }" @click.native="setActiveItem('holidaysValidation')">
        <v-list-item-title style="color: white">{{
          $t("menu.others.validatorsSpace.holidaysValidation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link to="/intranet/ia/validacion/validador" @click.native="setActiveItem('IaValidation')">
        <v-list-item-title style="color: white">{{
          $t("menu.others.validatorsSpace.IaValidation")
        }}</v-list-item-title>
      </v-list-item>

      <v-list-group 
        style="color: white" 
        sub-group 
        no-action
        :value="activeSubGroup === $t('menu.others.validatorsSpace.consults.title')"
        @click="toggleSubGroupState($t('menu.others.validatorsSpace.consults.title'))"
      >
        <template v-slot:activator>
          <v-list-item-title style="color: white">
            {{ $t("menu.others.validatorsSpace.consults.title") }}
          </v-list-item-title>
        </template>
        <v-list-item link to="/intranet/ia/consulta/validador">
          <v-list-item-title style="color: white">
            {{ $t("menu.others.validatorsSpace.consults.IAs") }}
          </v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/validador">
          <v-list-item-title style="color: white">{{
            $t("menu.others.validatorsSpace.consults.holidays")
          }}</v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>

    <!-- Responsable comercial -->
    <v-list-group 
      style="color: white" 
      group
      no-action 
      v-if="isRC" 
      :value="activeGroup === $t('menu.others.comercialResponsable.title')"
      @click="toggleGroupState($t('menu.others.comercialResponsable.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-briefcase-variant</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color: white">
          {{ $t("menu.others.comercialResponsable.title") }}
        </v-list-item-title>
      </template>

      <v-list-item
        @click="saveAndRedirectRC(); setActiveItem('projectsRC')"
        :class="{ 'active-item': activeItem === 'projectsRC' }"
      >
        <v-list-item-title style="color: white">{{
          $t("menu.others.comercialResponsable.projects")
        }}</v-list-item-title>
      </v-list-item>

      <!-- Consultas Proyectos Subgroup RC -->
      <v-list-group 
        style="color: white" 
        sub-group 
        no-action
        :value="activeSubGroup === $t('menu.others.comercialResponsable.consults.title')"
        @click="toggleSubGroupState($t('menu.others.comercialResponsable.consults.title'))"
      >
        <template v-slot:activator>
          <v-list-item-title style="color: white">{{
            $t("menu.others.comercialResponsable.consults.title")
          }}</v-list-item-title>
        </template>

        <!-- MENÚ LATERAL -> Responsable Comercial/Consultas/DistribucionMensualIngresos -->
        <v-list-item @click = "saveAndRedirectConsultaDistMenIngr('responsableComercial')">
          <v-list-item-title style="color: white">{{
            $t("menu.others.comercialResponsable.consults.monthlyIncomeDistribution")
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
    <v-list-group 
      style="color:white" 
      group
      no-action 
      v-if="isManager" 
      :value="activeGroup === $t('menu.others.managers.title')"
      @click="toggleGroupState($t('menu.others.managers.title'))"
    >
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
        <v-list-item link :to="{ name: 'solicitudSobreesfuerzo', params: { originView: 'manager' } }" @click.native="setActiveItem('solicitudSobreesfuerzoM')">
          <v-list-item-title style="color:white">{{
              $t("menu.others.managers.overexertion.overexertion")
            }}</v-list-item-title>
        </v-list-item>
      <v-list-item link :to="{ name: 'validacionVacacionesManager' }" @click.native="setActiveItem('validacionVacacionesM')">
        <v-list-item-title style="color:white">{{
          $t("menu.others.managers.validation")
        }}</v-list-item-title>
      </v-list-item>
      <v-list-item link to="/intranet/ia/validacion/Manager" @click.native="setActiveItem('IaValidationM')">
        <v-list-item-title style="color:white">{{
          $t("menu.others.projectLeader.IaValidation")
        }}</v-list-item-title>
      </v-list-item>
      
      <v-list-group 
        style="color:white" 
        sub-group 
        no-action 
        :value="activeSubGroup === $t('menu.others.managers.consults.title')"
        @click="toggleSubGroupState($t('menu.others.managers.consults.title'))"
      >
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
    <v-list-group 
      style="color: white"
      group
      no-action 
      v-if="isDirector" 
      :value="activeGroup === $t('menu.others.directors.title')"
      @click="toggleGroupState($t('menu.others.directors.title'))"
    >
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

      <v-list-item 
        @click="saveAndRedirectDirector(); setActiveItem('projectsD')"
        :class="{ 'active-item': activeItem === 'projectsD' }"
      >
        <v-list-item-title style="color: white">{{
          $t("menu.others.directors.projects")
        }}</v-list-item-title>
      </v-list-item>

      <v-list-group 
        style="color: white" 
        sub-group 
        no-action 
        :value="activeSubGroup === $t('menu.others.directors.consults.title')"
        @click="toggleSubGroupState($t('menu.others.directors.consults.title'))"
      >
        <template v-slot:activator>
          <v-list-item-title style="color: white">
            {{ $t("menu.others.directors.consults.title") }}
          </v-list-item-title>
        </template>

        <!-- MENÚ LATERAL -> Directores/Consultas/DistribucionMensualIngresos -->
        <v-list-item @click = "saveAndRedirectConsultaDistMenIngr('director')">
          <v-list-item-title style="color: white">{{
            $t("menu.others.directors.consults.monthlyIncomeDistribution")
          }}</v-list-item-title>
        </v-list-item>

        <v-list-item link to="/intranet/ia/consulta/director">
          <v-list-item-title style="color: white">
            {{ $t("menu.others.directors.consults.IAs") }}
          </v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/gestionProyectos/director">
          <v-list-item-title style="color: white">{{
            $t("menu.others.directors.consults.costEffectiveness")
          }}</v-list-item-title>
        </v-list-item>
        <v-list-item link to="/intranet/vacaciones/consulta/director">
          <v-list-item-title style="color: white">
            {{ $t("menu.others.directors.consults.holidays") }}
          </v-list-item-title>
        </v-list-item>
      </v-list-group>
    </v-list-group>

    <!-- RRHH y Administracion -->
    <v-list-group 
      style="color:white" 
      group
      no-action 
      v-if="isAdmin" 
      :value="activeGroup === $t('menu.others.administrationRrhh.title')"
      @click="toggleGroupState($t('menu.others.administrationRrhh.title'))"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0">
          <v-icon dense color="iconColor">mdi-account-group-outline</v-icon>
        </v-list-item-icon>
        <v-list-item-title class="pl-3 menu-title-bold" style="color:white">
          {{ $t("menu.others.administrationRrhh.title") }}
        </v-list-item-title>
      </template>  
      <v-list-item link :to="{ name: 'calendario' }" @click.native="setActiveItem('calendario')">
        <v-list-item-title style="color:white">
          {{ $t("menu.others.administrationRrhh.calendar.title") }}
        </v-list-item-title>
      </v-list-item>    
      <v-list-item link :to="{ name: 'empleado' }" @click.native="setActiveItem('empleado')">
        <v-list-item-title style="color:white">
          {{ $t("menu.others.administrationRrhh.employees") }}
        </v-list-item-title>
      </v-list-item>
      <v-list-item link :to="{ name: 'empleadosDeManager'}" @click.native="setActiveItem('empleadosDeManager')">
        <v-list-item-title style="color:white">
          {{ $t("menu.others.administrationRrhh.employeeManager") }}
        </v-list-item-title>
      </v-list-item>

      <!-- empleados y equipos -->
      <v-list-group 
        style="color:white" 
        sub-group 
        no-action
        :value="activeSubGroup === 'EmployeesAndWorkteams'"
        @click="toggleSubGroupState('EmployeesAndWorkteams')"
      >
        <template v-slot:activator>
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.EmployeesAndWorkteams.title") }}
          </v-list-item-title>
        </template>

        <v-list-item link :to="{ name: 'EmpleadosEquipo' }">
        <v-list-item-title style="color:white">
          {{ $t("menu.others.administrationRrhh.EmployeesAndWorkteams.employeeWorkteam") }}
        </v-list-item-title>
        </v-list-item>

        <v-list-item link :to="{ name: 'PLEmpleadosEquipo' }">
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.EmployeesAndWorkteams.PLEmployeeWorkteam") }}
          </v-list-item-title>
        </v-list-item>
      </v-list-group>

      <v-list-group 
        style="color:white" 
        sub-group 
        no-action 
        :value="activeSubGroup === $t('menu.others.administrationRrhh.signing.title')"
        @click="toggleSubGroupState($t('menu.others.administrationRrhh.signing.title'))"
      >
        <template v-slot:activator>
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.signing.title") }}
          </v-list-item-title>
        </template>
        <v-list-item link :to="{ name: 'desgloseMensual' }">
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.signing.mensual") }}
          </v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'fichajes' }">
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.signing.signing") }}
          </v-list-item-title>
        </v-list-item>
        <v-list-item link :to="{ name: 'horasTotales' }">
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.signing.totalHours") }}
          </v-list-item-title>
        </v-list-item>        
        <v-list-item link :to="{ name: 'tarjetas' }">
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.signing.tarjets") }}
          </v-list-item-title>
        </v-list-item>
      </v-list-group>

      <!-- IAs -->
      <v-list-group 
        style="color:white" 
        sub-group 
        no-action 
        :value="activeSubGroup === $t('menu.others.administrationRrhh.menuIAs.title')"
        @click="toggleSubGroupState($t('menu.others.administrationRrhh.menuIAs.title'))"
      >
        <template v-slot:activator>
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.menuIAs.title") }}
          </v-list-item-title>
        </template>

        <v-list-item link :to="{ name: 'administracion' }">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.menuIAs.week")
          }}</v-list-item-title>
        </v-list-item>

        <v-list-item link :to="{ name: 'largoPlazo' }">
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.menuIAs.longTerm") }}
          </v-list-item-title>
        </v-list-item>
      </v-list-group>

      <v-list-item @click="() => { saveAndRedirectAdmin(); setActiveItem('administrationRRHH'); }">
        <v-list-item-title style="color:white">
          {{ $t("menu.others.administrationRrhh.projects") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link :to="{ name: 'solicitudVacacionesAdmin' }" @click.native="setActiveItem('solicitudVacacionesAdmin')">
        <v-list-item-title style="color:white">{{
          $t("menu.others.administrationRrhh.holidays")
        }}</v-list-item-title>
      </v-list-item>

      <v-list-item link :to="{ name: 'validacionVacacionesRRHH' }" @click.native="setActiveItem('validacionVacacionesRRHH')">
        <v-list-item-title style="color:white">{{
          $t("menu.others.administrationRrhh.validationHollidays")
        }}</v-list-item-title>
      </v-list-item>

      <v-list-item link :to="{ name: 'validacionSobreesfurzo' }" @click.native="setActiveItem('validacionSobreesfurzo')">
          <v-list-item-title style="color:white">{{
              $t("menu.others.administrationRrhh.overexertion.validateOverexertion")
          }}</v-list-item-title>
      </v-list-item>    

      
      <v-list-group 
        style="color:white" 
        sub-group 
        no-action
        :value="activeSubGroup === $t('menu.others.administrationRrhh.consults.title')"
        @click="toggleSubGroupState($t('menu.others.administrationRrhh.consults.title'))"
      >
        <template v-slot:activator>
          <v-list-item-title style="color:white">
          {{ $t("menu.others.administrationRrhh.consults.title") }}
          </v-list-item-title>
        </template>

        <!-- MENÚ LATERAL -> RRHH & Administración/Consultas/DistribucionMensualIngresos -->
        <v-list-item @click = "saveAndRedirectConsultaDistMenIngr('admin')">
          <v-list-item-title style="color:white">
            {{ $t( "menu.others.administrationRrhh.consults.monthlyIncomeDistribution" ) }}
          </v-list-item-title>
        </v-list-item>

         <v-list-item link to="/intranet/ia/consulta/administraciónRRHH">
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.consults.IAs") }}
          </v-list-item-title>
        </v-list-item>   
         <v-list-item link to="/intranet/gestionProyectos/administraciónRRHH">
          <v-list-item-title style="color:white">{{
            $t("menu.others.administrationRrhh.consults.projects")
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
          <v-list-item-title style="color:white">
            {{ $t("menu.others.administrationRrhh.consults.yieldDocument") }}
          </v-list-item-title>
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

    <!-- Mantenimiento Intranet -->
    <v-list-group 
      style="color: white" 
      group
      no-action 
      :value="activeGroup === $t('menu.others.maintenance.title')"
      @click="toggleGroupState($t('menu.others.maintenance.title'))"
      v-if="isAdmin || isComunicacion || isRC"
    >
      <template v-slot:activator>
        <v-list-item-icon class="mx-0"
          ><v-icon dense color="iconColor"
            >mdi-traffic-cone</v-icon
          ></v-list-item-icon
        >
        <v-list-item-title 
          class="pl-3 menu-title-bold" 
          style="color: white"
        >
          {{ $t("menu.others.maintenance.title")}}
        </v-list-item-title>
      </template>
      <v-list-item link v-if="isAdmin" :to="{ name: 'alarmas' }" @click.native="setActiveItem('alarmas')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.alerts") }}
        </v-list-item-title>
      </v-list-item>
      <v-list-item link v-if="isAdmin || isRC" :to="{ name: 'clientes' }" @click.native="setActiveItem('clientes')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.clients") }}
        </v-list-item-title>
      </v-list-item>
      <v-list-item link v-if="isAdmin" :to="{ name: 'compañia' }" @click.native="setActiveItem('compañia')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.company") }}
        </v-list-item-title>
      </v-list-item>
      <v-list-group 
        style="color: white" 
        v-if="isAdmin || isComunicacion"
        sub-group 
        no-action
        :value="activeSubGroup === $t('menu.others.maintenance.title')"
        @click="toggleSubGroupState($t('menu.others.maintenance.title'))"
      >
        <template v-slot:activator>
          <v-list-item-title 
            style="color: white"
          >
            {{ $t("menu.others.maintenance.communication.title") }}
          </v-list-item-title>
        </template>
          <v-list-item link :to="{ name: 'videos' }" @click.stop>
            <v-list-item-title style="color: white">
              {{ $t("menu.others.maintenance.communication.videos") }}</v-list-item-title>
          </v-list-item>
          <v-list-item link :to="{ name: 'documentos' }" @click.stop>
            <v-list-item-title style="color: white">
              {{ $t("menu.others.maintenance.communication.documents") }}
            </v-list-item-title>
          </v-list-item>
      </v-list-group>

      <v-list-item v-if="isAdmin" link :to="{ name: 'estadosOferta' }" @click.native="setActiveItem('estadosOferta')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.offertStatus") }}
        </v-list-item-title>
      </v-list-item>
      
      <v-list-item v-if="isAdmin" link :to="{ name: 'estadosProyecto' }" @click.native="setActiveItem('estadosProyecto')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.projectsStatus") }}
        </v-list-item-title>
      </v-list-item>
      
      <v-list-item link v-if="isAdmin" :to="{ name: 'puestos' }" @click.native="setActiveItem('puestos')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.stalls") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'roles' }" @click.native="setActiveItem('roles')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.roles") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'sectores' }" @click.native="setActiveItem('sectores')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.sections") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'tipoActividad' }"  @click.native="setActiveItem('tipoActividad')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.activityTypes") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'tipoCliente' }" @click.native="setActiveItem('tipoCliente')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.clientsType") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'tipoProyecto' }" @click.native="setActiveItem('tipoCliente')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.categoryProject") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'tipoDesarrollo' }" @click.native="setActiveItem('tipoCliente')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.projectType") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'unidadesEjecucion' }" @click.native="setActiveItem('tipoCliente')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.units") }}
        </v-list-item-title>
      </v-list-item>

      <v-list-item link v-if="isAdmin" :to="{ name: 'lineasNegocio' }" @click.native="setActiveItem('tipoCliente')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.businessLines") }}
        </v-list-item-title>
      </v-list-item>
      
      <v-list-item link v-if="isAdmin" :to="{ name: 'valores' }" @click.native="setActiveItem('tipoCliente')">
        <v-list-item-title style="color: white">
          {{ $t("menu.others.maintenance.values") }}
        </v-list-item-title>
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
      isGroupOpen: false,
      isSubGroupOpen: false,
      activeGroup: localStorage.getItem('activeGroup') || null,
      activeSubGroup: localStorage.getItem('activeSubGroup') || null,
      activeItem: null,
      isAdmin: false,
      isValidator: false,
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
    toggleGroupState(groupName) {
      if (this.isGroupOpen === groupName) {
        this.isGroupOpen = null;
        this.activeSubGroup = null;
        localStorage.removeItem("activeGroup");
        localStorage.removeItem("activeSubGroup");
      } else {
        this.activeSubGroup = null;
        this.isGroupOpen = groupName;
        localStorage.setItem("activeGroup", groupName);
      }
    },
    toggleSubGroupState(subGroupName) {
      if (this.isSubGroupOpen === subGroupName) {
        this.isSubGroupOpen = null;
        localStorage.removeItem("activeSubGroup");
      } else {
        this.isSubGroupOpen = subGroupName;
        localStorage.setItem("activeSubGroup", subGroupName);
      }
    },
    setActiveItem(item) {
      this.activeItem = item;
      this.closeAllSubGroups();
    },
    closeAllGroups() {
      this.isGroupOpen = null;
      this.isSubGroupOpen = null;
      this.activeGroup = null;
      this.activeSubGroup = null;
      localStorage.removeItem("activeGroup");
      localStorage.removeItem("activeSubGroup");
    },
    closeAllSubGroups() {
      this.activeSubGroup = null;
      localStorage.removeItem("activeSubGroup");
    },
    /*********************************************************************
     * Modificación: se han implementado los métodos para identificar    *
     * de que URL se proviene para diferenciar los roles de RC y PL      *
     *********************************************************************/
    saveAndRedirectRC() {
        this.limpiarVariablesSesion(); //Limpia variable de sesión
        sessionStorage.setItem('responsableComercial', true) //Selecciona opción del menú lateral y guarda la opción.
        this.$router.push('/intranet/gestionProyectos/responsableComercial/proyectos');        
    },
    saveAndRedirectPL() {
      const targetRoute = '/intranet/gestionProyectos/responsableTécnico/proyectos';
      if (this.$route.path !== targetRoute) {
        this.limpiarVariablesSesion();
        sessionStorage.setItem('responsableTecnico', true);
        this.$router.push(targetRoute);
      }
    },
    saveAndRedirectAdmin() {
        this.limpiarVariablesSesion();
        sessionStorage.setItem('admin', true)
        this.$router.push('/intranet/gestionProyectos/rrhh/proyectos');        
    },

    saveAndRedirectDirector() {
        this.limpiarVariablesSesion();
        sessionStorage.setItem('admin', true)
        sessionStorage.setItem('director', true)
        this.$router.push('/intranet/gestionProyectos/director/proyectos');        
    },

    /**
     * Método que recibe como parámetro el rol que vamos a guardar en el almacenamiento de sesión. Elimina las variables de sesión existente 
     * y redirige al usuario a la página correspondiente. 
     * @param {*} rol rol del empleado que corresponde con la sección del menú lateral por la que ha accedido a Distribución Mensual Ingresos
     */
    saveAndRedirectConsultaDistMenIngr(rol) {
      this.limpiarVariablesSesion(); // Limpia variables anteriores
      sessionStorage.setItem(rol, true); // Guarda el nuevo rol en la sessionStorage
      this.$router.push('/intranet/gestionProyectos/consulta/consultaRentabilidad')
        .catch(err => {
          if (err.name !== 'NavigationDuplicated') {
            console.error(err); // Solo registra errores distintos a NavigationDuplicated
          }
      });        
    },

    saveAndRedirectMantenimientoClientesRC() {
        this.$router.push('/intranet/mantenimiento/clientes');        
    },

    limpiarVariablesSesion(){
        sessionStorage.removeItem('responsableTecnico')
        sessionStorage.removeItem('responsableComercial')
        sessionStorage.removeItem('admin')
        sessionStorage.removeItem('director')
    },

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
      this.$store.dispatch('AUTH_LOGOUT');
      localStorage.removeItem("activeGroup");
      localStorage.removeItem("activeSubGroup");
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
        if (i.nombre === "ROLE_ADMIN") this.isAdmin = true;
        if (i.nombre === "ROLE_RESP_COMERCIAL") this.isRC = true;
        if (i.nombre === "ROLE_VALIDADOR") this.isValidator = true;
        if (i.nombre === "ROLE_COMUNICACION") this.isComunicacion = true;
        if (i.nombre === "ROLE_DIRECTOR") this.isDirector = true;
        if (i.nombre === "ROLE_JEFE_PROYECTO") this.isPL = true;
        if (i.nombre === "ROLE_MANAGER") this.isManager = true;
      }
    },
    linkToDocument(tipoDocumento, oficinaId) {
      let idOficina = JSON.parse(this.$store.getters.user).oficina.idOficina
      comunicacionService
        .getUrlByNameAndIdOficina(idOficina, tipoDocumento)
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
      document.documentElement.style.setProperty('--list-item-title-color', this.$vuetify.theme.dark? 'white' : 'black');
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.getRoles();
    this.getUserLoggedIn();

    this.activeGroup = localStorage.getItem('activeGroup');
    this.activeSubGroup = localStorage.getItem('activeSubGroup');
  }
};
</script>
<style lang="scss">
  .v-list-item__title {
    font-size: 14px !important;
    color: var(--list-item-title-color)!important;
  }
  .v-list-group__header__append-icon {
    min-width: 0 !important;
  }
  .v-list-item__icon i {
    color: white !important;
  }
  .active-item {
    background-color: rgba(255, 255, 255, 0.25);
    color: var(--v-primary-base);
  }
</style>