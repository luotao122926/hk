/**
 * 平台页面运行时适配层。
 *
 * system 应用仍是权限与表格指令的实现方，但平台宿主和独立业务应用
 * 只通过该适配层接入，避免在多个应用中散落 system 内部路径。
 */
export { SYSTEM_PAGE_ACCESS_KEY } from '../system/src/composables/systemPageAccess';
export { SYSTEM_BUTTON_ACCESS_KEY, vSystemButtonAccess } from '../system/src/directives/systemButtonAccess';
export { vSystemColumnAccess } from '../system/src/directives/systemColumnAccess';
export { vSystemTableLayout } from '../system/src/directives/systemTableLayout';
export { vSystemTableSort } from '../system/src/directives/systemTableSort';
export { vSystemTableTruncate } from '../system/src/directives/systemTableTruncate';
