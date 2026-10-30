/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {computed, nextTick, onBeforeUnmount, onMounted, ref, watch} from 'vue';

const {defineProps, defineEmits, withDefaults,} = {};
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
        cells.push({year: date.getFullYear(), month: date.getMonth(), day: date.getDate(), inMonth: false});
    }
    for (let day = 1; day <= daysInMonth; day++) {
        cells.push({year, month, day, inMonth: true});
    }
    while (cells.length % 7 !== 0) {
        const last = cells[cells.length - 1];
        const date = new Date(last.year, last.month + 1, last.day + 1);
        cells.push({year: date.getFullYear(), month: date.getMonth(), day: date.getDate(), inMonth: false});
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

watch(() => props.modelValue, normalizeView, {immediate: true});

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
    } else {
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
const __VLS_defaults = {
    modelValue: null,
    type: 'date',
    placeholder: '请选择日期',
    disabled: false,
    clearable: true
};
void __VLS_defaults;
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(displayText, {});
// @ts-ignore
__VLS_withDotValue(open, {});
void {};
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker']} */
;
/** @type {__VLS_StyleScopedClasses['is-open']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__icon']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__clear']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__nav']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */
;
/** @type {__VLS_StyleScopedClasses['is-selected']} */
;
/** @type {__VLS_StyleScopedClasses['is-today']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__time-input']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__link']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker__confirm']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
    ref: "rootRef",
    ...{class: ({'is-open': open.value, 'is-disabled': __VLS_ctx.disabled})},
    ...{class: "system-date-picker"},
});
/** @type {__VLS_StyleScopedClasses['is-open']} */
;
/** @type {__VLS_StyleScopedClasses['is-disabled']} */
;
/** @type {__VLS_StyleScopedClasses['system-date-picker']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    ...{onClick: (toggleOpen)},
    ...{onKeydown: (handleTriggerKeydown)},
    ref: "triggerRef",
    'aria-expanded': (open.value),
    disabled: (__VLS_ctx.disabled),
    placeholder: (__VLS_ctx.placeholder),
    value: (displayText.value),
    ...{class: "system-date-picker__trigger"},
    readonly: true,
    role: "combobox",
});
/** @type {__VLS_StyleScopedClasses['system-date-picker__trigger']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
    'aria-hidden': "true",
    ...{class: "system-date-picker__icon"},
});
/** @type {__VLS_StyleScopedClasses['system-date-picker__icon']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.svg, __VLS_intrinsics.svg)({
    fill: "none",
    height: "16",
    stroke: "currentColor",
    'stroke-linecap': "round",
    'stroke-linejoin': "round",
    'stroke-width': "2",
    viewBox: "0 0 24 24",
    width: "16",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.rect)({
    height: "18",
    rx: "2",
    width: "18",
    x: "3",
    y: "4",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.path)({
    d: "M16 2v4M8 2v4M3 10h18",
});
if (__VLS_ctx.clearable && displayText.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{onClick: (clearValue)},
        'aria-label': "清除",
        ...{class: "system-date-picker__clear"},
        role: "button",
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__clear']} */
    ;
}
let __VLS_0;
/** @ts-ignore @type { | typeof __VLS_components.Teleport | typeof __VLS_components.Teleport} */
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const {default: __VLS_5} = __VLS_nonNull(__VLS_3.slots);
if (open.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{onKeydown: (handlePanelKeydown)},
        ref: "panelRef",
        ...{style: (__VLS_unwrap(panelStyle, {}))},
        'aria-label': "选择日期",
        ...{class: "system-date-picker__panel"},
        role: "dialog",
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__panel']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "system-date-picker__header"},
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__header']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{onClick: (prevMonth)},
        'aria-label': "上个月",
        ...{class: "system-date-picker__nav"},
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__nav']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.svg, __VLS_intrinsics.svg)({
        fill: "none",
        height: "16",
        stroke: "currentColor",
        'stroke-linecap': "round",
        'stroke-linejoin': "round",
        'stroke-width': "2.2",
        viewBox: "0 0 24 24",
        width: "16",
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.path)({
        d: "m15 18-6-6 6-6",
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{class: "system-date-picker__title"},
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__title']} */
    ;
    (__VLS_unwrap(viewYear, {}));
    (__VLS_unwrap(viewMonth, {}) + 1);
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{onClick: (nextMonth)},
        'aria-label': "下个月",
        ...{class: "system-date-picker__nav"},
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__nav']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.svg, __VLS_intrinsics.svg)({
        fill: "none",
        height: "16",
        stroke: "currentColor",
        'stroke-linecap': "round",
        'stroke-linejoin': "round",
        'stroke-width': "2.2",
        viewBox: "0 0 24 24",
        width: "16",
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.path)({
        d: "m9 18 6-6-6-6",
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "system-date-picker__week"},
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__week']} */
    ;
    const __VLS_6 = __VLS_tryAsConstant((__VLS_unwrap(weekLabels, {})));
    for (const [label] of __VLS_vFor(__VLS_nonNull(__VLS_6))) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
            key: (label),
            ...{class: "system-date-picker__week-label"},
        });
        /** @type {__VLS_StyleScopedClasses['system-date-picker__week-label']} */
        ;
        (label);
        // @ts-ignore
        [open, open, open, disabled, disabled, placeholder, displayText, displayText, clearable, panelStyle, viewYear, viewMonth, weekLabels,];
    }
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "system-date-picker__grid"},
        role: "grid",
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__grid']} */
    ;
    const __VLS_7 = __VLS_tryAsConstant((__VLS_unwrap(calendarCells, {})));
    for (const [cell] of __VLS_vFor(__VLS_nonNull(__VLS_7))) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
            ...{
                onClick: // @ts-ignore
                    (...[$event]) => {
                        void $event;
                        if (!(open.value))
                            throw 0;
                        return (selectDay(cell));
                        // @ts-ignore
                        [calendarCells,];
                    }
            },
            key: (`${cell.year}-${cell.month}-${cell.day}`),
            ...{
                class: ({
                    'is-outside': !cell.inMonth,
                    'is-selected': isSelected(cell.year, cell.month, cell.day),
                    'is-today': isToday(cell.year, cell.month, cell.day)
                })
            },
            ...{class: "system-date-picker__day"},
            role: "gridcell",
            type: "button",
        });
        /** @type {__VLS_StyleScopedClasses['is-outside']} */
        ;
        /** @type {__VLS_StyleScopedClasses['is-selected']} */
        ;
        /** @type {__VLS_StyleScopedClasses['is-today']} */
        ;
        /** @type {__VLS_StyleScopedClasses['system-date-picker__day']} */
        ;
        (cell.day);
        // @ts-ignore
        [];
    }
    if (__VLS_ctx.type === 'datetime-local') {
        __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
            ...{class: "system-date-picker__time"},
        });
        /** @type {__VLS_StyleScopedClasses['system-date-picker__time']} */
        ;
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
        __VLS_asFunctionalElement1(__VLS_intrinsics.input)({
            ...{onInput: (onHourInput)},
            value: (__VLS_unwrap(hourText, {})),
            'aria-label': "小时",
            ...{class: "system-date-picker__time-input"},
            inputmode: "numeric",
            maxlength: "2",
        });
        /** @type {__VLS_StyleScopedClasses['system-date-picker__time-input']} */
        ;
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
            ...{class: "system-date-picker__time-colon"},
        });
        /** @type {__VLS_StyleScopedClasses['system-date-picker__time-colon']} */
        ;
        __VLS_asFunctionalElement1(__VLS_intrinsics.input)({
            ...{onInput: (onMinuteInput)},
            value: (__VLS_unwrap(minuteText, {})),
            'aria-label': "分钟",
            ...{class: "system-date-picker__time-input"},
            inputmode: "numeric",
            maxlength: "2",
        });
        /** @type {__VLS_StyleScopedClasses['system-date-picker__time-input']} */
        ;
    }
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "system-date-picker__footer"},
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__footer']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{onClick: (selectToday)},
        ...{class: "system-date-picker__link"},
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__link']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{class: "system-date-picker__footer-spacer"},
    });
    /** @type {__VLS_StyleScopedClasses['system-date-picker__footer-spacer']} */
    ;
    if (__VLS_ctx.clearable) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
            ...{onClick: (clearValue)},
            ...{class: "system-date-picker__link"},
            type: "button",
        });
        /** @type {__VLS_StyleScopedClasses['system-date-picker__link']} */
        ;
    }
    if (__VLS_ctx.type === 'datetime-local') {
        __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
            ...{onClick: (confirmDateTime)},
            ...{class: "system-date-picker__confirm"},
            type: "button",
        });
        /** @type {__VLS_StyleScopedClasses['system-date-picker__confirm']} */
        ;
    }
}
// @ts-ignore
[clearable, type, type, hourText, minuteText,];
var __VLS_3;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
