import {DataType} from '@hk/core'
import {computed, reactive, ref, shallowRef} from 'vue'
import {
    type CalculationResult,
    type CalculationRuleListQuery,
    type CalculationRuleRow,
    createCalculationRule,
    deleteCalculationRule,
    getCalculationRule,
    listCalculationRules,
    testCalculationRule,
    updateCalculationRule,
    validateCalculationRule
} from '@hk/core'

function createEmptyRule(): CalculationRuleRow {
    return {
        ruleCode: '',
        ruleName: '',
        expression: '',
        inputDefinitions: [],
        resultType: DataType.NUMBER,
        decimalScale: 2,
        status: '0',
        remark: ''
    }
}

export function useSystemCalculationRules() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const validating = shallowRef(false)
    const testing = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const validationMessage = shallowRef('')
    const testError = shallowRef('')
    const testResult = ref<CalculationResult | null>(null)
    const rows = ref<CalculationRuleRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增计算规则')
    const formModel = ref<CalculationRuleRow>(createEmptyRule())
    const query = reactive<CalculationRuleListQuery>({
        pageNum: 1,
        pageSize: 10,
        ruleCode: '',
        ruleName: '',
        resultType: '',
        status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRules() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listCalculationRules(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取计算规则失败'
        } finally {
            loading.value = false
        }
    }

    function resetDialogState() {
        dialogError.value = ''
        validationMessage.value = ''
        testError.value = ''
        testResult.value = null
    }

    function openCreateForm() {
        formTitle.value = '新增计算规则'
        formModel.value = createEmptyRule()
        resetDialogState()
        formOpen.value = true
    }

    async function openEditForm(ruleId: string | number) {
        formTitle.value = '编辑计算规则'
        resetDialogState()
        formOpen.value = true
        try {
            const response = await getCalculationRule(ruleId)
            formModel.value = {...createEmptyRule(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取计算规则详情失败'
        }
    }

    function validatePayload(payload: CalculationRuleRow) {
        if (!payload.ruleCode.trim()) {
          throw new Error('请输入规则编码')
        }
        if (!payload.ruleName.trim()) {
          throw new Error('请输入规则名称')
        }
        if (!payload.expression.trim()) {
          throw new Error('请输入计算公式')
        }
        if (payload.resultType === DataType.NUMBER
            && (typeof payload.decimalScale !== 'number' || !Number.isInteger(payload.decimalScale)
                || payload.decimalScale < 0 || payload.decimalScale > 10)) {
            throw new Error('数字结果小数位数必须为0到10之间的整数')
        }
        const names = new Set<string>()
        payload.inputDefinitions.forEach((definition) => {
            if (!definition.inputName?.trim()) {
              throw new Error('请输入变量名')
            }
            if (!/^[A-Za-z_][A-Za-z0-9_]*$/.test(definition.inputName)) {
              throw new Error(`变量名格式错误：${definition.inputName}`)
            }
            if (names.has(definition.inputName)) {
              throw new Error(`变量名重复：${definition.inputName}`)
            }
            names.add(definition.inputName)
            if (!definition.inputLabel?.trim()) {
              throw new Error(`请输入变量 ${definition.inputName} 的显示名称`)
            }
            if (definition.inputType === DataType.NUMBER
                && (typeof definition.decimalScale !== 'number' || !Number.isInteger(definition.decimalScale)
                    || definition.decimalScale < 0 || definition.decimalScale > 10)) {
                throw new Error(`参数 ${definition.inputName} 的小数位数必须为0到10之间的整数`)
            }
        })
    }

    async function submitForm(payload: CalculationRuleRow) {
        saving.value = true
        dialogError.value = ''
        try {
            validatePayload(payload)
            if (payload.ruleId) {
              await updateCalculationRule(payload)
            }
            else {
              await createCalculationRule(payload)
            }
            formOpen.value = false
            await fetchRules()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存计算规则失败'
        } finally {
            saving.value = false
        }
    }

    async function validateDraft(payload: CalculationRuleRow) {
        validating.value = true
        dialogError.value = ''
        validationMessage.value = ''
        try {
            validatePayload(payload)
            const response = await validateCalculationRule(payload)
            validationMessage.value = response.data?.message || '公式校验通过'
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '公式校验失败'
        } finally {
            validating.value = false
        }
    }

    async function testDraft(payload: { rule: CalculationRuleRow; input: Record<string, unknown> }) {
        testing.value = true
        testError.value = ''
        testResult.value = null
        try {
            validatePayload(payload.rule)
            const response = await testCalculationRule({
                expression: payload.rule.expression,
                inputDefinitions: payload.rule.inputDefinitions,
                resultType: payload.rule.resultType,
                decimalScale: payload.rule.resultType === DataType.NUMBER ? payload.rule.decimalScale : null,
                input: payload.input
            })
            testResult.value = response.data
        } catch (error) {
            testError.value = error instanceof Error ? error.message : '执行测试失败'
        } finally {
            testing.value = false
        }
    }

    async function removeRule(ruleId: string | number) {
        listError.value = ''
        try {
            await deleteCalculationRule(ruleId)
            await fetchRules()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除计算规则失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        resetDialogState()
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1,
            pageSize: 10,
            ruleCode: '',
            ruleName: '',
            resultType: '',
            status: ''
        })
    }

    return {
        loading, saving, validating, testing, listError, dialogError, validationMessage, testError, testResult,
        rows, total, hasRows, query, formOpen, formTitle, formModel,
        fetchRules, openCreateForm, openEditForm, submitForm, validateDraft, testDraft, removeRule, closeForm,
        resetFilters
    }
}
