import { createRouter, createWebHistory } from 'vue-router';
export const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {path: '/pool-item-matrices', component: () => import('../pages/PoolItemMatricesPage.vue')},
        {path: '/pool-capacity-buckets', component: () => import('../pages/PoolCapacityBucketsPage.vue')},
        {path: '/resource-pools', component: () => import('../pages/ResourcePoolsPage.vue')},
        {path: '/resources', component: () => import('../pages/ResourcesPage.vue')},
        { path: '/', redirect: '/production-lines' },
        { path: '/production-lines', component: () => import('../pages/ProductionLinesPage.vue') },
        { path: '/organizations', component: () => import('../pages/OrganizationsPage.vue') },
        { path: '/warehouses', component: () => import('../pages/WarehousesPage.vue') },
        { path: '/item-warehouses', component: () => import('../pages/ItemWarehousesPage.vue') },
        { path: '/plan-locations', component: () => import('../pages/PlanLocationsPage.vue') },
        { path: '/plan-units', component: () => import('../pages/PlanUnitsPage.vue') },
        { path: '/plan-parameters', component: () => import('../pages/PlanParametersPage.vue') },
        {path: '/inventory-balances', component: () => import('../pages/InventoryBalancesPage.vue')},
        {path: '/in-transit-inventories', component: () => import('../pages/InTransitInventoriesPage.vue')},
        {path: '/wip-inventories', component: () => import('../pages/WipInventoriesPage.vue')},
        { path: '/customers', component: () => import('../../../demand/src/pages/CustomersPage.vue') },
        { path: '/product-families', component: () => import('../pages/ProductFamiliesPage.vue') },
        { path: '/items', component: () => import('../pages/ItemsPage.vue') },
        { path: '/item-substitutes', component: () => import('../pages/ItemSubstitutesPage.vue') },
        { path: '/item-specifications', component: () => import('../pages/ItemSpecificationsPage.vue') },
        { path: '/product-group-specifications', component: () => import('../pages/ProductGroupSpecificationsPage.vue') },
        { path: '/equipments', component: () => import('../pages/EquipmentsPage.vue') },
        { path: '/tools', component: () => import('../pages/ToolsPage.vue') },
        { path: '/ibp/standard-bom-data', component: () => import('../pages/StandardBomsPage.vue') }
    ]
});
