package com.hk.basicdata.calendar.service.excel;

import com.hk.basicdata.calendar.convert.ShiftRuleConvert;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.domain.excel.ShiftRuleExcel;
import com.hk.basicdata.calendar.service.IShiftRuleService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;


/**
 * 班次规则导入导出服务，仅支持新增导入。
 *
 * @author hk
 * @date 2026-11-11 10:11:36
 */
@Service
public class ShiftRuleExcelService extends AbstractExcelService<ShiftRuleExcel, ShiftRule> {

    @Resource
    private IShiftRuleService businessService;

    @Resource
    private ShiftRuleConvert converter;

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
     * 校验导入模式并按批次预加载编码，统一检查历史重复和批内重复。
     *
     * @param context 当前导入批次上下文
     * @throws ServiceException 请求启用导入更新时抛出
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ShiftRule> context) {
        context.dataList().forEach(row -> {
            if (row.getShiftCode() != null) {
                row.setShiftCode(row.getShiftCode().strip());
            }
        });
        List<String> codes = context.dataList().stream().map(ShiftRule::getShiftCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, String> existing = context.getCache(ImportValidationContext.EXISTING, String.class);
        BatchQueryUtils.query(codes, batch -> businessService.list(Wrappers.<ShiftRule>lambdaQuery()
                .in(ShiftRule::getShiftCode, batch)))
                .forEach(row -> existing.put(normalize(row.getShiftCode()), row.getId().toString()));
    }

    /**
     * 校验导入行的基础字段和起止日期，默认规则允许任一日期为空。
     *
     * @param item 当前导入行
     * @param context 导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateFieldLegal(ShiftRule item, ImportValidationContext<ShiftRule> context,
                                      List<String> errors) {
        super.validateFieldLegal(item, context, errors);
        if (item.getStartDate() != null && item.getEndDate() != null
                && item.getEndDate().isBefore(item.getStartDate())
                && !errors.contains("截止日期不能早于起始日期")) {
            errors.add("截止日期不能早于起始日期");
        }
    }

    /**
     * 获取班次编码唯一键，忽略大小写和尾部空白，与数据库编码比较保持一致。
     *
     * @param item 当前导入行
     * @param context 导入上下文
     * @return 编码唯一键
     */
    @Override
    protected Object getBatchUniqueValue(ShiftRule item, ImportValidationContext<ShiftRule> context) {
        return normalize(item.getShiftCode());
    }

    /**
     * 提供班次编码重复提示。
     *
     * @return 唯一键名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "班次编码";
    }

    /**
     * 导出查询使用查询对象，保留日期范围字段。
     *
     * @return 查询对象类型
     */
    @Override
    public Class<?> getQueryClass() {
        return ShiftRuleDTO.class;
    }

    /**
     * 按页面权限和完整查询条件导出班次规则。
     *
     * @param query 查询对象
     * @return 导出行
     */
    @Override
    public List<ShiftRuleExcel> selectExportDataByQuery(Object query) {
        return converter.toEntityListFromVoList(businessService.selectShiftRuleList((ShiftRuleDTO) query))
                .stream().map(this::convertToExcel).toList();
    }
}
