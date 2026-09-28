import {createRouter, createWebHistory} from 'vue-router'
import WorkflowShell from '../components/WorkflowShell.vue'
import WorkflowBusinessTypesPage from '../pages/WorkflowBusinessTypesPage.vue'
import WorkflowFormDesignerPage from '../pages/WorkflowFormDesignerPage.vue'
import WorkflowProcessDesignerPage from '../pages/WorkflowProcessDesignerPage.vue'
import WorkflowMyApplicationsPage from '../pages/WorkflowMyApplicationsPage.vue'
import WorkflowTaskCenterPage from '../pages/WorkflowTaskCenterPage.vue'
import WorkflowApplicationDetailPage from '../pages/WorkflowApplicationDetailPage.vue'
import WorkflowStartPage from '../pages/WorkflowStartPage.vue'
import WorkflowOutboxAdminPage from '../pages/WorkflowOutboxAdminPage.vue'

export default createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [{
        path: '/',
        component: WorkflowShell,
        redirect: '/tasks',
        children: [
            {path: 'business-types', component: WorkflowBusinessTypesPage},
            {path: 'forms', component: WorkflowFormDesignerPage},
            {path: 'processes', component: WorkflowProcessDesignerPage},
            {path: 'start', component: WorkflowStartPage},
            {path: 'applications', component: WorkflowMyApplicationsPage},
            {path: 'tasks', component: WorkflowTaskCenterPage},
            {path: 'applications/:applicationId', component: WorkflowApplicationDetailPage},
            {path: 'outbox', component: WorkflowOutboxAdminPage}
        ]
    }]
})
