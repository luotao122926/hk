import {createApp} from 'vue'
import App from './App.vue'
import router from './router'
import {installRenderPerformance} from './utils/renderPerformance'
import '@hk/ui/theme.css'
import './assets/system-ui.css'
import '../../shared/standard-page.css'

const app = createApp(App)
installRenderPerformance(app, router)
app.use(router).mount('#app')
