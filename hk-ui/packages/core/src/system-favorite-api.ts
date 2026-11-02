import {request} from './request'

export interface FavoritePage {
    favoriteId: string | number
    systemId: string | number
    systemCode?: string
    systemName: string
    systemType?: '0' | '1'
    menuId: string | number
    menuName: string
    menuPath?: string
    menuIcon?: string
    pageId: string | number
    pageName: string
    pagePath?: string
    pageComponent?: string
    pageRouteName?: string
    pageIcon?: string
    orderNum?: number
}

export interface FavoritePageContext {
    systemId: string | number
    menuId: string | number
    pageId: string | number
}

export function listFavoritePages() {
    return request<{ data?: FavoritePage[] }>({
        path: '/system/favorite/pages',
        method: 'GET'
    })
}

export function createFavoritePage(payload: FavoritePageContext) {
    return request<{ data: FavoritePage }>({
        path: '/system/favorite/pages',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function deleteFavoritePage(favoriteId: string | number) {
    return request<unknown>({
        path: `/system/favorite/remove/${favoriteId}`,
        method: 'DELETE'
    })
}
