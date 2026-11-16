package com.hk.system.resource.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.resource.domain.SystemMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统和菜单关联表 数据层
 *
 * @author hk
 */
public interface SystemMenuMapper extends BatchMapper<SystemMenu> {

    /**
     * 批量查询指定系统的菜单关系。
     *
     * @param systemIds 系统标识集合
     * @return 系统菜单关系集合
     */
    List<SystemMenu> selectBySystemIds(@Param("systemIds") List<Long> systemIds);

    List<SystemMenu> selectSystemMenuAll();

    List<Long> selectMenuListBySystemId(@Param("systemId") Long systemId);

    /**
     * 查询菜单主表中实际存在的菜单主键。
     *
     * @param menuIds 待校验菜单标识集合
     * @return 实际存在的菜单标识集合
     */
    List<Long> selectExistingMenuIds(@Param("menuIds") List<Long> menuIds);

    List<Long> selectMenuIdsBySystemAndMenuIds(@Param("systemId") Long systemId,
                                               @Param("menuIds") List<Long> menuIds);

    int deleteSystemMenuBySystemId(@Param("systemId") Long systemId);

    int deleteSystemMenuBySystemIds(@Param("systemIds") Long[] systemIds);

    /**
     * 删除指定菜单的全部系统关联。
     *
     * @param menuIds 菜单标识数组
     * @return 删除数量
     */
    int deleteByMenuIds(@Param("menuIds") Long[] menuIds);

    int deleteSystemMenuBySystemIdAndMenuId(@Param("systemId") Long systemId, @Param("menuId") Long menuId);

    int countSystemMenuByMenuId(@Param("menuId") Long menuId);

    int batchSystemMenu(@Param("systemMenuList") List<SystemMenu> systemMenuList);
}
