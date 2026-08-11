package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.SysMenuPage;
import com.hk.system.domain.SysPage;

import java.util.List;

/**
 * 页面管理服务接口。
 *
 * @author hk
 * @date 2026-08-10
 */
public interface ISysPageService extends IService<SysPage> {
    /**
     * 查询页面列表。
     *
     * @param query 查询条件
     * @return 页面列表
     */
    List<SysPage> selectPageList(SysPage query);

    /**
     * 查询全部页面。
     *
     * @return 页面列表
     */
    List<SysPage> selectPageAll();

    /**
     * 按系统和菜单查询页面选项。
     *
     * @param systemId 系统标识
     * @param menuId 菜单标识
     * @return 页面选项列表
     */
    List<SysPage> selectPageOptions(Long systemId, Long menuId);

    /**
     * 查询页面详情。
     *
     * @param pageId 页面标识
     * @param systemId 系统标识
     * @return 页面信息
     */
    SysPage selectPageById(Long pageId, Long systemId);

    /**
     * 查询页面在指定系统中的菜单关联。
     *
     * @param pageId 页面标识
     * @param systemId 系统标识
     * @return 页面关联信息
     */
    SysMenuPage selectPageRelation(Long pageId, Long systemId);

    /**
     * 新增页面。
     *
     * @param page 页面信息
     * @return 影响行数
     */
    int insertPage(SysPage page);

    /**
     * 新增页面并维护菜单关联。
     *
     * @param page 页面信息
     * @param systemId 系统标识
     * @param menuId 菜单标识
     * @return 影响行数
     */
    int insertPageWithMenu(SysPage page, Long systemId, Long menuId);

    /**
     * 批量新增页面。
     *
     * @param list 页面列表
     * @return 影响行数
     */
    int batchInsert(List<SysPage> list);

    /**
     * 修改页面。
     *
     * @param page 页面信息
     * @return 影响行数
     */
    int updatePage(SysPage page);

    /**
     * 修改页面并维护菜单关联。
     *
     * @param page 页面信息
     * @param systemId 系统标识
     * @param menuId 菜单标识
     * @return 影响行数
     */
    int updatePageWithMenu(SysPage page, Long systemId, Long menuId);

    /**
     * 批量修改页面。
     *
     * @param list 页面列表
     * @return 影响行数
     */
    int batchUpdate(List<SysPage> list);

    /**
     * 批量删除页面。
     *
     * @param pageIds 页面标识数组
     * @return 影响行数
     */
    int deletePageByIds(Long[] pageIds);
}
