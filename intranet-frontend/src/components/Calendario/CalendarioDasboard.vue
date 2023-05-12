<template>
  <v-row class="fill-height">
    <v-col>
      <v-sheet height="64" id="sheetCalendario">
        <v-toolbar
            flat
        >
          <v-btn
              outlined
              class="mr-4"
              color="grey darken-2"
              @click="setToday"
          >
            Today
          </v-btn>
          <v-btn
              fab
              text
              small
              color="grey darken-2"
              @click="prev"
          >
            <v-icon small>
              mdi-chevron-left
            </v-icon>
          </v-btn>
          <v-select
              v-model="type"
              :items="types"
              dense
              outlined
              hide-details
              class="ma-2"
              label="type"
          ></v-select>
          <v-btn
              fab
              text
              small
              color="grey darken-2"
              @click="next"
          >
            <v-icon small>
              mdi-chevron-right
            </v-icon>
          </v-btn>
          <v-toolbar-title v-if="$refs.calendar">
            {{ $refs.calendar.title }}
          </v-toolbar-title>


        </v-toolbar>
      </v-sheet>
      <v-sheet height="600">
        <v-calendar
            ref="calendar"
            v-model="focus"
            color="primary"
            :style="{'background-dark-card-calendar': isDark,'background-light-card-calendar': !isDark}"
            :events="events"
            :event-color="getEventColor"
            :type="type"
            @click:event="showEvent"
            @click:more="viewDay"
            @click:date="viewDay"

        ></v-calendar>
        <v-menu
            v-model="selectedOpen"
            :close-on-content-click="false"
            :activator="selectedElement"
            offset-x
        >
          <v-card
              id="cardInfoSolVacaciones"
              :style="{'background-dark-card-calendar': isDark,'background-light-card-calendar': !isDark}"
              min-width="350px"
              flat
          >
            <v-toolbar
                :color="this.getEventColor(selectedEvent)"
            >
              <v-btn icon>
                <v-icon>mdi-pencil</v-icon>
              </v-btn>
              <v-toolbar-title v-html="selectedEvent.name"></v-toolbar-title>
              <v-spacer></v-spacer>
              <v-btn icon>
                <v-icon>mdi-heart</v-icon>
              </v-btn>
              <v-btn icon>
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </v-toolbar>

            <div class="pa-5">
              <span style="white-space: pre-line" v-html="selectedEvent.details"
              ></span>

              <v-btn
                  class="mt-3"
                  right
                  :color="this.getEventColor(selectedEvent)"
                  @click="selectedOpen = false"
              >
                Cancel
              </v-btn>
            </div>
          </v-card>
        </v-menu>
      </v-sheet>
    </v-col>
  </v-row>
</template>


<script>
export default {
  name:'CalendarioDashboard.vue',
  props: {
    events:{Type: Array}
  },
  data: () => ({
    focus: '',

    type: 'month',
    types: ['month', 'week', 'day', '4day'],

    selectedEvent: {},
    selectedElement: null,
    selectedOpen: false,
    colors: ['blue', 'indigo', 'deep-purple', 'cyan', 'green', 'orange', 'grey darken-1'],
    names: ['Meeting', 'Holiday', 'PTO', 'Travel', 'Event', 'Birthday', 'Conference', 'Party'],
  }),
  mounted () {
    this.$refs.calendar.checkChange()
  },
  computed:{
    isDark() {
      return this.$vuetify.theme.dark
    },
  },
  methods: {
    defaultEvents(){
      return []
    },
    viewDay ({ date }) {
      this.focus = date
      this.type = 'day'
    },
    getEventColor (event) {
      if (event.estado === 'Validada'){
        return '#026FC1'
      }else if (event.estado === 'Disfrutada'){
        return '#51B44E'
      }else if(event.estado === 'Pendiente'){
        return '#FBBB61'
      }
    },
    setToday () {
      this.focus = ''
    },
    prev () {
      this.$refs.calendar.prev()
    },
    next () {
      this.$refs.calendar.next()
    },
    showEvent ({ nativeEvent, event }) {
      const open = () => {
        this.selectedEvent = event
        this.selectedElement = nativeEvent.target
        requestAnimationFrame(() => requestAnimationFrame(() => this.selectedOpen = true))
      }

      if (this.selectedOpen) {
        this.selectedOpen = false
        requestAnimationFrame(() => requestAnimationFrame(() => open()))
      } else {
        open()
      }

      nativeEvent.stopPropagation()
    },
  },
}
</script>

<style scoped>

</style>