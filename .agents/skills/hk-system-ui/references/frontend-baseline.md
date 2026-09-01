# HK UI Frontend Baseline

This reference records the frontend files and contracts that must be inspected before creating or migrating a system
management page. The paths are relative to the repository root (`C:/project/hk`). Read the actual source file when it is
present; this document is the stable index and contract summary, not a replacement for implementation code.

## Product And Shared Styling

- `hk-ui-next/PRODUCT.md`: product audience, restrained admin-console visual language, compact data density, and
  accessibility expectations.
- `hk-ui-next/apps/system/src/assets/system-ui.css`: shared dimensions, panel and toolbar layout, focus states,
  table operation-column behavior, pagination positioning, and truncation tooltip presentation. This file is the source
  of truth for shared CSS variables and cross-page layout; do not introduce page-local copies.
- `hk-ui-next/apps/basic-data/src/assets/basic-data-ui.css`: basic-data overrides used when basic-data pages are
  embedded by platform. It must remain compatible with the system stylesheet and must not create a second page shell.

## Shell And List Components

- `hk-ui-next/apps/system/src/components/SystemLayout.vue`: system-platform shell and the single boundary for page
  permission context, button access, column access, table layout, sorting, and truncation directives.
- `hk-ui-next/apps/system/src/components/SystemPagination.vue`: shared list footer. Keep it as the final direct child
  of a paginated result panel so flex layout pins it to the bottom.
- `hk-ui-next/apps/system/src/components/SystemDynamicQueryBar.vue`: permission-driven query fields, search/reset
  commands, field configuration entry, and the right-aligned page action slot.
- `hk-ui-next/apps/system/src/components/SystemSelectField.vue`: custom clearable select. It teleports the option panel
  to `body`, uses fixed positioning, and must not be replaced with native `<select>` for project pages.
- `hk-ui-next/apps/system/src/components/SystemDatePicker.vue`: custom date/date-time picker with the same control
  sizing and teleported overlay behavior as `SystemSelectField`.
- `hk-ui-next/apps/system/src/pages/SystemUsersPage.vue` (or another nearby system list page): reference CRUD list
  composition, permission attributes, GET list transport, result states, and dialog boundaries.

## Embedded Platform Files

- `hk-ui-next/apps/platform/src/components/PlatformPageContent.vue`: embeds a mapped page while providing the system
  button/column permission context and shared table directives. It must key the page by its resource context when the
  selected page changes.
- `hk-ui-next/apps/platform/src/components/PlatformHome.vue`: navigation host, page-context key, history/favorite
  integration, and platform content sizing.
- `hk-ui-next/apps/platform/src/platformPageMapping.ts`: maps global `sys_page` identifiers to Vue components. Reuse
  global page identifiers across systems; do not add system-prefixed duplicate mappings for the same business page.

## Permission And Table Directives

- `hk-ui-next/apps/system/src/directives/systemButtonAccess.ts`: hides unauthorized business controls while preserving
  structural controls. `data-button-name` must exactly match the visible command and `sys_btn.btn_name`.
- `hk-ui-next/apps/system/src/directives/systemColumnAccess.ts`: applies authorized `sys_column` codes to table,
  form, edit, and detail surfaces. Ordinary pages must declare `data-column-code` where labels differ from DTO names.
- `hk-ui-next/apps/system/src/directives/systemTableLayout.ts`: calculates container-relative equal column widths,
  keeps the operation column sticky, and renders the external scrollbar immediately above pagination.
- `hk-ui-next/apps/system/src/directives/systemTableSort.ts`: adds shared sort controls and dispatches the existing GET
  list action with `orderByColumn` and `isAsc`.
- `hk-ui-next/apps/system/src/directives/systemTableTruncate.ts`: truncates non-interactive values after 100 Unicode
  characters and owns the body-level full-content tooltip.

## Inspection Order

1. Read `PRODUCT.md` and the shared styles.
2. Read `SystemLayout.vue` and `SystemPagination.vue` when those source files are available.
3. Read `SystemDynamicQueryBar.vue`, `SystemSelectField.vue`, and `SystemDatePicker.vue` for control contracts.
4. Read one nearby list page and its composable, then inspect the applicable directives.
5. For platform-embedded pages, also read `PlatformPageContent.vue`, `PlatformHome.vue`, and
   `platformPageMapping.ts`.

If a listed source file is missing, do not recreate it in a page or in this skill. Use the nearest existing shared
component or report the missing shared implementation before making a cross-page architectural change.
