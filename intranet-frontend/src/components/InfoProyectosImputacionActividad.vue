<template>

    <!-- TODO: Componentizar este v-dialog -->
    <v-card id="info-proyectos-imputacion-actividad" class="py-6" color="background3">
      <h2 class="ml-10 mt-1 mb-6">{{ $t('lActivityDescription') }}</h2>
      <hr>
      <v-spacer />
      <h3 class="ml-10 mt-6">{{ $t('lProject0') }}</h3>
      <v-data-table
          class="mx-10 mt-5 mb-10"
          :headers="headersProyecto0"
          :items="itemsProyecto0"
          :class="{headerTablaDark: isDark, headerTablaLight: !isDark}"
          disable-pagination
          hide-default-footer>
      </v-data-table>
      <v-spacer></v-spacer>
      <h3 class="ml-10 mt-3">{{ $t('lOtherProjects') }}</h3>
      <v-data-table
          class="mx-10 mt-5 mb-10"
          :headers="headersProyecto0"
          :items="itemsOtrosProyectos"
          :class="{headerTablaDark: isDark, headerTablaLight: !isDark}"
          disable-pagination
          hide-default-footer>
      </v-data-table>
    </v-card>

</template>
<script>

export default {
  name: 'InfoActividad',
  data(){
    return{
      headersProyecto0:[
        {text: this.$t('lActivityIA')  , value: 'actividad',sortable: false, align: 'left', class: 'headerTableColor'},
        {text: this.$t('lDescription')  , value: 'descripcion',sortable: false, align: 'left', class: 'headerTableColor'},
      ],
      itemsProyecto0:[
        {actividad: this.$t('tHolidays'), descripcion: this.$t('lHolidaysDescription')},
        {actividad: this.$t('lOfficialHolidays'), descripcion: this.$t('lOfficialHolidaysDescription')},
        {actividad: this.$t('lDisease'), descripcion: this.$t('lDiseaseDescription')},
        {actividad: this.$t('lRegulatoryPermits'), descripcion: this.$t('lRegulatoryPermitsDescription')},
        {actividad: this.$t('lInternalTraining'), descripcion: this.$t('lInternalTrainingDescription')},
        {actividad: this.$t('lExternalTraining'), descripcion: this.$t('lExternalTrainingDescription')},
        {actividad: this.$t('lMeetingsClientSuplier'), descripcion: this.$t('lMeetingsClientSuplierDescription')},
        {actividad: this.$t('lInternalMeetings'), descripcion: this.$t('lInternalMeetingsDescirption')},
        {actividad: this.$t('lUnitOrganizationPlanning'), descripcion: this.$t('lUnitOrganizationPlanningDescription')},
        {actividad: this.$t('lInformationDocumentationSearch'), descripcion: this.$t('lInformationDocumentationSearchDescription')},
        {actividad: this.$t('lUnassignedTime'), descripcion: this.$t('lUnassignedTimeDescription')},
        {actividad: this.$t('lSelectionInterviews'), descripcion: this.$t('lSelectionInterviewsDescription')},
        {actividad: this.$t('lDaysFS'), descripcion: this.$t('lDaysFSDescription')},
        {actividad: this.$t('lOverexertionDaysCompensation'), descripcion: this.$t('lOverexertionDaysCompensationDescription')},
        {actividad: this.$t('lAdditionalVacationDays'), descripcion: this.$t('lAdditionalVacationDaysDescription')},
        {actividad: this.$t('lAtItPermissions'), descripcion: this.$t('lAtItPermissionsDescription')},
        {actividad: this.$t('lMartenityPaternityPermissions'), descripcion: this.$t('lMartenityPaternityPermissionsDescription')},
        {actividad: this.$t('lMarriagePermit'), descripcion: this.$t('lMarriagePermitDescription')},
        {actividad: this.$t('lManagement'), descripcion: this.$t('lManagement')},
        {actividad: this.$t('lCommercialActivityPresale'), descripcion: this.$t('lCommercialActivityPresaleDescription0')},
      ],
      itemsOtrosProyectos:[
        {actividad: this.$t('lCommercialActivityPresale'), descripcion: this.$t('lCommercialActivityPresaleDescription')},
        {actividad: this.$t('lProjectDevelopment'), descripcion: this.$t('lProjectDevelopmentDescription')},
      ],

    }

  },

  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  },

}

</script>