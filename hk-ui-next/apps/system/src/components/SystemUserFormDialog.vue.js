import SystemSelectField from './SystemSelectField.vue';
import SystemDialog from './SystemDialog.vue';
import SystemButton from './SystemButton.vue';
import { computed, reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    userId: undefined,
    deptId: undefined,
    userName: '',
    userType: '00',
    nickName: '',
    password: '',
    phonenumber: '',
    email: '',
    sex: '0',
    status: '0',
    remark: '',
    postIds: [],
    roleIds: []
});
function applyModel(payload) {
    form.userId = payload.userId;
    form.deptId = payload.deptId;
    form.userName = payload.userName || '';
    form.userType = payload.userType || '00';
    form.nickName = payload.nickName || '';
    form.password = payload.password || '';
    form.phonenumber = payload.phonenumber || '';
    form.email = payload.email || '';
    form.sex = payload.sex || '0';
    form.status = payload.status || '0';
    form.remark = payload.remark || '';
    form.postIds = Array.isArray(payload.postIds) ? [...payload.postIds] : [];
    form.roleIds = Array.isArray(payload.roleIds) ? [...payload.roleIds] : [];
}
watch(() => props.modelValue, (value) => applyModel(value), { immediate: true, deep: true });
const flattenedDeptOptions = computed(() => {
    const items = [];
    function walk(nodes, prefix = '') {
        nodes.forEach((node) => {
            const label = prefix ? `${prefix} / ${node.label}` : node.label;
            items.push({ id: node.id, label });
            if (node.children?.length) {
                walk(node.children, label);
            }
        });
    }
    walk(props.deptOptions);
    return items;
});
const allowedColumnCodes = computed(() => new Set(props.columnCodes.map(String)));
function canShowField(...codes) {
    return props.unrestricted || codes.some((code) => allowedColumnCodes.value.has(code));
}
function handleSubmit() {
    emit('submit', {
        ...form,
        userName: form.userName?.trim(),
        nickName: form.nickName?.trim(),
        phonenumber: form.phonenumber?.trim(),
        email: form.email?.trim(),
        remark: form.remark?.trim()
    });
}
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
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
/** @type {__VLS_StyleScopedClasses['dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-cancel']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-submit']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-grid']} */ ;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "用户管理",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "用户管理",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [loading, open, title, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.handleSubmit) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[handleSubmit,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid" },
    'data-column-access-managed': true,
});
if (__VLS_ctx.canShowField('nickName')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.form.nickName),
        placeholder: "请输入昵称",
        type: "text",
    });
    // @ts-ignore
    [form,];
}
if (__VLS_ctx.canShowField('userName')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.form.userName),
        disabled: (Boolean(__VLS_ctx.form.userId)),
        placeholder: "请输入用户名",
        type: "text",
    });
    // @ts-ignore
    [form, form,];
}
if (!__VLS_ctx.form.userId && __VLS_ctx.canShowField('password')) {
    // @ts-ignore
    [canShowField, form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        placeholder: "请输入初始密码",
        type: "password",
    });
    (__VLS_ctx.form.password);
    // @ts-ignore
    [form,];
}
if (!__VLS_ctx.form.userId && __VLS_ctx.canShowField('userType')) {
    // @ts-ignore
    [canShowField, form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.userType),
        options: ([{ value: '00', label: '系统平台' }, { value: '01', label: '业务平台' }]),
        placeholder: "请选择",
    }));
    const __VLS_10 = __VLS_9({
        modelValue: (__VLS_ctx.form.userType),
        options: ([{ value: '00', label: '系统平台' }, { value: '01', label: '业务平台' }]),
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_9));
    // @ts-ignore
    [form,];
}
if (__VLS_ctx.canShowField('phonenumber')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.form.phonenumber),
        placeholder: "请输入手机号码",
        type: "text",
    });
    // @ts-ignore
    [form,];
}
if (__VLS_ctx.canShowField('email')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.form.email),
        placeholder: "请输入邮箱",
        type: "text",
    });
    // @ts-ignore
    [form,];
}
if (__VLS_ctx.canShowField('deptId', 'deptName', 'dept')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_13 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.deptId),
        options: (__VLS_ctx.flattenedDeptOptions),
        optionLabel: "label",
        optionValue: "id",
        placeholder: "请选择",
    }));
    const __VLS_14 = __VLS_13({
        modelValue: (__VLS_ctx.form.deptId),
        options: (__VLS_ctx.flattenedDeptOptions),
        optionLabel: "label",
        optionValue: "id",
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_13));
    // @ts-ignore
    [form, flattenedDeptOptions,];
}
if (__VLS_ctx.canShowField('sex')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_17 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.sex),
        options: ([{ value: '0', label: '男' }, { value: '1', label: '女' }, { value: '2', label: '未知' }]),
        placeholder: "请选择",
    }));
    const __VLS_18 = __VLS_17({
        modelValue: (__VLS_ctx.form.sex),
        options: ([{ value: '0', label: '男' }, { value: '1', label: '女' }, { value: '2', label: '未知' }]),
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_17));
    // @ts-ignore
    [form,];
}
if (__VLS_ctx.canShowField('status')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_21 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.status),
        options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
        placeholder: "请选择",
    }));
    const __VLS_22 = __VLS_21({
        modelValue: (__VLS_ctx.form.status),
        options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_21));
    // @ts-ignore
    [form,];
}
if (__VLS_ctx.canShowField('postIds', 'postName', 'posts')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field system-dialog-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_25 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.postIds),
        options: (__VLS_ctx.postOptions),
        multiple: true,
        optionLabel: "postName",
        optionValue: "postId",
        placeholder: "请选择",
    }));
    const __VLS_26 = __VLS_25({
        modelValue: (__VLS_ctx.form.postIds),
        options: (__VLS_ctx.postOptions),
        multiple: true,
        optionLabel: "postName",
        optionValue: "postId",
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_25));
    // @ts-ignore
    [form, postOptions,];
}
if (__VLS_ctx.canShowField('roleIds', 'roleName', 'roles')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field system-dialog-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_29 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.roleIds),
        options: (__VLS_ctx.roleOptions),
        multiple: true,
        optionLabel: "roleName",
        optionValue: "roleId",
        placeholder: "请选择",
    }));
    const __VLS_30 = __VLS_29({
        modelValue: (__VLS_ctx.form.roleIds),
        options: (__VLS_ctx.roleOptions),
        multiple: true,
        optionLabel: "roleName",
        optionValue: "roleId",
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_29));
    // @ts-ignore
    [form, roleOptions,];
}
if (__VLS_ctx.canShowField('remark')) {
    // @ts-ignore
    [canShowField,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field system-dialog-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.textarea, __VLS_elements.textarea)({
        value: (__VLS_ctx.form.remark),
        placeholder: "请输入备注",
        rows: "4",
    });
    // @ts-ignore
    [form,];
}
{
    const { footer: __VLS_33 } = __VLS_2.slots;
    const [{ close, submit }] = __VLS_getSlotParameters(__VLS_33);
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_35 = __VLS_34({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_34));
    let __VLS_37;
    let __VLS_38;
    const __VLS_39 = ({ click: {} },
        { onClick: (close) });
    const { default: __VLS_40 } = __VLS_36.slots;
    var __VLS_36;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_41 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_42 = __VLS_41({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_41));
    let __VLS_44;
    let __VLS_45;
    const __VLS_46 = ({ click: {} },
        { onClick: (submit) });
    const { default: __VLS_47 } = __VLS_43.slots;
    // @ts-ignore
    [loading,];
    (__VLS_ctx.loading ? '提交中...' : '提交');
    // @ts-ignore
    [loading,];
    var __VLS_43;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
