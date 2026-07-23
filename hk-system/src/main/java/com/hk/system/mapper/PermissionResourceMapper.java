package com.hk.system.mapper;

import com.hk.system.domain.PermissionResourceRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Loads the resources visible to a user in one system/menu/page hierarchy.
 */
public interface PermissionResourceMapper {
    List<PermissionResourceRow> selectResourceRows(@Param("userId") Long userId,
                                                    @Param("admin") boolean admin);
}
