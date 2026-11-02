import {computed, onMounted} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import {AppShell} from '@hk/ui/shell';
import {showNotice} from '@hk/core';
import {getService, runtimeEnv} from '@hk/config/runtime';
import SystemButton from '../components/SystemButton.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import {useSystemRoleUsers} from '../composables/useSystemRoleUsers';

const route = useRoute();
const router = useRouter();
const service = getService('system');
const roleId = computed(() => String(route.params.roleId || ''));
const {
    loading,
    syncing,
    errorMessage,
    role,
    allocatedRows,
    candidateRows,
    allocatedTotal,
    candidateTotal,
    allocatedQuery,
    candidateQuery,
    selectedAllocatedIds,
    selectedCandidateIds,
    hasAllocatedRows,
    hasCandidateRows,
    fetchAll,
    fetchAllocatedUsers,
    fetchCandidateUsers,
    removeUser,
    removeSelectedUsers,
    assignSelectedUsers,
    resetAllocatedFilters,
    resetCandidateFilters
} = useSystemRoleUsers(roleId.value);

function goBackToRoleList() {
    void router.push('/roles');
}

async function handleAllocatedSearch() {
    allocatedQuery.pageNum = 1;
    await fetchAllocatedUsers();
}

async function handleCandidateSearch() {
    candidateQuery.pageNum = 1;
    await fetchCandidateUsers();
}

async function handleAllocatedReset() {
    resetAllocatedFilters();
    await fetchAllocatedUsers();
}

async function handleCandidateReset() {
    resetCandidateFilters();
    await fetchCandidateUsers();
}

async function handleRemoveUser(userId) {
    const confirmed = await showNotice(`确认移除角色用户 ${userId} 吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeUser(userId);
    } catch (error) {
        console.error(error);
    }
}

async function handleRemoveSelected() {
    if (!selectedAllocatedIds.value.length) {
        return;
    }
    const confirmed = await showNotice(`确认移除选中的 ${selectedAllocatedIds.value.length} 个用户吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeSelectedUsers();
    } catch (error) {
        console.error(error);
    }
}

async function handleAssignSelected() {
    if (!selectedCandidateIds.value.length) {
        return;
    }
    try {
        await assignSelectedUsers();
    } catch (error) {
        console.error(error);
    }
}

function toggleSelected(list, userId, checked) {
    const next = new Set(list.value);
    if (checked) {
        next.add(userId);
    } else {
        next.delete(userId);
    }
    list.value = Array.from(next);
}

function toggleAll(list, rows, checked) {
    list.value = checked ? rows.map((item) => item.userId) : [];
}

onMounted(fetchAll);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['role-status']} */
;
/** @type {__VLS_StyleScopedClasses['role-status']} */
;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */
;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 角色分配用户`),
    description: "继续沿着 system 服务迁移角色授权链路，这一页负责查看已分配用户，并批量添加或移除用户。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 角色分配用户`),
    description: "继续沿着 system 服务迁移角色授权链路，这一页负责查看已分配用户，并批量添加或移除用户。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const {default: __VLS_5} = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "role-users-page system-standard-page"},
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel role-summary system-standard-filter-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{class: "hk-eyebrow"},
});
__VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({
    ...{class: "hk-card-title"},
});
(__VLS_ctx.role?.roleName || `角色 ${__VLS_ctx.roleId}`);
// @ts-ignore
[role, roleId,];
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{class: "hk-card-desc"},
});
(__VLS_ctx.role?.roleKey || '-');
// @ts-ignore
[role,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "role-summary-links"},
});
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    dataButtonName: "返回角色列表",
    variant: "ghost",
}));
const __VLS_7 = __VLS_6({
    ...{'onClick': {}},
    dataButtonName: "返回角色列表",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({click: {}},
    {onClick: (__VLS_ctx.goBackToRoleList)});
const {default: __VLS_12} = __VLS_8.slots;
// @ts-ignore
[goBackToRoleList,];
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "table-head"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{class: "hk-eyebrow"},
});
__VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{class: "hk-card-desc"},
});
(__VLS_ctx.allocatedTotal);
// @ts-ignore
[allocatedTotal,];
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_13 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.syncing || !__VLS_ctx.selectedAllocatedIds.length),
    dataButtonName: "批量移除",
    variant: "danger",
}));
const __VLS_14 = __VLS_13({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.syncing || !__VLS_ctx.selectedAllocatedIds.length),
    dataButtonName: "批量移除",
    variant: "danger",
}, ...__VLS_functionalComponentArgsRest(__VLS_13));
let __VLS_16;
let __VLS_17;
const __VLS_18 = ({click: {}},
    {onClick: (__VLS_ctx.handleRemoveSelected)});
