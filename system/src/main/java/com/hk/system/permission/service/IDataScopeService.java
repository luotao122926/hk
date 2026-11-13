package com.hk.system.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.permission.domain.DataScope;
import com.hk.system.permission.domain.dto.DataScopeDTO;
import com.hk.system.permission.domain.vo.DataScopeVO;

import java.util.List;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * 角色数据权限业务接口。
 *
 * @author hk
 * @date 2026-10-14 13:20:00
 */
public interface IDataScopeService extends IService<DataScope> {

    /**
     * 查询角色配置的数据权限。
     *
     * @param roleId 角色标识
     * @return 数据权限集合
     */
    List<DataScopeVO> selectByRoleId(Long roleId);

    /**
     * 查询角色已授权页面及页面内支持过滤的有效列，不受角色列展示权限限制。
     *
     * @param roleId 被配置角色标识
     * @return 页面、列及可信资源映射
     */
    Map<String, Object> selectMetadataByRoleId(Long roleId);

    /**
     * 保存角色数据权限配置。
     *
     * @param roleId   角色标识
     * @param requests 完整规则集合，空集合表示取消全部授权
     * @return 保存结果
     */
    int replaceRoleDataScope(Long roleId, List<DataScopeDTO> requests);

    /**
     * 使用统一权限服务已加载的用户和有效角色构建快照，异常配置记录在快照中。
     *
     * @param user    数据库最新用户信息
     * @param roleIds 已校验的有效角色标识
     * @return 权限快照
     */
    DataScopePermission getDataScope(UserVO user, List<Long> roleIds);

    /**
     * 删除页面引用的数据权限条件。
     *
     * @param pageIds 页面标识集合
     */
    void removePageReferences(Long[] pageIds);

    /**
     * 删除列引用的数据权限条件。
     *
     * @param columnIds 列标识集合
     */
    void removeColumnReferences(Long[] columnIds);

    /**
     * 删除角色的全部数据权限配置。
     *
     * @param roleId 角色标识
     */
    void deleteByRoleId(Long roleId);

    /**
     * 汇总删除多个角色的全部数据权限配置。
     *
     * @param roleIds 角色标识集合
     */
    void deleteByRoleIds(Collection<Long> roleIds);

    /**
     * 同步被引用页面与列的展示快照，拒绝改变已有过滤字段的业务语义。
     *
     * @param pageIds   修改的页面标识
     * @param columnIds 修改的列标识
     */
    void synchronizeMetadata(Set<Long> pageIds, Set<Long> columnIds);
}

