<template>
  <div>
    <v-row>
      <v-col cols="12" md="10" sm="10">
        <Calendar 
            class="mt-3"
            :key="calendarKey"
            :data-source="dataSourceCalendar"
            :language="$i18n.locale"
            :min-date="limitDates ? new Date(new Date().getFullYear()-1,0,1) : null"
            :max-date="limitDates ? new Date(new Date().getFullYear()+1,11,31) : null"
            :year="selectedYear"
            render-style="custom"
            :custom-day-renderer="customDayRender"
            :allow-overlap="allowOverlap"
            @select-range="daysSelected"
            @click-day="daysSelected"
            @year-changed.self="changeCalendarYear"
        >
        </Calendar>
      </v-col>
      <v-col cols="12" md="2" sm="2">
        <div class="leyenda">
          <v-row v-if="!isDark" class="mb-6">
            <span style="background-color: #E6FBFE; border-radius: 3px; padding-right:19px; margin-right:5px"></span>
            {{  $t('lWorkingScheduleSpecial') }}
          </v-row>
          <v-row v-else class="mb-6">
            <span style="background-color: #123142; border-radius: 3px; padding-right:19px; margin-right:5px"></span>
            {{  $t('lWorkingScheduleSpecial') }}
          </v-row>
          <v-row class="mb-6">
            <span style="background-color: #026FC1; border-radius: 3px;  padding-right:19px; margin-right:5px"></span>
            {{ $t('lDayFuture') }}
          </v-row>
          <v-row class="mb-6">
            <span style="background-color: #F5207C; border-radius: 3px; padding-right:19px; margin-right:5px"></span>
            {{ $t('lDayFestive') }}
          </v-row>
          <v-row>
            <span style="background-color: #909090; border-radius: 3px; padding-right:19px; margin-right:5px" ></span>
            {{ $t('lExpiration') }}
          </v-row>
        </div>
      </v-col>
    </v-row>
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
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  }
}
</script>

<style scoped>
.leyenda{
  margin-top: 220px;
  margin-left: 20px;
  font-size: 100%;
}
@media(max-width: 1700px){
  .leyenda{
    margin-top: 380px;
    margin-left: 20px;
    font-size: 90%;
  }
}
@media(max-width: 1100px){
  .leyenda{
    margin-top: 380px;
    margin-left: 20px;
    font-size: 80%;
  }
}
@media(max-width: 1030px){
  .leyenda{
    margin-top: 380px;
    margin-left: 10px;
    font-size: 70%;
  }
}
@media(max-width: 940px){
  .leyenda{
    margin-top: 400px;
    margin-left: 10px;
    font-size: 60%;
  }
}
</style>