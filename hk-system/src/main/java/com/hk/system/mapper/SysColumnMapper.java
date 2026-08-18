package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysColumn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 页面固定列数据访问接口。
 *
 * @author hk
 * @date 2026-08-11 11:25:00
 */
public interface SysColumnMapper extends BaseMapper<SysColumn> {

    /**
     * 根据条件查询页面固定列。
     *
     * @param query 列查询条件
     * @return 页面固定列集合
     */
    List<SysColumn> selectColumnList(@Param("query") SysColumn query);

    /**
     * 查询全部页面固定列。
     *
     * @return 页面固定列集合
     */
    List<SysColumn> selectColumnAll();

    /**
     * 根据列标识查询页面固定列。
     *
     * @param columnId 列标识
     * @return 页面固定列，不存在时返回空
     */
    SysColumn selectColumnById(@Param("columnId") Long columnId);

    /**
     * 新增页面固定列。
     *
     * @param column 页面固定列
     * @return 新增数量
     */
    int insertColumn(@Param("column") SysColumn column);

    /**
     * 批量新增页面固定列。
     *
     * @param list 页面固定列集合
     * @return 新增数量
     */
    int batchInsert(@Param("list") List<SysColumn> list);

    /**
     * 修改页面固定列。
     *
     * @param column 页面固定列
     * @return 修改数量
     */
    int updateColumn(@Param("column") SysColumn column);

    /**
     * 批量修改页面固定列。
     *
     * @param list 页面固定列集合
     * @return 修改数量
     */
    int batchUpdate(@Param("list") List<SysColumn> list);

    /**
     * 删除单个页面固定列。
     *
     * @param columnId 列标识
     * @return 删除数量
     */
    int deleteColumnById(@Param("columnId") Long columnId);

    /**
     * 批量删除页面固定列。
     *
     * @param columnIds 列标识数组
     * @return 删除数量
     */
    int deleteColumnByIds(@Param("columnIds") Long[] columnIds);

    /**
     * 将待删除列的直接子节点调整为顶层节点。
     *
     * @param columnIds 待删除列标识数组
     * @return 修改数量
     */
    int clearParentByColumnIds(@Param("columnIds") Long[] columnIds);

    /**
     * 删除指定页面下的固定列。
     *
     * @param pageIds 页面标识数组
     * @return 删除数量
     */
    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    /**
     * 查询用户在指定页面上下文中允许展示的列编码。
     *
     * @param userId 用户标识
     * @param systemId 系统标识
     * @param menuId 菜单标识
     * @param pageId 页面标识
     * @param admin 是否管理员
     * @return 允许展示的列编码集合
     */
    List<String> selectColumnCodes(@Param("userId") Long userId, @Param("systemId") Long systemId,
                                   @Param("menuId") Long menuId, @Param("pageId") Long pageId,
                                   @Param("admin") boolean admin);
}
