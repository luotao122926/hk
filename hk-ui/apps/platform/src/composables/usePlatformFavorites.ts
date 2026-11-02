import {computed, readonly, ref, shallowRef} from 'vue'
import {
    createFavoritePage,
    deleteFavoritePage,
    type FavoritePage,
    type FavoritePageContext,
    listFavoritePages
} from '@hk/core'

const favorites = ref<FavoritePage[]>([])
const loading = shallowRef(false)
const loaded = shallowRef(false)
const mutatingKey = shallowRef('')
let loadRequest: Promise<void> | null = null

function favoriteKey(context: FavoritePageContext) {
    return `${context.systemId}:${context.menuId}:${context.pageId}`
}

export function usePlatformFavorites() {
    const favoriteKeys = computed(() => new Set(favorites.value.map(favoriteKey)))

    function findFavorite(context: FavoritePageContext) {
        const key = favoriteKey(context)
        return favorites.value.find(item => favoriteKey(item) === key)
    }

    async function loadFavorites(force = false) {
        if (loaded.value && !force) {
            return
        }
        if (loadRequest) {
            return loadRequest
        }
        loading.value = true
        loadRequest = listFavoritePages()
            .then(response => {
                favorites.value = response.data || []
                loaded.value = true
            })
            .finally(() => {
                loading.value = false
                loadRequest = null
            })
        return loadRequest
    }

    async function toggleFavorite(context: FavoritePageContext) {
        const key = favoriteKey(context)
        if (mutatingKey.value) {
            return
        }
        mutatingKey.value = key
        try {
            const favorite = findFavorite(context)
            if (favorite) {
                await deleteFavoritePage(favorite.favoriteId)
                favorites.value = favorites.value.filter(item => item.favoriteId !== favorite.favoriteId)
                return
            }
            const response = await createFavoritePage(context)
            favorites.value = [...favorites.value.filter(item => favoriteKey(item) !== key), response.data]
                .sort((left, right) => (left.orderNum || 0) - (right.orderNum || 0))
        } finally {
            mutatingKey.value = ''
        }
    }

    return {
        favorites: readonly(favorites),
        loading: readonly(loading),
        mutatingKey: readonly(mutatingKey),
        favoriteKeys,
        loadFavorites,
        findFavorite,
        toggleFavorite
    }
}
