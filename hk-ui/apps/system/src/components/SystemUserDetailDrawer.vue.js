import { computed } from 'vue';
const props = defineProps();
const emit = defineEmits();
const sexLabel = computed(() => {
    const value = String(props.user?.sex ?? '');
    if (value === '0') {
        return '男';
    }
    if (value === '1') {
        return '女';
    }
    if (value === '2') {
        return '未知';
    }
    return '-';
});
const statusLabel = computed(() => String(props.user?.status ?? '1') === '0' ? '启用' : '停用');
const roleNames = computed(() => {
    const ids = new Set(props.user?.roleIds || []);
    const names = props.roleOptions.filter((item) => ids.has(item.id)).map((item) => item.roleName);
    return names.length ? names.join(' / ') : '-';
});
const postNames = computed(() => {
    const ids = new Set(props.user?.postIds || []);
    const names = props.postOptions.filter((item) => ids.has(item.id)).map((item) => item.postName);
    return names.length ? names.join(' / ') : '-';
});
const allowedColumnCodes = computed(() => new Set(props.columnCodes.map(String)));
function canShowField(...codes) {
    return props.unrestricted || codes.some((code) => allowedColumnCodes.value.has(code));
}
const hasBasicFields = computed(() => [
    ['nickName'],
    ['deptId', 'deptName', 'dept'],
    ['phonenumber'],
    ['email'],
    ['userName'],
    ['status'],
    ['postIds', 'postName', 'posts'],
    ['sex'],
    ['roleIds', 'roleName', 'roles']
].some((codes) => canShowField(...codes)));
const hasOtherFields = computed(() => [
    'createBy',
    'createTime',
    'updateBy',
    'updateTime',
    'loginIp',
    'loginDate',
    'remark'
].some((code) => canShowField(code)));
