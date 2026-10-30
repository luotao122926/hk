import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({ pageId: '', btnName: '', orderNum: 0, status: '0', remark: '' });
watch(() => props.modelValue, (value) => Object.assign(form, { pageId: '', btnName: '', orderNum: 0, status: '0', remark: '', ...value }), { immediate: true, deep: true });
