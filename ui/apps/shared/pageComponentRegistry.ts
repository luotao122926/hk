import ResourceCalendarInstancesPage from '../basic-data/src/pages/ResourceCalendarInstancesPage.vue'
import ShiftGroupCalendarInstancesPage from '../basic-data/src/pages/ShiftGroupCalendarInstancesPage.vue'
import PoolConsumablesPage from '../basic-data/src/pages/PoolConsumablesPage.vue'
import TransferPathsPage from '../basic-data/src/pages/TransferPathsPage.vue'
import SupplyMethodsPage from '../basic-data/src/pages/SupplyMethodsPage.vue'
import ResourcePoolsPage from '../basic-data/src/pages/ResourcePoolsPage.vue'
import ShiftRulesPage from '../basic-data/src/pages/ShiftRulesPage.vue'
import HolidayRulesPage from '../basic-data/src/pages/HolidayRulesPage.vue'
import ExceptionCalendarsPage from '../basic-data/src/pages/ExceptionCalendarsPage.vue'
import PoolItemMatricesPage from '../basic-data/src/pages/PoolItemMatricesPage.vue'
import PoolCapacityBucketsPage from '../basic-data/src/pages/PoolCapacityBucketsPage.vue'
import ResourcesPage from '../basic-data/src/pages/ResourcesPage.vue'
import {type Component, defineAsyncComponent} from 'vue'
import type {PermissionPage} from 'core'
import {isRetiredPage, normalizePageIdentifier} from './pageNavigationResources'
// 工作流页面在系统/业务平台嵌入时也需要加载其公共视觉令牌和布局样式。
import '../workflow/src/assets/workflow-ui.css'

