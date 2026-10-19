import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import '@hk/ui';
import './assets/auth-form.css';
createApp(App).use(router).mount('#app');
