import {createApp} from 'vue'
import App from './App.vue'
import router from './router'
import '@hk/ui/theme.css'
import '../../shared/standard-page.css'
import './assets/workflow-ui.css'

createApp(App).use(router).mount('#app')
