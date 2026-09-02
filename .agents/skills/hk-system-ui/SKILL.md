---
name: hk-system-ui
description: Standardize and implement Vue 3 system-management pages with the HK admin-console conventions, including framework-wide permissions, fixed display-time formats, list and pagination layout, CRUD forms and details, date controls, dialogs, and visual consistency. Use for system-management pages and shared UI that follows the HK system-console contracts.
---

# HK System UI

Build system-management pages that match the existing HK admin console and remain consistent across repeated CRUD
workflows.

## Use The Built-In Baseline

This skill is self-contained. Treat the rules below as the authoritative frontend baseline; do not require generated
pages, checked-in CSS, project README files, or other repository artifacts to discover these conventions.

- Build for a restrained, compact, work-focused admin console. Prioritize scanning, comparison, predictable navigation,
  accessible controls, stable dimensions, and responsive behavior over decorative composition.
- Reuse the named shared components and composables when the host application provides them, but do not recreate their
  responsibilities inside a page. If a host does not provide one, preserve the contract and report the missing shared
  implementation instead of creating a page-local competing version.
- Keep gateway/API contracts unchanged for visual or layout work. Use the existing GET list and CRUD contracts.

### Built-In Component Contracts

- `SystemLayout` is the permission-loading and routed-content boundary. It owns page context, button access, column
  access, table layout, sorting, truncation, navigation metadata, and logout.
- `SystemPagination` is the shared list footer. It must be the final direct child of a paginated result panel.
- `SystemDynamicQueryBar` renders permission-filtered query fields and exposes search, reset, field configuration, and
  a right-aligned page-action slot. Query fields are metadata-driven, never a page-local field array.
- `SystemSelectField` is the keyboard-accessible, clearable dropdown. It owns selection state, option positioning,
  outside-click handling, Escape handling, and teleporting its panel to the document body.
- `SystemDatePicker` and `SystemDateRangeField` own date input and range state. Do not duplicate their picker or range
  behavior in pages.
- `SystemDialog` owns overlay, header, scrollable body, footer, and explicit close actions. Business form fields stay in
  the page or form component.
- `SystemBooleanSwitch` is the control for required two-state values; nullable three-state values remain dropdowns.
- `SystemMoreActions` owns the auxiliary-action trigger and teleported menu; business handlers remain in the page.
- `SystemTreeToggleButton` is the shared square expand/collapse control for permission and resource trees.
- `v-system-button-access`, `v-system-column-access`, `v-system-table-layout`, `v-system-table-sort`, and
  `v-system-table-truncate` are framework behaviors. Do not replace them with page-local directives or helpers.
- A basic-data or business-platform theme may override tokens and page accents, but it must remain compatible with the
  system shell, shared control dimensions, permission directives, and table behavior. Never create a second page shell.

### Built-In Platform Host Contracts

- An embedded page receives its system, menu, and page permission context from the host. The page must not load or parse
  permission resources independently and must remain keyed by its stable resource context when the selected page changes.
- The platform host owns navigation, page sizing, history tabs, favorites, and blank-state behavior. A route host adapts
  tab selection to router navigation; an embedded host adapts it to the platform navigation service.
- Opening a page calls `openTab` once and reuses the existing tab when revisited. Switching systems clears the old tab
  set before opening the first page of the new system. Closing all tabs shows the host blank state and never forces a
  user-management or other business page.
- Page-resource mapping uses the global `sys_page.page_id` identity. Reuse one page mapping across systems and add
  system/menu relationships instead of creating system-prefixed duplicate pages or routes.

### Missing Shared Implementation Rule

If a named shared component, directive, style token, or composable is unavailable in the host, treat that as a shared
implementation gap. Preserve the intended contract, use the nearest existing shared implementation when compatible,
and report the gap before making a cross-page architectural replacement. Do not silently create a page-local duplicate
that will diverge from the shared behavior.

### Built-In File And Data Contracts

These contracts are logical interfaces, not references to generated source files:

