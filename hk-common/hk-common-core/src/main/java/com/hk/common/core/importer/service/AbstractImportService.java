package com.hk.common.core.importer.service;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.importer.model.ImportResult;
import com.hk.common.core.importer.model.ImportValidationContext;
import com.hk.common.core.importer.strategy.ImportStrategy;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.bean.BeanValidators;
import com.hk.common.core.utils.poi.ExcelUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公共导入抽象服务
 *
 * @param <T> 导入数据类型
 */
public abstract class AbstractImportService<T> implements ImportStrategy<T> {
    protected final Validator validator;

    protected final ImportLogService importLogService;

    protected AbstractImportService(Validator validator, ImportLogService importLogService) {
        this.validator = validator;
        this.importLogService = importLogService;
    }

    /**
     * 获取导入实体类型
     *
     * @return 实体类型
     */
    protected abstract Class<T> getEntityClass();

    /**
     * 获取模板名称
     *
     * @return 模板名称
     */
    protected abstract String getSheetName();

    /**
     * 保存单条数据
     *
     * @param item          导入数据
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     */
    protected abstract void saveData(T item, boolean updateSupport, String operName);

    /**
     * 字段合法性校验
     *
     * @param item    导入数据
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateFieldLegal(T item, ImportValidationContext<T> context, List<String> errors) {
    }

    /**
     * 外键有效性校验
     *
     * @param item    导入数据
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateForeignKey(T item, ImportValidationContext<T> context, List<String> errors) {
    }

    /**
     * 数据唯一性校验
     *
     * @param item    导入数据
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateUniqueness(T item, ImportValidationContext<T> context, List<String> errors) {
    }

    /**
     * 导入前置处理
     *
     * @param dataList      导入数据
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     */
    protected void beforeImport(List<T> dataList, boolean updateSupport, String operName) {
    }

    /**
     * 导入后置处理
     *
     * @param result 导入结果
     */
    protected void afterImport(ImportResult result) {
    }

    @Override
    public ImportResult importData(MultipartFile file, boolean updateSupport, String operName) throws IOException {
        List<T> dataList = buildExcelUtil().importExcel(file.getInputStream());
        if (dataList == null || dataList.isEmpty()) {
            throw new ServiceException("导入数据不能为空");
        }
        beforeImport(dataList, updateSupport, operName);
        ImportResult result = new ImportResult();
        result.setBusinessType(getBusinessType());
        result.setTotalCount(dataList.size());
        result.setSuccessCount(0);
        result.setErrorCount(0);

        StringBuilder errorBuilder = new StringBuilder();
        Map<String, Object> sharedAttributes = new HashMap<>();
        for (int i = 0; i < dataList.size(); i++) {
            T item = dataList.get(i);
            int rowNum = i + 2;
            ImportValidationContext<T> context =
                    new ImportValidationContext<>(rowNum, updateSupport, operName, dataList, sharedAttributes);
            List<String> errors = new ArrayList<>();
            validateBean(item, errors);
            validateFieldLegal(item, context, errors);
            validateForeignKey(item, context, errors);
            validateUniqueness(item, context, errors);
            if (!errors.isEmpty()) {
                appendError(errorBuilder, rowNum, errors);
                result.setErrorCount(result.getErrorCount() + 1);
                continue;
            }
            try {
                saveData(item, updateSupport, operName);
                result.setSuccessCount(result.getSuccessCount() + 1);
            } catch (Exception ex) {
                List<String> saveErrors = new ArrayList<>();
                saveErrors.add(resolveErrorMessage(ex));
                appendError(errorBuilder, rowNum, saveErrors);
                result.setErrorCount(result.getErrorCount() + 1);
            }
        }
        result.setErrorLog(errorBuilder.toString());
        result.setMessage(buildMessage(result));
        importLogService.save(result, operName);
        afterImport(result);
        return result;
    }

    @Override
    public void importTemplate(HttpServletResponse response) throws IOException {
        buildExcelUtil().importTemplateExcel(response, getSheetName());
    }

    /**
     * 批次内唯一性校验辅助方法
     *
     * @param key     业务键
     * @param value   校验值
     * @param label   字段名称
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateBatchUnique(String key, Object value, String label, ImportValidationContext<T> context,
                                       List<String> errors) {
        if (value == null || StringUtils.isEmpty(String.valueOf(value))) {
            return;
        }
        Map<Object, Integer> cache = context.getUniqueCache("batch_unique_" + key);
        Integer existedRowNum = cache.putIfAbsent(value, context.getRowNum());
        if (existedRowNum != null) {
            errors.add(label + "重复，首次出现于第" + existedRowNum + "行");
        }
    }

    protected ExcelUtil<T> buildExcelUtil() {
        return new ExcelUtil<>(getEntityClass());
    }

    private void validateBean(T item, List<String> errors) {
        try {
            BeanValidators.validateWithException(validator, item);
        } catch (Exception ex) {
            errors.add(resolveErrorMessage(ex));
        }
    }

    private void appendError(StringBuilder errorBuilder, int rowNum, List<String> errors) {
        if (errorBuilder.length() > 0) {
            errorBuilder.append("\n");
        }
        errorBuilder.append("第").append(rowNum).append("行: ").append(String.join("；", errors));
    }

    private String buildMessage(ImportResult result) {
        return "导入完成，共" + result.getTotalCount() + "条，成功" + result.getSuccessCount() + "条，失败"
                + result.getErrorCount() + "条";
    }

    private String resolveErrorMessage(Exception ex) {
        String message = ex.getMessage();
        return StringUtils.isEmpty(message) ? "未知错误" : message;
    }
}
