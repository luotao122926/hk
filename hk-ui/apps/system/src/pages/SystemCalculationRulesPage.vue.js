import { showNotice } from '@hk/core';
import { onMounted } from 'vue';
import { getService } from '@hk/config/runtime';
import { useSystemCalculationRules } from '../composables/useSystemCalculationRules';
const service = getService('system');
const { loading, saving, validating, testing, listError, dialogError, validationMessage, testError, testResult, rows, total, hasRows, query, formOpen, formTitle, formModel, fetchRules, openCreateForm, openEditForm, submitForm, validateDraft, testDraft, removeRule, closeForm, resetFilters } = useSystemCalculationRules();
async function handleSearch() {
    query.pageNum = 1;
    await fetchRules();
}
async function handleReset() {
    resetFilters();
    await fetchRules();
}
async function handleDelete(ruleId, ruleName) {
    if (await showNotice(`确认删除计算规则“${ruleName}”吗？`)) {
        await removeRule(ruleId);
    }
}
onMounted(fetchRules);