| Area | Required contract |
| --- | --- |
| Query fields | Derive fields from permission-filtered `sys_column` metadata. |
| Select options | Use a shared clearable select and cached enum/API option requests. |
| Dates | Use the shared date picker and fixed project formats. |
| Buttons | `data-button-name`, visible text, and `sys_btn.btn_name` match exactly. |
| Columns | Use the real `sys_column.column_code`; preserve structural columns. |
| Table sizing | Shared equal-width calculation, sticky operation column, external scrollbar. |
| Sorting | Shared sort control and GET list parameters `orderByColumn` and `isAsc`. |
| Long text | First 100 Unicode characters plus `...`; complete value in a body-level tooltip. |
| Platform embedding | Provide permission context and a stable page key; do not duplicate page shells. |
| Resource identity | `sys_page.page_id` is globally reusable; systems add relationships only. |

## Use This Page Structure

Keep route pages as composition surfaces using `<script setup lang="ts">`.

1. Render the page through `AppShell` inside `SystemLayout`.
2. Put filters and page-level commands in the first `.hk-panel`.
3. Name the filter container with a `*-toolbar` class or use `.filters`.
4. Make each filter a direct child ending in `*-field`.
5. Put page-level commands in one direct child ending in `*-actions`; show CRUD commands directly and place auxiliary
   commands in `SystemMoreActions`.
6. Render the result summary, error, table or tree, empty state, and `SystemPagination` in the next `.hk-panel`.
7. Keep pagination as the final child of the result panel so shared flex styles pin it to the panel bottom.
8. Keep row commands inside a `*-row-actions` container in the final table column and never allow them to wrap onto a
   second line.
9. Do not add a workbench return button or a decorative account/brand box in the page header.

The shared stylesheet right-aligns the direct toolbar action group while keeping filters and actions on the same flex
row when space allows. Page-level commands must remain anchored to the right edge of the toolbar at every viewport
width and browser zoom level. Keep the action group as a non-overlapping flex item; when filters no longer fit, wrap
filter fields first and let the complete action group occupy a right-aligned row. Never use absolute or fixed
positioning for toolbar commands, because it can cover filters or detach commands from the page panel.

## Follow The Development Logic

- Keep request state and mutations in a focused `useSystemXxx` composable.
- Use typed props and emits for dialogs and reusable fields.
- Use `defineModel` only for true two-way control values.
- Reset `query.pageNum` to `1` before a new search.
- Make reset clear filters and reload the first page.
- Show loading text and disable commands while their request is active.
- Catch page-triggered mutations so rejected promises do not become unhandled errors.
- Keep page/list errors and dialog errors in separate reactive state. Never reuse one error ref for both surfaces.
- Render list loading, filtering, and non-dialog operation failures only in the result panel. Render dialog detail-load,
  validation, and save failures only inside the owning dialog, including failures raised by the same composable.
- Clear dialog errors when opening, closing, or successfully submitting the dialog. Opening an edit dialog must make
  the dialog visible before loading details so a detail-load failure can be shown inside it instead of above the list.
- Confirm destructive operations before calling the API.
- Use `SystemPagination` for paged backend lists.
- Render `SystemPagination` even when the total is zero, with the summary on the left and page controls on the right.
- When department or menu APIs return a complete tree without a total, flatten the filtered tree in the composable,
  derive `total`, and expose a page slice from `query.pageNum` and `query.pageSize`.
- Reset tree-list `pageNum` to `1` for a new query and clamp it after mutations remove the last row on a page.
- Always provide loading, error, populated, and empty result states.
- Send every GET `/list` request with `pageNum=1` and `pageSize=10` when pagination is not supplied. Preserve the
  user's current `pageNum` and `pageSize` after pagination changes. Do not add default business filters, system IDs,
  sort fields, or other query values; only send non-pagination query fields that the user selected or entered through
  the permission-filtered `sys_column` query controls, plus required parent-resource context IDs.

## Apply System Resource Binding Rules

### Require Resource Migration For Every Page

Every newly generated page, route page, or management screen must include a dated, idempotent SQL migration under
`sql/`. A page implementation is incomplete without all applicable permission-resource rows.

- Define one concrete `sys_page` row containing the page's real name, route path, component, route name, order,
  visibility, status, icon, and audit values.
- Define every concrete `sys_btn` row for independently authorizable business commands rendered by the page. Bind each
  row through `sys_btn.page_id`, and make `btn_name` exactly equal to the control's `data-button-name` and normal visible
  text. Do not register dialog confirmation, cancel, close, pagination, tabs, dropdowns, or other structural controls.
- Define every concrete `sys_column` row used by the page's list, create, edit, or detail surfaces. Bind through
  `sys_column.page_id`; map `column_code` to the actual DTO/VO or frontend field code and provide `column_name`,
  `data_type`, `data_source`, `parent_id`, order, and status.
