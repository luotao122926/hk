import {defineAsyncComponent, type Component} from 'vue'
import type {PermissionPage} from '@hk/core'

const CustomersPage = defineAsyncComponent(() => import('../../basic-data/src/pages/CustomersPage.vue'))
const EquipmentsPage = defineAsyncComponent(() => import('../../basic-data/src/pages/EquipmentsPage.vue'))
const ItemsPage = defineAsyncComponent(() => import('../../basic-data/src/pages/ItemsPage.vue'))
const ItemSpecificationsPage = defineAsyncComponent(() => import('../../basic-data/src/pages/ItemSpecificationsPage.vue'))
const ItemSubstitutesPage = defineAsyncComponent(() => import('../../basic-data/src/pages/ItemSubstitutesPage.vue'))
const OrganizationsPage = defineAsyncComponent(() => import('../../basic-data/src/pages/OrganizationsPage.vue'))
const ProductGroupsPage = defineAsyncComponent(() => import('../../basic-data/src/pages/ProductGroupsPage.vue'))
const ProductGroupSpecificationsPage = defineAsyncComponent(
    () => import('../../basic-data/src/pages/ProductGroupSpecificationsPage.vue')
)
const ProductionLinesPage = defineAsyncComponent(() => import('../../basic-data/src/pages/ProductionLinesPage.vue'))
const ToolsPage = defineAsyncComponent(() => import('../../basic-data/src/pages/ToolsPage.vue'))
const WarehousesPage = defineAsyncComponent(() => import('../../basic-data/src/pages/WarehousesPage.vue'))

const pageComponents: Record<string, Component> = {
  customers: CustomersPage,
  'customer-information': CustomersPage,
  'ibp-customer-information': CustomersPage,
  'hk-basic-data/customers/index': CustomersPage,
  'hk-demand/ibp/customer-information/index': CustomersPage,
  equipments: EquipmentsPage,
  'equipment-information': EquipmentsPage,
  'ibp-equipment-information': EquipmentsPage,
  'hk-basic-data/equipments/index': EquipmentsPage,
  'hk-demand/ibp/equipment-information/index': EquipmentsPage,
  item: ItemsPage,
  items: ItemsPage,
  'material-data': ItemsPage,
  'ibp-material-data': ItemsPage,
  'hk-basic-data/items/index': ItemsPage,
  'hk-demand/ibp/material-data/index': ItemsPage,
  'item-specifications': ItemSpecificationsPage,
  'hk-basic-data/item-specifications/index': ItemSpecificationsPage,
  'item-substitutes': ItemSubstitutesPage,
  'substitute-material-data': ItemSubstitutesPage,
  'ibp-substitute-material-data': ItemSubstitutesPage,
  'hk-basic-data/item-substitutes/index': ItemSubstitutesPage,
  'hk-demand/ibp/substitute-material-data/index': ItemSubstitutesPage,
  organizations: OrganizationsPage,
  'production-organization': OrganizationsPage,
  'ibp-production-organization': OrganizationsPage,
  'hk-basic-data/organizations/index': OrganizationsPage,
  'hk-demand/ibp/production-organization/index': OrganizationsPage,
  'product-groups': ProductGroupsPage,
  'product-group': ProductGroupsPage,
  'ibp-product-group': ProductGroupsPage,
  'hk-basic-data/product-groups/index': ProductGroupsPage,
  'hk-demand/ibp/product-group/index': ProductGroupsPage,
  'product-group-specifications': ProductGroupSpecificationsPage,
  'hk-basic-data/product-group-specifications/index': ProductGroupSpecificationsPage,
  'production-lines': ProductionLinesPage,
  'production-line': ProductionLinesPage,
  'ibp-production-line': ProductionLinesPage,
  'hk-basic-data/production-lines/index': ProductionLinesPage,
  'hk-demand/ibp/production-line/index': ProductionLinesPage,
  tools: ToolsPage,
  'tooling-information': ToolsPage,
  'ibp-tooling-information': ToolsPage,
  'hk-basic-data/tools/index': ToolsPage,
  'hk-demand/ibp/tooling-information/index': ToolsPage,
  warehouses: WarehousesPage,
  'warehouse-information': WarehousesPage,
  'ibp-warehouse-information': WarehousesPage,
  'hk-basic-data/warehouses/index': WarehousesPage,
  'hk-demand/ibp/warehouse-information/index': WarehousesPage
}

function normalizePageIdentifier(value?: string) {
  return String(value || '')
      .trim()
      .replace(/^\/+|\/+$/g, '')
      .toLowerCase()
}

export function resolvePlatformPageComponent(page: PermissionPage) {
  const identifiers = [page.routeName, page.path, page.component]
      .map(normalizePageIdentifier)
      .filter(Boolean)

  return identifiers.map(identifier => pageComponents[identifier]).find(Boolean)
}

export function hasPlatformPageComponent(page: PermissionPage) {
  return Boolean(resolvePlatformPageComponent(page))
}
