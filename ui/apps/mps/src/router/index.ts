import {createRouter, createWebHistory} from 'vue-router'

export const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {path: '/', redirect: '/sales-orders'},
        {path: '/order-executions', name: 'OrderExecutions', component: () => import('../pages/OrderExecutionsPage.vue')},
        {path: '/customers', component: () => import('../../../basic-data/src/pages/CustomersPage.vue')},
        {
            path: '/sales-orders',
            alias: '/ibp/order-information',
            component: () => import('../../../basic-data/src/pages/SalesOrdersPage.vue')
        },
        {path: '/demands', component: () => import('../../../basic-data/src/pages/DemandsPage.vue')}
    ]
})