- Bind the page to its menu with `sys_menu_page(menu_id, page_id)`. Bind the menu to its system separately with
  `sys_system_menu(system_id, menu_id)`. Resolve the system, menu, and page by stable codes, names, paths, or route names
  instead of hard-coded generated IDs.
- Treat `sys_page`, `sys_btn`, and `sys_column` as global reusable resources. Before creating a page, search existing
  pages by route name, path, component, and business purpose. When another system or menu uses the same business page,
  reuse its existing `page_id` and add only the required `sys_system_menu` / `sys_menu_page` relationships. Never copy
  the page under a system-prefixed route or duplicate its buttons and columns for one system. Keep role grants scoped by
  the existing system/menu/page permission context without changing ownership of the shared page resource.
- When the feature introduces a new menu or menu group, define the concrete `sys_menu` row in the same migration and
  bind it with `sys_system_menu(system_id, menu_id)` before inserting the page relation.
- Make inserts and updates safe to run repeatedly. Never produce duplicate resource or relationship rows.
- Do not grant resources to all roles by default. Only generate role grants when explicitly requested; when relocating
  an existing page, preserve its current role grants by updating the system/menu context in `sys_role_page`,
  `sys_role_btn`, and `sys_role_column`.
- Report the migration path and whether it was executed. A static sidebar entry or Vue route alone is not a complete
  page delivery.

- Treat `sys_menu_page(menu_id, page_id)` as the global menu-page relationship. `sys_page` does not own a `menu_id`,
  and `sys_menu_page` does not own a `system_id`; derive a page's system scope through
  `sys_system_menu -> sys_menu_page`. Page create and edit dialogs must not submit button or column selector fields.
- Treat `sys_btn.page_id` as the direct page-button relationship. Button create and edit dialogs must select a page from
  a dropdown and submit `pageId`; do not show or submit a button permission character field.
- Treat `sys_column.page_id` as the direct page-column relationship. Column create and edit dialogs must select a page
  from a dropdown and submit `pageId`.
- `sys_btn.perms` is removed from the active model. Do not add `perms` filters, table columns, form fields, API types,
  mapper columns, or permission queries for buttons.
- Keep legacy relation tables `sys_page_btn` and `sys_page_column` out of active button, column, route, and permission
  CRUD flows unless a task explicitly asks to maintain migration compatibility. Continue using `sys_menu_page` for
  active system-menu-page binding. If `sys_page_column` is touched for compatibility, include its `menu_id` field.
- System module create and edit dialogs must render an editable menu tree containing only menus and nested child menus.
  Use prefixed node keys such as `menu:1`; every menu level is selectable and only numeric menu IDs are submitted to
  `sys_system_menu`. Do not query or render pages and buttons in the system-module menu tree.
- Menu create and edit dialogs must render an editable page resource tree containing pages and their child pages only.
  Page nodes use `page:{pageId}` keys and are selectable; do not query or render button nodes in this dialog. Submit
  only numeric `pageIds`, replace the current `menuId` relations in `sys_menu_page`, and collect all relation entities
  before one batch insert. Never create, update, or delete page and button resource records from this binding flow.

## Apply List And Pagination Layout

- Make every permission-visible data column sortable through the shared table-sort directive. Render the compact sort
  button immediately to the right of the column label; exclude structural selection columns and the operation column.
- Resolve `orderByColumn` from the authorized `sys_column.column_code`, never from translated header text. Cycle each
  sort button through ascending (`asc`), descending (`desc`), and unsorted states, reset the list to page 1 through the
  page's existing query action, and preserve all entered filters.
- Send sorting to the existing GET `/list` endpoint as `orderByColumn` and `isAsc` so the backend sorts the complete
  result before pagination. Keep sort state scoped to its page and list endpoint so secondary lists are not affected.
- Reuse `v-system-table-sort`; do not add page-local sort icons, client-only row sorting, or fixed header-button widths
  that change the table's equal-column calculation.

- Apply the shared `v-system-table-layout` directive from `SystemLayout` to every system list table. Do not add
  page-local column-width calculations, resize listeners, fixed pixel column widths, or horizontal-scroll elements.
- Count only permission-visible data columns and exclude the final operation column. Divide the available data area
  equally across at most eight visible data columns. When more than eight data columns are visible, keep every
  additional column at the same calculated width as the first eight.
