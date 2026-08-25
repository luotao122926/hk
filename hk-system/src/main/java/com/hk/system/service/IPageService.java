package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.MenuPage;
import com.hk.system.domain.Page;
import com.hk.system.domain.dto.PageDTO;

import java.util.List;

/**
 * 页面管理服务接口。
 *
 * @author hk
 * @date 2026-08-10
 */
public interface IPageService extends IService<Page> {
    /**
     * 查询页面列表。
     *
     * @param query 查询条件
     * @return 页面列表
     */
    List<Page> selectPageList(PageDTO query);

    /**
     * 查询全部页面。
     *
     * @return 页面列表
     */
    List<Page> selectPageAll();

    /**
     * 按系统和菜单查询页面选项。
     *
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @return 页面选项列表
     */
    List<Page> selectPageOptions(Long systemId, Long menuId);

    /**
     * 查询页面详情。
     *
     * @param pageId   页面标识
     * @param systemId 系统标识
     * @return 页面信息
     */
    Page selectPageById(Long pageId, Long systemId);

    /**
     * 查询页面在指定系统中的菜单关联。
     *
     * @param pageId   页面标识
     * @param systemId 系统标识
     * @return 页面关联信息
     */
    MenuPage selectPageRelation(Long pageId, Long systemId);

    /**
     * 新增页面。
     *
     * @param page 页面信息
     * @return 影响行数
     */
    int insertPage(Page page);

    /**
     * 新增页面并维护菜单关联。
     *
     * @param page     页面信息
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @return 影响行数
     */
    int insertPageWithMenu(Page page, Long systemId, Long menuId);

    /**
     * 批量新增页面。
     *
     * @param list 页面列表
     * @return 影响行数
     */
    int batchInsert(List<Page> list);

    /**
     * 修改页面。
     *
     * @param page 页面信息
     * @return 影响行数
     */
    int updatePage(Page page);

    /**
     * 修改页面并维护菜单关联。
     *
     * @param page     页面信息
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @return 影响行数
     */
    int updatePageWithMenu(Page page, Long systemId, Long menuId);

    /**
     * 批量修改页面。
     *
     * @param list 页面列表
     * @return 影响行数
     */
    int batchUpdate(List<Page> list);

    /**
     * 批量新增系统、菜单和页面关联。
     *
     * @param relations 页面关联集合
     * @return 影响行数
     */
    int batchInsertPageRelations(List<MenuPage> relations);

    /**
     * 将指定页面子树关联到目标系统菜单，不新增页面、按钮和列数据。
     *
     * @param pageId         来源页面标识
     * @param sourceSystemId 来源系统标识
     * @param targetSystemId 目标系统标识
     * @param targetMenuId   目标菜单标识
     */
    void copyPageToMenu(Long pageId, Long sourceSystemId, Long targetSystemId, Long targetMenuId);

    /**
     * 批量删除页面。
     *
     * @param pageIds 页面标识数组
     * @return 影响行数
     */
    int deletePageByIds(Long[] pageIds);
}
