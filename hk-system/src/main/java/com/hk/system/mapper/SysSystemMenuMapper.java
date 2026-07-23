package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysSystemMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统和菜单关联表 数据层
 *
 * @author hk
 */
public interface SysSystemMenuMapper extends BaseMapper<SysSystemMenu> {
    List<SysSystemMenu> selectSystemMenuAll();

    List<Long> selectMenuListBySystemId(@Param("systemId") Long systemId);

    List<Long> selectPageIdsByMenuIds(@Param("menuIds") List<Long> menuIds);

    List<Long> selectMenuIdsBySystemAndMenuIds(@Param("systemId") Long systemId,
                                               @Param("menuIds") List<Long> menuIds);

    int deleteSystemMenuBySystemId(@Param("systemId") Long systemId);

    int deleteSystemMenuBySystemIds(@Param("systemIds") Long[] systemIds);

    int deleteSystemMenuBySystemIdAndMenuId(@Param("systemId") Long systemId, @Param("menuId") Long menuId);

    int countSystemMenuByMenuId(@Param("menuId") Long menuId);

    int batchSystemMenu(@Param("systemMenuList") List<SysSystemMenu> systemMenuList);
}