const OrderExecutionsPage = defineAsyncComponent(() => import('../mps/src/pages/OrderExecutionsPage.vue'))
const PlanPeriodPage = defineAsyncComponent(() => import('../basic-data/src/pages/PlanPeriodPage.vue'))
const SuppliersPage = defineAsyncComponent(() => import('../basic-data/src/pages/SuppliersPage.vue'))
const CustomersPage = defineAsyncComponent(() => import('../basic-data/src/pages/CustomersPage.vue'))
const SalesOrdersPage = defineAsyncComponent(() => import('../basic-data/src/pages/SalesOrdersPage.vue'))
const DemandsPage = defineAsyncComponent(() => import('../basic-data/src/pages/DemandsPage.vue'))
const ItemsPage = defineAsyncComponent(() => import('../basic-data/src/pages/ItemsPage.vue'))
const ItemSpecificationsPage = defineAsyncComponent(() => import('../basic-data/src/pages/ItemSpecificationsPage.vue'))
const ItemSubstitutesPage = defineAsyncComponent(() => import('../basic-data/src/pages/ItemSubstitutesPage.vue'))
const OrganizationsPage = defineAsyncComponent(() => import('../basic-data/src/pages/OrganizationsPage.vue'))
const ItemFamiliesPage = defineAsyncComponent(() => import('../basic-data/src/pages/ItemFamiliesPage.vue'))
const ItemGroupSpecificationsPage = defineAsyncComponent(
    () => import('../basic-data/src/pages/ItemGroupSpecificationsPage.vue')
)
const StandardRoutingResourcePoolsPage = defineAsyncComponent(() => import('../basic-data/src/pages/StandardRoutingResourcePoolsPage.vue'))
const StandardRoutingStepsPage = defineAsyncComponent(() => import('../basic-data/src/pages/StandardRoutingStepsPage.vue'))
const StandardRoutingsPage = defineAsyncComponent(() => import('../basic-data/src/pages/StandardRoutingsPage.vue'))
const WarehousesPage = defineAsyncComponent(() => import('../basic-data/src/pages/WarehousesPage.vue'))
const ItemWarehousesPage = defineAsyncComponent(() => import('../basic-data/src/pages/ItemWarehousesPage.vue'))
const PlanLocationsPage = defineAsyncComponent(() => import('../basic-data/src/pages/PlanLocationsPage.vue'))
const PlanUnitsPage = defineAsyncComponent(() => import('../basic-data/src/pages/PlanUnitsPage.vue'))
const PlanParametersPage = defineAsyncComponent(() => import('../basic-data/src/pages/PlanParametersPage.vue'))
const InventoryBalancesPage = defineAsyncComponent(() => import('../basic-data/src/pages/InventoryBalancesPage.vue'))
const InTransitInventoriesPage = defineAsyncComponent(() => import('../basic-data/src/pages/InTransitInventoriesPage.vue'))
const WipInventoriesPage = defineAsyncComponent(() => import('../basic-data/src/pages/WipInventoriesPage.vue'))
const StandardBomsPage = defineAsyncComponent(() => import('../basic-data/src/pages/StandardBomsPage.vue'))
// 系统日志页面属于跨平台公共资源，业务平台按权限展示同一套页面组件。
const SystemLoginInfosPage = defineAsyncComponent(() => import('../system/src/pages/SystemLoginInfosPage.vue'))
const SystemOperlogsPage = defineAsyncComponent(() => import('../system/src/pages/SystemOperlogsPage.vue'))
const SystemImportLogsPage = defineAsyncComponent(() => import('../system/src/pages/SystemImportLogsPage.vue'))
const SystemMessagesPage = defineAsyncComponent(() => import('../system/src/pages/SystemMessagesPage.vue'))
const SystemFileOperationLogsPage = defineAsyncComponent(
    () => import('../system/src/pages/SystemFileOperationLogsPage.vue')
)
const SystemUsersPage = defineAsyncComponent(() => import('../system/src/pages/SystemUsersPage.vue'))
const SystemRolesPage = defineAsyncComponent(() => import('../system/src/pages/SystemRolesPage.vue'))
const SystemDeptsPage = defineAsyncComponent(() => import('../system/src/pages/SystemDeptsPage.vue'))
const SystemPostsPage = defineAsyncComponent(() => import('../system/src/pages/SystemPostsPage.vue'))
const SystemConfigsPage = defineAsyncComponent(() => import('../system/src/pages/SystemConfigsPage.vue'))
const SystemModulesPage = defineAsyncComponent(() => import('../system/src/pages/SystemModulesPage.vue'))
const SystemNoticesPage = defineAsyncComponent(() => import('../system/src/pages/SystemNoticesPage.vue'))
const SystemMenusPage = defineAsyncComponent(() => import('../system/src/pages/SystemMenusPage.vue'))
const SystemPagesPage = defineAsyncComponent(() => import('../system/src/pages/SystemPagesPage.vue'))
const SystemBtnsPage = defineAsyncComponent(() => import('../system/src/pages/SystemBtnsPage.vue'))
const SystemColumnsPage = defineAsyncComponent(() => import('../system/src/pages/SystemColumnsPage.vue'))
const SystemDictTypesPage = defineAsyncComponent(() => import('../system/src/pages/SystemDictTypesPage.vue'))
const SystemDictDataPage = defineAsyncComponent(() => import('../system/src/pages/SystemDictDataPage.vue'))
const SystemTenantsPage = defineAsyncComponent(() => import('../system/src/pages/SystemTenantsPage.vue'))
const SystemProfilePage = defineAsyncComponent(() => import('../system/src/pages/SystemProfilePage.vue'))
const SystemRoleUsersPage = defineAsyncComponent(() => import('../system/src/pages/SystemRoleUsersPage.vue'))
const SystemCalculationRulesPage = defineAsyncComponent(() => import('../system/src/pages/SystemCalculationRulesPage.vue'))
const SystemDataSourceConfigsPage = defineAsyncComponent(() => import('../system/src/pages/SystemDataSourceConfigsPage.vue'))
const SystemIntegrationApisPage = defineAsyncComponent(() => import('../system/src/pages/SystemIntegrationApisPage.vue'))
const SystemBlankPage = defineAsyncComponent(() => import('../system/src/pages/SystemBlankPage.vue'))
const JobTasksPage = defineAsyncComponent(() => import('../job/src/pages/JobTasksPage.vue'))
const JobExecutorsPage = defineAsyncComponent(() => import('../job/src/pages/JobExecutorsPage.vue'))
const JobLogsPage = defineAsyncComponent(() => import('../job/src/pages/JobLogsPage.vue'))
const WorkflowBusinessTypesPage = defineAsyncComponent(() => import('../workflow/src/pages/WorkflowBusinessTypesPage.vue'))
const WorkflowProcessDesignerPage = defineAsyncComponent(() => import('../workflow/src/pages/WorkflowProcessDesignerPage.vue'))
const WorkflowStartPage = defineAsyncComponent(() => import('../workflow/src/pages/WorkflowStartPage.vue'))
const WorkflowMyApplicationsPage = defineAsyncComponent(() => import('../workflow/src/pages/WorkflowMyApplicationsPage.vue'))
const WorkflowTaskCenterPage = defineAsyncComponent(() => import('../workflow/src/pages/WorkflowTaskCenterPage.vue'))
const WorkflowApplicationDetailPage = defineAsyncComponent(() => import('../workflow/src/pages/WorkflowApplicationDetailPage.vue'))
const WorkflowOutboxAdminPage = defineAsyncComponent(() => import('../workflow/src/pages/WorkflowOutboxAdminPage.vue'))

