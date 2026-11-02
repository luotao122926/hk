import { onMounted } from 'vue';
import { getService } from '@hk/config/runtime';
import { showNotice } from '@hk/core';
import { useSystemMessages } from '../composables/useSystemMessages';
const service = getService('system');
const { loading, resending, errorMessage, rows, total, query, hasRows, fetchMessages, resendMessage, resetFilters } = useSystemMessages();
function statusLabel(value) {
    const map = {
        '0': '待发送',
        '1': '成功',
        '2': '失败',
        '3': '发送中'
    };
    return map[String(value ?? '')] || '-';
}
function statusClass(value) {
    return {
        'is-pending': String(value ?? '') === '0',
        'is-active': String(value ?? '') === '1',
        'is-inactive': String(value ?? '') === '2',
        'is-sending': String(value ?? '') === '3'
    };
}
function canResend(row) {
    const consumeStatus = String(row.consumeStatus ?? '').trim().toUpperCase();
    const consumedSuccessfully = consumeStatus === 'SUCCESS' || consumeStatus === '1';
    return Boolean(row.id)
        && String(row.status ?? '') === '2'
        && !consumedSuccessfully;
}
async function handleSearch() {
    query.pageNum = 1;
    await fetchMessages();
}
async function handleReset() {
    resetFilters();
    await fetchMessages();
}
async function handleResend(row) {
    if (!canResend(row)) {
        return;
    }
    if (!await showNotice(`确认重新发送消息 ${row.messageId || row.id} 吗？`)) {
        return;
    }
    try {
        await resendMessage(row.id);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(fetchMessages);
