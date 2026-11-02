/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {runtimeEnv} from '@hk/config/runtime';
import {useRouter} from 'vue-router';
import SystemButton from './SystemButton.vue';
import {SystemRowActions} from '@hk/ui';
import SystemDynamicQueryBar from './SystemDynamicQueryBar.vue';
import SystemMoreActions from './SystemMoreActions.vue';
import SystemPagination from './SystemPagination.vue';
import SystemAuditTableColumns from './SystemAuditTableColumns.vue';

const pageNum = defineModel('pageNum', {required: true});
const pageSize = defineModel('pageSize', {required: true});
const router = useRouter();
const props = defineProps();
const emit = defineEmits();
const __VLS_slots = defineSlots();

function memberSummary(roleId) {
    return roleId === undefined ? undefined : props.members[String(roleId)];
}

function isSelected(roleId) {
    return roleId !== undefined && String(roleId) === String(props.selectedRoleId);
}

function openRoleUsers(roleId) {
    if (roleId === undefined) {
        return;
    }
    void router.push(`/roles/${roleId}/users`);
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_modelEmit = defineEmits();
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['role-list-table']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-status']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-status']} */
;
/** @type {__VLS_StyleScopedClasses['role-member-name']} */
;
/** @type {__VLS_StyleScopedClasses['role-member-name']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-members__muted']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-members__error']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-panel']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-table']} */
;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "role-list-panel system-standard-page"},
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-filter-panel role-list-filter-panel"},
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (props.query),
}));
const __VLS_1 = __VLS_0({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (props.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({reset: {}},
    {
        onReset: (...[$event]) => {
            __VLS_ctx.emit('reset');
            // @ts-ignore
            [runtimeEnv, loading, emit,];
        }
    });
const __VLS_6 = ({search: {}},
    {
        onSearch: (...[$event]) => {
            __VLS_ctx.emit('search');
            // @ts-ignore
            [emit,];
        }
    });
const {default: __VLS_7} = __VLS_2.slots;
{
    const {actions: __VLS_8} = __VLS_2.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_9 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }));
    const __VLS_10 = __VLS_9({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_9));
    let __VLS_12;
    let __VLS_13;
    const __VLS_14 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.emit('create');
                // @ts-ignore
                [emit,];
            }
        });
    const {default: __VLS_15} = __VLS_11.slots;
    var __VLS_11;
}
{
    const {moreActions: __VLS_16} = __VLS_2.slots;
    __VLS_asFunctionalSlot(__VLS_slots.excelActions)({});
}
var __VLS_2;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel role-list-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "role-list-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "role-list-table system-table--managed"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "roleName",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "roleKey",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "roleSort",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "status",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "roleId",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "menuCheckStrictly",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "deptCheckStrictly",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "users",
});
/** @type {[typeof SystemAuditTableColumns, ]} */
;
// @ts-ignore
const __VLS_18 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    mode: "header",
}));
const __VLS_19 = __VLS_18({
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_18));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "system-table-operation-column"},
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.roleId),
        ...{class: ({'is-selected': __VLS_ctx.isSelected(row.roleId)})},
    });
    // @ts-ignore
    [isSelected,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.emit('select', row.roleId || '');
                // @ts-ignore
                [emit,];
            }
        },
        'aria-pressed': (__VLS_ctx.isSelected(row.roleId)),
        ...{class: "role-list-name"},
        'data-button-access-ignore': "true",
        type: "button",
    });
    // @ts-ignore
    [isSelected,];
    (row.roleName || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.roleKey || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.roleSort ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.status === '0' ? 'is-active' : 'is-inactive')},
        ...{class: "role-list-status"},
    });
    (row.status === '0' ? '启用' : '停用');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.roleId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.menuCheckStrictly ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.deptCheckStrictly ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "role-list-members-cell"},
    });
    if (__VLS_ctx.memberSummary(row.roleId)?.loading) {
        // @ts-ignore
        [memberSummary,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "role-list-members__muted"},
        });
    } else if (__VLS_ctx.memberSummary(row.roleId)?.error) {
        // @ts-ignore
        [memberSummary,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "role-list-members__error"},
        });
    } else if (__VLS_ctx.memberSummary(row.roleId)?.rows.length) {
        // @ts-ignore
        [memberSummary,];
        for (const [user] of __VLS_getVForSourceType((__VLS_ctx.memberSummary(row.roleId)?.rows))) {
            // @ts-ignore
            [memberSummary,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                key: (user.userId),
                ...{class: "role-member-name"},
            });
            (user.nickName || user.userName);
        }
        if ((__VLS_ctx.memberSummary(row.roleId)?.total || 0) > (__VLS_ctx.memberSummary(row.roleId)?.rows.length || 0)) {
            // @ts-ignore
            [memberSummary, memberSummary,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                ...{class: "role-list-members__muted"},
            });
            (__VLS_ctx.memberSummary(row.roleId)?.total);
            // @ts-ignore
            [memberSummary,];
        }
    } else {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "role-list-members__muted"},
        });
    }
    /** @type {[typeof SystemAuditTableColumns, ]} */
    ;
    // @ts-ignore
    const __VLS_22 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        row: (row),
        mode: "cells",
    }));
    const __VLS_23 = __VLS_22({
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_22));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_26 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
    ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_27 = __VLS_asFunctionalComponent(__VLS_26, new __VLS_26({}));
    const __VLS_28 = __VLS_27({}, ...__VLS_functionalComponentArgsRest(__VLS_27));
    const {default: __VLS_30} = __VLS_29.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_31 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_32 = __VLS_31({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_31));
    let __VLS_34;
    let __VLS_35;
    const __VLS_36 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.emit('edit', row.roleId || '');
                // @ts-ignore
                [emit,];
            }
        });
    const {default: __VLS_37} = __VLS_33.slots;
    var __VLS_33;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_38 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_39 = __VLS_38({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_38));
    let __VLS_41;
    let __VLS_42;
    const __VLS_43 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.emit('remove', row);
                // @ts-ignore
                [emit,];
            }
        });
    const {default: __VLS_44} = __VLS_40.slots;
    var __VLS_40;
    /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
    ;
    // @ts-ignore
    const __VLS_45 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
    const __VLS_46 = __VLS_45({}, ...__VLS_functionalComponentArgsRest(__VLS_45));
    const {default: __VLS_48} = __VLS_47.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_49 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "启用|停用",
        variant: "ghost",
    }));
    const __VLS_50 = __VLS_49({
        ...{'onClick': {}},
        dataButtonName: "启用|停用",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_49));
    let __VLS_52;
    let __VLS_53;
    const __VLS_54 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.emit('toggleStatus', row);
                // @ts-ignore
                [emit,];
            }
        });
    const {default: __VLS_55} = __VLS_51.slots;
    (row.status === '0' ? '停用' : '启用');
    var __VLS_51;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_56 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "数据权限",
        variant: "ghost",
    }));
    const __VLS_57 = __VLS_56({
        ...{'onClick': {}},
        dataButtonName: "数据权限",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_56));
    let __VLS_59;
    let __VLS_60;
    const __VLS_61 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.emit('dataScope', row.roleId || '');
                // @ts-ignore
                [emit,];
            }
        });
    const {default: __VLS_62} = __VLS_58.slots;
    var __VLS_58;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_63 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "租户权限",
        variant: "ghost",
    }));
    const __VLS_64 = __VLS_63({
        ...{'onClick': {}},
        dataButtonName: "租户权限",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_63));
    let __VLS_66;
    let __VLS_67;
    const __VLS_68 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.emit('tenantScope', row.roleId || '');
                // @ts-ignore
                [emit,];
            }
        });
    const {default: __VLS_69} = __VLS_65.slots;
    var __VLS_65;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_70 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "分配用户",
        variant: "ghost",
    }));
    const __VLS_71 = __VLS_70({
        ...{'onClick': {}},
        dataButtonName: "分配用户",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_70));
    let __VLS_73;
    let __VLS_74;
    const __VLS_75 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openRoleUsers(row.roleId);
                // @ts-ignore
                [openRoleUsers,];
            }
        });
    const {default: __VLS_76} = __VLS_72.slots;
    var __VLS_72;
    var __VLS_47;
    var __VLS_29;
}
if (!__VLS_ctx.loading && !__VLS_ctx.rows.length) {
    // @ts-ignore
    [loading, rows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "role-list-empty"},
    });
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "role-list-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_77 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.pageNum),
    pageSize: (__VLS_ctx.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_78 = __VLS_77({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.pageNum),
    pageSize: (__VLS_ctx.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_77));
let __VLS_80;
let __VLS_81;
const __VLS_82 = ({change: {}},
    {
        onChange: (...[$event]) => {
            __VLS_ctx.emit('pageChange');
            // @ts-ignore
            [emit, pageNum, pageSize, total,];
        }
    });
var __VLS_79;
/** @type {__VLS_StyleScopedClasses['role-list-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['is-selected']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-name']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-status']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-members-cell']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-members__muted']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-members__error']} */
;
/** @type {__VLS_StyleScopedClasses['role-member-name']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-members__muted']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-members__muted']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-empty']} */
;
/** @type {__VLS_StyleScopedClasses['role-list-empty']} */
;
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
const __VLS_export = {};
export default {};
