import {computed, onBeforeUnmount, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {formatDisplayTime, getCommonEnumOptions, getCurrentPlanPeriod, previewPlanPeriod, savePlanPeriod,
    showError, type LabelValue, type PlanPeriodConfig, type PlanPeriodView} from 'core'

function createConfig(): PlanPeriodConfig {
    return {startDate: formatDisplayTime(new Date(), 'yyyy-MM-dd'), frozenDuration: 0, frozenUnit: 'DAY',
        outlookDuration: 1, outlookUnit: 'MONTH', remark: ''}
}

function configOf(view: PlanPeriodConfig): PlanPeriodConfig {
    return {startDate: view.startDate, frozenDuration: view.frozenDuration, frozenUnit: view.frozenUnit,
        outlookDuration: view.outlookDuration, outlookUnit: view.outlookUnit, remark: view.remark ?? ''}
}

export function usePlanPeriod() {
    const current = ref<PlanPeriodView | null>(null)
    const model = ref<PlanPeriodConfig>(createConfig())
    const initial = ref<PlanPeriodConfig>(createConfig())
    const preview = ref<PlanPeriodView | null>(null)
    const units = ref<LabelValue<string>[]>([])
    const loading = shallowRef(true)
    const loaded = shallowRef(false)
    const saving = shallowRef(false)
    const previewing = shallowRef(false)
    const previewError = shallowRef('')
    const success = shallowRef('')
    let previewRequest = 0
    let loadRequest = 0
    let timer: ReturnType<typeof setTimeout> | undefined
    let disposed = false

    const dirty = computed(() => JSON.stringify(configOf(model.value)) !== JSON.stringify(configOf(initial.value)))
    const validationError = computed(() => {
        const value = model.value
        if (!value.startDate || !/^\d{4}-\d{2}-\d{2}$/.test(value.startDate)) return '请选择周期开始日期'
        if (value.frozenDuration == null || !Number.isInteger(value.frozenDuration) || value.frozenDuration < 0
            || value.frozenDuration > 2147483647) return '冻结期时长须为大于或等于0的整数，且不能超过2147483647'
        if (value.outlookDuration == null || !Number.isInteger(value.outlookDuration) || value.outlookDuration < 1
            || value.outlookDuration > 2147483647) return '展望期时长须为大于0的整数，且不能超过2147483647'
        if (!value.frozenUnit || !value.outlookUnit) return '请选择冻结期与展望期单位'
        return ''
    })
    const errorMessage = computed(() => validationError.value || previewError.value)
    const canSave = computed(() => loaded.value && !loading.value && !saving.value && !previewing.value
        && !!preview.value && !errorMessage.value && (dirty.value || !current.value) && units.value.length > 0)

    async function requestPreview() {
        clearTimeout(timer)
        const request = ++previewRequest
        preview.value = null
        previewError.value = ''
        if (!loaded.value || validationError.value) {previewing.value = false; return}
        previewing.value = true
        try {
            const response = await previewPlanPeriod(configOf(model.value))
            if (disposed || request !== previewRequest) return
            if (!response.data) throw new Error('未获取到周期预览')
            preview.value = response.data
        } catch (error) {
            if (!disposed && request === previewRequest) previewError.value = error instanceof Error ? error.message : '周期预览失败'
        } finally {
            if (!disposed && request === previewRequest) previewing.value = false
        }
    }

    watch(model, () => {
        ++previewRequest
        clearTimeout(timer)
        success.value = ''
        preview.value = null
        previewError.value = ''
        previewing.value = loaded.value && !validationError.value
        if (previewing.value) timer = setTimeout(() => {void requestPreview()}, 220)
    }, {deep: true, flush: 'sync'})

    async function load() {
        const request = ++loadRequest
        ++previewRequest
        clearTimeout(timer)
        loading.value = true
        loaded.value = false
        previewing.value = false
        preview.value = null
        success.value = ''
        try {
            const [response, options] = await Promise.all([getCurrentPlanPeriod(),
                getCommonEnumOptions('PlanPeriodUnit', runtimeEnv.prefixes.basicData, false)])
            if (disposed || request !== loadRequest) return
            if (!options.length) throw new Error('未获取到周期单位，请重新加载')
            current.value = response.data
            units.value = options
            model.value = response.data ? configOf(response.data) : createConfig()
            initial.value = configOf(model.value)
            loaded.value = true
            await requestPreview()
        } catch (error) {
            if (!disposed && request === loadRequest) void showError(error instanceof Error ? error.message : '加载计划周期失败')
        } finally {
            if (!disposed && request === loadRequest) loading.value = false
        }
    }

    async function save() {
        if (!canSave.value) return
        saving.value = true
        success.value = ''
        const payload = {...configOf(model.value), expectedUpdateTime: current.value?.updateTime ?? null}
        try {
            const response = await savePlanPeriod(payload)
            if (disposed) return
            if (!response.data) throw new Error('保存结果为空，请重新加载核对')
            current.value = response.data
            model.value = configOf(response.data)
            initial.value = configOf(response.data)
            clearTimeout(timer)
            ++previewRequest
            preview.value = response.data
            previewing.value = false
            success.value = '计划周期已保存'
        } catch (error) {
            if (!disposed) void showError(error instanceof Error ? error.message : '保存计划周期失败')
        } finally {
            if (!disposed) saving.value = false
        }
    }

    function discard() {
        model.value = configOf(initial.value)
        void requestPreview()
    }

    onBeforeUnmount(() => {disposed = true; ++previewRequest; ++loadRequest; clearTimeout(timer)})
    return {current, model, preview, units, loading, loaded, saving, previewing, dirty, errorMessage,
        success, canSave, load, save, discard, requestPreview}
}
