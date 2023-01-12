<template>
  <div>
    <v-row class="mx-3 d-flex flex-row justify-space-between">
      <v-col class="text-center" v-if="!isDark">
        {{  $t('lWorkingScheduleReduced') }}
        <span style="background-color: #efe6ff; border-radius: 3px; padding-left:19px; margin-left:5px"></span>
      </v-col>
      <v-col class="text-center" v-else>
        {{  $t('lWorkingScheduleReduced') }}
        <span style="background-color: #150038; border-radius: 3px; padding-left:19px; margin-left:5px"></span>
      </v-col>
      <v-col class="text-center" v-if="!isDark">
        {{  $t('lWorkingScheduleIntensive') }}
        <span style="background-color:#E6FBFE;  border-radius: 3px; padding-left:19px; margin-left:5px"></span>
      </v-col>
      <v-col class="text-center" v-else>
        {{  $t('lWorkingScheduleIntensive') }}
        <span style="background-color: #123142; border-radius: 3px; padding-left:19px; margin-left:5px"></span>
      </v-col>
      <v-col class="text-center">
        {{ $t('lDayFuture') }}
        <span style="background-color:#026FC1; border-radius: 3px;  padding-left:19px; margin-left:5px"></span>
      </v-col>
      <v-col class="text-center">
        {{ $t('lDayFestive') }}
        <span style="background-color:#F5207C; border-radius: 3px; padding-left:19px; margin-left:5px"></span>
      </v-col>
      <v-col class="text-center">
        {{ $t('lExpiration') }}
        <span style="background-color: #909090; border-radius: 3px; padding-left:19px; margin-left:5px" ></span>
      </v-col>
    </v-row>
    <Calendar
        v-if="limitDates"
        class="mt-3"
        :key="calendarKey"
        :data-source="dataSourceCalendar"
        :language="$i18n.locale"
        :min-date="new Date(new Date().getFullYear()-1,0,1)"
        :max-date="new Date(new Date().getFullYear()+1,11,31)"
        :year="selectedYear"
        render-style="custom"
        :custom-day-renderer="customDayRender"
        :allow-overlap="allowOverlap"
        @select-range="daysSelected"
        @click-day="daysSelected"
        @year-changed.self="changeCalendarYear"
    >
    </Calendar>
    <Calendar
        v-else
        class="mt-3"
        :key="calendarKey"
        :data-source="dataSourceCalendar"
        :language="$i18n.locale"
        :year="selectedYear"
        render-style="custom"
        :custom-day-renderer="customDayRender"
        :allow-overlap="allowOverlap"
        @select-range="daysSelected"
        @click-day="daysSelected"
        @year-changed.self="changeCalendarYear"
    >
    </Calendar>
  </div>
</template>
<script>
import Calendar from 'v-year-calendar'
export default {
  components:{
    Calendar,
  },
  props:{
    limitDates:{Type: Boolean, default:true},
    isCalendarLoaded:{Type:Boolean, requiered: true},
    dataSourceCalendar:{Type:Array, required: true},
    customDayRender:{Type: Function, required: true},
    calendarKey:{Type: Number},
    selectedYear:{Type: Number},
    allowOverlap:{Type:Boolean},
    changeCalendarYear:{Type: Function, required: false},
    daysSelected:{Type: Function, required: false,}
  },
  data(){
    return{

    }
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  }
}

</script>