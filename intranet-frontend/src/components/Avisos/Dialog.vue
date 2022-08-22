<template>
  <div>
  <v-dialog v-if="!persistent" v-model="active" width="500px" @click:outside="isDimissed">
    <v-card color="background1">
      <div class="py-10 px-10">
      <v-row class="d-flex flex-row justify-center mb-3">
        <v-icon v-if="icon == 'question'" size="90" class="text_light">mdi-help-circle-outline</v-icon>
        <v-icon v-else-if="icon == 'success'" size="90" style="color: yellowgreen">mdi-check-circle-outline</v-icon>
        <v-icon v-else-if="icon == 'error'" size="90" style="color: red">mdi-close-circle-outline</v-icon>
        <v-icon v-else-if="icon == 'warning'" size="90" style="color: goldenrod">mdi-alert-circle-outline</v-icon>
      </v-row>
      <v-row class="d-flex flex-row justify-center mb-3">
        <h2 class="mx-5" style="text-align: center !important;">{{this.title}}</h2>
      </v-row>
      <v-row class="d-flex flex-row justify-center mb-5">
        <span class="mx-5" style="text-align: center !important;">{{this.string}}</span>
      </v-row>
      <!--<v-btn @click="!isActive">Click out</v-btn>-->
        <v-row v-if="flagButtonYesOrNo" class="d-flex flex-row justify-center">
          <v-btn class="mr-3" color="primary" @click="confirm">{{ this.$t('bYes') }}</v-btn>
          <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="denied">{{ this.$t('bNo') }}</v-btn>
        </v-row>
      </div>
    </v-card>
  </v-dialog>
  <v-dialog v-if="persistent" persistent v-model="active" width="500px" >
    <v-card color="background1">
      <div class="py-10 px-10">
        <v-row class="d-flex flex-row justify-center mb-3">
          <v-icon v-if="icon == 'question'" size="90" class="text_light">mdi-help-circle-outline</v-icon>
          <v-icon v-else-if="icon == 'success'" size="90" style="color: yellowgreen">mdi-check-circle-outline</v-icon>
          <v-icon v-else-if="icon == 'error'" size="90" style="color: red">mdi-close-circle-outline</v-icon>
        </v-row>
        <v-row class="d-flex flex-row justify-center mb-3">
          <h2>{{this.title}}</h2>
        </v-row>
        <v-row class="d-flex flex-row justify-center mb-5">
          <span>{{this.string}}</span>
        </v-row>
        <!--<v-btn @click="!isActive">Click out</v-btn>-->
        <v-row v-if="flagButtonYesOrNo" class="d-flex flex-row justify-center">
          <v-btn class="mr-3" color="primary" @click="confirm">{{ this.$t('bYes') }}</v-btn>
          <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="denied">{{ this.$t('bNo') }}</v-btn>
        </v-row>
      </div>
    </v-card>
  </v-dialog>
  </div>
</template>
<script>
export default {
  name: 'DialogAvisos',
  props:{
    persistent: {Type: Boolean, default: false},
    title: {Type: String, required: false},
    string:{Type: String, required: false},
    icon:{Type: String, required: false},
    flagButtonYesOrNo:{Type: Boolean, required:false},



  },
  data(){
    return{
      resultYesOrNo:{
        value:'',
        isConfirmed:'',
        isDenied:'',
        isDimissed:''
      },
      resultDimissed:{
        dimiss:'',
        isConfirmed:'',
        isDenied:'',
        isDimissed:''
      },
      active: false,
      resolve: null
    }
  },
  methods:{
    popUp(){
      this.active = true
    },
    popUpPromise(){
      this.active = true
      return new Promise( (resolve, reject) => { this.resolve = resolve })
    },
    confirm() {
      console.log('si')
      this.active = false
      this.resultYesOrNo.isConfirmed = true
      this.resultYesOrNo.isDenied = false
      this.resultYesOrNo.isDismissed = false
      this.resultYesOrNo.value = true
      this.resolve(this.resultYesOrNo)
    },
    denied(){
      console.log('no')
      this.active = false
      this.resultYesOrNo.isConfirmed = false
      this.resultYesOrNo.isDenied = true
      this.resultYesOrNo.isDismissed = false
      this.resultYesOrNo.value = false
      this.resolve(this.resultYesOrNo)
    },
    isDimissed(){
      if(this.flagButtonYesOrNo){
        this.resultDimissed.dimiss = 'backdrop'
        this.resultDimissed.isConfirmed = false
        this.resultDimissed.isDenied = false
        this.resultDimissed.isDimissed = true
        this.resolve(this.resultDimissed)
      }
    }
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  }
}
</script>