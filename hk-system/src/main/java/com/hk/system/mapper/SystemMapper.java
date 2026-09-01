package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.domain.System;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统管理 数据层
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
public interface SystemMapper extends BatchMapper<System> {
    /**
     * 查询符合条件的系统列表。
     *
     * @param system 系统查询条件
     * @return 系统列表
     */
    List<System> selectSystemList(System system);

    /**
     * 查询全部启用的系统。
     *
     * @return 系统列表
     */
    List<System> selectSystemAll();

    /**
     * 查询用户已获授权的系统。
     *
     * @param userId 用户标识
     * @return 系统列表
     */
    List<System> selectSystemListByUserId(Long userId);

    /**
     * 查询角色已获授权的系统标识。
     *
     * @param roleId 角色标识
     * @return 系统标识列表
     */
    List<Long> selectSystemListByRoleId(Long roleId);

    /**
     * 根据名称查询系统。
     *
     * @param systemName 系统名称
     * @return 系统信息，不存在时返回空
     */
    System checkSystemNameUnique(String systemName);

    /**
     * 根据编码查询系统。
     *
     * @param systemCode 系统编码
     * @return 系统信息，不存在时返回空
     */
    System checkSystemCodeUnique(String systemCode);

    /**
     * 统计系统关联的角色数量。
     *
     * @param systemId 系统标识
     * @return 关联数量
     */
    int countRoleSystemBySystemId(Long systemId);

    /**
     * 统计指定类型的系统数量，并可排除当前编辑记录。
     *
     * @param systemType      系统类型
     * @param excludeSystemId 统计时排除的系统标识
     * @return 符合条件的记录数量
     */
    int countSystemByTypeExcludingId(@Param("systemType") String systemType,
                                     @Param("excludeSystemId") Long excludeSystemId);
}