- Calculate widths from the current table-container size rather than fixed pixels. Recalculate after viewport,
  browser-zoom, sidebar, column-permission, or button-permission changes.
- Size the final operation column from its currently visible permitted actions, keep its actions on one line with
  `flex-wrap: nowrap`, and preserve its sticky right-edge presentation when permissions change.
- Keep the table viewport's horizontal overflow hidden and let it retain vertical scrolling. Render the shared
  synchronized horizontal scrollbar as a sibling immediately after the complete list viewport and immediately before
  `SystemPagination`; never place the horizontal scrollbar inside or directly beneath the table rows.
- Pin the visible external horizontal scrollbar to the bottom of the result panel, directly above pagination, even when
  a short result leaves unused vertical space between the final row and the panel footer. Let the scrollbar absorb that
  remaining flex space and remove pagination's auto top margin only while the scrollbar is visible. Do not leave the
  scrollbar immediately after the final data row.
- Show the external horizontal scrollbar only when more than eight permission-visible data columns exist. Its scroll
  position must stay synchronized with the table viewport, while the operation column remains fixed at the right edge.
- Use fixed table layout and allow ordinary data cells to wrap long values within their equal-width columns.
- Keep the operation column as the final table column, add `system-table-operation-column` to its `<th>`, and use the
  shared styles to make its header and cells `position: sticky` at the right edge. It must stay visible while the table
  or content viewport scrolls horizontally. Apply this only to operation columns, not to ordinary final data columns,
  and give sticky header/body cells opaque backgrounds and an edge shadow so scrolled content cannot show through.
- Give every result panel a stable viewport-relative minimum height and use `margin-top: auto` on pagination so data
  stays above the footer.
- Keep pagination at the bottom of the result panel rather than immediately after the last row when the result set is
  short or empty.
- Use the shared full-height flex chain defined by the host shell and shared style contract: the content viewport, `AppShell`,
  slot wrapper, page container, and paginated result panel must propagate the available height. Do not replace it with a
  page-local pixel or viewport-height calculation.
- Let every direct `.hk-panel` containing `SystemPagination` grow into the remaining page height. Keep
  `SystemPagination` as the panel's final direct child with `margin-top: auto`; this applies to empty, short, tree, and
  multi-list pages.
- Apply the shared `v-system-table-truncate` behavior from `SystemLayout` to every system list table. Non-interactive
  cell values longer than 100 Unicode characters must render the first 100 characters followed by `...` and expose the
  complete value in the shared hover and keyboard-focus tooltip.
- Render the truncation tooltip as a body-level floating element so table overflow cannot clip it. Use the shared fixed
  size of `520px × 320px`, shrinking only to avoid overflowing a smaller viewport, and show the complete untruncated
  value with internal scrollbars when needed.
- Keep the tooltip open while the pointer moves from the truncated cell into the tooltip. Hide it after the pointer
  leaves both the source cell and tooltip; allow selecting and scrolling the complete value while the pointer is inside
  the tooltip.
- Do not implement page-local substring helpers, native `title` attributes, or one-off ellipsis styles for list data.
  Keep interactive cells containing links, buttons, inputs, selects, textareas, or button roles out of automatic text
  replacement.
- On narrow screens, preserve the shared container-relative calculation and external scrollbar instead of introducing
  page-local responsive widths or an internal horizontal scrollbar.

## Dynamic Query Fields

- Use the current page's permission-filtered `sys_column` rows as the only source for dynamic query fields. Never define
  page-local `queryFields` or pass a hand-written field list into `SystemDynamicQueryBar`; derive the field code, label,
  order, and control type from `PermissionColumn` metadata returned by the permission resource endpoint.
- Render `SystemDynamicQueryBar` and keep `查询字段设置` in `SystemMoreActions`. Its dialog must show every authorized
  `sys_column`, including `createBy`, `createTime`, `updateBy`, `updateTime`, `remark`, and other base fields. Do not
  maintain a frontend base-field exclusion set.
- Render selected fields in the left query area without per-field remove icons. Fields may only be added or removed
  through `查询字段设置`; removing one there clears its value, and selecting no field is valid. Keep page commands such
  as `新增` in the right actions slot.
