import { useRouter } from 'vue-router';
const pageNum = defineModel('pageNum', { required: true });
const pageSize = defineModel('pageSize', { required: true });
const router = useRouter();
const props = defineProps();
const emit = defineEmits();
defineSlots();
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