const {default: __VLS_19} = __VLS_15.slots;
// @ts-ignore
[syncing, selectedAllocatedIds, handleRemoveSelected,];
(__VLS_ctx.syncing ? '处理中...' : `批量移除 (${__VLS_ctx.selectedAllocatedIds.length})`);
// @ts-ignore
[syncing, selectedAllocatedIds,];
var __VLS_15;
/** @type {[typeof SystemDynamicQueryBar, ]} */
;
// @ts-ignore
const __VLS_20 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.allocatedQuery),
}));
const __VLS_21 = __VLS_20({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.allocatedQuery),
}, ...__VLS_functionalComponentArgsRest(__VLS_20));
let __VLS_23;
let __VLS_24;
const __VLS_25 = ({reset: {}},
    {onReset: (__VLS_ctx.handleAllocatedReset)});
const __VLS_26 = ({search: {}},
    {onSearch: (__VLS_ctx.handleAllocatedSearch)});
// @ts-ignore
[runtimeEnv, loading, allocatedQuery, handleAllocatedReset, handleAllocatedSearch,];
var __VLS_22;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "role-table system-table--managed"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{
        onChange: (...[$event]) => {
            __VLS_ctx.toggleAll(__VLS_ctx.selectedAllocatedIds, __VLS_ctx.allocatedRows, $event.target.checked);
            // @ts-ignore
            [selectedAllocatedIds, toggleAll, allocatedRows,];
        }
    },
    checked: (__VLS_ctx.selectedAllocatedIds.length === __VLS_ctx.allocatedRows.length && __VLS_ctx.allocatedRows.length > 0),
    type: "checkbox",
});
// @ts-ignore
[selectedAllocatedIds, allocatedRows, allocatedRows,];
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
/** @type {[typeof SystemAuditTableColumns, ]} */
;
// @ts-ignore
const __VLS_28 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    fields: (['createTime']),
    mode: "header",
}));
const __VLS_29 = __VLS_28({
    fields: (['createTime']),
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_28));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "system-table-operation-column"},
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.allocatedRows))) {
    // @ts-ignore
    [allocatedRows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.userId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onChange: (...[$event]) => {
                __VLS_ctx.toggleSelected(__VLS_ctx.selectedAllocatedIds, row.userId, $event.target.checked);
                // @ts-ignore
                [selectedAllocatedIds, toggleSelected,];
            }
        },
        checked: (__VLS_ctx.selectedAllocatedIds.includes(row.userId)),
        type: "checkbox",
    });
    // @ts-ignore
    [selectedAllocatedIds,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.userId);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.userName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.nickName || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.deptName || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.phonenumber || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.status === '0' ? 'is-active' : 'is-inactive')},
        ...{class: "role-status"},
    });
    (row.status === '0' ? '启用' : '停用');
    /** @type {[typeof SystemAuditTableColumns, ]} */
    ;
    // @ts-ignore
    const __VLS_32 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        fields: (['createTime']),
        row: (row),
        mode: "cells",
    }));
    const __VLS_33 = __VLS_32({
        fields: (['createTime']),
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_32));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_36 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "移除",
        variant: "danger",
    }));
    const __VLS_37 = __VLS_36({
        ...{'onClick': {}},
        dataButtonName: "移除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_36));
    let __VLS_39;
    let __VLS_40;
    const __VLS_41 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.handleRemoveUser(row.userId);
                // @ts-ignore
                [handleRemoveUser,];
            }
        });
    const {default: __VLS_42} = __VLS_38.slots;
    var __VLS_38;
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasAllocatedRows) {
    // @ts-ignore
    [loading, hasAllocatedRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "role-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_43 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.allocatedQuery.pageNum),
    pageSize: (__VLS_ctx.allocatedQuery.pageSize),
    total: (__VLS_ctx.allocatedTotal),
}));
const __VLS_44 = __VLS_43({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.allocatedQuery.pageNum),
    pageSize: (__VLS_ctx.allocatedQuery.pageSize),
    total: (__VLS_ctx.allocatedTotal),
}, ...__VLS_functionalComponentArgsRest(__VLS_43));
let __VLS_46;
let __VLS_47;
const __VLS_48 = ({change: {}},
    {onChange: (__VLS_ctx.fetchAllocatedUsers)});
// @ts-ignore
[allocatedTotal, allocatedQuery, allocatedQuery, fetchAllocatedUsers,];
var __VLS_45;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "table-head"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{class: "hk-eyebrow"},
});
__VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{class: "hk-card-desc"},
});
(__VLS_ctx.candidateTotal);
// @ts-ignore
[candidateTotal,];
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_50 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.syncing || !__VLS_ctx.selectedCandidateIds.length),
    dataButtonName: "批量分配",
    variant: "primary",
}));
const __VLS_51 = __VLS_50({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.syncing || !__VLS_ctx.selectedCandidateIds.length),
    dataButtonName: "批量分配",
    variant: "primary",
}, ...__VLS_functionalComponentArgsRest(__VLS_50));
let __VLS_53;
let __VLS_54;
const __VLS_55 = ({click: {}},
    {onClick: (__VLS_ctx.handleAssignSelected)});