- On initial page load, ordinary list pages must select every authorized `API` association field, then add ordinary
  fields in permission order only until at least three default query controls are present. Keep every authorized column
  available in `查询字段设置`; do not activate the complete ordinary field set by default. Button management and column
  management retain the first-three-fields behavior because their association columns remain part of their tables.
- Derive query controls from `sys_column.data_type`: `STRING` uses a text input, `DATE` uses `SystemDatePicker` in date
  mode, `DATETIME` uses `SystemDatePicker` in date-time mode, `NUMBER` uses a number input, and `ENUM` or `API` uses
  `SystemSelectField`. Load `ENUM` options through the shared `/common/enums/{name}` API using `data_source` as the enum
  identifier. For `API`, store a gateway-relative backend path such as `/system/user/options` in `data_source`; never
  store an origin, frontend path, or absolute URL. Both option APIs must return `LabelValue` items with `label` and
  `value`, and shared core code must cache requests. Never restore page-local option lists or endpoint-specific mappings.
- Treat `API` columns as query-only association fields in ordinary list pages: keep them authorized and available to
  dynamic query controls, but hide their table headers and row cells for every user, including unrestricted admins.
  Button management and column management are the only exceptions because their owning-page and parent-resource
  relationships are part of the managed entity and must remain visible in those two tables. Do not hide association
  fields from create, edit, or detail surfaces under this table-only rule.
- Search resets `pageNum` to `1` and submits the existing GET list endpoint with ordinary URL query parameters. Do
  not add a POST request-body list endpoint, nest generic `conditions`, or accept client SQL/operators.
- On wide layouts, divide the query area into exactly five equal tracks even when fewer than five fields are selected;
  render at most five fields per row and wrap additional fields onto the next row. Reduce the equal track count at
  shared responsive breakpoints so fields remain usable on narrower resolutions; never exceed five tracks.
- Reuse `useSystemDynamicQuery`, `SystemDynamicQueryBar`, and `SystemQueryFieldDialog` instead of implementing field
  selection, permission intersection, or value clearing in individual pages. Do not introduce page-local list
  transport branches or alternative request-body list endpoints.

## Apply Column Permissions Across The Framework

- Treat column permission as an application-wide rule, never as a user-page-only feature. Every system list, create
  form, edit form, and detail view must apply the current page's `sys_column.code` permissions.
- Load page permissions once from the route `systemId`, `menuId`, and `pageId` context through `usePagePermissions`.
  Do not duplicate user-ID checks or parse cached permission resources inside pages.
- Use `pagePermissions.unrestricted` for the super administrator (`userId = 1`). The super administrator always sees
  every list column and form/detail field; ordinary users default to no data-column access until permissions load.
- `v-system-column-access` in `SystemLayout` enforces every list and CRUD/detail surface. Match ordinary table headers
  and CRUD/detail field labels against the authorized column code/name, retain checkbox/selection columns and the final
  operation column, ignore non-CRUD action dialogs, and reapply access after asynchronous content renders.
- Add `data-column-code="code|alias"` when a displayed label does not exactly match `sys_column.name`; use it on the
  field wrapper or table header. Do not add page-local DOM filtering directives.
- Use `pagePermissions.visibleColumns(columns)` for configuration-driven tables and
  `pagePermissions.canShowColumn(...codes)` for create, edit, and detail fields. Pass aliases only when multiple entity
  properties represent the same database column, such as `deptId`, `deptName`, and `dept`.
- Preserve hidden form values in the payload. Column permission controls visibility; it must not clear fields, mutate
  API data, replace button permission, or change operation-column behavior.
- When adding a page, implement list, add, edit, and detail column access together. Never ship column filtering for only
  one of those surfaces.

## Apply Display Time Formats Across The Framework

- Treat time normalization as an application-wide display rule. Use `formatDisplayTime` from `@hk/core`; do not add
  page-local substring, `replace('T', ' ')`, `Date.toLocaleString`, or raw ISO rendering.
- Only render these formats: `yyyy-MM-dd HH:mm:ss`, `yyyy-MM-dd`, `yyyy-MM`, `HH:mm`, and
  `yyyy-MM-dd HH:mm`.
- Render backend timestamps such as `2026-08-11T07:43:09.000Z` as `2026-08-11 07:43:09`. Formatting must remove ISO
  separators, milliseconds, and zone suffixes without silently shifting the represented clock time.
