import {computed, readonly, ref, shallowRef} from 'vue'
import {
    createFavoritePage,
    deleteFavoritePage,
    type FavoritePage,
    type FavoritePageContext,
    listFavoritePages
} from '@hk/core'
import {resolvePermissionPagePath} from './usePermissionNavigation'

const favorites = ref<FavoritePage[]>([])
const loading = shallowRef(false)
const loaded = shallowRef(false)
const mutatingKey = shallowRef('')
let loadRequest: Promise<void> | null = null

function favoriteKey(context: FavoritePageContext) {
    return `${context.systemId}:${context.menuId}:${context.pageId}`
}

export function favoritePageLocation(favorite: FavoritePage) {
    return {
        path: resolvePermissionPagePath({
            pageId: favorite.pageId,
            name: favorite.pageName,
            path: favorite.pagePath,
            component: favorite.pageComponent,
            routeName: favorite.pageRouteName,
            icon: favorite.pageIcon,
            btns: [],
            columns: []
        }, favorite.menuPath),
        query: {
            systemId: String(favorite.systemId),
            menuId: String(favorite.menuId),
            pageId: String(favorite.pageId)
        }
    }
}

export function useSystemFavorites() {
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

    async function addFavorite(context: FavoritePageContext) {
        const key = favoriteKey(context)
        if (favoriteKeys.value.has(key) || mutatingKey.value) {
            return
        }
        mutatingKey.value = key
        try {
            const response = await createFavoritePage(context)
            const favorite = response.data
            favorites.value = [...favorites.value.filter(item => favoriteKey(item) !== key), favorite]
                .sort((left, right) => (left.orderNum || 0) - (right.orderNum || 0))
        } finally {
            mutatingKey.value = ''
        }
    }

    async function removeFavorite(context: FavoritePageContext) {
        const favorite = findFavorite(context)
        if (!favorite || mutatingKey.value) {
            return
        }
        mutatingKey.value = favoriteKey(context)
        try {
            await deleteFavoritePage(favorite.favoriteId)
            favorites.value = favorites.value.filter(item => item.favoriteId !== favorite.favoriteId)
        } finally {
            mutatingKey.value = ''
        }
    }

    return {
        favorites: readonly(favorites),
        loading: readonly(loading),
        loaded: readonly(loaded),
        mutatingKey: readonly(mutatingKey),
        loadFavorites,
        findFavorite,
        addFavorite,
        removeFavorite
    }
}