const {default: __VLS_56} = __VLS_52.slots;
// @ts-ignore
[syncing, selectedCandidateIds, handleAssignSelected,];
(__VLS_ctx.syncing ? '处理中...' : `批量分配 (${__VLS_ctx.selectedCandidateIds.length})`);
// @ts-ignore
[syncing, selectedCandidateIds,];
var __VLS_52;
/** @type {[typeof SystemDynamicQueryBar, ]} */
;
// @ts-ignore
const __VLS_57 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.candidateQuery),
}));
const __VLS_58 = __VLS_57({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.candidateQuery),
}, ...__VLS_functionalComponentArgsRest(__VLS_57));
let __VLS_60;
let __VLS_61;
const __VLS_62 = ({reset: {}},
    {onReset: (__VLS_ctx.handleCandidateReset)});
const __VLS_63 = ({search: {}},
    {onSearch: (__VLS_ctx.handleCandidateSearch)});
// @ts-ignore
[runtimeEnv, loading, candidateQuery, handleCandidateReset, handleCandidateSearch,];
var __VLS_59;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "role-table system-table--managed"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{
        onChange: (...[$event]) => {
            __VLS_ctx.toggleAll(__VLS_ctx.selectedCandidateIds, __VLS_ctx.candidateRows, $event.target.checked);
            // @ts-ignore
            [toggleAll, selectedCandidateIds, candidateRows,];
        }
    },
    checked: (__VLS_ctx.selectedCandidateIds.length === __VLS_ctx.candidateRows.length && __VLS_ctx.candidateRows.length > 0),
    type: "checkbox",
});
// @ts-ignore
[selectedCandidateIds, candidateRows, candidateRows,];
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
/** @type {[typeof SystemAuditTableColumns, ]} */
;
// @ts-ignore
const __VLS_65 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    fields: (['createTime']),
    mode: "header",
}));
const __VLS_66 = __VLS_65({
    fields: (['createTime']),
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_65));
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.candidateRows))) {
    // @ts-ignore
    [candidateRows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.userId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onChange: (...[$event]) => {
                __VLS_ctx.toggleSelected(__VLS_ctx.selectedCandidateIds, row.userId, $event.target.checked);
                // @ts-ignore
                [toggleSelected, selectedCandidateIds,];
            }
        },
        checked: (__VLS_ctx.selectedCandidateIds.includes(row.userId)),
        type: "checkbox",
    });
    // @ts-ignore
    [selectedCandidateIds,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.userId);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.userName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.nickName || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.deptName || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.phonenumber || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.status === '0' ? 'is-active' : 'is-inactive')},
        ...{class: "role-status"},
    });
    (row.status === '0' ? '启用' : '停用');
    /** @type {[typeof SystemAuditTableColumns, ]} */
    ;
    // @ts-ignore
    const __VLS_69 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        fields: (['createTime']),
        row: (row),
        mode: "cells",
    }));
    const __VLS_70 = __VLS_69({
        fields: (['createTime']),
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_69));
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasCandidateRows) {
    // @ts-ignore
    [loading, hasCandidateRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "role-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_73 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.candidateQuery.pageNum),
    pageSize: (__VLS_ctx.candidateQuery.pageSize),
    total: (__VLS_ctx.candidateTotal),
}));
const __VLS_74 = __VLS_73({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.candidateQuery.pageNum),
    pageSize: (__VLS_ctx.candidateQuery.pageSize),
    total: (__VLS_ctx.candidateTotal),
}, ...__VLS_functionalComponentArgsRest(__VLS_73));
let __VLS_76;
let __VLS_77;
const __VLS_78 = ({change: {}},
    {onChange: (__VLS_ctx.fetchCandidateUsers)});
// @ts-ignore
[candidateTotal, candidateQuery, candidateQuery, fetchCandidateUsers,];
var __VLS_75;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['role-users-page']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['role-summary']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['hk-eyebrow']} */
;
/** @type {__VLS_StyleScopedClasses['hk-card-title']} */
;
/** @type {__VLS_StyleScopedClasses['hk-card-desc']} */
;
/** @type {__VLS_StyleScopedClasses['role-summary-links']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['table-head']} */
;
/** @type {__VLS_StyleScopedClasses['hk-eyebrow']} */
;
/** @type {__VLS_StyleScopedClasses['hk-card-desc']} */
;
/** @type {__VLS_StyleScopedClasses['table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['role-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['role-status']} */
;
/** @type {__VLS_StyleScopedClasses['role-empty']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['table-head']} */
;
/** @type {__VLS_StyleScopedClasses['hk-eyebrow']} */
;
/** @type {__VLS_StyleScopedClasses['hk-card-desc']} */
;
/** @type {__VLS_StyleScopedClasses['table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['role-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['role-status']} */
;
/** @type {__VLS_StyleScopedClasses['role-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