- Use `yyyy-MM-dd HH:mm:ss` for audit and entity timestamps, `yyyy-MM-dd` for dates, `yyyy-MM` for month values,
  `HH:mm` for time-only values, and `yyyy-MM-dd HH:mm` for minute-level date-time controls.
- Apply the same formatter to list cells, details, summaries, and CSV exports. Do not mutate API DTOs, form models,
  query values, or request payloads for display formatting.
- `SystemDatePicker` must display `yyyy-MM-dd` or `yyyy-MM-dd HH:mm` while continuing to emit the existing backend
  model values.

## Apply Button Rules

- Treat `sys_btn.page_id` as the source of truth for page buttons. The permission resource endpoint must join active
  `sys_btn` rows by `page_id`; do not require the legacy `sys_page_btn` relation for runtime button discovery.
- Build role resource trees and validate submitted role button grants from `sys_menu_page + sys_btn.page_id`. The legacy
  `sys_page_btn` table may only be used by idempotent migration or compatibility cleanup code and must not drive role
  authorization, permission-resource responses, or page button option queries.
- `SystemLayout` is the single permission-loading boundary. Apply `v-system-button-access` to the routed content root so
  ordinary page buttons are hidden until permissions load and remain hidden when the current role has no matching button.
  The super administrator uses the shared `pagePermissions.unrestricted` bypass.
- Prefer `data-button-id` on a button when its database `btn_id` is known; otherwise use `data-button-name` matching the
  exact `sys_btn.btn_name`. The shared directive may use the visible label as a compatibility fallback, but new pages
  should declare an explicit identifier or name.
- Treat route-page `data-button-name` declarations as the canonical page-button inventory. When synchronizing `sys_btn`,
  insert missing `(page_id, btn_name)` rows, remove rows not declared by that page, migrate duplicate-row role grants to
  the retained button, and delete stale `sys_role_btn` plus legacy `sys_page_btn` references in one transaction. Exclude
  dialog confirmation, pagination, dropdown, tab, tree-expansion, and other structural controls from this inventory.
- Give every independently authorizable business operation its own exact button name. Detail, status toggle, password
  reset, role assignment, data-scope assignment, execution, retry, and similar operations must not reuse a generic query
  or edit declaration merely because they call the same page composable. `sys_btn.btn_name` must exactly match the
  normal visible text of the page control, such as `查询`, `新增用户`, `重置`, `编辑`, or `删除`; do not add a page-name
  prefix that is absent from the UI. Split dynamic alternatives such as `启用|停用` into separate database rows. Include
  visible page commands that navigate elsewhere, such as `个人中心`, while continuing to exclude structural controls.
- `SystemMoreActions` must filter its teleported menu items through the same button permission state and hide the `···`
  trigger when no menu action is authorized. Structural controls such as dialog cancel/close/confirm, pagination, and
  history-tab controls are excluded from business-button filtering.

- Every enabled interactive button and compact row command must use `cursor: pointer` so toolbar and row actions
  consistently show the hand cursor on hover; disabled buttons must retain `cursor: not-allowed`.
- Use the shared `--system-control-height` token; the system standard is `34px`.
- Let width follow the button text. Never assign a fixed width to a text command.
- Keep `min-width: max-content`, horizontal padding, and `white-space: nowrap` through the shared stylesheet.
- Keep page-level buttons in the toolbar action group and table commands in the final column.
- Align every page-level button group to the right edge of its toolbar unless a requirement explicitly assigns a
  different location. Do not change row-operation placement under this rule. Toolbar actions must not shift left or be
  covered as viewport width, resolution, or zoom changes; filters wrap before the right-aligned action row.
- Show only create, delete, update, and query commands directly.
- Put every auxiliary command, including reset, refresh, import, export, navigation, permission assignment, cache
  actions, unlock, and batch utilities, inside `SystemMoreActions` under the `···` trigger.
- Use the exact visible label `导入` for import and `导出` for export. Do not use `导入数据`, `导出表格`, or similar
  variants.
- Keep create and query as primary toolbar commands; keep edit and delete as compact row commands when they apply to one
  record.
- Preserve hover, focus-visible, active, disabled, and loading states.
- Use text links only for compact row operations. Use a familiar icon instead of text for icon-only utility actions when
  the project icon set supports it.

## Apply Form And Time Rules

