import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import 'ui';
import './assets/auth-form.css';
createApp(App).use(router).mount('#app');
