import { request } from './request';
export function listFavoritePages() {
    return request({
        path: '/system/favorite/pages',
        method: 'GET'
    });
}
export function createFavoritePage(payload) {
    return request({
        path: '/system/favorite/pages',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function deleteFavoritePage(favoriteId) {
    return request({
        path: `/system/favorite/remove/${favoriteId}`,
        method: 'DELETE'
    });
}