const pageComponents: Record<string, Component> = {
    'pool-consumables': PoolConsumablesPage,
    'basic-data/pool-consumables/index': PoolConsumablesPage,
    'transfer-paths': TransferPathsPage,
    'basic-data/transfer-paths/index': TransferPathsPage,
    'supply-methods': SupplyMethodsPage,
    'basic-data/supply-methods/index': SupplyMethodsPage,
    'resource-calendar-instances': ResourceCalendarInstancesPage,
    'basic-data/resource-calendar-instances/index': ResourceCalendarInstancesPage,
    'shift-group-calendar-instances': ShiftGroupCalendarInstancesPage,
    'basic-data/shift-group-calendar-instances/index': ShiftGroupCalendarInstancesPage,
    'shift-rules': ShiftRulesPage,
    'basic-data/shift-rules/index': ShiftRulesPage,
    'holiday-rules': HolidayRulesPage,
    'basic-data/holiday-rules/index': HolidayRulesPage,
    'exception-calendars': ExceptionCalendarsPage,
    'basic-data/exception-calendars/index': ExceptionCalendarsPage,
    'pool-item-matrices': PoolItemMatricesPage,
    'basic-data/pool-item-matrices/index': PoolItemMatricesPage,
    'pool-capacity-buckets': PoolCapacityBucketsPage,
    'basic-data/pool-capacity-buckets/index': PoolCapacityBucketsPage,
    'resource-pools': ResourcePoolsPage,
    'basic-data/resource-pools/index': ResourcePoolsPage,
    'resources': ResourcesPage,
    'basic-data/resources/index': ResourcesPage,
    'order-executions': OrderExecutionsPage,
    'mps/order-executions/index': OrderExecutionsPage,
    'ibp/planning-cycle': PlanPeriodPage,
    'basic-data/ibp/planning-cycle/index': PlanPeriodPage,
    'sales-orders': SalesOrdersPage,
    'basic-data/sales-orders/index': SalesOrdersPage,
    'basic-data/ibp/order-information/index': SalesOrdersPage,
    'demands': DemandsPage,
    'basic-data/demands/index': DemandsPage,
    suppliers: SuppliersPage,
    'basic-data/suppliers/index': SuppliersPage,
    customers: CustomersPage,
    'customer-information': CustomersPage,
    'basic-data/customers/index': CustomersPage,
    'basic-data/ibp/customer-information/index': CustomersPage,
    item: ItemsPage,
    items: ItemsPage,
    'material-data': ItemsPage,
    'basic-data/items/index': ItemsPage,
    'mps/ibp/material-data/index': ItemsPage,
    'item-specifications': ItemSpecificationsPage,
    'basic-data/item-specifications/index': ItemSpecificationsPage,
    'item-substitutes': ItemSubstitutesPage,
    'substitute-material-data': ItemSubstitutesPage,
    'basic-data/item-substitutes/index': ItemSubstitutesPage,
    'mps/ibp/substitute-material-data/index': ItemSubstitutesPage,
    organizations: OrganizationsPage,
    'production-organization': OrganizationsPage,
    'basic-data/organizations/index': OrganizationsPage,
    'mps/ibp/production-organization/index': OrganizationsPage,
    'item-families': ItemFamiliesPage,
    'item-family': ItemFamiliesPage,
    'basic-data/item-families/index': ItemFamiliesPage,
    'mps/ibp/item-family/index': ItemFamiliesPage,
    'item-group-specifications': ItemGroupSpecificationsPage,
    'basic-data/item-group-specifications/index': ItemGroupSpecificationsPage,
    'standard-routing-resource-pools': StandardRoutingResourcePoolsPage,
    'basic-data/standard-routing-resource-pools/index': StandardRoutingResourcePoolsPage,
    'standard-routing-steps': StandardRoutingStepsPage,
    'basic-data/standard-routing-steps/index': StandardRoutingStepsPage,
    'ibp/process-route': StandardRoutingStepsPage,
    'ibp-process-route': StandardRoutingStepsPage,
    'mps/ibp/process-route/index': StandardRoutingStepsPage,
    'standard-routings': StandardRoutingsPage,
    'basic-data/standard-routings/index': StandardRoutingsPage,
    'ibp/process-information': StandardRoutingsPage,
    'ibp-process-information': StandardRoutingsPage,
    'mps/ibp/process-information/index': StandardRoutingsPage,
    warehouses: WarehousesPage,
    'item-warehouses': ItemWarehousesPage,
    'plan-locations': PlanLocationsPage,
    'plan-units': PlanUnitsPage,
    'basic-data/plan-units/index': PlanUnitsPage,
    'plan-parameters': PlanParametersPage,
    'basic-data/plan-parameters/index': PlanParametersPage,
    'inventory-balances': InventoryBalancesPage,
    'basic-data/inventory-balances/index': InventoryBalancesPage,
    'in-transit-inventories': InTransitInventoriesPage,
    'basic-data/in-transit-inventories/index': InTransitInventoriesPage,
    'wip-inventories': WipInventoriesPage,
    'basic-data/wip-inventories/index': WipInventoriesPage,
    'basic-data/plan-locations/index': PlanLocationsPage,
    'basic-data/item-warehouses/index': ItemWarehousesPage,
    'warehouse-information': WarehousesPage,
    'basic-data/warehouses/index': WarehousesPage,
    'mps/ibp/warehouse-information/index': WarehousesPage,
    'ibp-standard-bom-data': StandardBomsPage,
    'ibp/standard-bom-data': StandardBomsPage,
    'basic-data/standard-bom-data/index': StandardBomsPage
    ,
    // 日志管理公共页面（系统平台、业务平台统一复用）
    logininfo: SystemLoginInfosPage,
    logininfos: SystemLoginInfosPage,
    'system/logininfo': SystemLoginInfosPage,
    'system/logininfo/index': SystemLoginInfosPage,
    operlog: SystemOperlogsPage,
    operlogs: SystemOperlogsPage,
    'operation-log': SystemOperlogsPage,
    'system/operlog': SystemOperlogsPage,
    'import-logs': SystemImportLogsPage,
    'system/import-logs/index': SystemImportLogsPage,
    message: SystemMessagesPage,
    messages: SystemMessagesPage,
    'message-log': SystemMessagesPage,
    'system/message': SystemMessagesPage,
    fileoperationlog: SystemFileOperationLogsPage,
    'file-operation-log': SystemFileOperationLogsPage,
    'file-operation-logs': SystemFileOperationLogsPage,
    fileOperationLog: SystemFileOperationLogsPage,
    'system/fileoperationlog': SystemFileOperationLogsPage,
    users: SystemUsersPage,
    user: SystemUsersPage,
    roles: SystemRolesPage,
    role: SystemRolesPage,
    depts: SystemDeptsPage,
    dept: SystemDeptsPage,
    posts: SystemPostsPage,
    post: SystemPostsPage,
    configs: SystemConfigsPage,
    config: SystemConfigsPage,
    systems: SystemModulesPage,
    system: SystemModulesPage,
    notices: SystemNoticesPage,
    notice: SystemNoticesPage,
    menus: SystemMenusPage,
    menu: SystemMenusPage,
    pages: SystemPagesPage,
    page: SystemPagesPage,
    buttons: SystemBtnsPage,
    btn: SystemBtnsPage,
    columns: SystemColumnsPage,
    column: SystemColumnsPage,
    dicts: SystemDictTypesPage,
    dict: SystemDictTypesPage,
    'dict-data': SystemDictDataPage,
    tenants: SystemTenantsPage,
    tenant: SystemTenantsPage,
    profile: SystemProfilePage,
    'personal-profile': SystemProfilePage,
    'profile/:activetab?': SystemProfilePage,
    'role-users': SystemRoleUsersPage,
    'roles/users': SystemRoleUsersPage,
    'roles/:roleid/users': SystemRoleUsersPage,
    'calculation-rules': SystemCalculationRulesPage,
    calculationrule: SystemCalculationRulesPage,
    'calculation-rule': SystemCalculationRulesPage,
    'data-source-configs': SystemDataSourceConfigsPage,
    datasourceconfig: SystemDataSourceConfigsPage,
    'data-source-config': SystemDataSourceConfigsPage,
    interfaces: SystemIntegrationApisPage,
    swagger: SystemIntegrationApisPage,
    'system-interface': SystemIntegrationApisPage,
    'integration/api': SystemIntegrationApisPage
    ,
    jobs: JobTasksPage,
    'job/tasks': JobTasksPage,
    'jobinfo': JobTasksPage,
    'system/jobs/index': JobTasksPage,
    'job/jobs/index': JobTasksPage,
    'job': JobTasksPage,
    dashboard: JobTasksPage,
    'job/dashboard': JobTasksPage,
    executors: JobExecutorsPage,
    'jobgroup': JobExecutorsPage,
    'job/executors': JobExecutorsPage,
    'joblog': JobLogsPage,
    logs: JobLogsPage,
    'job/logs': JobLogsPage,
    'system-empty': SystemBlankPage,
    'workflow/business-types': WorkflowBusinessTypesPage,
    'workflow/business-types/index': WorkflowBusinessTypesPage,
    'workflow/processes': WorkflowProcessDesignerPage,
    'workflow/processes/index': WorkflowProcessDesignerPage,
    'workflow/start': WorkflowStartPage,
    'workflow/start/index': WorkflowStartPage,
    'workflow/applications': WorkflowMyApplicationsPage,
    'workflow/applications/index': WorkflowMyApplicationsPage,
    'workflow/tasks': WorkflowTaskCenterPage,
    'workflow/tasks/index': WorkflowTaskCenterPage,
    'workflow/application-detail': WorkflowApplicationDetailPage,
    'workflow/application-detail/index': WorkflowApplicationDetailPage,
    'workflow/outbox': WorkflowOutboxAdminPage,
    'workflow/outbox/index': WorkflowOutboxAdminPage
}

export function resolvePageComponent(page: PermissionPage) {
    if (isRetiredPage(page)) {
        return undefined
    }
    const identifiers = [page.routeName, page.path, page.component]
        .map(normalizePageIdentifier)
        .filter(Boolean)

    return identifiers.map(identifier => pageComponents[identifier]).find(Boolean)
}

export function hasPageComponent(page: PermissionPage) {
    return Boolean(resolvePageComponent(page))
}

export function getPageComponent(identifier: string) {
    return pageComponents[normalizePageIdentifier(identifier)] || SystemBlankPage
}
