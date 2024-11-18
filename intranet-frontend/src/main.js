import Vue from "vue";
import "./plugins/axios";
import App from "./App.vue";
import router from "./router";
import store from "./store";
import vuetify from "./plugins/vuetify";
import { i18n } from "@/plugins/i18n";
import "./scss/intranetv3.scss";

Vue.config.productionTip = false;

router.afterEach((to, from) => {
    Vue.nextTick(() => {
        document.title = 'Intranet - FS'
    });
});

new Vue({
    router,
    store,
    vuetify,
    i18n,
    render: h => h(App)
}).$mount("#app");
