package com.hk.basicdata.calendar.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.ShiftRuleConvert;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.calendar.domain.excel.ShiftRuleExcel;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.calendar.service.IShiftRuleService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 班次规则导入导出服务，仅支持新增导入。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Service
public class ShiftRuleExcelService extends AbstractExcelService<ShiftRuleExcel, ShiftRule> {

    private final IShiftRuleService businessService;

    private final ShiftRuleConvert converter;

    @Autowired
    private ResourcePoolMapper relatedMapper;

    /**
     * 注册导入导出模型和字段校验转换。
     *
     * @param businessService 业务持久化服务
     * @param converter 业务对象转换器
     */
    public ShiftRuleExcelService(IShiftRuleService businessService, ShiftRuleConvert converter) {
        super(businessService, "shiftRule", "班次规则", converter::toDto);
        this.businessService = businessService;
        this.converter = converter;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出实体
     */
    @Override
    protected List<ShiftRule> selectPersistenceData(ShiftRule query) {
        return converter.toEntityListFromVoList(businessService.selectShiftRuleList(converter.toDto(query)));
    }

    /**
     * 批量查询当前批次的关联对象，不在逐行校验中访问数据库。
     *
     * @param context 当前导入批次上下文
     * @throws ServiceException 请求启用导入更新时抛出
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ShiftRule> context) {
        if (context.updateSupport()) {
            throw new ServiceException("班次规则仅支持新增导入");
        }
        List<String> codes = context.dataList().stream().map(ShiftRule::getPoolCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, ResourcePool> sources = context.getCache(SOURCES, ResourcePool.class);
        BatchQueryUtils.query(codes, batch -> relatedMapper.selectList(
                        Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                .forEach(related -> sources.put(normalize(related.getPoolCode()), related));
        for (ShiftRule row : context.dataList()) {
            ResourcePool related = sources.get(normalize(row.getPoolCode()));
            if (related != null) {
                row.setPoolId(related.getId());
                row.setPoolCode(related.getPoolCode());
                row.setPoolName(related.getPoolName());
            }
        }
    }

    /**
     * 使用批次缓存校验关联有效性。
     *
     * @param item 当前行
     * @param context 当前导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(ShiftRule item, ImportValidationContext<ShiftRule> context, List<String> errors) {
        if (!context.getCache(SOURCES, ResourcePool.class).containsKey(normalize(item.getPoolCode()))) {
            errors.add("资源池编码不存在");
        }
    }
}
