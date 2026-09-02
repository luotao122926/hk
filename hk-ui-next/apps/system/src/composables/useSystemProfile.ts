import {computed, reactive, ref} from 'vue'
import {
    getCurrentUserProfile,
    getUserProfile,
    type ProfileUser,
    setUserProfile,
    updateCurrentUserPassword,
    updateCurrentUserProfile,
    uploadCurrentUserAvatar
} from '@hk/core'

interface ProfileFormState {
    nickName: string
    phonenumber: string
    email: string
    sex: string
}

interface PasswordFormState {
    oldPassword: string
    newPassword: string
    confirmPassword: string
}

export function useSystemProfile() {
    const loading = ref(false)
    const saving = ref(false)
    const passwordSaving = ref(false)
    const avatarSaving = ref(false)
    const errorMessage = ref('')
    const successMessage = ref('')
    const passwordMessage = ref('')
    const avatarMessage = ref('')

    const profile = ref<ProfileUser | null>(null)
    const roleGroup = ref('')
    const postGroup = ref('')
    const activeTab = ref<'info' | 'password'>('info')

    const profileForm = reactive<ProfileFormState>({
        nickName: '',
        phonenumber: '',
        email: '',
        sex: '0'
    })

    const passwordForm = reactive<PasswordFormState>({
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
    })

    const avatarPreview = ref('')

    const displayName = computed(() => profile.value?.nickName || profile.value?.userName || '当前用户')
    const avatarUrl = computed(() => avatarPreview.value || profile.value?.avatar || getUserProfile()?.avatar || '')

    function hydrateProfileForm(user: ProfileUser) {
        profileForm.nickName = user.nickName || ''
        profileForm.phonenumber = user.phonenumber || ''
        profileForm.email = user.email || ''
        profileForm.sex = user.sex || '0'
    }

    function resetPasswordForm() {
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
    }

    async function fetchProfile() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await getCurrentUserProfile()
            profile.value = response.data
            roleGroup.value = response.roleGroup || ''
            postGroup.value = response.postGroup || ''
            hydrateProfileForm(response.data)

            const cachedProfile = getUserProfile() || {}
            setUserProfile({
                ...cachedProfile,
                ...response.data
            })
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取个人信息失败'
        } finally {
            loading.value = false
        }
    }

    async function submitProfile() {
        successMessage.value = ''
        errorMessage.value = ''

        if (!profileForm.nickName.trim()) {
            throw new Error('用户昵称不能为空')
        }
        if (!profileForm.email.trim()) {
            throw new Error('邮箱不能为空')
        }
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(profileForm.email)) {
            throw new Error('请输入正确的邮箱地址')
        }
        if (!/^1[3-9]\d{9}$/.test(profileForm.phonenumber)) {
            throw new Error('请输入正确的手机号码')
        }

        saving.value = true
        try {
            await updateCurrentUserProfile({...profileForm})
            if (profile.value) {
                profile.value = {...profile.value, ...profileForm}
            }
            const cachedProfile = getUserProfile() || {}
            setUserProfile({
                ...cachedProfile,
                ...profile.value
            })
            successMessage.value = '基本资料已更新'
        } finally {
            saving.value = false
        }
    }

    async function submitPassword() {
        passwordMessage.value = ''

        if (!passwordForm.oldPassword) {
            throw new Error('请输入旧密码')
        }
        if (passwordForm.newPassword.length < 6 || passwordForm.newPassword.length > 20) {
            throw new Error('新密码长度必须在 6 到 20 位之间')
        }
        if (/[<>"'|\\]/.test(passwordForm.newPassword)) {
            throw new Error('新密码不能包含非法字符 < > " \' \\ |')
        }
        if (passwordForm.newPassword !== passwordForm.confirmPassword) {
            throw new Error('两次输入的新密码不一致')
        }

        passwordSaving.value = true
        try {
            await updateCurrentUserPassword(passwordForm.oldPassword, passwordForm.newPassword)
            passwordMessage.value = '密码已修改'
            resetPasswordForm()
        } finally {
            passwordSaving.value = false
        }
    }

    async function uploadAvatar(file: File) {
        avatarMessage.value = ''

        if (!file.type.startsWith('image/')) {
            throw new Error('请上传图片文件')
        }

        avatarSaving.value = true
        try {
            avatarPreview.value = URL.createObjectURL(file)
            const response = await uploadCurrentUserAvatar(file, file.name)
            const nextAvatar = response.imgUrl || avatarPreview.value
            if (profile.value) {
                profile.value = {...profile.value, avatar: nextAvatar}
            }
            const cachedProfile = getUserProfile() || {}
            setUserProfile({
                ...cachedProfile,
                ...profile.value,
                avatar: nextAvatar
            })
            avatarPreview.value = ''
            avatarMessage.value = '头像已更新'
        } finally {
            avatarSaving.value = false
        }
    }

    return {
        loading,
        saving,
        passwordSaving,
        avatarSaving,
        errorMessage,
        successMessage,
        passwordMessage,
        avatarMessage,
        profile,
        roleGroup,
        postGroup,
        activeTab,
        profileForm,
        passwordForm,
        displayName,
        avatarUrl,
        fetchProfile,
        submitProfile,
        submitPassword,
        uploadAvatar
    }
}

