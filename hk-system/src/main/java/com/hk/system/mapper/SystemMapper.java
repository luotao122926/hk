package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.api.domain.System;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统管理 数据层
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
public interface SystemMapper extends BaseMapper<System> {
    /**
     * Selects systems matching the query.
     * @param system query
     * @return systems
     */
    List<System> selectSystemList(System system);

    /**
     * Selects all enabled systems.
     * @return systems
     */
    List<System> selectSystemAll();

    /**
     * Selects systems granted to a user.
     * @param userId user identifier
     * @return systems
     */
    List<System> selectSystemListByUserId(Long userId);

    /**
     * Selects system identifiers granted to a role.
     * @param roleId role identifier
     * @return system identifiers
     */
    List<Long> selectSystemListByRoleId(Long roleId);

    /**
     * Selects one system.
     * @param systemId system identifier
     * @return system or null
     */
    System selectSystemById(Long systemId);

    /**
     * Finds a system by name.
     * @param systemName system name
     * @return system or null
     */
    System checkSystemNameUnique(String systemName);

    /**
     * Finds a system by code.
     * @param systemCode system code
     * @return system or null
     */
    System checkSystemCodeUnique(String systemCode);

    /**
     * Inserts a system.
     * @param system system data
     * @return affected rows
     */
    int insertSystem(System system);

    /**
     * Inserts systems in one statement.
     * @param list systems
     * @return affected rows
     */
    int batchInsert(@Param("list") List<System> list);

    /**
     * Updates a system.
     * @param system system data
     * @return affected rows
     */
    int updateSystem(System system);

    /**
     * Deletes one system.
     * @param systemId system identifier
     * @return affected rows
     */
    int deleteSystemById(Long systemId);

    /**
     * Deletes systems.
     * @param systemIds system identifiers
     * @return affected rows
     */
    int deleteSystemByIds(Long[] systemIds);

    /**
     * Counts role bindings for a system.
     * @param systemId system identifier
     * @return binding count
     */
    int countRoleSystemBySystemId(Long systemId);

    /**
     * Counts systems of one type while optionally excluding the edited row.
     *
     * @param systemType system type
     * @param excludeSystemId system identifier excluded from the count
     * @return matching row count
     */
    int countSystemByTypeExcludingId(@Param("systemType") String systemType,
                                     @Param("excludeSystemId") Long excludeSystemId);
}
