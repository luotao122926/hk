import { ref } from 'vue';
import { getCodeImg } from '@hk/core';
export function useCaptcha() {
    const captchaEnabled = ref(true);
    const captchaImage = ref('');
    const captchaUuid = ref('');
    async function refreshCaptcha() {
        const payload = await getCodeImg();
        captchaEnabled.value = payload.captchaEnabled ?? true;
        captchaImage.value = payload.img ? `data:image/gif;base64,${payload.img}` : '';
        captchaUuid.value = payload.uuid || '';
    }
    return {
        captchaEnabled,
        captchaImage,
        captchaUuid,
        refreshCaptcha
    };
}