- Keep text inputs, selects, date pickers, and buttons at the shared control height (42px).
- Use `SystemBooleanSwitch` instead of a dropdown for required two-state form values such as yes/no, enabled/disabled,
  cache/no-cache, and allow/deny. Preserve each backend field's existing active and inactive values through explicit
  `active-value` and `inactive-value` props, and use short semantic labels when they are clearer than yes/no. Keep
  dropdowns for nullable or three-state choices such as all/yes/no and none/yes/no because a switch cannot represent
  the third state.
- Use the inherited application font, `14px`/`600` control text, and the same placeholder color across input types.
- Never use native `<input type="date">` or `<input type="datetime-local">`: browser-locale rendering shows `yyyy/mm/日` and cannot be restyled. Use `SystemDatePicker` for single dates and `SystemDateRangeField` for begin/end ranges.
- `SystemDateRangeField` composes two `SystemDatePicker` controls around a `至` separator and keeps the `v-model:start` / `v-model:end` API; do not introduce duplicate date state. Select `type="date"` for day-level queries and `type="datetime-local"` for audit-log queries.
- Displayed text is always `yyyy-MM-dd` (`yyyy-MM-dd HH:mm` for datetime), while the emitted model value stays `yyyy-MM-dd` (`yyyy-MM-ddTHH:mm` for datetime) so backend contracts are unchanged.
- The picker trigger matches the dropdown trigger: `42px` min-height, `10px` radius, `1.5px #c9dbe9` border, cyan ring while focused or expanded, and a calendar icon on the right.
- The calendar panel follows the dropdown panel rules: teleported to `body` with `position: fixed` and a high `z-index`, positioned from the trigger rect and recomputed on resize/scroll, `12px` radius, cyan border, soft shadow, `9px` rounded day cells, cyan tint for hover/selected, outline for today, and `今天` / `清空` quick actions. `datetime-local` adds clamped `HH:mm` inputs and a `确定` button.
- Keep accessible names and labels for both range endpoints.

## Apply Dialog Rules

- Use `SystemDialog` for all new dialogs: a fixed overlay, a white panel with `16px` rounded corners, cyan corner
  accents, a light gradient header with eyebrow and bold title, a scrollable body, and a footer holding status text
  plus actions.
- Keep every dialog open when the user clicks its overlay, clicks elsewhere outside the dialog panel, presses Escape,
  or moves focus outside the panel. A dialog may close only through an explicit button inside the dialog, such as its
  close, cancel, confirm, or business-action button. Never add `@click.self` close handlers to masks, global outside-click
  close listeners, Escape-to-close handlers, or blur-to-close behavior to dialogs, drawers, and shared prompt overlays.
- Existing dialog shells are visually normalized by the shared style contract; keep their DOM semantics and classes, but do not
  reintroduce square corners, heavy shadows, or browser-default controls.
- Group related fields with `.system-dialog-section` and `.system-dialog-section-label`; lay fields out with
  `.system-dialog-grid` and `.system-dialog-field`. Keep error text inside the dialog body as
  `.system-dialog-error`; never surface dialog detail-load, client validation, or save failures above the list, in a
  page-level alert, or through the list error state.
- Dialog actions use `.system-btn--primary` (cyan) for the main action and `.system-btn--ghost` (white) for cancel;
  both are `40px` tall with `10px` radius, `14px` and `600` weight text.
- Keep the dialog body as the only scroll region (`overflow-y: auto` with a thin rounded scrollbar); the header and
  footer stay fixed.

## Apply Dropdown Rules

- Never use native `<select>` for form or filter dropdowns in the management console; use `SystemSelectField` so the opened
  panel follows the rounded light-tech style and remains keyboard accessible.
- Trigger: `42px` min-height (`30px` with `size="small"` inside `SystemPagination`), `10px` radius, `1.5px` border,
  bold `14px` text, and a cyan ring while focused or expanded. The global `.system-main button` rule must not resize
  the trigger.
- Panel: `12px` radius, cyan border, soft shadow, `max-height: 218px`, thin rounded scrollbar, and options with `9px`
  radius, `600` weight labels, hover/selected cyan tints, and a check icon on the selected option.
- Position: render the opened panel through `Teleport to="body"` with `position: fixed`, a high `z-index`,
  and coordinates derived from the trigger rect; recompute on window resize and scroll. This keeps the
  panel above list-panel overflow clipping, so table rows and filters never cover it.
- Support `multiple` (selected labels joined with `、` and checkmarks) and `clearable`; map dynamic options with
  `option-value` / `option-label`, and allow primitive option arrays.
