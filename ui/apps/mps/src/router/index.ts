import {createRouter, createWebHistory} from 'vue-router'

export const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {path: '/item-routing-stages', name: 'ItemRoutingStages', component: () => import('../pages/ItemRoutingStagesPage.vue')},
        {path: '/outsourcing-capacities', name: 'OutsourcingCapacities', component: () => import('../pages/OutsourcingCapacitiesPage.vue')},
        {path: '/process-segments', name: 'ProcessSegments', component: () => import('../pages/ProcessSegmentsPage.vue')},
        {path: '/outsourcing-quotas', name: 'OutsourcingQuotas', component: () => import('../pages/OutsourcingQuotasPage.vue')},
        {path: '/tools', name: 'Tools', component: () => import('../pages/ToolsPage.vue')},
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
