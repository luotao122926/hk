package com.hk.basicdata.material.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.SupplyMethodConvert;
import com.hk.basicdata.material.domain.Bom;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.material.domain.SupplyMethod;
import com.hk.basicdata.material.domain.dto.SupplyMethodDTO;
import com.hk.basicdata.material.domain.vo.SupplyMethodVO;
import com.hk.basicdata.material.enums.SupplyMethodType;
import com.hk.basicdata.material.mapper.BomMapper;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.planning.mapper.PlanLocationMapper;
import com.hk.basicdata.material.mapper.SupplyMethodMapper;
import com.hk.basicdata.material.service.ISupplyMethodService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesNoFlag;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 物料供应方法业务实现。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
@Service
public class SupplyMethodServiceImpl extends BaseServiceImpl<SupplyMethodMapper, SupplyMethod, SupplyMethodVO>
        implements ISupplyMethodService {

    @Resource
    private SupplyMethodConvert converter;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private PlanLocationMapper locationMapper;

    @Resource
    private BomMapper bomMapper;

    /**
     * 查询应用当前页面数据权限的主数据。
     *
     * @param query 查询条件
     * @return 供应方法列表
     */
    @Override
    public List<SupplyMethodVO> selectSupplyMethodList(SupplyMethodDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectSupplyMethodList",
                () -> getBaseMapper().selectSupplyMethodList(query));
    }

    /**
     * 校验关联和业务规则后新增供应方法。
     *
     * @param dto 供应方法
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertSupplyMethod(SupplyMethodDTO dto) {
        SupplyMethod entity = converter.toEntity(dto);
        entity.setId(null);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(CommonStatus.ENABLED.getCode());
        }
        validateAndFill(entity);
        return save(entity);
    }

    /**
     * 校验关联和业务规则后更新供应方法，支持清空可选字段。
     *
     * @param dto 供应方法
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSupplyMethod(SupplyMethodDTO dto) {
        SupplyMethod original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的物料供应方法不存在");
        }
        SupplyMethod entity = converter.toEntity(dto);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original.getStatus());
        }
        validateAndFill(entity);
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 先确认关联并填充快照，再执行字段校验和默认方法唯一性校验。
     * 工艺路线模块尚未建立，路线编码暂按制造类型必填处理。
     *
     * @param entity 供应方法
     * @throws ServiceException 关联、字段或唯一性不合法时抛出
     */
    private void validateAndFill(SupplyMethod entity) {
        Item item = itemMapper.selectOne(Wrappers.<Item>lambdaQuery()
                .eq(Item::getItemCode, entity.getItemCode()));
        if (item == null) {
            throw new ServiceException("物料编码不存在");
        }
        entity.setItemId(item.getId());
        entity.setItemCode(item.getItemCode());
        entity.setItemName(item.getItemName());
        entity.setPlanLocationId(null);
        entity.setPlanLocationName(null);
        if (entity.getPlanLocationCode() != null && !entity.getPlanLocationCode().isBlank()) {
            PlanLocation location = locationMapper.selectOne(Wrappers.<PlanLocation>lambdaQuery()
                    .eq(PlanLocation::getPlanLocationCode, entity.getPlanLocationCode()));
            if (location == null) {
                throw new ServiceException("计划地点编码不存在");
            }
            entity.setPlanLocationId(location.getId());
            entity.setPlanLocationCode(location.getPlanLocationCode());
            entity.setPlanLocationName(location.getLocationName());
        } else {
            entity.setPlanLocationCode(null);
        }
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if (SupplyMethodType.MANUFACTURE.getCode().equals(entity.getMethodType())
                && !bomMapper.exists(Wrappers.<Bom>lambdaQuery()
                .eq(Bom::getParentMaterialCode, entity.getItemCode())
                .eq(Bom::getVersion, entity.getBomVersion()))) {
            throw new ServiceException("物料与BOM版本未配对存在");
        }
        if (YesNoFlag.YES.getCode().equals(entity.getDefaultFlag())
                && getBaseMapper().exists(Wrappers.<SupplyMethod>lambdaQuery()
                .eq(SupplyMethod::getItemId, entity.getItemId())
                .eq(SupplyMethod::getDefaultFlag, YesNoFlag.YES.getCode())
                .ne(entity.getId() != null, SupplyMethod::getId, entity.getId()))) {
            throw new ServiceException("同一物料最多只能设置一个默认供应方法");
        }
    }
}
