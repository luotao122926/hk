# Frontend File Contracts

Use this short contract sheet while reviewing generated pages. It captures the cross-file invariants that are easy to
break when a page is copied between system and business platforms.

| Area | Canonical source | Required contract |
| --- | --- | --- |
| Query fields | `SystemDynamicQueryBar.vue` + `useSystemDynamicQuery.ts` | Fields come from permission-filtered `sys_column`; no page-local field list. |
| Select options | `SystemSelectField.vue` + common option APIs | Use custom clearable select; enum/API options are loaded and cached through shared APIs. |
| Date input | `SystemDatePicker.vue` | Use the custom date/date-time control and fixed project formats. |
| Buttons | `systemButtonAccess.ts` | `data-button-name`, visible text, and `sys_btn.btn_name` are identical. |
| Columns | `systemColumnAccess.ts` | Declare real `data-column-code`; preserve operation and structural columns. |
| Table sizing | `systemTableLayout.ts` | Container-relative widths, sticky operation column, external scrollbar before pagination. |
| Sorting | `systemTableSort.ts` | Shared sort button; GET list request with `orderByColumn` and `isAsc`. |
| Long text | `systemTableTruncate.ts` | First 100 Unicode characters plus `...`; full content in body-level hover/focus tooltip. |
| Platform embedding | `PlatformPageContent.vue` | Provide permission context and stable page keys; do not duplicate page shells. |
| Resource identity | `platformPageMapping.ts` + SQL | `sys_page/page_id` is global and reusable; systems add relationships only. |

## Missing Shared Files

Some checkout states may omit a shared source file while retaining imports or build output. Treat that as a repository
state issue. Do not silently create a second implementation inside a page. First locate the canonical file with
`rg --files`; if it is genuinely absent, keep the page compatible with the existing import contract and flag the gap.
