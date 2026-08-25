package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.domain.PermissionResourceRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Loads the resources visible to a user in one system/menu/page hierarchy.
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
public interface PermissionResourceMapper extends BatchMapper<PermissionResourceRow> {
    /**
     * Loads the complete resource hierarchy for one user category.
     *
     * @param userId     user identifier
     * @param allAccess  whether role bindings should be bypassed
     * @param systemType requested system type
     * @return flattened permission resource rows
     */
    List<PermissionResourceRow> selectResourceRows(@Param("userId") Long userId,
                                                   @Param("allAccess") boolean allAccess,
                                                   @Param("systemType") String systemType);
}
