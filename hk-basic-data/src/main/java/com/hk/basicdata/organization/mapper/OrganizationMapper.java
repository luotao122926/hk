package com.hk.basicdata.organization.mapper;

import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.organization.domain.dto.OrganizationDTO;
import com.hk.basicdata.organization.domain.vo.OrganizationVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 缁勭粐淇℃伅鏁版嵁璁块棶鎺ュ彛銆? *
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
public interface OrganizationMapper extends BatchMapper<Organization> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ缁勭粐鍒楄〃銆?     *
     *
     * @param query 查询条件
     * @return 缁勭粐淇℃伅鍒楄〃
     */
    List<OrganizationVO> selectOrganizationList(OrganizationDTO query);

    /**
     * 鏌ヨ鍏ㄩ儴鍙€夌粍缁囥€?     *
     *
     * @return 缁勭粐淇℃伅鍒楄〃
     */
    List<OrganizationVO> selectOrganizationOptions();

    /**
     * 鏍规嵁缁勭粐浠ｇ爜鏌ヨ缁勭粐銆?     *
     *
     * @param orgCode 缁勭粐浠ｇ爜
     * @return 缁勭粐淇℃伅锛屼笉瀛樺湪鏃惰繑鍥炵┖
     */
    OrganizationVO selectByOrgCode(String orgCode);

    /**
     * 缁熻鎸囧畾缁勭粐涓嬬殑鐩存帴瀛愮粍缁囨暟閲忋€?     *
     *
     * @param ids 缁勭粐鏍囪瘑闆嗗悎
     * @return 瀛愮粍缁囨暟閲?
     */
    int countChildrenByParentIds(@Param("ids") Collection<Long> ids);

    /**
     * 缁熻鎸囧畾缁勭粐缁戝畾鐨勪骇绾挎暟閲忋€?     *
     *
     * @param ids 缁勭粐鏍囪瘑闆嗗悎
     * @return 缁戝畾浜х嚎鏁伴噺
     */
    int countProductionLinesByOrganizationIds(@Param("ids") Collection<Long> ids);

    /**
     * 缁熻鎸囧畾缁勭粐缁戝畾鐨勪粨搴撴暟閲忋€?     *
     *
     * @param ids 缁勭粐鏍囪瘑闆嗗悎
     * @return 缁戝畾浠撳簱鏁伴噺
     */
    int countWarehousesByOrganizationIds(@Param("ids") Collection<Long> ids);
}
