/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue';
const props = withDefaults(defineProps(), {
    modelValue: null,
    type: 'date',
    placeholder: '请选择日期',
    disabled: false,
    clearable: true
});
const emit = defineEmits();
const rootRef = ref(null);
const triggerRef = ref(null);
const panelRef = ref(null);
const open = ref(false);
const panelStyle = ref({});
const weekLabels = ['日', '一', '二', '三', '四', '五', '六'];
const viewYear = ref(0);
const viewMonth = ref(0);
const pickYear = ref(0);
const pickMonth = ref(0);
const pickDay = ref(0);
const hourText = ref('00');
const minuteText = ref('00');
function pad(value) {
    return String(value).padStart(2, '0');
}
function parseModel(value) {
    const text = String(value || '');
    const match = text.match(/^(\d{4})-(\d{2})-(\d{2})(?:[T ](\d{2}):(\d{2}))?/);
    if (!match) {
        return null;
    }
    return {
        year: Number(match[1]),
        month: Number(match[2]) - 1,
        day: Number(match[3]),
        hour: match[4] ?? '00',
        minute: match[5] ?? '00'
    };
}
const displayText = computed(() => {
    const parsed = parseModel(props.modelValue);
    if (!parsed) {
        return '';
    }
    const datePart = `${pad(parsed.year)}-${pad(parsed.month + 1)}-${pad(parsed.day)}`;
    if (props.type === 'datetime-local') {
        return `${datePart} ${parsed.hour}:${parsed.minute}`;
    }
    return datePart;
});
const calendarCells = computed(() => {
    const year = viewYear.value;
    const month = viewMonth.value;
    const firstDay = new Date(year, month, 1).getDay();
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const cells = [];
    for (let i = 0; i < firstDay; i++) {
        const date = new Date(year, month, -firstDay + i);
        cells.push({ year: date.getFullYear(), month: date.getMonth(), day: date.getDate(), inMonth: false });
    }
    for (let day = 1; day <= daysInMonth; day++) {
        cells.push({ year, month, day, inMonth: true });
    }
    while (cells.length % 7 !== 0) {
        const last = cells[cells.length - 1];
        const date = new Date(last.year, last.month + 1, last.day + 1);
        cells.push({ year: date.getFullYear(), month: date.getMonth(), day: date.getDate(), inMonth: false });
    }
    return cells;
});
function normalizeView() {
    const parsed = parseModel(props.modelValue);
    const now = new Date();
    viewYear.value = parsed?.year ?? now.getFullYear();
    viewMonth.value = parsed ? parsed.month : now.getMonth();
    pickYear.value = parsed?.year ?? 0;
    pickMonth.value = parsed ? parsed.month + 1 : 0;
    pickDay.value = parsed?.day ?? 0;
    hourText.value = parsed?.hour ?? '00';
    minuteText.value = parsed?.minute ?? '00';
}
watch(() => props.modelValue, normalizeView, { immediate: true });
function isSelected(year, month, day) {
    return pickYear.value === year && pickMonth.value === month + 1 && pickDay.value === day;
}
function isToday(year, month, day) {
    const now = new Date();
    return now.getFullYear() === year && now.getMonth() === month && now.getDate() === day;
}
function prevMonth() {
    const date = new Date(viewYear.value, viewMonth.value - 1, 1);
    viewYear.value = date.getFullYear();
    viewMonth.value = date.getMonth();
}
function nextMonth() {
    const date = new Date(viewYear.value, viewMonth.value + 1, 1);
    viewYear.value = date.getFullYear();
    viewMonth.value = date.getMonth();
}
function clampTime() {
    const hour = Math.min(23, Math.max(0, Number(hourText.value) || 0));
    const minute = Math.min(59, Math.max(0, Number(minuteText.value) || 0));
    hourText.value = pad(hour);
    minuteText.value = pad(minute);
}
function commit() {
    if (pickYear.value === 0) {
        return;
    }
    const value = `${pad(pickYear.value)}-${pad(pickMonth.value)}-${pad(pickDay.value)}`;
    const result = props.type === 'datetime-local' ? `${value}T${hourText.value}:${minuteText.value}` : value;
    emit('update:modelValue', result);
    emit('change', result);
}
function selectDay(cell) {
    pickYear.value = cell.year;
    pickMonth.value = cell.month + 1;
    pickDay.value = cell.day;
    viewYear.value = cell.year;
    viewMonth.value = cell.month;
    if (props.type === 'date') {
        commit();
        close();
    }
}
function selectToday() {
    const now = new Date();
    pickYear.value = now.getFullYear();
    pickMonth.value = now.getMonth() + 1;
    pickDay.value = now.getDate();
    viewYear.value = now.getFullYear();
    viewMonth.value = now.getMonth();
    hourText.value = pad(now.getHours());
    minuteText.value = pad(now.getMinutes());
    if (props.type === 'date') {
        commit();
        close();
    }
}
function confirmDateTime() {
    clampTime();
    commit();
    close();
}
function clearValue() {
    emit('update:modelValue', null);
    emit('change', null);
    close();
}
function onHourInput(event) {
    const input = event.target;
    hourText.value = input.value.replace(/\D/g, '').slice(0, 2);
}
function onMinuteInput(event) {
    const input = event.target;
    minuteText.value = input.value.replace(/\D/g, '').slice(0, 2);
}
async function adjustPosition() {
    await nextTick();
    const trigger = triggerRef.value;
    const panel = panelRef.value;
    if (!trigger || !panel) {
        return;
    }
    const rect = trigger.getBoundingClientRect();
    const panelHeight = panel.clientHeight || 340;
    const margin = 6;
    const style = {
        position: 'fixed',
        left: `${rect.left}px`,
        width: `${rect.width}px`,
        minWidth: '280px',
        zIndex: '300'
    };
    if (rect.bottom + panelHeight + margin <= window.innerHeight) {
        style.top = `${rect.bottom + margin}px`;
    }
    else {
        style.bottom = `${window.innerHeight - rect.top + margin}px`;
    }
    panelStyle.value = style;
}
function toggleOpen() {
    if (props.disabled) {
        return;
    }
    open.value = !open.value;
    if (open.value) {
        void adjustPosition();
    }
}
function close() {
    open.value = false;
}
function handleDocumentClick(event) {
    const root = rootRef.value;
    const panel = panelRef.value;
    if (root && panel && !root.contains(event.target) && !panel.contains(event.target)) {
        close();
    }
}
function handleViewportChange() {
    if (open.value) {
        void adjustPosition();
    }
}
function handleTriggerKeydown(event) {
    if (event.key === 'Escape' && open.value) {
        close();
        triggerRef.value?.focus();
    }
}
function handlePanelKeydown(event) {
    if (event.key === 'Escape') {
        close();
        triggerRef.value?.focus();
    }
}
onMounted(() => {
    document.addEventListener('click', handleDocumentClick);
    window.addEventListener('resize', handleViewportChange);
    window.addEventListener('scroll', handleViewportChange, true);
});
onBeforeUnmount(() => {
    document.removeEventListener('click', handleDocumentClick);
    window.removeEventListener('resize', handleViewportChange);
    window.removeEventListener('scroll', handleViewportChange, true);
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    modelValue: null,
    type: 'date',
    placeholder: '请选择日期',
    disabled: false,
    clearable: true
};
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
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker']} */ ;
/** @type {__VLS_StyleScopedClasses['is-open']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__clear']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__nav']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */ ;
/** @type {__VLS_StyleScopedClasses['is-selected']} */ ;
/** @type {__VLS_StyleScopedClasses['is-today']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__time-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__link']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__confirm']} */ ;
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ref: "rootRef",
    ...{ class: ({ 'is-open': __VLS_ctx.open, 'is-disabled': __VLS_ctx.disabled }) },
    ...{ class: "system-date-picker" },
});
/** @type {typeof __VLS_ctx.rootRef} */ ;
// @ts-ignore
[open, disabled, rootRef,];
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{ onClick: (__VLS_ctx.toggleOpen) },
    ...{ onKeydown: (__VLS_ctx.handleTriggerKeydown) },
    ref: "triggerRef",
    'aria-expanded': (__VLS_ctx.open),
    disabled: (__VLS_ctx.disabled),
    placeholder: (__VLS_ctx.placeholder),
    value: (__VLS_ctx.displayText),
    ...{ class: "system-date-picker__trigger" },
    readonly: true,
    role: "combobox",
});
/** @type {typeof __VLS_ctx.triggerRef} */ ;
// @ts-ignore
[open, disabled, toggleOpen, handleTriggerKeydown, placeholder, displayText, triggerRef,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    'aria-hidden': "true",
    ...{ class: "system-date-picker__icon" },
});
__VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
    fill: "none",
    height: "16",
    stroke: "currentColor",
    'stroke-linecap': "round",
    'stroke-linejoin': "round",
    'stroke-width': "2",
    viewBox: "0 0 24 24",
    width: "16",
});
__VLS_asFunctionalElement(__VLS_elements.rect)({
    height: "18",
    rx: "2",
    width: "18",
    x: "3",
    y: "4",
});
__VLS_asFunctionalElement(__VLS_elements.path)({
    d: "M16 2v4M8 2v4M3 10h18",
});
if (__VLS_ctx.clearable && __VLS_ctx.displayText) {
    // @ts-ignore
    [displayText, clearable,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ onClick: (__VLS_ctx.clearValue) },
        'aria-label': "清除",
        ...{ class: "system-date-picker__clear" },
        role: "button",
    });
    // @ts-ignore
    [clearValue,];
}
const __VLS_0 = {}.Teleport;
/** @type {[typeof __VLS_components.Teleport, typeof __VLS_components.Teleport, ]} */ ;
// @ts-ignore
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const { default: __VLS_4 } = __VLS_3.slots;
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ onKeydown: (__VLS_ctx.handlePanelKeydown) },
        ref: "panelRef",
        ...{ style: (__VLS_ctx.panelStyle) },
        'aria-label': "选择日期",
        ...{ class: "system-date-picker__panel" },
        role: "dialog",
    });
    /** @type {typeof __VLS_ctx.panelRef} */ ;
    // @ts-ignore
    [handlePanelKeydown, panelStyle, panelRef,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "system-date-picker__header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.prevMonth) },
        'aria-label': "上个月",
        ...{ class: "system-date-picker__nav" },
        type: "button",
    });
    // @ts-ignore
    [prevMonth,];
    __VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
        fill: "none",
        height: "16",
        stroke: "currentColor",
        'stroke-linecap': "round",
        'stroke-linejoin': "round",
        'stroke-width': "2.2",
        viewBox: "0 0 24 24",
        width: "16",
    });
    __VLS_asFunctionalElement(__VLS_elements.path)({
        d: "m15 18-6-6 6-6",
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "system-date-picker__title" },
    });
    (__VLS_ctx.viewYear);
    (__VLS_ctx.viewMonth + 1);
    // @ts-ignore
    [viewYear, viewMonth,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.nextMonth) },
        'aria-label': "下个月",
        ...{ class: "system-date-picker__nav" },
        type: "button",
    });
    // @ts-ignore
    [nextMonth,];
    __VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
        fill: "none",
        height: "16",
        stroke: "currentColor",
        'stroke-linecap': "round",
        'stroke-linejoin': "round",
        'stroke-width': "2.2",
        viewBox: "0 0 24 24",
        width: "16",
    });
    __VLS_asFunctionalElement(__VLS_elements.path)({
        d: "m9 18 6-6-6-6",
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "system-date-picker__week" },
    });
    for (const [label] of __VLS_getVForSourceType((__VLS_ctx.weekLabels))) {
        // @ts-ignore
        [weekLabels,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            key: (label),
            ...{ class: "system-date-picker__week-label" },
        });
        (label);
    }
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "system-date-picker__grid" },
        role: "grid",
    });
    for (const [cell] of __VLS_getVForSourceType((__VLS_ctx.calendarCells))) {
        // @ts-ignore
        [calendarCells,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{ onClick: (...[$event]) => {
                    if (!(__VLS_ctx.open))
                        return;
                    __VLS_ctx.selectDay(cell);
                    // @ts-ignore
                    [selectDay,];
                } },
            key: (`${cell.year}-${cell.month}-${cell.day}`),
            ...{ class: ({
                    'is-outside': !cell.inMonth,
                    'is-selected': __VLS_ctx.isSelected(cell.year, cell.month, cell.day),
                    'is-today': __VLS_ctx.isToday(cell.year, cell.month, cell.day)
                }) },
            ...{ class: "system-date-picker__day" },
            role: "gridcell",
            type: "button",
        });
        // @ts-ignore
        [isSelected, isToday,];
        (cell.day);
    }
    if (__VLS_ctx.type === 'datetime-local') {
        // @ts-ignore
        [type,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "system-date-picker__time" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{ onInput: (__VLS_ctx.onHourInput) },
            value: (__VLS_ctx.hourText),
            'aria-label': "小时",
            ...{ class: "system-date-picker__time-input" },
            inputmode: "numeric",
            maxlength: "2",
        });
        // @ts-ignore
        [onHourInput, hourText,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "system-date-picker__time-colon" },
        });
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{ onInput: (__VLS_ctx.onMinuteInput) },
            value: (__VLS_ctx.minuteText),
            'aria-label': "分钟",
            ...{ class: "system-date-picker__time-input" },
            inputmode: "numeric",
            maxlength: "2",
        });
        // @ts-ignore
        [onMinuteInput, minuteText,];
    }
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "system-date-picker__footer" },
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.selectToday) },
        ...{ class: "system-date-picker__link" },
        type: "button",
    });
    // @ts-ignore
    [selectToday,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "system-date-picker__footer-spacer" },
    });
    if (__VLS_ctx.clearable) {
        // @ts-ignore
        [clearable,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{ onClick: (__VLS_ctx.clearValue) },
            ...{ class: "system-date-picker__link" },
            type: "button",
        });
        // @ts-ignore
        [clearValue,];
    }
    if (__VLS_ctx.type === 'datetime-local') {
        // @ts-ignore
        [type,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{ onClick: (__VLS_ctx.confirmDateTime) },
            ...{ class: "system-date-picker__confirm" },
            type: "button",
        });
        // @ts-ignore
        [confirmDateTime,];
    }
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['is-open']} */ ;
/** @type {__VLS_StyleScopedClasses['is-disabled']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__clear']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__header']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__nav']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__title']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__nav']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__week']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__week-label']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['is-outside']} */ ;
/** @type {__VLS_StyleScopedClasses['is-selected']} */ ;
/** @type {__VLS_StyleScopedClasses['is-today']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__time']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__time-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__time-colon']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__time-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__footer']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__link']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__footer-spacer']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__link']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-picker__confirm']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
