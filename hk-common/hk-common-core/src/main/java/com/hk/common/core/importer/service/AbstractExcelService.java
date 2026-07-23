package com.hk.common.core.importer.service;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.importer.model.ImportResult;
import com.hk.common.core.importer.model.ImportValidationContext;
import com.hk.common.core.importer.strategy.ImportStrategy;
import com.hk.common.core.exporter.strategy.ExportStrategy;
import com.hk.common.core.utils.ServletUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.bean.BeanValidators;
import com.hk.common.core.utils.poi.ExcelUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;
import java.util.HashSet;
import java.lang.reflect.Field;

/**
 * 公共导入抽象服务
 *
 * @param <T> 导入数据类型
 */
@Service
public abstract class AbstractExcelService<T, M extends IService<T>> implements ImportStrategy<T>, ExportStrategy<T> {

    protected Validator validator;

    protected ImportLogService importLogService;

    protected M service;

    /**
     * 获取导入实体类型
     *
     * @return 实体类型
     */
    public abstract Class<T> getEntityClass();

    /**
     * 获取模板名称
     *
     * @return 模板名称
     */
    protected String getSheetName() {
        return getBusinessType();
    }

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
    @Transactional(rollbackFor = Exception.class)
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
        List<T> validData = new ArrayList<>();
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
            validData.add(item);
        }
        if (!validData.isEmpty()) {
            try {
                saveData(validData, updateSupport, operName);
                result.setSuccessCount(validData.size());
            } catch (Exception ex) {
                if (!errorBuilder.isEmpty()) {
                    errorBuilder.append("\n");
                }
                errorBuilder.append("批量保存失败: ").append(resolveErrorMessage(ex));
                result.setErrorCount(result.getErrorCount() + validData.size());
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

    @Override
    public void export(HttpServletResponse response, List<T> data) {
        ExcelUtil<T> util = buildStrictExportUtil();
        util.exportExcel(response, data, null);
    }

    @Override
    public void exportTemplate(HttpServletResponse response) {
        ExcelUtil<T> util = buildStrictExportUtil();
        util.exportExcel(response, new ArrayList<>(), null);
    }

    protected void saveData(List<T> dataList, boolean updateSupport, String operName) {
        TableInfo tableInfo = TableInfoHelper.getTableInfo(getEntityClass());
        if (tableInfo == null || StringUtils.isEmpty(tableInfo.getKeyProperty())) {
            throw new ServiceException("Excel实体未配置主键: " + getEntityClass().getName());
        }
        List<T> inserts = new ArrayList<>();
        List<T> updates = new ArrayList<>();
        for (T item : dataList) {
            Object id = new BeanWrapperImpl(item).getPropertyValue(tableInfo.getKeyProperty());
            if (updateSupport && id != null) {
                setAuditUser(item, operName, false);
                updates.add(item);
            } else {
                setAuditUser(item, operName, true);
                inserts.add(item);
            }
        }
        if (!inserts.isEmpty()) {
            service.saveBatch(inserts);
        }
        if (!updates.isEmpty()) {
            service.updateBatchById(updates);
        }
    }

    private ExcelUtil<T> buildStrictExportUtil() {
        String scopeKey = requiredHeader("X-System-Id") + ":" + requiredHeader("X-Menu-Id") + ":"
                + requiredHeader("X-Page-Id");
        @SuppressWarnings("unchecked")
        Map<String, Set<String>> scopes = SecurityContextHolder.get(
                SecurityConstants.COLUMN_PERMISSION_SCOPES, Map.class);
        Set<String> allowedCodes = scopes == null ? Set.of() : scopes.getOrDefault(scopeKey, Set.of());
        Set<String> entityFields = new HashSet<>();
        for (Class<?> type = getEntityClass(); type != null; type = type.getSuperclass()) {
            Arrays.stream(type.getDeclaredFields()).map(Field::getName).forEach(entityFields::add);
        }
        String[] fields = allowedCodes.stream().filter(entityFields::contains).distinct().toArray(String[]::new);
        if (fields.length == 0) {
            throw new ServiceException("当前页面没有可导出的列权限");
        }
        ExcelUtil<T> util = buildExcelUtil();
        util.showColumnStrict(fields);
        return util;
    }

    private void setAuditUser(T item, String operName, boolean insert) {
        BeanWrapperImpl wrapper = new BeanWrapperImpl(item);
        String property = insert ? "createBy" : "updateBy";
        if (wrapper.isWritableProperty(property)) {
            wrapper.setPropertyValue(property, operName);
        }
    }

    private String requiredHeader(String name) {
        String value = ServletUtils.getRequest().getHeader(name);
        if (!StringUtils.hasText(value)) {
            throw new ServiceException("导出请求缺少页面权限上下文: " + name);
        }
        try {
            return Long.valueOf(value).toString();
        } catch (NumberFormatException ex) {
            throw new ServiceException("无效的页面权限上下文: " + name);
        }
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
        if (!errorBuilder.isEmpty()) {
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