- Enable `clearable` by default for every form and filter dropdown, including multiple selection. Emit `null` for a
  cleared single selection and `[]` for a cleared multiple selection. Disable clearing only for structural controls
  whose empty value is invalid, such as the pagination page-size selector.
- Emit `update:modelValue` and `change`; close on outside click and Escape; flip the panel upward when it would
  overflow the viewport bottom.
## Preserve Component Boundaries

## Apply Shared History Tabs

- Use the public `HistoryTabs` component and `createHistoryTabsController` from `@hk/ui` for both system and business platforms; do not copy a second tab bar implementation into an app.
- Router hosts adapt `select` to `router.push(tab.path)`. Non-router hosts (such as the business platform's embedded page shell) use a stable page context ID (`systemId:menuId:pageId`) and adapt `select` to the navigation service.
- Opening a page calls `openTab` exactly once and keeps the existing tab when revisiting it. The component provides refresh, close current, close others, and close all context actions; business handlers remain in the host.
- Switching the active system must call `clearTabs` before selecting the new system's first page. Do not retain tabs from the previous system in memory or `sessionStorage`.
- Closing all tabs displays the host's blank state. The shared component must not force a user-management page or another fallback page.

- `SystemLayout`: navigation, page metadata, logout, and routed content only.
- Route page: compose filters, result state, table/tree, pagination, and feature dialogs.
- `useSystemXxx`: query state, API calls, mutation state, and reset behavior.
- Form/dialog component: typed local form UI with props down and events up.
- SystemDialog: dialog shell, header/eyebrow/title, scrollable body, footer actions, and overlay behavior only; business forms stay in the page or form component.
- SystemSelectField: rounded dropdown presentation, selection state, panel positioning, and keyboard/outside-click behavior only; option data comes from the parent.
- `SystemBooleanSwitch`: accessible two-state form control with explicit active/inactive value mapping, stable
  dimensions, semantic labels, cyan active styling, restrained inactive styling, and keyboard focus treatment.
- `SystemMoreActions`: `···` trigger, teleported menu positioning, close behavior, and auxiliary-action presentation
  only; keep business handlers in the page.
- `SystemTreeToggleButton`: the shared expand/collapse control for permission trees and resource trees. Its visible
  border box must be square and exactly match the owning node label's line height through the inherited
  `--system-tree-node-line-height` token (default `18px`). Keep the symbol centered inside that box, align the complete
  control to the text line, and preserve a same-width placeholder for leaf nodes. Do not recreate tree toggle buttons
  with page-local `<button>` markup or allow the global `34px` command-button dimensions, padding, or radius to override
  this structural control.
- `v-system-table-truncate`: Unicode-aware 100-character truncation and fixed-size, scrollable full-value tooltip
  behavior for non-interactive table cells only.
- `v-system-table-layout`: permission-aware, container-relative equal data-column sizing; adaptive sticky operation
  width; and the synchronized horizontal scrollbar positioned between the list viewport and pagination.
- Shared style contract: cross-page dimensions, toolbar alignment, focus treatment, truncation tooltip presentation, and
  responsive rules.

## Verify Before Finishing

Before handing off a page, verify the implementation against this skill's contracts rather than against copied or
generated project files:

- Every business button has an exact `data-button-name` and matching `sys_btn.btn_name`; structural controls are not
  included in the button inventory.
- Every permission-controlled field has a real `data-column-code` matching an authorized `sys_column.column_code`.
- New or changed resources have idempotent SQL for the page, buttons, columns, menu-page relation, and system-menu
  relation, with no hard-coded generated IDs.
- No page uses native date inputs, native selects, page-local truncation, page-local table-width calculations, or an
  internal horizontal scrollbar that duplicates shared behavior.
- Type-check and build with the host frontend's standard commands, then inspect dense, empty, tree, and date-filtered
  views at desktop and mobile widths.

Inspect at least one dense list page, one empty list, one tree list, and one date-filtered page at desktop and mobile
widths. Open both a toolbar and a row-level `···` menu. Confirm equal button heights, content-based widths,
right-aligned page actions, readable date text, no header account box, at most eight equally sized visible data columns,
an external horizontal scrollbar between the list and pagination when more columns exist, bottom-aligned pagination,
an adaptive fixed operation column, no clipped teleported menus, and correct keyboard dismissal with Escape.
