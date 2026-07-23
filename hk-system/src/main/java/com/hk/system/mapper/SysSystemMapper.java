package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.api.domain.SysSystem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统管理 数据层
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
public interface SysSystemMapper extends BaseMapper<SysSystem> {
    /**
     * Selects systems matching the query.
     * @param system query
     * @return systems
     */
    List<SysSystem> selectSystemList(SysSystem system);

    /**
     * Selects all enabled systems.
     * @return systems
     */
    List<SysSystem> selectSystemAll();

    /**
     * Selects systems granted to a user.
     * @param userId user identifier
     * @return systems
     */
    List<SysSystem> selectSystemListByUserId(Long userId);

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
    SysSystem selectSystemById(Long systemId);

    /**
     * Finds a system by name.
     * @param systemName system name
     * @return system or null
     */
    SysSystem checkSystemNameUnique(String systemName);

    /**
     * Finds a system by code.
     * @param systemCode system code
     * @return system or null
     */
    SysSystem checkSystemCodeUnique(String systemCode);

    /**
     * Inserts a system.
     * @param system system data
     * @return affected rows
     */
    int insertSystem(SysSystem system);

    /**
     * Inserts systems in one statement.
     * @param list systems
     * @return affected rows
     */
    int batchInsert(@Param("list") List<SysSystem> list);

    /**
     * Updates a system.
     * @param system system data
     * @return affected rows
     */
    int updateSystem(SysSystem system);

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
