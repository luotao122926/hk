package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.domain.PermissionResourceRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户权限资源层级聚合数据访问接口。
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
public interface PermissionResourceMapper extends BatchMapper<PermissionResourceRow> {

    /**
     * 拒绝向权限资源聚合投影执行批量新增。
     *
     * @param entities 权限资源聚合投影集合
     * @return 不返回结果
     * @throws UnsupportedOperationException 权限资源聚合投影不支持写入时抛出
     */
    @Override
    default int executeBatchInsert(List<PermissionResourceRow> entities) {
        throw new UnsupportedOperationException("权限资源聚合投影不支持批量新增");
    }

    /**
     * 拒绝向权限资源聚合投影执行批量修改。
     *
     * @param entities 权限资源聚合投影集合
     * @return 不返回结果
     * @throws UnsupportedOperationException 权限资源聚合投影不支持写入时抛出
     */
    @Override
    default int executeBatchUpdate(List<PermissionResourceRow> entities) {
        throw new UnsupportedOperationException("权限资源聚合投影不支持批量修改");
    }

    /**
     * 查询指定用户类别的完整权限资源层级。
     *
     * @param userId 用户标识
     * @param allAccess 是否绕过角色绑定并访问全部资源
     * @param systemType 系统类型
     * @return 扁平化权限资源集合
     */
    List<PermissionResourceRow> selectResourceRows(@Param("userId") Long userId,
                                                   @Param("allAccess") boolean allAccess,
                                                   @Param("systemType") String systemType);
}
