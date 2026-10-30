import {createApp} from 'vue'
import App from './App.vue'
import '@hk/ui/theme.css'
import '../../shared/system-ui.css'
import '../../basic-data/src/assets/basic-data-ui.css'
import {router} from './router'

createApp(App).use(router).mount('#app')
