import Vue from "vue";
import "./plugins/axios";
import App from "./App.vue";
import router from "./router";
import store from "./store";
import vuetify from "./plugins/vuetify";
import { i18n } from "@/plugins/i18n"
import VueSweetalert2 from 'vue-sweetalert2'
import "./scss/intranetv3.scss"
import "./assets/GlobalStyles.css"

Vue.config.productionTip = false;
Vue.use(VueSweetalert2)


router.afterEach((to, from) => {
  Vue.nextTick(() => {
    document.title = 'Intranet - FS'
  })
})

new Vue({
  router,
  store,
  vuetify,
  i18n,
  render: h => h(App)
}).$mount("#app");
